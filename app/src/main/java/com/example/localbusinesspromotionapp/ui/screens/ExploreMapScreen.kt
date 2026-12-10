package com.example.localbusinesspromotionapp.ui.screens

import android.graphics.PointF
import android.view.ViewGroup
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.data.models.Offer
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.*
import com.example.localbusinesspromotionapp.ui.viewmodels.MapViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.UserLocation
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.layers.SymbolLayer
import org.maplibre.android.style.sources.GeoJsonSource

// MapTiler OSM tile style URL (API key read from BuildConfig — never hardcoded)
private const val MAPTILER_STYLE =
    "https://api.maptiler.com/maps/streets/style.json?key=${com.example.localbusinesspromotionapp.BuildConfig.MAPTILER_API_KEY}"

private const val BIZ_SOURCE_ID = "biz-source"
private const val BIZ_LAYER_ID  = "biz-symbols"
private const val MARKER_IMG_ID = "navy-pin"

private const val USER_SOURCE_ID  = "user-source"
private const val USER_LAYER_ID   = "user-symbols"
private const val USER_DOT_IMG_ID = "user-dot-blue"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreMapScreen(
    navController: NavController,
    focusBusinessId: String? = null,
    viewModel: MapViewModel = viewModel()
) {
    val context          = LocalContext.current
    val lifecycleOwner   = LocalLifecycleOwner.current
    val businesses       by viewModel.filteredBusinesses.collectAsState()
    val offerMap         by viewModel.activeOffersByBusinessId.collectAsState()
    val selectedCat      by viewModel.selectedCategory.collectAsState()
    val selectedBusiness by viewModel.selectedBusiness.collectAsState()
    val userLoc          by viewModel.userLocation.collectAsState()
    val focusBusiness    by viewModel.focusBusiness.collectAsState()

    // Keep MapLibre references stable across recompositions
    val mapViewRef    = remember { mutableStateOf<MapView?>(null) }
    val mapRef        = remember { mutableStateOf<MapLibreMap?>(null) }
    val styleReadyRef = remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fine = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) {
            viewModel.startLocationUpdates()
        }
    }

    // ── CRITICAL: initialize MapLibre synchronously (before AndroidView factory runs)
    remember(context) { MapLibre.getInstance(context) }

    // ── Location updates
    LaunchedEffect(Unit) {
        val fine = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            viewModel.startLocationUpdates()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // ── Proper MapView lifecycle tied to the Compose host Activity lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME  -> mapViewRef.value?.onResume()
                Lifecycle.Event.ON_PAUSE   -> mapViewRef.value?.onPause()
                Lifecycle.Event.ON_STOP    -> mapViewRef.value?.onStop()
                Lifecycle.Event.ON_DESTROY -> {
                    viewModel.stopLocationUpdates()
                    mapViewRef.value?.onDestroy()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopLocationUpdates()
        }
    }

    // Pan camera to focused business (from search wire-up)
    LaunchedEffect(focusBusiness) {
        val biz = focusBusiness ?: return@LaunchedEffect
        val geo = biz.geoPoint  ?: return@LaunchedEffect
        mapRef.value?.animateCamera(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder()
                    .target(LatLng(geo.latitude, geo.longitude))
                    .zoom(16.0).build()
            ), 900
        )
        viewModel.clearFocus()
    }

    // Wire focusBusinessId from navigation argument
    LaunchedEffect(focusBusinessId, businesses) {
        if (!focusBusinessId.isNullOrBlank()) {
            businesses.firstOrNull { it.id == focusBusinessId }
                ?.let { viewModel.focusOnBusiness(it) }
        }
    }

    // Refresh markers whenever businesses / offers change and style is ready
    LaunchedEffect(businesses, offerMap, styleReadyRef.value) {
        if (!styleReadyRef.value) return@LaunchedEffect
        val map = mapRef.value ?: return@LaunchedEffect
        refreshGeoJsonSource(map, businesses, offerMap)
    }

    // Center on live GPS fix once without sliding animation
    var hasCenteredOnUser by remember { mutableStateOf(false) }

    LaunchedEffect(userLoc, styleReadyRef.value) {
        val loc = userLoc ?: return@LaunchedEffect
        val map = mapRef.value   ?: return@LaunchedEffect
        if (!styleReadyRef.value) return@LaunchedEffect

        // Update map-pinned user location dot
        val style = map.style
        val userSource = style?.getSourceAs<GeoJsonSource>(USER_SOURCE_ID)
        userSource?.setGeoJson("""{"type":"Feature","geometry":{"type":"Point","coordinates":[${loc.lng},${loc.lat}]}}""")

        if (!hasCenteredOnUser) {
            hasCenteredOnUser = true
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LatLng(loc.lat, loc.lng), 14.5))
        }
    }

    val categories = listOf("All", "Food", "Cafes", "Services", "Shops", "Health")

    Scaffold(
        bottomBar = { CustomerBottomNav(navController, currentRoute = Screen.ExploreMap.route) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // ── Real MapLibre GL map ──────────────────────────────
            AndroidView(
                factory = { ctx ->
                    // MapLibre.getInstance already called in remember block above
                    MapView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        // Full MapView lifecycle: onCreate → onStart → onResume
                        onCreate(null)
                        onStart()
                        onResume()  // ← Required for tile rendering to begin
                        getMapAsync { map ->
                            mapRef.value = map
                            map.uiSettings.isAttributionEnabled = false
                            map.uiSettings.isLogoEnabled        = false

                            map.setStyle(MAPTILER_STYLE) { style ->
                                // Register navy pin bitmap & blue user dot bitmap
                                style.addImage(MARKER_IMG_ID, createNavyMarkerBitmap(ctx, 52))
                                style.addImage(USER_DOT_IMG_ID, createUserDotBitmap(ctx, 28))

                                // GeoJSON source for business markers
                                style.addSource(GeoJsonSource(BIZ_SOURCE_ID))

                                // GeoJSON source & layer for map-pinned user location dot
                                style.addSource(GeoJsonSource(USER_SOURCE_ID))
                                style.addLayer(
                                    SymbolLayer(USER_LAYER_ID, USER_SOURCE_ID)
                                        .withProperties(
                                            PropertyFactory.iconImage(USER_DOT_IMG_ID),
                                            PropertyFactory.iconAllowOverlap(true),
                                            PropertyFactory.iconIgnorePlacement(true)
                                        )
                                )

                                // Symbol layer rendering business markers from source
                                style.addLayer(
                                    SymbolLayer(BIZ_LAYER_ID, BIZ_SOURCE_ID)
                                        .withProperties(
                                            PropertyFactory.iconImage(MARKER_IMG_ID),
                                            PropertyFactory.iconSize(0.85f),
                                            PropertyFactory.iconAllowOverlap(false),
                                            PropertyFactory.iconIgnorePlacement(false),
                                            PropertyFactory.textField("{hasDeal_dot}"),
                                            PropertyFactory.textSize(20f),
                                            PropertyFactory.textColor("#F0632E"),
                                            PropertyFactory.textOffset(arrayOf(0.65f, -0.95f)),
                                            PropertyFactory.textAllowOverlap(true)
                                        )
                                )

                                styleReadyRef.value = true
                                // Populate initial markers
                                refreshGeoJsonSource(map, businesses, offerMap)

                                // Initial camera target: user location if available, otherwise default to Chennai
                                val initLat = userLoc?.lat ?: 13.0827
                                val initLng = userLoc?.lng ?: 80.2707
                                map.cameraPosition = CameraPosition.Builder()
                                    .target(LatLng(initLat, initLng))
                                    .zoom(14.0).build()
                            }

                            // Handle marker taps via queryRenderedFeatures
                            map.addOnMapClickListener { latLng ->
                                val pixel = map.projection.toScreenLocation(latLng)
                                val pt    = PointF(pixel.x, pixel.y)
                                val hits  = map.queryRenderedFeatures(pt, BIZ_LAYER_ID)
                                if (hits.isNotEmpty()) {
                                    val props = hits[0].properties()
                                    val bizId = props?.get("businessId")?.asString
                                    val biz   = businesses.firstOrNull { it.id == bizId }
                                    if (biz != null) {
                                        viewModel.selectBusiness(biz)
                                        return@addOnMapClickListener true
                                    }
                                }
                                // Tap on empty area — dismiss bottom sheet
                                viewModel.selectBusiness(null)
                                false
                            }
                        }
                        mapViewRef.value = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // ── Category filter chips (floating over map) ─────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCat == cat
                    Surface(
                        color  = if (isSelected) NavyGradientStart else CardWhite.copy(alpha = 0.93f),
                        shape  = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) NavyGradientStart else CardBorder
                        ),
                        shadowElevation = 2.dp,
                        modifier = Modifier.clickable { viewModel.setCategory(cat) }
                    ) {
                        Text(
                            text       = cat,
                            color      = if (isSelected) Color.White else TextDarkGray,
                            fontSize   = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier   = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // ── Recenter FAB ──────────────────────────────────────
            FloatingActionButton(
                onClick = {
                    val loc = userLoc ?: return@FloatingActionButton
                    mapRef.value?.animateCamera(
                        CameraUpdateFactory.newCameraPosition(
                            CameraPosition.Builder()
                                .target(LatLng(loc.lat, loc.lng))
                                .zoom(15.5).build()
                        ), 700
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = 72.dp),
                containerColor = NavyGradientStart,
                contentColor   = PrimaryOrange,
                shape          = CircleShape,
                elevation      = FloatingActionButtonDefaults.elevation(6.dp)
            ) {
                Icon(
                    Icons.Default.MyLocation,
                    contentDescription = "Recenter to my location",
                    modifier = Modifier.size(22.dp)
                )
            }

            // ── OSM attribution (license requirement — do not remove) ─
            Text(
                text     = "© OpenStreetMap contributors",
                color    = TextMutedGray,
                fontSize = 9.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 8.dp, bottom = 60.dp)
                    .background(CardWhite.copy(alpha = 0.78f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            )

            // ── Business bottom-sheet preview card ────────────────
            AnimatedVisibility(
                visible  = selectedBusiness != null,
                enter    = slideInVertically(initialOffsetY = { it }),
                exit     = slideOutVertically(targetOffsetY  = { it }),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                selectedBusiness?.let { biz ->
                    MapBusinessPreviewCard(
                        business     = biz,
                        offer        = offerMap[biz.id],
                        distance     = viewModel.distanceTo(biz),
                        onDismiss    = { viewModel.selectBusiness(null) },
                        onDirections = {
                            val geo = biz.geoPoint ?: return@MapBusinessPreviewCard
                            navController.navigate(
                                Screen.Directions.createRoute(
                                    lat     = geo.latitude,
                                    lng     = geo.longitude,
                                    name    = biz.name,
                                    address = biz.address
                                )
                            )
                        },
                        onViewDetails = { navController.navigate(Screen.Deals.route) }
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────
// Bottom-sheet preview card
// ─────────────────────────────────────────────────────────────────────
@Composable
private fun MapBusinessPreviewCard(
    business: Business,
    offer: Offer?,
    distance: Double?,
    onDismiss: () -> Unit,
    onDirections: () -> Unit,
    onViewDetails: () -> Unit
) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(12.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NavyGradientStart),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = categoryIcon(business.category),
                        contentDescription = business.category,
                        tint               = Color.White,
                        modifier           = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        business.name,
                        fontWeight = FontWeight.Bold,
                        fontSize   = 16.sp,
                        color      = TextDarkGray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (business.ratingCount > 0) {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint     = ChampagneGold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                " ${String.format("%.1f", business.ratingAvg)} · ${business.ratingCount} reviews",
                                color    = TextMutedGray,
                                fontSize = 12.sp
                            )
                        } else {
                            Text(
                                "No reviews yet",
                                color    = TextMutedGray,
                                fontSize = 12.sp
                            )
                        }
                    }
                    if (distance != null) {
                        Text(
                            "${String.format("%.1f", distance)} km away",
                            color    = TextMutedGray,
                            fontSize = 11.sp
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("✕", color = TextMutedGray, fontSize = 16.sp)
                }
            }

            // Active deal badge
            if (offer != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color    = PrimaryOrange,
                    shape    = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        offer.badgeText.ifBlank { "Active Deal" },
                        color      = Color.White,
                        fontSize   = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier   = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick  = onDirections,
                    modifier = Modifier.weight(1f).height(44.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape    = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint     = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Get Directions", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick  = onViewDetails,
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape    = RoundedCornerShape(12.dp),
                    border   = BorderStroke(1.dp, CardBorder)
                ) {
                    Text("View Details", color = TextDarkGray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────
// GeoJSON source refresh
// ─────────────────────────────────────────────────────────────────────

/**
 * Rebuild the GeoJSON source from the current business + offer lists.
 * Uses MapLibre's built-in GeoJsonSource — no annotation plugin required.
 */
private fun refreshGeoJsonSource(
    map: MapLibreMap,
    businesses: List<Business>,
    offerMap: Map<String, Offer>
) {
    val style  = map.style ?: return
    val source = style.getSourceAs<GeoJsonSource>(BIZ_SOURCE_ID) ?: return

    // Build a GeoJSON FeatureCollection string from business records
    val features = businesses
        .map { biz ->
            if (biz.geoPoint == null) {
                biz.copy(geoPoint = com.example.localbusinesspromotionapp.data.BusinessesRepository.resolveGeoPoint(biz.id, biz.name, biz.address, null))
            } else biz
        }
        .filter { it.geoPoint != null }
        .joinToString(",") { biz ->
            val geo      = biz.geoPoint!!
            val hasDeal  = offerMap.containsKey(biz.id)
            val dot      = if (hasDeal) "●" else ""
            // Escape quotes in name/address for JSON safety
            val safeName = biz.name.replace("\"", "\\\"")
            """{"type":"Feature","geometry":{"type":"Point","coordinates":[${geo.longitude},${geo.latitude}]},"properties":{"businessId":"${biz.id}","name":"$safeName","hasDeal":$hasDeal,"hasDeal_dot":"$dot"}}"""
        }

    val geoJson = """{"type":"FeatureCollection","features":[$features]}"""
    source.setGeoJson(geoJson)
}
