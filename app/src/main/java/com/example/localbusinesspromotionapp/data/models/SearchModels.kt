package com.example.localbusinesspromotionapp.data.models

data class SearchResultItem(
    val id: String,
    val name: String,
    val desc: String,
    val rating: Double,
    val dist: String,
    val badge: String?,
    val isBoosted: Boolean,
    val icon: String
)
