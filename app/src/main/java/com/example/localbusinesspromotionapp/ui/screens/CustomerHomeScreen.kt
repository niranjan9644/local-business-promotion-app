package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.data.models.Offer
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CategoryPill
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.CardBorder
import com.example.localbusinesspromotionapp.ui.theme.CardWhite
import com.example.localbusinesspromotionapp.ui.theme.LiveEmerald
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.NavyIconTile
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray
import com.example.localbusinesspromotionapp.ui.viewmodels.CustomerHomeFeedState
import com.example.localbusinesspromotionapp.ui.viewmodels.CustomerHomeViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileViewModel

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.filled.Close

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    navController: NavController,
    viewModel: CustomerHomeViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val feedState by viewModel.feedState.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val profileState by profileViewModel.profileState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    val context = androidx.compose.ui.platform.LocalContext.current

    val savedLoc = com.example.localbusinesspromotionapp.data.local.UserSessionManager.getUserLocation(context)
    var liveLocationName by remember { mutableStateOf(if (savedLoc.isNotBlank()) savedLoc else "Central District, Chennai") }
    var userCoordinates by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var isRefreshingLocation by remember { mutableStateOf(false) }

    // Personalized daily welcome banner (shows once per day upon login/first launch)
    var showWelcomeBanner by remember { mutableStateOf(false) }
    var welcomeUserName by remember { mutableStateOf("") }

    androidx.compose.runtime.LaunchedEffect(profileState) {
        val shouldShowToday = com.example.localbusinesspromotionapp.data.local.UserSessionManager.shouldShowWelcomeToday(context)
        if (shouldShowToday && profileState is ProfileState.Success) {
            val prof = (profileState as ProfileState.Success).profile
            welcomeUserName = if (prof.firstName.isBlank()) prof.username else prof.firstName
            showWelcomeBanner = true
            com.example.localbusinesspromotionapp.data.local.UserSessionManager.markWelcomeShownToday(context)
            com.example.localbusinesspromotionapp.data.FirebaseAuthRepository().markWelcomeSeen(prof.uid, "customer")
        }
    }

    androidx.compose.runtime.LaunchedEffect(showWelcomeBanner) {
        if (showWelcomeBanner) {
            kotlinx.coroutines.delay(6000)
            showWelcomeBanner = false
        }
    }

    val liveLocationData by com.example.localbusinesspromotionapp.utils.LiveLocationTracker.currentLocation.collectAsState()

    fun refreshLocation() {
        if (!com.example.localbusinesspromotionapp.utils.LiveLocationTracker.hasLocationPermission(context)) {
            navController.navigate(Screen.LocationPermission.route)
            return
        }
        isRefreshingLocation = true
        com.example.localbusinesspromotionapp.utils.LiveLocationTracker.requestFreshLocation(context) { res ->
            isRefreshingLocation = false
            if (res.addressName.isNotBlank() && res.addressName != "Locating...") {
                liveLocationName = res.addressName
                userCoordinates = Pair(res.latitude, res.longitude)
            }
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (com.example.localbusinesspromotionapp.utils.LiveLocationTracker.hasLocationPermission(context)) {
            com.example.localbusinesspromotionapp.utils.LiveLocationTracker.startContinuousTracking(context)
        } else {
            refreshLocation()
        }
    }

    androidx.compose.runtime.LaunchedEffect(liveLocationData) {
        if (liveLocationData.isLive) {
            liveLocationName = liveLocationData.addressName
            userCoordinates = Pair(liveLocationData.latitude, liveLocationData.longitude)
            viewModel.loadFeedForLocation(liveLocationData.latitude, liveLocationData.longitude)
        }
    }

    Scaffold(
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.CustomerHome.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
        ) {
            // One-time personalized welcome banner
            AnimatedVisibility(
                visible = showWelcomeBanner,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Surface(
                    color = LiveEmerald,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showWelcomeBanner = false }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "🎉 Welcome to LocalBoost, ${welcomeUserName.ifBlank { "Explorer" }}! 👋 Discover deals near you.",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showWelcomeBanner = false }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.White)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
            // Dark Navy Gradient Header Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyHeaderGradient)
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Column {
                        // Top Bar: Location & Notifications + App Directory Link
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { refreshLocation() }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isRefreshingLocation) {
                                    androidx.compose.material3.CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        color = PrimaryOrange,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(text = "YOUR LOCATION", color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = liveLocationName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(text = " ▾", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { navController.navigate(Screen.ExploreMap.route) }) {
                                    Icon(Icons.Default.Map, contentDescription = "Map View", tint = Color.White)
                                }
                                IconButton(onClick = { navController.navigate(Screen.Notifications.route) }) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.White)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        val name = if (profileState is ProfileState.Success) {
                            (profileState as ProfileState.Success).profile.firstName
                        } else {
                            "Explorer"
                        }
                        Text(
                            text = "WELCOME TO LOCALBOOST",
                            color = PrimaryOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Find local gems\nnearby 👋",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            lineHeight = 36.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Search Bar (White background, Dark black input font)
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search coffee, salon, pizza...", color = TextMutedGray) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMutedGray) },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextDarkGray,
                                unfocusedTextColor = TextDarkGray,
                                focusedContainerColor = CardWhite,
                                unfocusedContainerColor = CardWhite,
                                unfocusedBorderColor = CardBorder,
                                focusedBorderColor = PrimaryOrange
                            ),
                            singleLine = true,
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = PrimaryOrange,
                                        modifier = Modifier
                                            .padding(end = 12.dp)
                                            .clickable { navController.navigate("search_results/${searchQuery}") }
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // Category Filter Chips & Highlight Banner
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
                    val categories = listOf(
                        "All" to "All",
                        "🍕 Food" to "Food",
                        "✂️ Services" to "Services",
                        "🛒 Shops" to "Shops",
                        "☕ Cafes" to "Cafes"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(categories) { (label, rawCategory) ->
                            CategoryPill(
                                name = label,
                                isSelected = selectedCategory == rawCategory,
                                onClick = { viewModel.setCategory(rawCategory) }
                            )
                        }
                    }

                    val activeOffers = if (feedState is CustomerHomeFeedState.Success) {
                        (feedState as CustomerHomeFeedState.Success).featuredOffers
                    } else emptyList()

                    if (activeOffers.isNotEmpty()) {
                        val topOffer = activeOffers.first()
                        Spacer(modifier = Modifier.height(24.dp))

                        // Full-Width Orange Flash-Deal Highlight Banner — ONLY shown when deals are available
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navController.navigate("offer_details/${topOffer.id}") },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = PrimaryOrange),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.25f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "⚡ LIMITED TIME FLASH DEAL",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = topOffer.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp,
                                        lineHeight = 22.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${topOffer.businessName} · CODE: ${topOffer.promoCode.ifBlank { "DEAL20" }}",
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Button(
                                    onClick = { navController.navigate(Screen.Deals.route) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CardWhite),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text("Grab →", color = PrimaryOrange, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Section Heading: Nearby Businesses
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Nearby Businesses", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)
                        Text(
                            "Map view →",
                            color = PrimaryOrange,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { navController.navigate(Screen.ExploreMap.route) }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // Nearby Business Row Items
            when (val state = feedState) {
                is CustomerHomeFeedState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PrimaryOrange)
                        }
                    }
                }
                is CustomerHomeFeedState.Success -> {
                    val currentCoords = userCoordinates ?: resolveCityCoordinates(liveLocationName)
                    val pairedList: List<Pair<Business, Double>> = state.nearbyBusinesses.map { b ->
                        val geo = com.example.localbusinesspromotionapp.data.BusinessesRepository.resolveGeoPoint(
                            b.id, b.name, b.address, b.geoPoint
                        )
                        val distKm = haversineKm(currentCoords.first, currentCoords.second, geo.latitude, geo.longitude)
                        Pair(b, distKm)
                    }
                    val withinRadius: List<Business> = pairedList.filter { it.second <= 50.0 }.sortedBy { it.second }.map { it.first }
                    val filteredCityBusinesses: List<Business> = if (withinRadius.isNotEmpty()) withinRadius else pairedList.sortedBy { it.second }.map { it.first }

                    if (filteredCityBusinesses.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("No businesses found near $liveLocationName", color = TextMutedGray, fontWeight = FontWeight.Medium)
                            }
                        }
                    } else {
                        items(filteredCityBusinesses) { business ->
                            val bizOffer = state.featuredOffers.find { it.businessId == business.id }
                            ReferenceBusinessRow(
                                business = business,
                                activeOffer = bizOffer,
                                navController = navController,
                                userCoords = userCoordinates
                            )
                        }
                    }
                }
                else -> {}
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
}

/**
 * Reference Business Row:
 * Square Navy Icon Tile (#0A1128) + Name + Star Rating + Category + Colored Pill Badge (ONLY if deal is available) + distance
 */
@Composable
fun ReferenceBusinessRow(
    business: Business,
    navController: NavController,
    activeOffer: Offer? = null,
    userCoords: Pair<Double, Double>? = null
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val defaultAnchor = com.example.localbusinesspromotionapp.data.BusinessesRepository.getAnchorPoint(business.name, business.address)
    val userLat = if (userCoords != null && userCoords.first != 0.0) userCoords.first else defaultAnchor.first
    val userLng = if (userCoords != null && userCoords.second != 0.0) userCoords.second else defaultAnchor.second
    val geo = com.example.localbusinesspromotionapp.data.BusinessesRepository.resolveGeoPoint(
        business.id, business.name, business.address, business.geoPoint, userLat, userLng
    )
    val destLat = geo.latitude
    val destLng = geo.longitude
    val destName = business.name
    val destAddress = business.address.ifBlank { resolveCityName(destLat, destLng) }

    val distanceKm = haversineKm(userLat, userLng, destLat, destLng)
    val distanceStr = if (distanceKm < 1.0) "${(distanceKm * 1000).toInt()} m" else "%.1f km".format(distanceKm)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable {
                if (activeOffer != null) {
                    navController.navigate("offer_details/${activeOffer.id}")
                } else {
                    navController.navigate("offer_details/${business.id}")
                }
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Square Navy Tile Icon (#0A1128)
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NavyIconTile),
                contentAlignment = Alignment.Center
            ) {
                Text(getIconEmoji(business.icon, business.category), fontSize = 26.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Main Info Column with weight(1f) to fit nicely within card boundaries
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                // Row 1: Business Name + Active Offer Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = business.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = TextDarkGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (activeOffer != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = PrimaryOrange.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = activeOffer.badgeText.ifBlank { "DEAL" },
                                color = PrimaryOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Row 2: Badges (Rating Pill + Category + Distance)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (business.ratingCount > 0) {
                        Surface(
                            color = Color(0xFFFFF8E1),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "%.1f".format(business.ratingAvg),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = TextDarkGray
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Text(
                        text = "📍 $distanceStr · ${business.category}",
                        color = TextMutedGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Row 3: Address or Active Deal Title
                Text(
                    text = if (activeOffer != null) "🏷️ ${activeOffer.title}" else destAddress,
                    color = if (activeOffer != null) PrimaryOrange else TextMutedGray,
                    fontSize = 12.sp,
                    fontWeight = if (activeOffer != null) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Compact Action Buttons Column / Row (Heart + Directions)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                var isFav by remember(business.id) {
                    mutableStateOf(com.example.localbusinesspromotionapp.data.local.UserSessionManager.isFavorite(context, business.id))
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isFav) PrimaryOrange.copy(alpha = 0.12f) else Color(0xFFF4F5F8))
                        .clickable {
                            val emoji = getIconEmoji(business.icon, business.category)
                            val newFavState = com.example.localbusinesspromotionapp.data.local.UserSessionManager.toggleFavorite(
                                context, business.id, business.name, destAddress, emoji
                            )
                            isFav = newFavState
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Save to Favourites",
                        tint = if (isFav) PrimaryOrange else TextMutedGray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PrimaryOrange)
                        .clickable {
                            navController.navigate(
                                Screen.Directions.createRoute(destLat, destLng, destName, destAddress)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Get Directions",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// Chennai is the only supported city
fun resolveCityName(lat: Double, lng: Double): String = "Chennai, Tamil Nadu"


// Chennai is the only supported city — always return Chennai coordinates
fun resolveCityCoordinates(locationName: String): Pair<Double, Double> = Pair(13.0827, 80.2707)


fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val R = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return R * c
}

fun getIconEmoji(icon: String, category: String): String {
    val cleanIcon = icon.lowercase().trim()
    val cleanCat = category.lowercase().trim()
    return when {
        cleanIcon.contains("cafe") || cleanCat.contains("cafe") -> "☕"
        cleanIcon.contains("restaurant") || cleanIcon.contains("food") || cleanCat.contains("food") -> "🍽️"
        cleanIcon.contains("shopping") || cleanIcon.contains("bag") || cleanIcon.contains("saree") || cleanCat.contains("shop") -> "🛍️"
        cleanIcon.contains("pharmacy") || cleanIcon.contains("health") || cleanCat.contains("health") -> "🏥"
        cleanIcon.contains("fitness") || cleanIcon.contains("gym") -> "🏋️"
        cleanIcon.contains("salon") || cleanIcon.contains("hair") || cleanIcon.contains("cut") -> "💇"
        cleanIcon.contains("diamond") || cleanIcon.contains("jewel") -> "💎"
        cleanIcon.contains("book") -> "📚"
        cleanIcon.contains("service") || cleanCat.contains("service") -> "🛠️"
        cleanIcon.isNotBlank() && cleanIcon.length <= 4 -> cleanIcon
        else -> "🏬"
    }
}

