package com.example.localbusinesspromotionapp.ui.viewmodels

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.OsrmRepository
import com.example.localbusinesspromotionapp.data.models.DirectionsResult
import com.example.localbusinesspromotionapp.data.models.TravelMode
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DirectionsUiState {
    object Loading : DirectionsUiState()
    data class Success(
        val result: DirectionsResult,
        val lastUpdatedMs: Long = System.currentTimeMillis()
    ) : DirectionsUiState()
    data class Error(val message: String) : DirectionsUiState()
}

class DirectionsViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    private val osrmRepo    = OsrmRepository()
    private val fusedClient = LocationServices.getFusedLocationProviderClient(application)

    private val rawLat = savedStateHandle.get<Float>("lat")?.toDouble() ?: 0.0
    private val rawLng = savedStateHandle.get<Float>("lng")?.toDouble() ?: 0.0

    // Fall back to Chennai center if coordinates are missing/zero
    val destLat: Double = if (rawLat != 0.0) rawLat else 13.0827
    val destLng: Double = if (rawLng != 0.0) rawLng else 80.2707
    val businessName: String = savedStateHandle.get<String>("name") ?: ""
    val businessAddress: String = savedStateHandle.get<String>("address") ?: ""

    private val _directionsState = MutableStateFlow<DirectionsUiState>(DirectionsUiState.Loading)
    val directionsState: StateFlow<DirectionsUiState> = _directionsState.asStateFlow()

    private val _travelMode = MutableStateFlow(TravelMode.DRIVING)
    val travelMode: StateFlow<TravelMode> = _travelMode.asStateFlow()

    private val defaultOrigin by lazy { resolveDefaultOrigin(destLat, destLng) }
    private val _userLocation = MutableStateFlow<UserLocation?>(null)
    val userLocation: StateFlow<UserLocation?> = _userLocation.asStateFlow()

    private var lastFetchLat: Double? = null
    private var lastFetchLng: Double? = null
    private var hasAcquiredRealGps = false
    private var fetchJob: Job? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation ?: return
            val current = _userLocation.value

            // Ignore micro GPS noise (< 10 meters)
            if (current != null) {
                val dist = floatArrayOf(0f)
                Location.distanceBetween(current.lat, current.lng, loc.latitude, loc.longitude, dist)
                if (dist[0] < 10f) {
                    return
                }
            }

            val newLocation = UserLocation(loc.latitude, loc.longitude, loc.bearing)
            _userLocation.value = newLocation
            hasAcquiredRealGps = true

            // Only recalculate route if user moved more than 150m from previous fetch origin
            if (lastFetchLat != null && lastFetchLng != null) {
                val devDist = floatArrayOf(0f)
                Location.distanceBetween(lastFetchLat!!, lastFetchLng!!, loc.latitude, loc.longitude, devDist)
                if (devDist[0] > 150f) {
                    fetchRoute()
                }
            } else {
                fetchRoute()
            }
        }
    }

    init {
        _userLocation.value = defaultOrigin
        startLocationUpdates()
        fetchRoute()
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        try {
            val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5_000L)
                .setMinUpdateIntervalMillis(2_500L)
                .build()
            fusedClient.requestLocationUpdates(req, locationCallback, null)
            fusedClient.lastLocation.addOnSuccessListener { loc: Location? ->
                if (loc != null) {
                    _userLocation.value = UserLocation(loc.latitude, loc.longitude, loc.bearing)
                    hasAcquiredRealGps = true
                    // Re-route with accurate real GPS fix
                    fetchRoute()
                }
            }
        } catch (_: Exception) {}
    }

    private fun resolveDefaultOrigin(dLat: Double, dLng: Double): UserLocation {
        val app = getApplication<Application>()
        val (savedLat, savedLng) = com.example.localbusinesspromotionapp.data.local.UserSessionManager.getUserCoordinates(app)
        return if (savedLat != 0.0 && savedLng != 0.0) {
            UserLocation(savedLat, savedLng)
        } else {
            UserLocation(13.0827, 80.2707) // Chennai center fallback
        }
    }

    fun fetchRoute() {
        val loc = _userLocation.value ?: defaultOrigin
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _directionsState.value = DirectionsUiState.Loading
            lastFetchLat = loc.lat
            lastFetchLng = loc.lng
            val result = osrmRepo.getRoute(
                originLat = loc.lat,
                originLng = loc.lng,
                destLat   = destLat,
                destLng   = destLng,
                mode      = _travelMode.value
            )
            _directionsState.value = result.fold(
                onSuccess = { DirectionsUiState.Success(it, System.currentTimeMillis()) },
                onFailure = { DirectionsUiState.Error(it.message ?: "Routing unavailable") }
            )
        }
    }

    fun setMode(mode: TravelMode) {
        if (_travelMode.value == mode) return
        _travelMode.value = mode
        fetchRoute()
    }

    override fun onCleared() {
        super.onCleared()
        try {
            fusedClient.removeLocationUpdates(locationCallback)
        } catch (_: Exception) {}
    }
}
