package com.example.localbusinesspromotionapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessesRepository
import com.example.localbusinesspromotionapp.data.FirestoreSeeder
import com.example.localbusinesspromotionapp.data.OffersRepository
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.data.models.Offer
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.*

sealed class CustomerHomeFeedState {
    object Loading : CustomerHomeFeedState()
    data class Success(
        val featuredOffers: List<Offer>,
        val nearbyBusinesses: List<Business>
    ) : CustomerHomeFeedState()
    data class Error(val message: String) : CustomerHomeFeedState()
}

class CustomerHomeViewModel : ViewModel() {
    private val businessesRepo = BusinessesRepository()
    private val offersRepo = OffersRepository()

    private val _feedState = MutableStateFlow<CustomerHomeFeedState>(CustomerHomeFeedState.Loading)
    val feedState: StateFlow<CustomerHomeFeedState> = _feedState.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Current coordinates tracked here; updated whenever GPS or manual location changes
    private var currentLat: Double = 13.0827
    private var currentLng: Double = 80.2707
    private var currentCityKeyword: String = "Chennai"

    // Single pipeline job — cancelled & replaced whenever city changes
    private var pipelineJob: Job? = null

    init {
        viewModelScope.launch { FirestoreSeeder.seedIfEmpty() }
        startPipeline("Chennai")
    }

    /**
     * Starts the reactive data pipeline for the given city.
     * Cancels any previous pipeline (removes stale Firestore listeners).
     */
    private fun startPipeline(cityKeyword: String) {
        pipelineJob?.cancel()
        pipelineJob = viewModelScope.launch {
            combine(
                businessesRepo.getBusinessesForCity(cityKeyword),
                offersRepo.getActiveOffers(),
                _selectedCategory
            ) { businesses, offers, category ->
                filterAndBuildState(businesses, offers, category)
            }.catch { e ->
                emit(CustomerHomeFeedState.Error(e.message ?: "Failed to load feed"))
            }.collect { state ->
                _feedState.value = state
            }
        }
    }

    /**
     * Converts GPS coordinates to a city keyword for Firestore regionName filtering.
     */
    // Chennai is the only supported city — always return "Chennai"
    private fun coordsToCityKeyword(lat: Double, lng: Double): String = "Chennai"

    private fun filterAndBuildState(
        businesses: List<Business>,
        offers: List<Offer>,
        cat: String
    ): CustomerHomeFeedState {
        val lat = currentLat
        val lng = currentLng

        // Sort by distance from current GPS coordinates
        val sortedPairs = businesses
            .map { b ->
                val geo = BusinessesRepository.resolveGeoPoint(b.id, b.name, b.address, b.geoPoint, lat, lng)
                val dist = haversineKm(lat, lng, geo.latitude, geo.longitude)
                Pair(b, dist)
            }
            .sortedBy { it.second }

        val nearby = sortedPairs.map { it.first }

        val nearbyOffers = offers.map { offer ->
            val hardcoded = businessesRepo.getHardcodedBusinessById(offer.businessId)
            val biz = businesses.find { it.id == offer.businessId }
            val bizGeo = hardcoded?.let {
                BusinessesRepository.resolveGeoPoint(it.id, it.name, it.address, it.geoPoint, lat, lng)
            } ?: biz?.let {
                BusinessesRepository.resolveGeoPoint(it.id, it.name, it.address, it.geoPoint, lat, lng)
            }
            val dist = if (bizGeo != null) haversineKm(lat, lng, bizGeo.latitude, bizGeo.longitude) else 1.0
            Pair(offer, dist)
        }.sortedBy { it.second }.map { it.first }

        val filteredBusinesses = if (cat == "All") nearby
            else nearby.filter { it.category.equals(cat, ignoreCase = true) }
        val filteredOffers = if (cat == "All") nearbyOffers
            else nearbyOffers.filter { it.businessCategory.equals(cat, ignoreCase = true) }

        return CustomerHomeFeedState.Success(
            featuredOffers = filteredOffers.take(5),
            nearbyBusinesses = filteredBusinesses
        )
    }

    /**
     * Called from the screen whenever the live GPS location or manually-picked
     * city changes. Detects the new city and restarts the pipeline if city changed,
     * otherwise just re-sorts with the new GPS coordinates.
     */
    fun loadFeedForLocation(lat: Double, lng: Double) {
        val newCity = coordsToCityKeyword(lat, lng)
        val cityChanged = newCity != currentCityKeyword

        currentLat = lat
        currentLng = lng

        if (cityChanged) {
            currentCityKeyword = newCity
            // Show loading while the new city's businesses fetch
            _feedState.value = CustomerHomeFeedState.Loading
            // Cancel old pipeline (removes stale Firestore listeners for old city)
            startPipeline(newCity)
        } else {
            // Same city: the pipeline is already live; force a re-filter with the
            // new GPS coords by restarting (city data is cached in the flow emissions)
            startPipeline(newCity)
        }
    }

    fun setCategory(category: String) {
        // _selectedCategory is included in combine(), so updating it triggers re-emission
        _selectedCategory.value = category
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return R * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
