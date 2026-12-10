package com.example.localbusinesspromotionapp.ui.screens

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.models.DirectionStep
import com.example.localbusinesspromotionapp.data.models.TravelMode
import com.example.localbusinesspromotionapp.data.models.toDistanceString
import com.example.localbusinesspromotionapp.data.models.toDurationString
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.*
import com.example.localbusinesspromotionapp.ui.viewmodels.DirectionsUiState
import com.example.localbusinesspromotionapp.ui.viewmodels.DirectionsViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.UserLocation
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource

private const val DIR_STYLE_URL =
    "https://api.maptiler.com/maps/streets/style.json?key=${com.example.localbusinesspromotionapp.BuildConfig.MAPTILER_API_KEY}"
private const val DIR_ROUTE_SOURCE = "dir-route-source"
private const val DIR_ROUTE_LAYER  = "dir-route-layer"
private const val DIR_USER_SOURCE  = "dir-user-source"
private const val DIR_USER_HALO    = "dir-user-halo"
private const val DIR_USER_DOT     = "dir-user-dot"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectionsScreen(
    navController: NavController,
    destLat: Double = 0.0,
    destLng: Double = 0.0,
    businessName: String = "Destination",
    businessAddress: String = ""
) {
    val context        = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // CRITICAL: Initialize MapLibre synchronously before AndroidView factory runs
    remember(context) { MapLibre.getInstance(context) }

    // Build ViewModel with destination coordinates
    val viewModel: DirectionsViewModel = viewModel(
        factory = object : ViewModelProvider.AndroidViewModelFactory(
            context.applicationContext as android.app.Application
        ) {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DirectionsViewModel(
                    context.applicationContext as android.app.Application,
                    SavedStateHandle(
                        mapOf(
                            "lat"     to destLat.toFloat(),
                            "lng"     to destLng.toFloat(),
                            "name"    to businessName,
                            "address" to businessAddress
                        )
                    )
                ) as T
            }
        }
    )

    val directionsState by viewModel.directionsState.collectAsState()
    val travelMode      by viewModel.travelMode.collectAsState()
    val userLoc         by viewModel.userLocation.collectAsState()

    val mapViewRef  = remember { mutableStateOf<MapView?>(null) }
    val mapRef      = remember { mutableStateOf<MapLibreMap?>(null) }
    val styleReady  = remember { mutableStateOf(false) }

    // Proper MapView lifecycle tied to the Activity lifecycle
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME  -> mapViewRef.value?.onResume()
                Lifecycle.Event.ON_PAUSE   -> mapViewRef.value?.onPause()
                Lifecycle.Event.ON_STOP    -> mapViewRef.value?.onStop()
                Lifecycle.Event.ON_DESTROY -> mapViewRef.value?.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hasFittedCamera = remember { mutableStateOf(false) }

    // Reset camera fit flag when travel mode changes
    LaunchedEffect(travelMode) {
        hasFittedCamera.value = false
    }

    // Draw/update polyline whenever route data changes and style is ready
    LaunchedEffect(directionsState, styleReady.value) {
        if (!styleReady.value) return@LaunchedEffect
        val state = directionsState as? DirectionsUiState.Success ?: return@LaunchedEffect
        val map   = mapRef.value ?: return@LaunchedEffect
        drawRoutePolyline(map, state.result.polylineCoords)
        if (!hasFittedCamera.value) {
            fitCameraToRoute(map, state.result.polylineCoords, userLoc, destLat, destLng)
            hasFittedCamera.value = true
        }
    }

    // Live location dot pinned to exact map road coordinates
    LaunchedEffect(userLoc, styleReady.value) {
        if (!styleReady.value) return@LaunchedEffect
        val map = mapRef.value ?: return@LaunchedEffect
        val loc = userLoc ?: return@LaunchedEffect
        val style = map.style ?: return@LaunchedEffect
        val source = style.getSourceAs<GeoJsonSource>(DIR_USER_SOURCE) ?: return@LaunchedEffect
        val geoJson = """{"type":"Feature","geometry":{"type":"Point","coordinates":[${loc.lng},${loc.lat}]}}"""
        source.setGeoJson(geoJson)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Directions",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 17.sp
                        )
                        if (businessName.isNotBlank()) {
                            Text(
                                businessName,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyGradientStart)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
        ) {
            // ── Map section ────────────────────────────────────────
            Box(modifier = Modifier
                .fillMaxWidth()
                .weight(1f)) {

                AndroidView(
                    factory = { ctx ->
                        // MapLibre.getInstance already called in remember block above
                        MapView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            // Full lifecycle: onCreate → onStart → onResume
                            onCreate(null)
                            onStart()
                            onResume()  // ← Required: without this, tiles never render
                            getMapAsync { map ->
                                mapRef.value = map
                                map.uiSettings.isAttributionEnabled = false
                                map.uiSettings.isLogoEnabled        = false

                                map.setStyle(DIR_STYLE_URL) { style ->
                                    // Route polyline source + layer (empty initially)
                                    style.addSource(GeoJsonSource(DIR_ROUTE_SOURCE))
                                    style.addLayer(
                                        LineLayer(DIR_ROUTE_LAYER, DIR_ROUTE_SOURCE)
                                            .withProperties(
                                                PropertyFactory.lineColor("#F0632E"),
                                                PropertyFactory.lineWidth(5.5f),
                                                PropertyFactory.lineCap("round"),
                                                PropertyFactory.lineJoin("round")
                                            )
                                    )

                                    // Live User Location Source + Circle Layers (pinned directly to vector map!)
                                    style.addSource(GeoJsonSource(DIR_USER_SOURCE))
                                    style.addLayer(
                                        CircleLayer(DIR_USER_HALO, DIR_USER_SOURCE).withProperties(
                                            PropertyFactory.circleColor("#F0632E"),
                                            PropertyFactory.circleRadius(16f),
                                            PropertyFactory.circleOpacity(0.25f)
                                        )
                                    )
                                    style.addLayer(
                                        CircleLayer(DIR_USER_DOT, DIR_USER_SOURCE).withProperties(
                                            PropertyFactory.circleColor("#0A1128"),
                                            PropertyFactory.circleRadius(9f),
                                            PropertyFactory.circleStrokeColor("#FFFFFF"),
                                            PropertyFactory.circleStrokeWidth(3f)
                                        )
                                    )

                                    // Initial camera: destination
                                    map.cameraPosition = CameraPosition.Builder()
                                        .target(LatLng(destLat, destLng))
                                        .zoom(13.0).build()

                                    styleReady.value = true

                                    // If route already loaded, draw it immediately
                                    val s = directionsState as? DirectionsUiState.Success
                                    if (s != null) {
                                        drawRoutePolyline(map, s.result.polylineCoords)
                                        fitCameraToRoute(map, s.result.polylineCoords, userLoc, destLat, destLng)
                                    }
                                }
                            }
                            mapViewRef.value = this
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // OSM attribution (license requirement — do not remove)
                Text(
                    text = "© OpenStreetMap contributors",
                    color = TextMutedGray,
                    fontSize = 9.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(4.dp)
                        .background(CardWhite.copy(alpha = 0.78f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // ── Bottom info panel ──────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardWhite)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                // Travel mode toggle
                TravelModeToggle(selected = travelMode, onSelect = { viewModel.setMode(it) })
                Spacer(modifier = Modifier.height(14.dp))

                when (val state = directionsState) {
                    is DirectionsUiState.Loading -> {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(80.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = PrimaryOrange, strokeWidth = 3.dp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Fetching route…", color = TextMutedGray, fontSize = 12.sp)
                            }
                        }
                    }

                    is DirectionsUiState.Error -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors   = CardDefaults.cardColors(containerColor = Color(0xFFFFF0EE)),
                            border   = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = PrimaryOrange)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text("Could not calculate turn-by-turn route.", color = TextDarkGray, fontSize = 13.sp)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = { viewModel.fetchRoute() },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().height(36.dp)
                                ) {
                                    Text("Retry Route", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    is DirectionsUiState.Success -> {
                        val result = state.result

                        // Animate values on refresh for smooth ticking effect
                        val animDist by animateFloatAsState(
                            targetValue    = result.distanceMeters.toFloat(),
                            animationSpec  = tween(700),
                            label          = "animDist"
                        )
                        val animDuration by animateFloatAsState(
                            targetValue    = result.durationSeconds.toFloat(),
                            animationSpec  = tween(700),
                            label          = "animDur"
                        )

                        // Distance + ETA row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("DISTANCE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMutedGray, letterSpacing = 1.sp)
                                Text(
                                    animDist.toDouble().toDistanceString(),
                                    fontSize = 28.sp, fontWeight = FontWeight.Black, color = NavyGradientStart
                                )
                            }
                            Box(modifier = Modifier.width(1.dp).height(48.dp).background(CardBorder))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("ETA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMutedGray, letterSpacing = 1.sp)
                                Text(
                                    animDuration.toDouble().toDurationString(),
                                    fontSize = 28.sp, fontWeight = FontWeight.Black, color = PrimaryOrange
                                )
                            }
                            Box(modifier = Modifier.width(1.dp).height(48.dp).background(CardBorder))
                            Column(horizontalAlignment = Alignment.End) {
                                Text("MODE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMutedGray, letterSpacing = 1.sp)
                                Text(travelMode.label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = CardBorder)
                        Spacer(modifier = Modifier.height(8.dp))

                        // Expandable turn-by-turn steps (all data from OSRM response)
                        TurnByTurnSteps(steps = result.steps)
                        Spacer(modifier = Modifier.height(14.dp))
                    }
                }

                // Open in Google Maps (deep-link to native navigation)
                Button(
                    onClick = {
                        val geo = Uri.parse("geo:$destLat,$destLng?q=$destLat,$destLng(${Uri.encode(businessName)})")
                        try {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, geo).apply { setPackage("com.google.android.apps.maps") }
                            )
                        } catch (_: Exception) {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?daddr=$destLat,$destLng"))
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors   = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape    = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open in Google Maps", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Share Location (existing behaviour — unchanged)
                OutlinedButton(
                    onClick  = { navController.navigate(Screen.ShareSheet.route) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape    = RoundedCornerShape(14.dp),
                    border   = BorderStroke(1.dp, CardBorder)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = TextDarkGray, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Location", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────
// Travel mode toggle
// ─────────────────────────────────────────────────────────────────────
@Composable
private fun TravelModeToggle(selected: TravelMode, onSelect: (TravelMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(BackgroundCream)
    ) {
        TravelMode.entries.forEach { mode ->
            val isSelected = selected == mode
            Surface(
                color    = if (isSelected) NavyGradientStart else BackgroundCream,
                shape    = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(mode) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (mode == TravelMode.DRIVING)
                            Icons.Default.DirectionsCar
                        else
                            Icons.AutoMirrored.Filled.DirectionsWalk,
                        contentDescription = mode.label,
                        tint     = if (isSelected) Color.White else TextMutedGray,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        mode.label,
                        color      = if (isSelected) Color.White else TextMutedGray,
                        fontSize   = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────
// Expandable turn-by-turn steps
// All data sourced from real OSRM response — nothing hardcoded.
// ─────────────────────────────────────────────────────────────────────
@Composable
private fun TurnByTurnSteps(steps: List<DirectionStep>) {
    var expanded by remember { mutableStateOf(false) }
    val totalDist = steps.sumOf { it.distanceMeters }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${steps.size} steps · ${totalDist.toDistanceString()}",
                color      = TextDarkGray,
                fontWeight = FontWeight.SemiBold,
                fontSize   = 13.sp
            )
            Icon(
                imageVector        = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse steps" else "Expand steps",
                tint               = TextMutedGray
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter   = expandVertically(),
            exit    = shrinkVertically()
        ) {
            LazyColumn(
                modifier = Modifier.heightIn(max = 230.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                itemsIndexed(steps) { idx, step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(
                                    if (step.maneuverType == "arrive") PrimaryOrange else BackgroundCream
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector        = stepIcon(step.maneuverType, step.maneuverModifier),
                                contentDescription = null,
                                tint     = if (step.maneuverType == "arrive") Color.White else NavyGradientStart,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                step.instruction,
                                color    = if (step.maneuverType == "arrive") PrimaryOrange else TextDarkGray,
                                fontSize = 12.sp,
                                fontWeight = if (step.maneuverType == "arrive") FontWeight.Bold else FontWeight.Normal,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (step.distanceMeters > 0) {
                                Text(
                                    step.distanceMeters.toDistanceString(),
                                    color = TextMutedGray, fontSize = 11.sp
                                )
                            }
                        }
                    }
                    if (idx < steps.lastIndex) {
                        HorizontalDivider(
                            color    = CardBorder.copy(alpha = 0.4f),
                            modifier = Modifier.padding(start = 40.dp)
                        )
                    }
                }
            }
        }
    }
}

/** Map OSRM maneuver type + modifier to a Material icon */
private fun stepIcon(type: String, modifier: String): ImageVector = when {
    type == "arrive"             -> Icons.Default.Place
    type == "depart"             -> Icons.Default.Start
    modifier.contains("left")    -> Icons.Default.TurnLeft
    modifier.contains("right")   -> Icons.Default.TurnRight
    modifier.contains("uturn")   -> Icons.Default.UTurnLeft
    type == "roundabout"         -> Icons.Default.ChangeHistory
    type == "fork"               -> Icons.Default.CallSplit
    else                         -> Icons.Default.Straight
}

// ─────────────────────────────────────────────────────────────────────
// Map helpers for polyline rendering
// ─────────────────────────────────────────────────────────────────────

/** Draw the OSRM polyline onto the map's GeoJsonSource */
private fun drawRoutePolyline(map: MapLibreMap, coords: List<Pair<Double, Double>>) {
    val style  = map.style ?: return
    val source = style.getSourceAs<GeoJsonSource>(DIR_ROUTE_SOURCE) ?: return
    val coordsJson = coords.joinToString(",") { (lat, lng) -> "[$lng,$lat]" }
    val geoJson    = """{"type":"Feature","geometry":{"type":"LineString","coordinates":[$coordsJson]}}"""
    source.setGeoJson(geoJson)
}

/** Fit camera bounds to show the full route including origin and destination */
private fun fitCameraToRoute(
    map: MapLibreMap,
    coords: List<Pair<Double, Double>>,
    userLoc: UserLocation?,
    destLat: Double,
    destLng: Double
) {
    if (coords.isEmpty()) return
    val allLats = coords.map { it.first }  + listOfNotNull(userLoc?.lat) + listOf(destLat)
    val allLngs = coords.map { it.second } + listOfNotNull(userLoc?.lng) + listOf(destLng)
    val bounds  = LatLngBounds.Builder()
        .include(LatLng(allLats.max(), allLngs.max()))
        .include(LatLng(allLats.min(), allLngs.min()))
        .build()
    map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80), 1000)
}
