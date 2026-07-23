package com.example.localbusinesspromotionapp.data.models

data class HomeFeedResponse(
    val featuredOffers: List<FeaturedOffer>,
    val nearbyPlaces: List<NearbyPlace>
)

data class FeaturedOffer(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val icon: String,
    val bgColorHex: String
)

data class NearbyPlace(
    val id: String,
    val name: String,
    val description: String,
    val rating: Double,
    val icon: String,
    val isOpen: Boolean
)
