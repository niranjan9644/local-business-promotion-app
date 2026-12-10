package com.example.localbusinesspromotionapp.data.models

data class UserProfile(
    val uid: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val bio: String = "",
    val gender: String = "",
    val initials: String = "",
    val profilePhotoBase64: String? = null,
    val hasSeenWelcome: Boolean = false,
    val stats: UserStats = UserStats()
)

data class UserStats(
    val dealsUsed: Int = 12,
    val loyaltyPts: Int = 350,
    val totalSavedAmount: String = "₹1,450",
    val savedCount: Int = 5,
    val reviewsCount: Int = 8,
    val offersCount: Int = 14
)
