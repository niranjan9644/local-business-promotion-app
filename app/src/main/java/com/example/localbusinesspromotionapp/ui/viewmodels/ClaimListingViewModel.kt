package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.BusinessesRepository
import com.example.localbusinesspromotionapp.data.models.Business
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ClaimListingState {
    object Idle    : ClaimListingState()
    object Searching : ClaimListingState()
    /** A claimable OSM-imported listing was found nearby */
    data class MatchFound(val business: Business) : ClaimListingState()
    /** No match found — owner can create a fresh listing */
    object NoMatch : ClaimListingState()
    /** Claim succeeded; businessId is the claimed document ID */
    data class Claimed(val businessId: String) : ClaimListingState()
    /** New business created from scratch */
    data class Created(val businessId: String) : ClaimListingState()
    data class Error(val message: String) : ClaimListingState()
}

class ClaimListingViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = BusinessesRepository()

    private val _state = MutableStateFlow<ClaimListingState>(ClaimListingState.Idle)
    val state: StateFlow<ClaimListingState> = _state.asStateFlow()

    // ── Step 1: Search for a claimable match ─────────────────────────────────

    /**
     * Search existing unclaimed OSM-imported listings for a business with
     * a similar name within ~55 m of [lat]/[lng].
     */
    fun search(name: String, lat: Double, lng: Double) {
        if (name.isBlank()) {
            _state.value = ClaimListingState.Error("Please enter your business name")
            return
        }
        viewModelScope.launch {
            _state.value = ClaimListingState.Searching
            val match = repo.findClaimableMatch(name, lat, lng)
            _state.value = if (match != null) ClaimListingState.MatchFound(match)
                           else ClaimListingState.NoMatch
        }
    }

    // ── Step 2a: Claim an existing OSM listing ────────────────────────────────

    fun claimListing(businessId: String) {
        viewModelScope.launch {
            _state.value = ClaimListingState.Searching
            val result = repo.claimBusiness(businessId)
            _state.value = result.fold(
                onSuccess = { ClaimListingState.Claimed(it) },
                onFailure = { ClaimListingState.Error(it.message ?: "Claim failed") }
            )
        }
    }

    // ── Step 2b: Create a fresh new business listing ──────────────────────────

    fun createNewListing(
        name: String,
        category: String,
        description: String,
        address: String,
        hours: String,
        icon: String
    ) {
        if (name.isBlank()) {
            _state.value = ClaimListingState.Error("Business name is required")
            return
        }
        viewModelScope.launch {
            _state.value = ClaimListingState.Searching
            val result = repo.registerBusiness(name, category, description, address, hours, icon)
            _state.value = result.fold(
                onSuccess = { ClaimListingState.Created(it) },
                onFailure = { ClaimListingState.Error(it.message ?: "Registration failed") }
            )
        }
    }

    fun reset() { _state.value = ClaimListingState.Idle }

    fun skipToNewListing() { _state.value = ClaimListingState.NoMatch }
}
