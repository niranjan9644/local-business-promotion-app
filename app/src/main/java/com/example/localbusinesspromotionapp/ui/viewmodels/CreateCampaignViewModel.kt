package com.example.localbusinesspromotionapp.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.OffersRepository
import com.example.localbusinesspromotionapp.data.BusinessesRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Calendar

sealed class CampaignSubmissionState {
    object Idle : CampaignSubmissionState()
    object Loading : CampaignSubmissionState()
    data class Success(val offerId: String) : CampaignSubmissionState()
    data class Error(val message: String) : CampaignSubmissionState()
}

class CreateCampaignViewModel : ViewModel() {
    private val offersRepo = OffersRepository()
    private val auth: FirebaseAuth = Firebase.auth
    private val db: FirebaseFirestore = Firebase.firestore

    private val _submissionState = MutableStateFlow<CampaignSubmissionState>(CampaignSubmissionState.Idle)
    val submissionState: StateFlow<CampaignSubmissionState> = _submissionState.asStateFlow()

    fun createCampaign(
        title: String,
        description: String,
        type: String,
        value: Double,
        radiusKm: Double,
        durationDays: Int,
        maxRedemptions: Int,
        colorHex: String,
        badgeText: String
    ) {
        viewModelScope.launch {
            _submissionState.value = CampaignSubmissionState.Loading
            try {
                val uid = auth.currentUser?.uid
                    ?: throw Exception("You must be logged in to create a campaign")

                // Fetch business info
                val businessDoc = withContext(Dispatchers.IO) {
                    db.collection("businesses").document(uid).get().await()
                }
                val businessName = businessDoc.getString("name") ?: "My Business"
                val businessIcon = businessDoc.getString("icon") ?: "🏪"
                val businessCategory = businessDoc.getString("category") ?: "Food"

                val startAt = Timestamp.now()
                val calendar = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, durationDays) }
                val endAt = Timestamp(calendar.time)

                val offerId = offersRepo.createOffer(
                    businessId = uid,
                    businessName = businessName,
                    businessIcon = businessIcon,
                    businessCategory = businessCategory,
                    title = title,
                    description = description,
                    type = type,
                    value = value,
                    radiusKm = radiusKm,
                    startAt = startAt,
                    endAt = endAt,
                    maxRedemptions = maxRedemptions,
                    maxPerUser = 1,
                    colorHex = colorHex,
                    badgeText = badgeText
                ).getOrThrow()

                _submissionState.value = CampaignSubmissionState.Success(offerId)
            } catch (e: Exception) {
                _submissionState.value = CampaignSubmissionState.Error(e.message ?: "Failed to publish campaign")
            }
        }
    }

    fun resetState() {
        _submissionState.value = CampaignSubmissionState.Idle
    }
}
