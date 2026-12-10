package com.example.localbusinesspromotionapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.OffersRepository
import com.example.localbusinesspromotionapp.data.models.Offer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed class DealsUiState {
    object Loading : DealsUiState()
    data class Success(val offers: List<Offer>) : DealsUiState()
    data class Error(val message: String) : DealsUiState()
}

sealed class RedemptionState {
    object Idle : RedemptionState()
    object Loading : RedemptionState()
    object Success : RedemptionState()
    data class Error(val message: String) : RedemptionState()
}

class DealsViewModel : ViewModel() {
    private val repo = OffersRepository()
    private val businessesRepo = com.example.localbusinesspromotionapp.data.BusinessesRepository()

    private val _uiState = MutableStateFlow<DealsUiState>(DealsUiState.Loading)
    val uiState: StateFlow<DealsUiState> = _uiState.asStateFlow()

    private val _redemptionState = MutableStateFlow<RedemptionState>(RedemptionState.Idle)
    val redemptionState: StateFlow<RedemptionState> = _redemptionState.asStateFlow()

    var currentLat: Double = 13.0827
        private set
    var currentLng: Double = 80.2707
        private set
    var searchRadiusKm: Double = 50.0
        private set

    init {
        loadDeals()
    }

    fun loadDealsForLocation(lat: Double, lng: Double) {
        currentLat = lat
        currentLng = lng
        loadDeals()
    }

    fun expandSearchRadius() {
        searchRadiusKm *= 2.0
        loadDeals()
    }

    private fun loadDeals() {
        viewModelScope.launch {
            repo.getActiveOffers()
                .catch { emit(emptyList()) }
                .collect { offers ->
                    val withDistance = offers.map { offer ->
                        val bizGeo = businessesRepo.getBusinessGeoPoint(offer.businessId, currentLat, currentLng)
                        val dist = if (bizGeo != null) {
                            haversineKm(currentLat, currentLng, bizGeo.latitude, bizGeo.longitude)
                        } else {
                            1.0
                        }
                        Pair(offer, dist)
                    }.sortedBy { it.second }.map { it.first }

                    _uiState.value = DealsUiState.Success(withDistance)
                }
        }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return r * c
    }

    fun redeemOffer(offerId: String, businessId: String) {
        viewModelScope.launch {
            _redemptionState.value = RedemptionState.Loading
            repo.redeemOffer(offerId, businessId).onSuccess {
                _redemptionState.value = RedemptionState.Success
            }.onFailure { e ->
                _redemptionState.value = RedemptionState.Error(e.message ?: "Redemption failed")
            }
        }
    }

    fun resetRedemptionState() {
        _redemptionState.value = RedemptionState.Idle
    }
}
