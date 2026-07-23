package com.example.localbusinesspromotionapp.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.localbusinesspromotionapp.data.models.UserProfile
import com.example.localbusinesspromotionapp.data.models.UserStats
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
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

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Loading)
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()

    private val _updateState = MutableStateFlow<ProfileState>(ProfileState.Idle)
    val updateState: StateFlow<ProfileState> = _updateState.asStateFlow()

    init {
        fetchProfile()
    }

    fun fetchProfile() {
        viewModelScope.launch {
            _profileState.value = ProfileState.Loading
            val currentUser = auth.currentUser
            if (currentUser != null) {
                try {
                    val uid = currentUser.uid
                    val bizDoc = db.collection("businesses").document(uid).get().await()
                    if (bizDoc.exists()) {
                        val name = bizDoc.getString("name") ?: "Business Owner"
                        _profileState.value = ProfileState.Success(
                            UserProfile(
                                firstName = name.substringBefore(" "),
                                lastName = name.substringAfter(" ", ""),
                                username = name.replace(" ", "").lowercase(),
                                email = currentUser.email ?: "",
                                phone = "",
                                city = "Business",
                                bio = "",
                                gender = "",
                                initials = name.take(1),
                                stats = UserStats(0, 0, 0)
                            )
                        )
                    } else {
                        val userDoc = db.collection("users").document(uid).get().await()
                        if (userDoc.exists()) {
                            val name = userDoc.getString("name") ?: "Customer"
                            _profileState.value = ProfileState.Success(
                                UserProfile(
                                    firstName = name.substringBefore(" "),
                                    lastName = name.substringAfter(" ", ""),
                                    username = name.replace(" ", "").lowercase(),
                                    email = currentUser.email ?: "",
                                    phone = "",
                                    city = "Customer",
                                    bio = "",
                                    gender = "",
                                    initials = name.take(1),
                                    stats = UserStats(0, 0, 0)
                                )
                            )
                        } else {
                            _profileState.value = ProfileState.Error("Profile not found")
                        }
                    }
                } catch (e: Exception) {
                    _profileState.value = ProfileState.Error(e.message ?: "Failed to fetch profile")
                }
            } else {
                _profileState.value = ProfileState.Error("No user logged in")
            }
        }
    }

    fun updateProfile(profile: UserProfile) {
        // Implement update logic when needed
    }
    
    fun resetUpdateState() {
        _updateState.value = ProfileState.Idle
    }
}
