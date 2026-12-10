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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.models.Offer
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.CardBorder
import com.example.localbusinesspromotionapp.ui.theme.CardWhite
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.NavyIconTile
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray
import com.example.localbusinesspromotionapp.ui.viewmodels.DealsUiState
import com.example.localbusinesspromotionapp.ui.viewmodels.DealsViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.RedemptionState
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealsScreen(
    navController: NavController,
    viewModel: DealsViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val redemptionState by viewModel.redemptionState.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    var redeemedPromoCode by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val fineGranted = androidx.core.content.ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarseGranted = androidx.core.content.ContextCompat.checkSelfPermission(
            context, android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            try {
                val fusedClient = com.google.android.gms.location.LocationServices.getFusedLocationProviderClient(context)
                fusedClient.lastLocation.addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModel.loadDealsForLocation(loc.latitude, loc.longitude)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    if (redemptionState is RedemptionState.Success) {
        val code = redeemedPromoCode ?: "LOCALBOOST20"
        AlertDialog(
            onDismissRequest = { viewModel.resetRedemptionState() },
            title = { Text("Coupon Claimed! 🎉", fontWeight = FontWeight.Bold, color = TextDarkGray) },
            text = {
                Column {
                    Text("Show this code at checkout to claim your discount:", color = TextMutedGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = PrimaryOrange.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            code,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            color = PrimaryOrange,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(code))
                        viewModel.resetRedemptionState()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Copy Code")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.resetRedemptionState() }) {
                    Text("Close", color = TextMutedGray)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Deals Feed", fontWeight = FontWeight.Black, color = Color.White) },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.SearchResults.route) }) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(NavyHeaderGradient)
            )
        },
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.Deals.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
        ) {
            when (val state = uiState) {
                is DealsUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryOrange)
                    }
                }
                is DealsUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(state.message, color = TextMutedGray)
                    }
                }
                is DealsUiState.Success -> {
                    if (state.offers.isEmpty()) {
                        DealsEmptyStateView(navController = navController, viewModel = viewModel)
                    } else {
                        LazyColumn(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(state.offers) { offer ->
                                ReferenceDealCard(
                                    offer = offer,
                                    navController = navController,
                                    isRedeeming = redemptionState is RedemptionState.Loading,
                                    onGetCoupon = {
                                        redeemedPromoCode = offer.promoCode
                                        viewModel.redeemOffer(offer.id, offer.businessId)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DealsEmptyStateView(
    navController: NavController,
    viewModel: DealsViewModel
) {
    val context = LocalContext.current
    var geofenceEnabled by remember {
        mutableStateOf(com.example.localbusinesspromotionapp.data.local.UserSessionManager.isGeofenceNotificationEnabled(context))
    }
    val bizRepo = remember { com.example.localbusinesspromotionapp.data.BusinessesRepository() }
    val nearbyBusinesses = remember { bizRepo.hardcodedBusinessesForCity("Chennai").take(4) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(16.dp)) }

        // 1. Upbeat Header Icon & Message
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(NavyIconTile),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalOffer,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No deals nearby right now — check back soon!",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextDarkGray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Local businesses in your area release exclusive promotions daily. Turn on alerts or expand your search to discover nearby offers.",
                        fontSize = 13.sp,
                        color = TextMutedGray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // 2. Geofence Notification Toggle
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Notify me when a deal appears nearby",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDarkGray
                            )
                            Text(
                                text = "Geofenced instant alerts when campaigns go live",
                                fontSize = 11.sp,
                                color = TextMutedGray
                            )
                        }
                    }
                    Switch(
                        checked = geofenceEnabled,
                        onCheckedChange = { isChecked ->
                            geofenceEnabled = isChecked
                            com.example.localbusinesspromotionapp.data.local.UserSessionManager.setGeofenceNotification(context, isChecked)
                            val msg = if (isChecked) "Geofence deal alerts enabled!" else "Geofence alerts paused."
                            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PrimaryOrange
                        )
                    )
                }
            }
        }

        // 3. Expand Search Radius Button
        item {
            Button(
                onClick = { viewModel.expandSearchRadius() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
            ) {
                Icon(
                    imageVector = Icons.Default.ZoomOutMap,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Expand Search Radius (${viewModel.searchRadiusKm.toInt()} km → ${(viewModel.searchRadiusKm * 2).toInt()} km)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // 4. Category Browse Chips
        item {
            Column {
                Text(
                    text = "BROWSE CATEGORIES NEARBY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = TextMutedGray,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val categories = listOf("Food", "Cafes", "Shops", "Services")
                    categories.forEach { cat ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { navController.navigate(Screen.Categories.route) },
                            shape = RoundedCornerShape(10.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, CardBorder)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDarkGray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // 5. Popular Nearby Businesses
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Popular Nearby Businesses", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)
                Text(
                    "Map →",
                    color = PrimaryOrange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { navController.navigate(Screen.ExploreMap.route) }
                )
            }
        }

        items(nearbyBusinesses) { biz ->
            ReferenceBusinessRow(
                business = biz,
                navController = navController,
                activeOffer = null,
                userCoords = Pair(viewModel.currentLat, viewModel.currentLng)
            )
        }

        // 6. Recently Wrapped Up Nearby Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = TextMutedGray,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Daily Hyperlocal Updates",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDarkGray
                        )
                        Text(
                            text = "New deals from neighborhood stores go live throughout the day. Turn on notifications to be alerted instantly!",
                            fontSize = 12.sp,
                            color = TextMutedGray,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

/**
 * Reference Deal Card matching Screenshot #2:
 * Colored Badge (e.g. 20% OFF / BOGO), Heart Save Icon, Code Chip, and colored "Save ₹XX" button
 */
@Composable
fun ReferenceDealCard(
    offer: Offer,
    navController: NavController,
    isRedeeming: Boolean,
    onGetCoupon: () -> Unit
) {
    val expiryLabel = offer.endAt?.toDate()?.let {
        "Expires " + SimpleDateFormat("MMM d", Locale.getDefault()).format(it)
    } ?: "No expiry"

    val dealBadgeText = when (offer.type) {
        "percent_off" -> "${offer.value.toInt()}% OFF"
        "flat_off" -> "₹${offer.value.toInt()} OFF"
        "bogo" -> "BOGO DEAL"
        "free_item" -> "FREE GIFT"
        else -> offer.badgeText.ifBlank { "SPECIAL DEAL" }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate("offer_details/${offer.id}") },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Square Navy Icon Tile + Business Name & Heart Save Icon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NavyIconTile),
                    contentAlignment = Alignment.Center
                ) {
                    Text(offer.businessIcon.ifBlank { "🏷️" }, fontSize = 20.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(offer.businessName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDarkGray)
                    Text(offer.businessCategory.ifBlank { "Local Business" }, color = TextMutedGray, fontSize = 12.sp)
                }

                IconButton(onClick = { /* Save deal */ }) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = "Save", tint = TextMutedGray)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Deal Title & Badge Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = PrimaryOrange,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = dealBadgeText,
                        color = CardWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    color = PrimaryOrange.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "CODE: ${offer.promoCode}",
                        color = PrimaryOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(offer.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)

            Spacer(modifier = Modifier.height(14.dp))

            // Footer Row: Expiry Label & "Claim Offer →" Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = TextMutedGray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(expiryLabel, color = TextMutedGray, fontSize = 12.sp)
                }

                Button(
                    onClick = onGetCoupon,
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isRedeeming
                ) {
                    if (isRedeeming) {
                        CircularProgressIndicator(color = CardWhite, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Claim Offer →", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
