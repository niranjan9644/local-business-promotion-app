package com.example.localbusinesspromotionapp.utils

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class LocationResultData(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val addressName: String = "Locating...",
    val isLive: Boolean = false
)

object LiveLocationTracker {
    private const val TAG = "LiveLocationTracker"
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _currentLocation = MutableStateFlow(LocationResultData())
    val currentLocation: StateFlow<LocationResultData> = _currentLocation.asStateFlow()

    private var isTracking = false

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun requestFreshLocation(context: Context, onLocationObtained: ((LocationResultData) -> Unit)? = null) {
        if (!hasLocationPermission(context)) {
            Log.w(TAG, "Location permission not granted")
            return
        }

        try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)

            // High Accuracy Current Location Request
            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setMaxUpdateAgeMillis(5000L)
                .build()

            val cts = CancellationTokenSource()

            fusedClient.getCurrentLocation(request, cts.token).addOnSuccessListener { location: Location? ->
                if (location != null) {
                    processLocationUpdate(context, location, onLocationObtained)
                } else {
                    // Fallback to lastLocation if getCurrentLocation is null
                    fusedClient.lastLocation.addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            processLocationUpdate(context, lastLoc, onLocationObtained)
                        }
                    }
                }
            }.addOnFailureListener { e ->
                Log.e(TAG, "Failed to fetch current location: ${e.message}", e)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initiating location request: ${e.message}", e)
        }
    }

    @SuppressLint("MissingPermission")
    fun startContinuousTracking(context: Context) {
        if (isTracking || !hasLocationPermission(context)) return
        isTracking = true

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateIntervalMillis(2000L)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                processLocationUpdate(context, loc, null)
            }
        }

        fusedClient.requestLocationUpdates(locationRequest, callback, context.mainLooper)
        requestFreshLocation(context, null)
    }

    private fun processLocationUpdate(context: Context, location: Location, onObtained: ((LocationResultData) -> Unit)?) {
        scope.launch {
            val lat = location.latitude
            val lng = location.longitude
            var addressStr = UserSessionManager.getUserLocation(context)

            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(lat, lng, 1) { addresses ->
                        if (addresses.isNotEmpty()) {
                            val addr = addresses[0]
                            val subLoc = addr.subLocality ?: addr.thoroughfare ?: ""
                            val loc = addr.locality ?: addr.subAdminArea ?: ""
                            addressStr = if (subLoc.isNotBlank() && loc.isNotBlank()) "$subLoc, $loc" else subLoc.ifBlank { loc }
                            if (addressStr.isNotBlank()) {
                                UserSessionManager.saveUserLocation(context, addressStr, lat, lng)
                            }
                        }
                        val result = LocationResultData(lat, lng, addressStr, true)
                        _currentLocation.value = result
                        onObtained?.invoke(result)
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val subLoc = addr.subLocality ?: addr.thoroughfare ?: ""
                        val loc = addr.locality ?: addr.subAdminArea ?: ""
                        addressStr = if (subLoc.isNotBlank() && loc.isNotBlank()) "$subLoc, $loc" else subLoc.ifBlank { loc }
                        if (addressStr.isNotBlank()) {
                            UserSessionManager.saveUserLocation(context, addressStr, lat, lng)
                        }
                    }
                    val result = LocationResultData(lat, lng, addressStr, true)
                    _currentLocation.value = result
                    onObtained?.invoke(result)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Geocoding failed, using coordinates fallback: ${e.message}")
                val result = LocationResultData(lat, lng, addressStr.ifBlank { "Lat: %.3f, Lng: %.3f".format(lat, lng) }, true)
                _currentLocation.value = result
                onObtained?.invoke(result)
            }
        }
    }
}
