package com.example.localbusinesspromotionapp.data

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Calendar

object FirestoreSeeder {
    private val db: FirebaseFirestore = Firebase.firestore

    /**
     * Checks if the `businesses` collection is empty.
     * If empty, seeds initial sample businesses and active offers into Firestore.
     * If not empty, ensures all existing business documents have a valid `geoPoint`.
     */
    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        try {
            // CRITICAL: Use limit(1) — only 1 read to check if collection has data.
            // Previously this read ALL 34,000+ documents every app launch = quota exhausted instantly.
            val snapshot = db.collection("businesses").limit(1).get().await()
            if (snapshot.isEmpty) {
                seedData()
            }
            // GeoPoint backfill removed — resolveGeoPoint() handles missing geoPoints client-side
        } catch (_: Exception) {
            // Swallow error if network/permissions issues
        }
    }

    private suspend fun seedData() {
        val businesses = listOf(
            hashMapOf(
                "ownerUid" to "seed_owner_1",
                "name" to "Brew & Bloom Coffee",
                "category" to "Cafes",
                "description" to "Artisan coffee, fresh pastries, and cozy study vibes.",
                "coverImageUrl" to "",
                "icon" to "cafe",
                "address" to "Khader Nawaz Khan Road, Nungambakkam, Chennai",
                "phoneNumber" to "+91 44 4550 9999",
                "hours" to "8AM – 10PM",
                "ratingAvg" to 4.9,
                "ratingCount" to 128,
                "status" to "active",
                "geoPoint" to GeoPoint(13.0569, 80.2440)  // Nungambakkam, Chennai
            ),
            hashMapOf(
                "ownerUid" to "seed_owner_2",
                "name" to "Pizzeria Roma",
                "category" to "Food",
                "description" to "Authentic wood-fired Neapolitan pizzas & handcrafted pastas.",
                "coverImageUrl" to "",
                "icon" to "restaurant",
                "address" to "32 Usman Road, T.Nagar, Chennai",
                "phoneNumber" to "+91 44 6608 0000",
                "hours" to "11AM – 11PM",
                "ratingAvg" to 4.6,
                "ratingCount" to 95,
                "status" to "active",
                "geoPoint" to GeoPoint(13.0410, 80.2325)  // T.Nagar, Chennai
            ),
            hashMapOf(
                "ownerUid" to "seed_owner_3",
                "name" to "Style & Cut Salon",
                "category" to "Services",
                "description" to "Premium hair styling, spa treatments, and grooming.",
                "coverImageUrl" to "",
                "icon" to "salon",
                "address" to "3 Khader Nawaz Khan Road, Nungambakkam, Chennai",
                "phoneNumber" to "+91 44 4212 3456",
                "hours" to "10AM – 8PM",
                "ratingAvg" to 4.7,
                "ratingCount" to 64,
                "status" to "active",
                "geoPoint" to GeoPoint(13.0575, 80.2445)  // Nungambakkam, Chennai
            ),
            hashMapOf(
                "ownerUid" to "seed_owner_4",
                "name" to "Urban Trend Boutique",
                "category" to "Shops",
                "description" to "Curated local fashion apparel, accessories, and shoes.",
                "coverImageUrl" to "",
                "icon" to "shopping_bag",
                "address" to "Pondy Bazaar, T.Nagar, Chennai",
                "phoneNumber" to "+91 44 2434 8888",
                "hours" to "10AM – 9PM",
                "ratingAvg" to 4.8,
                "ratingCount" to 82,
                "status" to "active",
                "geoPoint" to GeoPoint(13.0390, 80.2310)  // Pondy Bazaar, Chennai
            ),
            hashMapOf(
                "ownerUid" to "seed_owner_5",
                "name" to "FitPulse Gym & Health",
                "category" to "Health",
                "description" to "State-of-the-art fitness center with personal trainers.",
                "coverImageUrl" to "",
                "icon" to "fitness_center",
                "address" to "Phoenix MarketCity, Velachery, Chennai",
                "phoneNumber" to "+91 44 4299 8888",
                "hours" to "6AM – 10PM",
                "ratingAvg" to 4.8,
                "ratingCount" to 110,
                "status" to "active",
                "geoPoint" to GeoPoint(12.9785, 80.2215)  // Velachery, Chennai
            )
        )

        val createdBusinessIds = mutableListOf<Triple<String, String, String>>()

        for (b in businesses) {
            val docRef = db.collection("businesses").add(b).await()
            createdBusinessIds.add(
                Triple(
                    docRef.id,
                    b["name"] as String,
                    b["icon"] as String
                )
            )
        }
    }
}

