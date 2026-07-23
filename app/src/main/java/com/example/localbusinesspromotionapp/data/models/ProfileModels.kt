package com.example.localbusinesspromotionapp.data.models

data class UserProfile(
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val phone: String,
    val city: String,
    val bio: String,
    val gender: String,
    val initials: String,
    val stats: UserStats
)

data class UserStats(
    val savedCount: Int,
    val reviewsCount: Int,
    val offersCount: Int
)
