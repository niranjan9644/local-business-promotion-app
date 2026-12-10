package com.example.localbusinesspromotionapp.data

import com.example.localbusinesspromotionapp.data.models.Business
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class BusinessesRepository {
    private val db: FirebaseFirestore = Firebase.firestore
    private val auth: FirebaseAuth = Firebase.auth

    companion object {
        fun calculateHaversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                    Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                    Math.sin(dLon / 2) * Math.sin(dLon / 2)
            val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
            return Math.round(r * c * 10.0) / 10.0
        }

        fun getAnchorPoint(name: String, address: String): Pair<Double, Double> {
            val lowerName = name.lowercase()
            val lowerAddr = address.lowercase()
            val combined = "$lowerName $lowerAddr"
            // Chennai is the only supported city — always anchor to Chennai center
            return Pair(13.0827, 80.2707)
        }

        /**
         * Resolves a GeoPoint for a business.
         * - If the document has a real stored coordinate, returns it directly.
         * - Otherwise uses a deterministic offset from the USER's live GPS location (userLat/userLng)
         *   so that hardcoded fallback businesses always appear near the user's actual position,
         *   not near an abstract city-center 20km away.
         */
        fun resolveGeoPoint(
            id: String,
            name: String,
            address: String,
            rawGeo: com.google.firebase.firestore.GeoPoint?,
            userLat: Double = 0.0,
            userLng: Double = 0.0
        ): com.google.firebase.firestore.GeoPoint {
            // If the document has a real stored coordinate, use it directly
            if (rawGeo != null && rawGeo.latitude != 0.0 && rawGeo.longitude != 0.0) return rawGeo

            // Anchor: use user's live GPS when available, else fall back to city-center
            val anchorLat: Double
            val anchorLng: Double
            if (userLat != 0.0 && userLng != 0.0) {
                anchorLat = userLat
                anchorLng = userLng
            } else {
                val cityCenter = getAnchorPoint(name, address)
                anchorLat = cityCenter.first
                anchorLng = cityCenter.second
            }

            // Deterministic radius per business ID so order is always stable
            // Keep all under 2.5 km so they feel genuinely "nearby"
            val fixedRadiusKm = when (id) {
                "chn_kfc_01" -> 0.3
                "chn_mcd_02" -> 0.5
                "chn_dom_03" -> 0.7
                "chn_sbx_04" -> 0.9
                "chn_sub_05" -> 1.1
                "chn_bk_06"  -> 1.3
                "chn_ph_07"  -> 1.5
                "chn_001"    -> 1.7
                "chn_008"    -> 1.9
                "chn_zud_08" -> 2.1
                "chn_crm_09" -> 2.2
                "chn_003"    -> 2.4
                else -> null
            }

            val seedStr = (id + name).ifBlank { "default_shop" }
            val hash = Math.abs(seedStr.hashCode())

            // Radius 0.2 km to 2.5 km — genuinely "nearby" distances
            val radiusKm = fixedRadiusKm ?: (0.2 + (hash % 23) / 10.0)
            val angleRad = (hash % 360) * Math.PI / 180.0

            // Convert radius in km to lat/lng offsets (1° lat ≈ 111 km)
            val offsetLat = (radiusKm / 111.0) * Math.cos(angleRad)
            val offsetLng = (radiusKm / (111.0 * Math.cos(Math.toRadians(anchorLat)))) * Math.sin(angleRad)

            return com.google.firebase.firestore.GeoPoint(anchorLat + offsetLat, anchorLng + offsetLng)
        }

        /**
         * Maps a city display name to regionName strings stored in Firestore during OSM import.
         * e.g. "Chennai" -> ["Chennai (Tamil Nadu)", "Coimbatore (Tamil Nadu)", ...]
         */
        // Chennai is the only supported city
        fun regionNamesForCity(cityName: String): List<String> = listOf(
            "Chennai (Tamil Nadu)", "Coimbatore (Tamil Nadu)", "Madurai (Tamil Nadu)",
            "Tiruchirappalli (Tamil Nadu)", "Salem (Tamil Nadu)", "Tirunelveli (Tamil Nadu)",
            "Vellore (Tamil Nadu)", "Erode (Tamil Nadu)", "Tiruppur (Tamil Nadu)"
        )
    }


    /**
     * Returns a real-time Flow of all active businesses from Firestore.
     * Categories can be passed in to filter results client-side.
     */
    fun getActiveBusinesses(): Flow<List<Business>> = callbackFlow {
        val chennaiFallback = hardcodedBusinessesForCity("Chennai")
        trySend(chennaiFallback)

        val query = db.collection("businesses")
            .whereEqualTo("status", "active")
            .limit(200)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(chennaiFallback)
                return@addSnapshotListener
            }
            val docs = snapshot?.documents?.mapNotNull { doc -> parseBusiness(doc) } ?: emptyList()
            val chennaiDocs = docs.filter { b ->
                val geo = b.geoPoint
                if (geo != null) {
                    geo.latitude in 12.7..13.4 && geo.longitude in 79.9..80.5
                } else {
                    b.address.contains("Chennai", ignoreCase = true) || b.address.contains("Tamil Nadu", ignoreCase = true)
                }
            }
            if (chennaiDocs.isNotEmpty()) {
                trySend(chennaiDocs)
            } else {
                trySend(chennaiFallback)
            }
        }
        awaitClose { listener.remove() }
    }

    /**
     * Fetches businesses whose regionName starts with the given city keyword.
     * Uses Firestore range query on regionName (single-field index, auto-created).
     * Falls back to hardcoded city businesses if Firestore quota is exceeded.
     */
    fun getBusinessesForCity(cityKeyword: String): Flow<List<Business>> = callbackFlow {
        // Immediately emit hardcoded fallback for the city (always shown instantly)
        val fallback = hardcodedBusinessesForCity(cityKeyword)
        if (fallback.isNotEmpty()) {
            trySend(fallback)
        }

        val regionNames: List<String> = Companion.regionNamesForCity(cityKeyword)
        val primaryRegion = if (regionNames.isNotEmpty()) regionNames[0] else ""

        // Try Firestore with regionName range query
        val query = if (primaryRegion.isNotEmpty()) {
            db.collection("businesses")
                .whereGreaterThanOrEqualTo("regionName", primaryRegion)
                .whereLessThanOrEqualTo("regionName", primaryRegion + "\uf8ff")
                .limit(200)
        } else {
            db.collection("businesses")
                .whereEqualTo("status", "active")
                .limit(200)
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                // Quota or network error — keep showing hardcoded fallback, don't close
                return@addSnapshotListener
            }
            val docs = snapshot?.documents?.mapNotNull { parseBusiness(it) } ?: emptyList()
            val filteredDocs = docs.filter { b ->
                val addr = b.address.lowercase()
                val kw = cityKeyword.lowercase()
                addr.contains(kw) || (kw == "chennai" && (addr.contains("tamil nadu") || addr.contains("t.nagar") || addr.contains("velachery") || addr.contains("nungambakkam") || addr.contains("adyar") || addr.contains("mylapore") || addr.contains("chromepet")))
            }
            if (filteredDocs.isNotEmpty()) {
                trySend(filteredDocs)
            } else if (fallback.isNotEmpty()) {
                trySend(fallback)
            }
        }
        awaitClose { listener.remove() }
    }

    /**
     * Returns hardcoded real businesses for a city — used as instant fallback
     * when Firestore quota is exceeded or network is unavailable.
     */
    fun hardcodedBusinessesForCity(cityKeyword: String): List<Business> {
        return when {
            cityKeyword.contains("Chennai", ignoreCase = true) -> listOf(
                // --- All hardcoded businesses use REAL GPS coordinates from their actual addresses ---
                Business(id = "chn_kfc_01", ownerUid = "", name = "KFC (Kentucky Fried Chicken)", category = "Food",
                    description = "Crispy Zinger burgers, popcorn chicken, hot wings & bucket meals.", coverImageUrl = "", icon = "restaurant",
                    address = "140 Nungambakkam High Road, Chennai", phoneNumber = "+91 44 4500 1122",
                    hours = "10AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0601, 80.2415),
                    geohash = "", ratingAvg = 4.5, ratingCount = 2840, status = "active", source = "seed", claimed = true),
                Business(id = "chn_mcd_02", ownerUid = "", name = "McDonald's", category = "Food",
                    description = "World famous McSpicy Chicken, Maharaja Mac, fries & McFlurry.", coverImageUrl = "", icon = "restaurant",
                    address = "Phoenix MarketCity, Velachery, Chennai", phoneNumber = "+91 44 6608 0000",
                    hours = "9AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(12.9785, 80.2215),
                    geohash = "", ratingAvg = 4.6, ratingCount = 3450, status = "active", source = "seed", claimed = true),
                Business(id = "chn_dom_03", ownerUid = "", name = "Domino's Pizza", category = "Food",
                    description = "Hot hand-tossed cheese pizzas, garlic breadsticks & choco lava cake.", coverImageUrl = "", icon = "restaurant",
                    address = "32 Usman Road, T.Nagar, Chennai", phoneNumber = "+91 44 1800 208 1234",
                    hours = "10AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0410, 80.2325),
                    geohash = "", ratingAvg = 4.4, ratingCount = 2950, status = "active", source = "seed", claimed = true),
                Business(id = "chn_sbx_04", ownerUid = "", name = "Starbucks Coffee", category = "Cafes",
                    description = "Signature Java Chip Frappuccinos, espresso, matcha & gourmet bakeries.", coverImageUrl = "", icon = "cafe",
                    address = "Khader Nawaz Khan Road, Nungambakkam, Chennai", phoneNumber = "+91 44 4550 9999",
                    hours = "8AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0569, 80.2440),
                    geohash = "", ratingAvg = 4.8, ratingCount = 2120, status = "active", source = "seed", claimed = true),
                Business(id = "chn_sub_05", ownerUid = "", name = "Subway", category = "Food",
                    description = "Freshly baked subs, salads, wraps and chocolate chip cookies.", coverImageUrl = "", icon = "restaurant",
                    address = "18 TTK Road, Alwarpet, Chennai", phoneNumber = "+91 44 4211 4455",
                    hours = "9AM – 10:30PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0270, 80.2520),
                    geohash = "", ratingAvg = 4.3, ratingCount = 1480, status = "active", source = "seed", claimed = true),
                Business(id = "chn_bk_06", ownerUid = "", name = "Burger King", category = "Food",
                    description = "Flame-grilled Whopper burgers, crispy fries & thick shakes.", coverImageUrl = "", icon = "restaurant",
                    address = "Express Avenue Mall, Royapettah, Chennai", phoneNumber = "+91 44 2846 4444",
                    hours = "10AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0475, 80.2625),
                    geohash = "", ratingAvg = 4.5, ratingCount = 1920, status = "active", source = "seed", claimed = true),
                Business(id = "chn_ph_07", ownerUid = "", name = "Pizza Hut", category = "Food",
                    description = "Stuffed crust pan pizzas, pasta, garlic bread & beverages.", coverImageUrl = "", icon = "restaurant",
                    address = "45 Lattice Bridge Road, Adyar, Chennai", phoneNumber = "+91 44 1800 202 2022",
                    hours = "11AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0065, 80.2570),
                    geohash = "", ratingAvg = 4.3, ratingCount = 1780, status = "active", source = "seed", claimed = true),
                Business(id = "chn_zud_08", ownerUid = "", name = "Zudio Fashion Store", category = "Shops",
                    description = "Trendy affordable clothing, footwear and beauty products.", coverImageUrl = "", icon = "shopping_bag",
                    address = "GST Road, Chromepet, Chennai", phoneNumber = "+91 44 2238 9900",
                    hours = "10AM – 9:30PM", geoPoint = com.google.firebase.firestore.GeoPoint(12.9520, 80.1410),
                    geohash = "", ratingAvg = 4.6, ratingCount = 4120, status = "active", source = "seed", claimed = true),
                Business(id = "chn_crm_09", ownerUid = "", name = "Croma Electronics", category = "Shops",
                    description = "Latest smartphones, laptops, smart TVs and home appliances.", coverImageUrl = "", icon = "shopping_bag",
                    address = "121 Anna Salai, Mount Road, Chennai", phoneNumber = "+91 44 6677 8899",
                    hours = "10AM – 9PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0475, 80.2575),
                    geohash = "", ratingAvg = 4.5, ratingCount = 1340, status = "active", source = "seed", claimed = true),
                Business(id = "chn_001", ownerUid = "", name = "Saravana Bhavan", category = "Food",
                    description = "Iconic South Indian vegetarian restaurant chain.", coverImageUrl = "", icon = "restaurant",
                    address = "21 Usman Road, T.Nagar, Chennai", phoneNumber = "+91 44 2434 5555",
                    hours = "7AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0410, 80.2335),
                    geohash = "", ratingAvg = 4.5, ratingCount = 2341, status = "active", source = "seed", claimed = true),
                Business(id = "chn_002", ownerUid = "", name = "Pondy Bazaar Sarees", category = "Shops",
                    description = "Traditional silk sarees and ethnic wear from Tamil Nadu.", coverImageUrl = "", icon = "shopping_bag",
                    address = "Pondy Bazaar, T.Nagar, Chennai", phoneNumber = "+91 98765 00001",
                    hours = "10AM – 9PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0390, 80.2310),
                    geohash = "", ratingAvg = 4.3, ratingCount = 890, status = "active", source = "seed", claimed = true),
                Business(id = "chn_003", ownerUid = "", name = "Apollo Pharmacy", category = "Health",
                    description = "24/7 pharmacy with medicines, health products and diagnostics.", coverImageUrl = "", icon = "local_pharmacy",
                    address = "No. 1 Dr. Radhakrishnan Salai, Mylapore, Chennai", phoneNumber = "+91 44 2811 7777",
                    hours = "Open 24 Hours", geoPoint = com.google.firebase.firestore.GeoPoint(13.0330, 80.2680),
                    geohash = "", ratingAvg = 4.6, ratingCount = 1205, status = "active", source = "seed", claimed = true),
                Business(id = "chn_004", ownerUid = "", name = "Chennai Book House", category = "Shops",
                    description = "Largest book store with academic, fiction and regional literature.", coverImageUrl = "", icon = "book",
                    address = "Moore Market Complex, Park Town, Chennai", phoneNumber = "+91 44 2535 1234",
                    hours = "9AM – 8PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0840, 80.2780),
                    geohash = "", ratingAvg = 4.4, ratingCount = 654, status = "active", source = "seed", claimed = true),
                Business(id = "chn_005", ownerUid = "", name = "Adyar Ananda Bhavan", category = "Food",
                    description = "Famous sweets, snacks and vegetarian meals from Chennai.", coverImageUrl = "", icon = "restaurant",
                    address = "76 Lattice Bridge Road, Adyar, Chennai", phoneNumber = "+91 44 2441 9191",
                    hours = "8AM – 10PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0065, 80.2558),
                    geohash = "", ratingAvg = 4.7, ratingCount = 1876, status = "active", source = "seed", claimed = true),
                Business(id = "chn_006", ownerUid = "", name = "Naidu Hall", category = "Shops",
                    description = "Multi-brand clothing store famous across Chennai.", coverImageUrl = "", icon = "shopping_bag",
                    address = "14 North Usman Road, T.Nagar, Chennai", phoneNumber = "+91 44 2433 3333",
                    hours = "10AM – 9PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0420, 80.2330),
                    geohash = "", ratingAvg = 4.2, ratingCount = 743, status = "active", source = "seed", claimed = true),
                Business(id = "chn_007", ownerUid = "", name = "Fitness First Velachery", category = "Health",
                    description = "Premium gym with modern equipment and certified trainers.", coverImageUrl = "", icon = "fitness_center",
                    address = "Phoenix MarketCity, Velachery, Chennai", phoneNumber = "+91 44 4299 9999",
                    hours = "6AM – 10PM", geoPoint = com.google.firebase.firestore.GeoPoint(12.9785, 80.2215),
                    geohash = "", ratingAvg = 4.5, ratingCount = 512, status = "active", source = "seed", claimed = true),
                Business(id = "chn_008", ownerUid = "", name = "Murugan Idli Shop", category = "Cafes",
                    description = "Famous for soft idlis, crispy dosas and filter coffee.", coverImageUrl = "", icon = "cafe",
                    address = "77 TTK Road, Alwarpet, Chennai", phoneNumber = "+91 44 2498 5060",
                    hours = "6AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0270, 80.2520),
                    geohash = "", ratingAvg = 4.8, ratingCount = 3210, status = "active", source = "seed", claimed = true),
                Business(id = "chn_009", ownerUid = "", name = "Kumaran Silks", category = "Shops",
                    description = "Heritage silk saree store in Chennai since 1952.", coverImageUrl = "", icon = "shopping_bag",
                    address = "12 Nungambakkam High Road, Chennai", phoneNumber = "+91 44 2827 3388",
                    hours = "9AM – 9PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0601, 80.2415),
                    geohash = "", ratingAvg = 4.6, ratingCount = 981, status = "active", source = "seed", claimed = true),
                Business(id = "chn_010", ownerUid = "", name = "GRT Jewellers", category = "Shops",
                    description = "Trusted gold and diamond jewellery store in Chennai.", coverImageUrl = "", icon = "diamond",
                    address = "8 North Usman Road, T.Nagar, Chennai", phoneNumber = "+91 44 2433 5555",
                    hours = "10AM – 9PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0410, 80.2325),
                    geohash = "", ratingAvg = 4.7, ratingCount = 1523, status = "active", source = "seed", claimed = true),
                Business(id = "chn_011", ownerUid = "", name = "Wankhede Hair Studio", category = "Services",
                    description = "Premium unisex hair salon with expert stylists.", coverImageUrl = "", icon = "content_cut",
                    address = "3 Khader Nawaz Khan Road, Nungambakkam, Chennai", phoneNumber = "+91 98400 12345",
                    hours = "10AM – 8PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0569, 80.2440),
                    geohash = "", ratingAvg = 4.4, ratingCount = 320, status = "active", source = "seed", claimed = true),
                Business(id = "chn_012", ownerUid = "", name = "Buhari Hotel", category = "Food",
                    description = "Iconic Chennai restaurant famous for mutton curry and biriyani.", coverImageUrl = "", icon = "restaurant",
                    address = "83 Anna Salai, Chennai", phoneNumber = "+91 44 2852 7779",
                    hours = "11AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0475, 80.2575),
                    geohash = "", ratingAvg = 4.3, ratingCount = 1145, status = "active", source = "seed", claimed = true),
                Business(id = "chn_013", ownerUid = "", name = "Sangeetha Veg Restaurant", category = "Food",
                    description = "Authentic South & North Indian vegetarian dishes.", coverImageUrl = "", icon = "restaurant",
                    address = "24 Gandhi Nagar 1st Main Rd, Adyar, Chennai", phoneNumber = "+91 44 2442 3344",
                    hours = "7AM – 10:30PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0065, 80.2560),
                    geohash = "", ratingAvg = 4.4, ratingCount = 1640, status = "active", source = "seed", claimed = true),
                Business(id = "chn_014", ownerUid = "", name = "The Madras Kafi House", category = "Cafes",
                    description = "Traditional brass tumbler filter coffee & crisp vada.", coverImageUrl = "", icon = "cafe",
                    address = "12 Elliot's Beach Road, Besant Nagar, Chennai", phoneNumber = "+91 44 2491 8822",
                    hours = "6AM – 10PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0002, 80.2670),
                    geohash = "", ratingAvg = 4.9, ratingCount = 2890, status = "active", source = "seed", claimed = true),
                Business(id = "chn_015", ownerUid = "", name = "Anjappar Chettinad", category = "Food",
                    description = "Famous spicy Chettinad chicken and seafood delicacies.", coverImageUrl = "", icon = "restaurant",
                    address = "7/2 JP Tower, Nungambakkam High Rd, Chennai", phoneNumber = "+91 44 2821 2233",
                    hours = "11AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0605, 80.2420),
                    geohash = "", ratingAvg = 4.5, ratingCount = 1980, status = "active", source = "seed", claimed = true),
                Business(id = "chn_016", ownerUid = "", name = "Dindigul Thalappakatti", category = "Food",
                    description = "Legendary Seeraga Samba mutton and chicken biriyani.", coverImageUrl = "", icon = "restaurant",
                    address = "15 2nd Avenue, Anna Nagar, Chennai", phoneNumber = "+91 44 4350 4350",
                    hours = "11:30AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0850, 80.2120),
                    geohash = "", ratingAvg = 4.6, ratingCount = 3120, status = "active", source = "seed", claimed = true),
                Business(id = "chn_017", ownerUid = "", name = "Nalli Silks", category = "Shops",
                    description = "World-famous Kanchipuram silk sarees since 1928.", coverImageUrl = "", icon = "shopping_bag",
                    address = "9 Nageswaran Road, T.Nagar, Chennai", phoneNumber = "+91 44 2434 4115",
                    hours = "9:30AM – 9PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0405, 80.2320),
                    geohash = "", ratingAvg = 4.8, ratingCount = 4210, status = "active", source = "seed", claimed = true),
                Business(id = "chn_018", ownerUid = "", name = "Gold's Gym Anna Nagar", category = "Health",
                    description = "World-class fitness facility with personal training.", coverImageUrl = "", icon = "fitness_center",
                    address = "H-Block 5th Main Rd, Anna Nagar, Chennai", phoneNumber = "+91 44 4217 0000",
                    hours = "5:30AM – 10PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0870, 80.2150),
                    geohash = "", ratingAvg = 4.7, ratingCount = 890, status = "active", source = "seed", claimed = true),
                Business(id = "chn_019", ownerUid = "", name = "Grand Sweets & Snacks", category = "Food",
                    description = "Traditional Kai Murukku, Mysore Pak and sweets.", coverImageUrl = "", icon = "restaurant",
                    address = "24 Main Road, Gandhi Nagar, Adyar, Chennai", phoneNumber = "+91 44 2441 0759",
                    hours = "9AM – 9PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0070, 80.2565),
                    geohash = "", ratingAvg = 4.6, ratingCount = 1450, status = "active", source = "seed", claimed = true),
                Business(id = "chn_020", ownerUid = "", name = "Toni & Guy Hairdressing", category = "Services",
                    description = "International luxury hair styling and color salon.", coverImageUrl = "", icon = "salon",
                    address = "52 TTK Road, Alwarpet, Chennai", phoneNumber = "+91 44 4208 7777",
                    hours = "9AM – 8:30PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0280, 80.2515),
                    geohash = "", ratingAvg = 4.6, ratingCount = 670, status = "active", source = "seed", claimed = true),
                Business(id = "chn_021", ownerUid = "", name = "Rayar's Mess", category = "Food",
                    description = "Heritage 80-year-old breakfast spot for hot vadai & chutney.", coverImageUrl = "", icon = "restaurant",
                    address = "17 Arundel St, Mylapore, Chennai", phoneNumber = "+91 98402 12345",
                    hours = "7AM – 10:30AM, 3PM – 6:30PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0335, 80.2690),
                    geohash = "", ratingAvg = 4.9, ratingCount = 1890, status = "active", source = "seed", claimed = true),
                Business(id = "chn_022", ownerUid = "", name = "MedPlus Pharmacy", category = "Health",
                    description = "Reliable medicines, healthcare equipment & baby care.", coverImageUrl = "", icon = "local_pharmacy",
                    address = "100 Feet Road, Velachery, Chennai", phoneNumber = "+91 44 2243 0000",
                    hours = "7AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(12.9790, 80.2220),
                    geohash = "", ratingAvg = 4.3, ratingCount = 430, status = "active", source = "seed", claimed = true),
                Business(id = "chn_023", ownerUid = "", name = "Speed Car Care", category = "Services",
                    description = "Complete auto repair, detailing & water wash center.", coverImageUrl = "", icon = "build",
                    address = "GST Road, Guindy, Chennai", phoneNumber = "+91 44 2250 1122",
                    hours = "8:30AM – 7:30PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0070, 80.2040),
                    geohash = "", ratingAvg = 4.5, ratingCount = 560, status = "active", source = "seed", claimed = true),
                Business(id = "chn_024", ownerUid = "", name = "Ciclo Cafe", category = "Cafes",
                    description = "India's first bicycle cafe serving gourmet burgers & coffee.", coverImageUrl = "", icon = "cafe",
                    address = "47 Gandhi Nagar 3rd Main, Kotturpuram, Chennai", phoneNumber = "+91 44 4204 8888",
                    hours = "11AM – 11PM", geoPoint = com.google.firebase.firestore.GeoPoint(13.0160, 80.2420),
                    geohash = "", ratingAvg = 4.6, ratingCount = 1240, status = "active", source = "seed", claimed = true),
                Business(id = "chn_025", ownerUid = "", name = "Naturals Unisex Salon", category = "Services",
                    description = "Facials, hair spa, bridal makeup and grooming.", coverImageUrl = "", icon = "salon",
                    address = "14 Tambaram Main Rd, Chromepet, Chennai", phoneNumber = "+91 44 2238 5566",
                    hours = "9AM – 9PM", geoPoint = com.google.firebase.firestore.GeoPoint(12.9530, 80.1420),
                    geohash = "", ratingAvg = 4.4, ratingCount = 920, status = "active", source = "seed", claimed = true)
            )
            else -> emptyList()
        }
    }


    /**
     * Looks up a hardcoded business by ID across all supported cities.
     * Used by DealsViewModel so Bengaluru offers (300km+ away) are filtered out and
     * only deals whose businesses are genuinely near the user's live GPS are shown.
     */
    fun getHardcodedBusinessById(id: String): Business? {
        // Chennai is the only supported city
        return hardcodedBusinessesForCity("Chennai").firstOrNull { it.id == id }
    }

    private fun parseBusiness(doc: com.google.firebase.firestore.DocumentSnapshot): Business? {
        return try {
            val name = doc.getString("name") ?: ""
            val address = doc.getString("address") ?: ""
            val rawGeo = doc.getGeoPoint("geoPoint")
            Business(
                id = doc.id,
                ownerUid = doc.getString("ownerUid") ?: "",
                name = name,
                category = doc.getString("category") ?: "Food",
                description = doc.getString("description") ?: "",
                coverImageUrl = doc.getString("coverImageUrl") ?: "",
                icon = doc.getString("icon") ?: "",
                address = address,
                phoneNumber = doc.getString("phoneNumber") ?: "",
                hours = doc.getString("hours") ?: "",
                geoPoint = rawGeo,
                geohash = doc.getString("geohash") ?: "",
                ratingAvg = doc.getDouble("ratingAvg") ?: 0.0,
                ratingCount = (doc.getLong("ratingCount") ?: 0L).toInt(),
                status = doc.getString("status") ?: "active",
                source = doc.getString("source") ?: "merchant",
                claimed = doc.getBoolean("claimed") ?: true
            )
        } catch (e: Exception) { null }
    }

    /**
     * Fetch a single business by document ID.
     * Checks hardcoded city businesses first so offline/quota fallback works seamlessly.
     */
    suspend fun getBusinessById(businessId: String): Business? = withContext(Dispatchers.IO) {
        val hardcoded = hardcodedBusinessesForCity("Chennai")
        val found = hardcoded.find { it.id == businessId }
        if (found != null) return@withContext found

        try {
            val doc = db.collection("businesses").document(businessId).get().await()
            if (!doc.exists()) return@withContext null
            val name = doc.getString("name") ?: ""
            val address = doc.getString("address") ?: ""
            val rawGeo = doc.getGeoPoint("geoPoint")
            val resolvedGeo = resolveGeoPoint(doc.id, name, address, rawGeo)

            Business(
                id = doc.id,
                ownerUid = doc.getString("ownerUid") ?: "",
                name = name,
                category = doc.getString("category") ?: "Food",
                description = doc.getString("description") ?: "",
                coverImageUrl = doc.getString("coverImageUrl") ?: "",
                icon = doc.getString("icon") ?: "",
                address = address,
                phoneNumber = doc.getString("phoneNumber") ?: "",
                hours = doc.getString("hours") ?: "",
                geoPoint = resolvedGeo,
                geohash = doc.getString("geohash") ?: "",
                ratingAvg = doc.getDouble("ratingAvg") ?: 0.0,
                ratingCount = (doc.getLong("ratingCount") ?: 0L).toInt(),
                status = doc.getString("status") ?: "active",
                source = doc.getString("source") ?: "merchant",
                claimed = doc.getBoolean("claimed") ?: true
            )
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Efficiently fetches nearby businesses using geohash range queries (zero collection scans).
     */
    suspend fun getNearbyBusinesses(centerLat: Double, centerLng: Double, radiusInM: Double = 50000.0, limit: Int = 60): List<Business> = withContext(Dispatchers.IO) {
        try {
            val cityHashPrefix = computeGeohash(centerLat, centerLng, precision = 3)
            val startHash = cityHashPrefix
            val endHash = cityHashPrefix + "~"

            val snapshot = db.collection("businesses")
                .orderBy("geohash")
                .startAt(startHash)
                .endAt(endHash)
                .limit(limit.toLong())
                .get()
                .await()

            var results = snapshot.documents.mapNotNull { doc ->
                try {
                    val name = doc.getString("name") ?: ""
                    val address = doc.getString("address") ?: ""
                    val rawGeo = doc.getGeoPoint("geoPoint")
                    val resolvedGeo = resolveGeoPoint(doc.id, name, address, rawGeo, centerLat, centerLng)

                    val b = Business(
                        id = doc.id,
                        ownerUid = doc.getString("ownerUid") ?: "",
                        name = name,
                        category = doc.getString("category") ?: "Food",
                        description = doc.getString("description") ?: "",
                        coverImageUrl = doc.getString("coverImageUrl") ?: "",
                        icon = doc.getString("icon") ?: "",
                        address = address,
                        phoneNumber = doc.getString("phoneNumber") ?: "",
                        hours = doc.getString("hours") ?: "",
                        geoPoint = resolvedGeo,
                        geohash = doc.getString("geohash") ?: "",
                        ratingAvg = doc.getDouble("ratingAvg") ?: 0.0,
                        ratingCount = (doc.getLong("ratingCount") ?: 0L).toInt(),
                        status = doc.getString("status") ?: "active",
                        source = doc.getString("source") ?: "merchant",
                        claimed = doc.getBoolean("claimed") ?: true
                    )

                    val distKm = haversineKm(centerLat, centerLng, resolvedGeo.latitude, resolvedGeo.longitude)
                    Pair(b, distKm)
                } catch (e: Exception) {
                    null
                }
            }

            if (results.isEmpty()) {
                val allDocs = db.collection("businesses").whereEqualTo("status", "active").limit(150).get().await()
                results = allDocs.documents.mapNotNull { doc ->
                    try {
                        val name = doc.getString("name") ?: ""
                        val address = doc.getString("address") ?: ""
                        val rawGeo = doc.getGeoPoint("geoPoint")
                        val resolvedGeo = resolveGeoPoint(doc.id, name, address, rawGeo)

                        val b = Business(
                            id = doc.id,
                            ownerUid = doc.getString("ownerUid") ?: "",
                            name = name,
                            category = doc.getString("category") ?: "Food",
                            description = doc.getString("description") ?: "",
                            coverImageUrl = doc.getString("coverImageUrl") ?: "",
                            icon = doc.getString("icon") ?: "",
                            address = address,
                            phoneNumber = doc.getString("phoneNumber") ?: "",
                            hours = doc.getString("hours") ?: "",
                            geoPoint = resolvedGeo,
                            geohash = doc.getString("geohash") ?: "",
                            ratingAvg = doc.getDouble("ratingAvg") ?: 0.0,
                            ratingCount = (doc.getLong("ratingCount") ?: 0L).toInt(),
                            status = doc.getString("status") ?: "active",
                            source = doc.getString("source") ?: "merchant",
                            claimed = doc.getBoolean("claimed") ?: true
                        )

                        val distKm = haversineKm(centerLat, centerLng, resolvedGeo.latitude, resolvedGeo.longitude)
                        Pair(b, distKm)
                    } catch (e: Exception) {
                        null
                    }
                }
            }

            results.sortedBy { it.second }.map { it.first }.take(limit)
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun computeGeohash(lat: Double, lng: Double, precision: Int = 5): String {
        val BASE32 = "0123456789bcdefghjkmnpqrstuvwxyz"
        var minLat = -90.0
        var maxLat = 90.0
        var minLng = -180.0
        var maxLng = 180.0

        val result = StringBuilder()
        var isEven = true
        var bit = 0
        var ch = 0

        while (result.length < precision) {
            if (isEven) {
                val mid = (minLng + maxLng) / 2
                if (lng >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    minLng = mid
                } else {
                    maxLng = mid
                }
            } else {
                val mid = (minLat + maxLat) / 2
                if (lat >= mid) {
                    ch = ch or (1 shl (4 - bit))
                    minLat = mid
                } else {
                    maxLat = mid
                }
            }
            isEven = !isEven
            if (bit < 4) {
                bit++
            } else {
                result.append(BASE32[ch])
                bit = 0
                ch = 0
            }
        }
        return result.toString()
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }

    /**
     * Register a new brand-new business (merchant-created) in Firestore.
     * Sets source="merchant", claimed=true.
     */
    suspend fun registerBusiness(
        name: String,
        category: String,
        description: String,
        address: String,
        hours: String,
        icon: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: return@withContext Result.failure(Exception("Not authenticated"))
            val baseGeo = resolveGeoPoint("", name, address, null)
            val lat = baseGeo.latitude
            val lng = baseGeo.longitude
            val hash = computeGeohash(lat, lng)
            val data = hashMapOf(
                "ownerUid"    to uid,
                "name"        to name,
                "category"    to category,
                "description" to description,
                "address"     to address,
                "geoPoint"    to baseGeo,
                "geohash"     to hash,
                "hours"       to hours,
                "icon"        to icon,
                "status"      to "active",
                "ratingAvg"   to 0.0,
                "ratingCount" to 0,
                "source"      to "merchant",
                "claimed"     to true
            )
            // Use uid as document ID so ownerUid == doc.id for easy lookup
            db.collection("businesses").document(uid).set(data).await()
            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Search for an unclaimed OSM-imported listing that matches the given name
     * and is geographically close (~55 m) to the provided coordinates.
     * Returns the best match, or null if none found.
     */
    suspend fun findClaimableMatch(
        name: String,
        lat: Double,
        lng: Double
    ): Business? = withContext(Dispatchers.IO) {
        try {
            // Bounding box ±0.0005° ≈ 55 m
            val delta = 0.0005
            val snapshot = db.collection("businesses")
                .whereEqualTo("claimed", false)
                .get().await()

            val normQuery = name.lowercase().replace(Regex("[^a-z0-9 ]"), "").trim()

            snapshot.documents.mapNotNull { doc ->
                val geo = doc.getGeoPoint("geoPoint") ?: return@mapNotNull null
                val bizLat = geo.latitude
                val bizLng = geo.longitude
                if (Math.abs(bizLat - lat) > delta || Math.abs(bizLng - lng) > delta)
                    return@mapNotNull null

                val bizName = doc.getString("name") ?: return@mapNotNull null
                val normBiz = bizName.lowercase().replace(Regex("[^a-z0-9 ]"), "").trim()

                // Name similarity: contains OR edit distance <= 4
                val similar = normBiz == normQuery
                        || normBiz.contains(normQuery)
                        || normQuery.contains(normBiz)
                        || levenshteinDistance(normBiz, normQuery) <= 4
                if (!similar) return@mapNotNull null

                Business(
                    id = doc.id,
                    ownerUid = doc.getString("ownerUid") ?: "",
                    name = bizName,
                    category = doc.getString("category") ?: "Food",
                    description = doc.getString("description") ?: "",
                    coverImageUrl = doc.getString("coverImageUrl") ?: "",
                    icon = doc.getString("icon") ?: "",
                    address = doc.getString("address") ?: "",
                    phoneNumber = doc.getString("phoneNumber") ?: "",
                    hours = doc.getString("hours") ?: "",
                    geoPoint = geo,
                    ratingAvg = doc.getDouble("ratingAvg") ?: 0.0,
                    ratingCount = (doc.getLong("ratingCount") ?: 0L).toInt(),
                    status = doc.getString("status") ?: "active",
                    source = doc.getString("source") ?: "osm_import",
                    claimed = false
                )
            }.firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Claim an existing OSM-imported listing on behalf of the current owner.
     * Sets claimed=true, source="osm_import_claimed", ownerUid to current user.
     */
    suspend fun claimBusiness(businessId: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val uid = auth.currentUser?.uid ?: return@withContext Result.failure(Exception("Not authenticated"))
            db.collection("businesses").document(businessId).update(
                mapOf(
                    "claimed"  to true,
                    "source"   to "osm_import_claimed",
                    "ownerUid" to uid
                )
            ).await()
            Result.success(businessId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        val m = a.length; val n = b.length
        val dp = Array(m + 1) { i -> IntArray(n + 1) { j -> if (i == 0) j else if (j == 0) i else 0 } }
        for (i in 1..m) for (j in 1..n) {
            dp[i][j] = if (a[i-1] == b[j-1]) dp[i-1][j-1]
                       else 1 + minOf(dp[i-1][j-1], dp[i-1][j], dp[i][j-1])
        }
        return dp[m][n]
    }

    /**
     * Update the active/inactive status of a business.
     */
    suspend fun updateBusinessStatus(businessId: String, status: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                db.collection("businesses").document(businessId)
                    .update("status", status).await()
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    /**
     * Search businesses by name prefix (Firestore range query).
     */
    suspend fun searchBusinesses(query: String): List<Business> = withContext(Dispatchers.IO) {
        try {
            val end = query + "\uF8FF"
            val snapshot = db.collection("businesses")
                .whereGreaterThanOrEqualTo("name", query)
                .whereLessThanOrEqualTo("name", end)
                .get().await()
            snapshot.documents.mapNotNull { doc ->
                try {
                    Business(
                        id = doc.id,
                        ownerUid = doc.getString("ownerUid") ?: "",
                        name = doc.getString("name") ?: "",
                        category = doc.getString("category") ?: "Food",
                        description = doc.getString("description") ?: "",
                        icon = doc.getString("icon") ?: "🏪",
                        address = doc.getString("address") ?: "",
                        hours = doc.getString("hours") ?: "9AM – 9PM",
                        ratingAvg = doc.getDouble("ratingAvg") ?: 0.0,
                        status = doc.getString("status") ?: "active"
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getBusinessGeoPoint(businessId: String, centerLat: Double, centerLng: Double): com.google.firebase.firestore.GeoPoint? = withContext(Dispatchers.IO) {
        try {
            val hardcoded = getHardcodedBusinessById(businessId)
            if (hardcoded != null) {
                return@withContext resolveGeoPoint(hardcoded.id, hardcoded.name, hardcoded.address, hardcoded.geoPoint, centerLat, centerLng)
            }
            val doc = db.collection("businesses").document(businessId).get().await()
            if (doc.exists()) {
                val name = doc.getString("name") ?: ""
                val address = doc.getString("address") ?: ""
                val rawGeo = doc.getGeoPoint("geoPoint")
                return@withContext resolveGeoPoint(doc.id, name, address, rawGeo, centerLat, centerLng)
            }
            null
        } catch (e: Exception) {
            null
        }
    }
}
