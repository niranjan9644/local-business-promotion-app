package com.example.localbusinesspromotionapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessesRepository
import com.example.localbusinesspromotionapp.data.OffersRepository
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.data.models.Offer
import com.google.firebase.firestore.GeoPoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class OfferDetailState {
    object Loading : OfferDetailState()
    data class Success(val offer: Offer, val business: Business? = null) : OfferDetailState()
    data class Error(val message: String) : OfferDetailState()
}

class OfferDetailViewModel : ViewModel() {
    private val offersRepo = OffersRepository()
    private val bizRepo = BusinessesRepository()

    private val _offerState = MutableStateFlow<OfferDetailState>(OfferDetailState.Loading)
    val offerState: StateFlow<OfferDetailState> = _offerState.asStateFlow()

    private val _redemptionState = MutableStateFlow<RedemptionState>(RedemptionState.Idle)
    val redemptionState: StateFlow<RedemptionState> = _redemptionState.asStateFlow()

    fun loadOffer(id: String) {
        if (id.isBlank()) {
            _offerState.value = OfferDetailState.Error("No ID provided")
            return
        }
        viewModelScope.launch {
            _offerState.value = OfferDetailState.Loading

            // 1. Try to load as an Offer ID
            val offer = offersRepo.getOfferById(id)
            if (offer != null) {
                val biz = if (offer.businessId.isNotBlank()) {
                    bizRepo.getBusinessById(offer.businessId)
                } else null
                _offerState.value = OfferDetailState.Success(offer, biz)
                return@launch
            }

            // 2. Try to load as a Business ID from Firestore
            val biz = bizRepo.getBusinessById(id)
            if (biz != null) {
                val synthOffer = Offer(
                    id = "offer_${biz.id}",
                    businessId = biz.id,
                    businessName = biz.name,
                    businessIcon = biz.icon.ifBlank { "🏬" },
                    businessCategory = biz.category,
                    title = "Special Offer at ${biz.name}",
                    description = biz.description.ifBlank { "Exclusive local promotion available today! Visit us in-store to claim discount." },
                    promoCode = "LOCALBOOST20",
                    badgeText = "DEAL",
                    value = 20.0,
                    type = "percent_off"
                )
                _offerState.value = OfferDetailState.Success(synthOffer, biz)
                return@launch
            }

            // 3. Fallback for sample/demo business IDs
            val mockSample = getMockSample(id)
            if (mockSample != null) {
                _offerState.value = OfferDetailState.Success(mockSample.first, mockSample.second)
            } else {
                _offerState.value = OfferDetailState.Error("Listing not found")
            }
        }
    }

    fun redeemOffer(offerId: String, businessId: String) {
        viewModelScope.launch {
            _redemptionState.value = RedemptionState.Loading
            offersRepo.redeemOffer(offerId, businessId).onSuccess {
                _redemptionState.value = RedemptionState.Success
            }.onFailure { e ->
                _redemptionState.value = RedemptionState.Error(e.message ?: "Redemption failed")
            }
        }
    }

    fun resetRedemptionState() {
        _redemptionState.value = RedemptionState.Idle
    }

    private fun getMockSample(id: String): Pair<Offer, Business>? {
        val samples = mapOf(
            "biz1" to Pair("Pizzeria Roma", GeoPoint(12.9716, 77.5946)),
            "biz2" to Pair("Brew & Bloom Coffee", GeoPoint(12.9780, 77.5990)),
            "biz3" to Pair("Petal Bakery", GeoPoint(12.9650, 77.5850)),
            "biz4" to Pair("Sushi Master", GeoPoint(12.9740, 77.6080)),
            "biz5" to Pair("Burger Joint", GeoPoint(12.9800, 77.5900)),
            "biz21" to Pair("The Daily Grind", GeoPoint(12.9720, 77.6010)),
            "biz22" to Pair("Morning Glory", GeoPoint(12.9680, 77.5920)),
            "biz23" to Pair("Matcha Magic", GeoPoint(12.9750, 77.5880)),
            "biz31" to Pair("Style & Cut Salon", GeoPoint(12.9690, 77.6050)),
            "biz32" to Pair("QuickFix Mechanics", GeoPoint(12.9820, 77.5750)),
            "biz33" to Pair("Sparkle Clean", GeoPoint(12.9630, 77.6100)),
            "biz34" to Pair("Tech Guru", GeoPoint(12.9730, 77.5960)),
            "biz41" to Pair("Urban Trend Boutique", GeoPoint(12.9760, 77.6020)),
            "biz42" to Pair("Fresh Mornings Market", GeoPoint(12.9700, 77.5950)),
            "biz43" to Pair("The Reading Nook", GeoPoint(12.9770, 77.5890)),
            "biz44" to Pair("Blossom Flowers", GeoPoint(12.9640, 77.6030))
        )
        val data = samples[id] ?: return null
        val (name, geo) = data
        val biz = Business(
            id = id,
            name = name,
            address = "",
            geoPoint = geo
        )
        val offer = Offer(
            id = "offer_$id",
            businessId = id,
            businessName = name,
            title = "Special 20% OFF at $name",
            description = "Enjoy 20% off on all items today! Present this deal code at checkout.",
            promoCode = "BOOST20",
            badgeText = "20% OFF"
        )
        return Pair(offer, biz)
    }
}
