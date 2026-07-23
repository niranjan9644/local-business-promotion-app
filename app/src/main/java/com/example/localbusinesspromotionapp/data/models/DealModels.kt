package com.example.localbusinesspromotionapp.data.models

data class DealItem(
    val id: String,
    val storeName: String,
    val storeInfo: String,
    val dealString: String,
    val badge: String,
    val colorHex: String,
    val expiresAt: String
)

data class DealDetails(
    val id: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val bigTitle: String,
    val description: String,
    val bigCode: String,
    val badges: List<DealBadge>,
    val storeName: String,
    val storeInfo: String,
    val storeRating: Double,
    val storeStatus: String,
    val redeemSteps: List<RedeemStep>,
    val avgSaving: String,
    val redeemedCount: Int,
    val terms: List<String>,
    val mainColorHex: String
)

data class DealBadge(
    val text: String,
    val bgHex: String,
    val textHex: String
)

data class RedeemStep(
    val num: Int,
    val title: String,
    val description: String
)
