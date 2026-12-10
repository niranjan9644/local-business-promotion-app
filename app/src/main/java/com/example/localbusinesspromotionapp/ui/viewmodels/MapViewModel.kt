package com.example.localbusinesspromotionapp.ui.viewmodels

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import kotlin.math.pow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessesRepository
import com.example.localbusinesspromotionapp.data.OffersRepository
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.data.models.Offer
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class UserLocation(val lat: Double, val lng: Double, val bearing: Float = 0f)

class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val businessesRepo = BusinessesRepository()
    private val offersRepo     = OffersRepository()
    private val fusedClient    = LocationServices.getFusedLocationProviderClient(application)

    // ── Business / Offer state ──────────────────────────────────────
    private val _businesses = MutableStateFlow<List<Business>>(emptyList())
    val businesses: StateFlow<List<Business>> = _businesses.asStateFlow()

    private val _activeOffersByBusinessId = MutableStateFlow<Map<String, Offer>>(emptyMap())
    val activeOffersByBusinessId: StateFlow<Map<String, Offer>> = _activeOffersByBusinessId.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _filteredBusinesses = MutableStateFlow<List<Business>>(emptyList())
    val filteredBusinesses: StateFlow<List<Business>> = _filteredBusinesses.asStateFlow()

    // ── Selected business for bottom sheet ──────────────────────────
    private val _selectedBusiness = MutableStateFlow<Business?>(null)
    val selectedBusiness: StateFlow<Business?> = _selectedBusiness.asStateFlow()

    // ── Live user location ──────────────────────────────────────────
    private val _userLocation = MutableStateFlow<UserLocation?>(null)
    val userLocation: StateFlow<UserLocation?> = _userLocation.asStateFlow()

    // ── Focus business (from search wiring) ─────────────────────────
    private val _focusBusiness = MutableStateFlow<Business?>(null)
    val focusBusiness: StateFlow<Business?> = _focusBusiness.asStateFlow()

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val loc = result.lastLocation ?: return
            _userLocation.value = UserLocation(loc.latitude, loc.longitude, loc.bearing)
        }
    }

    init {
        // Pre-seed user location immediately with saved location or Chennai center
        val (savedLat, savedLng) = UserSessionManager.getUserCoordinates(application)
        if (savedLat != 0.0 && savedLng != 0.0) {
            _userLocation.value = UserLocation(savedLat, savedLng)
        } else {
            _userLocation.value = UserLocation(13.0827, 80.2707)
        }
        loadData()
    }

    private fun loadData() {
        // Immediately populate with verified Chennai businesses so map is never empty
        val seedChennai = businessesRepo.hardcodedBusinessesForCity("Chennai")
        _businesses.value = seedChennai
        applyFilter()

        viewModelScope.launch {
            combine(
                businessesRepo.getActiveBusinesses(),
                offersRepo.getActiveOffers()
            ) { businesses, offers ->
                val offerMap = offers
                    .filter { it.status == "active" }
                    .associateBy { it.businessId }
                Pair(businesses, offerMap)
            }.catch {
                // If network/firestore fails, keep verified Chennai businesses
            }.collect { (businesses, offerMap) ->
                // Filter to Chennai businesses only (lat: ~12.8 - 13.3, lng: ~80.0 - 80.4 or Chennai address)
                val chennaiOnly = businesses.filter { b ->
                    val geo = b.geoPoint
                    if (geo != null) {
                        geo.latitude in 12.7..13.4 && geo.longitude in 79.9..80.5
                    } else {
                        b.address.contains("Chennai", ignoreCase = true) || b.address.contains("Tamil Nadu", ignoreCase = true)
                    }
                }
                if (chennaiOnly.isNotEmpty()) {
                    _businesses.value = chennaiOnly
                } else if (_businesses.value.isEmpty()) {
                    _businesses.value = seedChennai
                }
                _activeOffersByBusinessId.value = offerMap
                applyFilter()
            }
        }
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
        applyFilter()
    }

    private fun applyFilter() {
        val cat = _selectedCategory.value
        _filteredBusinesses.value = if (cat == "All") {
            _businesses.value
        } else {
            _businesses.value.filter { it.category.equals(cat, ignoreCase = true) }
        }
    }

    fun selectBusiness(business: Business?) {
        _selectedBusiness.value = business
    }

    fun focusOnBusiness(business: Business) {
        _focusBusiness.value = business
        _selectedBusiness.value = business
    }

    fun clearFocus() {
        _focusBusiness.value = null
    }

    @SuppressLint("MissingPermission")
    fun startLocationUpdates() {
        val app = getApplication<Application>()
        if (!com.example.localbusinesspromotionapp.utils.LiveLocationTracker.hasLocationPermission(app)) return

        // Seed location from last known fix right away
        fusedClient.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                _userLocation.value = UserLocation(loc.latitude, loc.longitude, loc.bearing)
            }
        }

        // Direct fallback updates through fusedClient
        try {
            val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5_000L)
                .setMinUpdateIntervalMillis(2_000L)
                .build()
            fusedClient.requestLocationUpdates(req, locationCallback, null)
        } catch (_: Exception) {}

        // Continuous updates from LiveLocationTracker
        com.example.localbusinesspromotionapp.utils.LiveLocationTracker.startContinuousTracking(app)
        viewModelScope.launch {
            com.example.localbusinesspromotionapp.utils.LiveLocationTracker.currentLocation.collect { locData ->
                if (locData.isLive) {
                    _userLocation.value = UserLocation(locData.latitude, locData.longitude)
                }
            }
        }
    }

    fun stopLocationUpdates() {
        try {
            fusedClient.removeLocationUpdates(locationCallback)
        } catch (_: Exception) {}
    }

    override fun onCleared() {
        super.onCleared()
        stopLocationUpdates()
    }

    /** Haversine distance in km between user location and a business */
    fun distanceTo(business: Business): Double? {
        val user = _userLocation.value ?: return null
        val geo  = business.geoPoint   ?: return null
        val r    = 6371.0 // Earth radius km
        val dLat = Math.toRadians(geo.latitude  - user.lat)
        val dLng = Math.toRadians(geo.longitude - user.lng)
        val a    = Math.sin(dLat / 2).pow(2) +
                   Math.cos(Math.toRadians(user.lat)) *
                   Math.cos(Math.toRadians(geo.latitude)) *
                   Math.sin(dLng / 2).pow(2)
        return r * 2 * Math.asin(Math.sqrt(a))
    }
}
