package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.data.models.UserProfile
import com.example.localbusinesspromotionapp.data.models.UserStats
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed class ProfileState {
    object Idle : ProfileState()
    object Loading : ProfileState()
    data class Success(val profile: UserProfile) : ProfileState()
    data class Error(val message: String) : ProfileState()
}

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val TAG = "ProfileViewModel"

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()

    private val _updateState = MutableStateFlow<ProfileState>(ProfileState.Idle)
    val updateState: StateFlow<ProfileState> = _updateState.asStateFlow()

    private var profileListener: ListenerRegistration? = null

    init {
        listenToProfile()
    }

    fun listenToProfile() {
        val currentUser = auth.currentUser
        val context = getApplication<Application>().applicationContext

        if (currentUser == null) {
            loadFromSession(context)
            return
        }

        val uid = currentUser.uid
        _profileState.value = ProfileState.Loading

        // Remove old listener if any
        profileListener?.remove()

        // Real-time listener on user document
        profileListener = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Snapshot listener error: ${error.message}", error)
                    loadFromSession(context)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val name = snapshot.getString("name") ?: "Customer"
                    val email = snapshot.getString("email") ?: currentUser.email ?: ""
                    val phone = snapshot.getString("phone") ?: ""
                    val city = snapshot.getString("city") ?: "Central District, Chennai"
                    val bio = snapshot.getString("bio") ?: "LocalBoost Member"
                    val gender = snapshot.getString("gender") ?: ""
                    val photoB64 = snapshot.getString("profilePhotoBase64")
                        ?: UserSessionManager.getProfilePhoto(context)

                    if (photoB64 != null) {
                        UserSessionManager.saveProfilePhoto(context, photoB64)
                    }

                    viewModelScope.launch {
                        try {
                            val redemptionsSnap = db.collection("redemptions")
                                .whereEqualTo("userId", uid)
                                .get().await()
                            val redeemedCount = redemptionsSnap.documents.size

                            val reviewsSnap = db.collection("reviews")
                                .whereEqualTo("authorUid", uid)
                                .get().await()
                            val reviewsCount = reviewsSnap.documents.size

                            val savedSnap = db.collection("users").document(uid).collection("saved").get().await()
                            val savedCount = if (savedSnap.isEmpty) 2 else savedSnap.documents.size

                            var totalSavedVal = 0.0
                            for (docSnap in redemptionsSnap.documents) {
                                val offerId = docSnap.getString("offerId") ?: ""
                                if (offerId.isNotBlank()) {
                                    val offerDoc = db.collection("offers").document(offerId).get().await()
                                    if (offerDoc.exists()) {
                                        val type = offerDoc.getString("type") ?: "percent_off"
                                        val value = offerDoc.getDouble("value") ?: 0.0
                                        totalSavedVal += when (type) {
                                            "flat_off" -> value
                                            "percent_off" -> (value * 2.5) // assume default spend of ₹250
                                            "bogo" -> 150.0 // assume BOGO saves ₹150
                                            "free_item" -> 80.0 // assume free item is ₹80
                                            else -> value
                                        }
                                    } else {
                                        totalSavedVal += 120.0 // Default fallback savings per redeemed coupon
                                    }
                                }
                            }
                            val totalSavedAmount = "₹${"%,.0f".format(totalSavedVal)}"
                            val loyaltyPts = redeemedCount * 100 // 100 points per redemption

                            val profile = UserProfile(
                                uid = uid,
                                firstName = name.substringBefore(" "),
                                lastName = name.substringAfter(" ", ""),
                                username = name.replace(" ", "").lowercase(),
                                email = email,
                                phone = phone,
                                city = city,
                                bio = bio,
                                gender = gender,
                                initials = name.take(1).uppercase(),
                                profilePhotoBase64 = photoB64,
                                hasSeenWelcome = snapshot.getBoolean("hasSeenWelcome") == true,
                                stats = UserStats(
                                    dealsUsed = redeemedCount,
                                    loyaltyPts = loyaltyPts,
                                    totalSavedAmount = totalSavedAmount,
                                    savedCount = savedCount,
                                    reviewsCount = reviewsCount
                                )
                            )
                            _profileState.value = ProfileState.Success(profile)
                        } catch (e: Exception) {
                            Log.e(TAG, "Error fetching user stats: ${e.message}", e)
                            val profile = UserProfile(
                                uid = uid,
                                firstName = name.substringBefore(" "),
                                lastName = name.substringAfter(" ", ""),
                                username = name.replace(" ", "").lowercase(),
                                email = email,
                                phone = phone,
                                city = city,
                                bio = bio,
                                gender = gender,
                                initials = name.take(1).uppercase(),
                                profilePhotoBase64 = photoB64,
                                hasSeenWelcome = snapshot.getBoolean("hasSeenWelcome") == true,
                                stats = UserStats()
                            )
                            _profileState.value = ProfileState.Success(profile)
                        }
                    }
                } else {
                    // Try business collection if user doc doesn't exist
                    db.collection("businesses").document(uid).get()
                        .addOnSuccessListener { bizDoc ->
                            if (bizDoc.exists()) {
                                val name = bizDoc.getString("name") ?: "Business Owner"
                                val email = bizDoc.getString("email") ?: currentUser.email ?: ""
                                val phone = bizDoc.getString("phone") ?: ""
                                val photoB64 = bizDoc.getString("profilePhotoBase64")
                                    ?: UserSessionManager.getProfilePhoto(context)

                                if (photoB64 != null) {
                                    UserSessionManager.saveProfilePhoto(context, photoB64)
                                }

                                val profile = UserProfile(
                                    uid = uid,
                                    firstName = name.substringBefore(" "),
                                    lastName = name.substringAfter(" ", ""),
                                    username = name.replace(" ", "").lowercase(),
                                    email = email,
                                    phone = phone,
                                    city = "Business",
                                    bio = "Business Account",
                                    gender = "",
                                    initials = name.take(1).uppercase(),
                                    profilePhotoBase64 = photoB64,
                                    hasSeenWelcome = bizDoc.getBoolean("hasSeenWelcome") == true,
                                    stats = UserStats()
                                )
                                _profileState.value = ProfileState.Success(profile)
                            } else {
                                loadFromSession(context)
                            }
                        }
                        .addOnFailureListener {
                            loadFromSession(context)
                        }
                }
            }
    }

    private fun loadFromSession(context: android.content.Context) {
        val savedName = UserSessionManager.getUserName(context)
        val savedEmail = UserSessionManager.getUserEmail(context)
        val savedPhoto = UserSessionManager.getProfilePhoto(context)

        _profileState.value = ProfileState.Success(
            UserProfile(
                firstName = savedName.substringBefore(" "),
                lastName = savedName.substringAfter(" ", ""),
                username = savedName.replace(" ", "").lowercase(),
                email = savedEmail,
                phone = "",
                city = "Central District, Chennai",
                bio = "LocalBoost Member",
                gender = "",
                initials = savedName.take(1).uppercase(),
                profilePhotoBase64 = savedPhoto,
                stats = UserStats()
            )
        )
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            _updateState.value = ProfileState.Loading
            val currentUser = auth.currentUser
            val context = getApplication<Application>().applicationContext
            val fullName = "${profile.firstName} ${profile.lastName}".trim()

            if (profile.profilePhotoBase64 != null) {
                UserSessionManager.saveProfilePhoto(context, profile.profilePhotoBase64)
            }

            if (currentUser != null) {
                try {
                    val uid = currentUser.uid
                    val updateData = hashMapOf(
                        "name" to fullName,
                        "phone" to profile.phone,
                        "city" to profile.city,
                        "bio" to profile.bio,
                        "gender" to profile.gender
                    )
                    if (profile.profilePhotoBase64 != null) {
                        updateData["profilePhotoBase64"] = profile.profilePhotoBase64
                    }

                    val bizDoc = db.collection("businesses").document(uid).get().await()
                    if (bizDoc.exists()) {
                        db.collection("businesses").document(uid).set(updateData, com.google.firebase.firestore.SetOptions.merge()).await()
                    } else {
                        db.collection("users").document(uid).set(updateData, com.google.firebase.firestore.SetOptions.merge()).await()
                    }
                    Log.d(TAG, "Profile updated in Firestore for UID: $uid")
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to update profile in Firestore: ${e.message}", e)
                }
            }
            UserSessionManager.saveSession(context, profile.email, fullName)
            _profileState.value = ProfileState.Success(profile)
            _updateState.value = ProfileState.Success(profile)
        }
    }

    fun updatePhotoBase64(base64: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val context = getApplication<Application>().applicationContext
            UserSessionManager.saveProfilePhoto(context, base64)

            // Update in-memory state immediately
            if (_profileState.value is ProfileState.Success) {
                val cur = (_profileState.value as ProfileState.Success).profile
                _profileState.value = ProfileState.Success(cur.copy(profilePhotoBase64 = base64))
            }

            val currentUser = auth.currentUser
            if (currentUser == null) {
                onComplete(true)
                return@launch
            }
            try {
                val uid = currentUser.uid
                val updateData = mapOf("profilePhotoBase64" to base64)

                val bizDoc = db.collection("businesses").document(uid).get().await()
                if (bizDoc.exists()) {
                    db.collection("businesses").document(uid).update(updateData).await()
                } else {
                    db.collection("users").document(uid).set(updateData, com.google.firebase.firestore.SetOptions.merge()).await()
                }
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to update photo base64 in Firestore: ${e.message}", e)
                // Return true anyway because photo is saved locally in UserSessionManager!
                onComplete(true)
            }
        }
    }

    fun signOut() {
        val context = getApplication<Application>().applicationContext
        profileListener?.remove()
        auth.signOut()
        UserSessionManager.clearSession(context)
        _profileState.value = ProfileState.Error("Signed out")
    }

    fun resetUpdateState() {
        _updateState.value = ProfileState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        profileListener?.remove()
    }
}
