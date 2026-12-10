package com.example.localbusinesspromotionapp.data.models

import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint

// ─────────────────────────────────────────────
// User / Auth
// ─────────────────────────────────────────────

data class FirestoreUserAccount(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val role: String = "customer",   // "customer" | "owner" | "staff"
    val homeGeohash: String = "",
    val fcmToken: String = ""
)

// ─────────────────────────────────────────────
// Business
// ─────────────────────────────────────────────

enum class BusinessCategory(val displayName: String) {
    ALL("All"),
    FOOD("Food"),
    CAFES("Cafes"),
    SHOPS("Shops"),
    SERVICES("Services"),
    HEALTH("Health")
}

data class Business(
    val id: String = "",
    val ownerUid: String = "",
    val name: String = "",
    val category: String = "Food",
    val description: String = "",
    val coverImageUrl: String = "",
    val icon: String = "🏪",
    val address: String = "",
    val phoneNumber: String = "",
    val hours: String = "9AM – 9PM",
    val geoPoint: GeoPoint? = null,
    val geohash: String = "",
    val ratingAvg: Double = 0.0,
    val ratingCount: Int = 0,
    val status: String = "active",       // "active" | "inactive" | "pending"
    val distanceMeters: Double = 0.0,   // computed client-side, not stored
    val source: String = "merchant",    // "merchant" | "osm_import" | "osm_import_claimed"
    val claimed: Boolean = true         // false for OSM-imported listings pending merchant claim
)

// ─────────────────────────────────────────────
// Inventory
// ─────────────────────────────────────────────

data class InventoryItem(
    val id: String = "",
    val businessId: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: Int = 0,
    val inStock: Boolean = true,
    val updatedAt: Timestamp? = null
)

// ─────────────────────────────────────────────
// Offers / Campaigns
// ─────────────────────────────────────────────

enum class OfferType(val displayName: String) {
    BOGO("Buy 1 Get 1"),
    PERCENT_OFF("% Off"),
    FLAT_OFF("Flat Discount"),
    FREE_ITEM("Free Item")
}

data class Offer(
    val id: String = "",
    val businessId: String = "",
    val businessName: String = "",
    val businessIcon: String = "🏪",
    val businessCategory: String = "Food",
    val title: String = "",
    val description: String = "",
    val type: String = "percent_off",   // "bogo" | "percent_off" | "flat_off" | "free_item"
    val value: Double = 0.0,            // e.g. 20 for 20% off; ignored for BOGO
    val promoCode: String = "",
    val radiusKm: Double = 5.0,
    val startAt: Timestamp? = null,
    val endAt: Timestamp? = null,
    val maxRedemptions: Int = 100,
    val maxPerUser: Int = 1,
    val redemptionCount: Int = 0,
    val status: String = "active",       // "active" | "expired" | "paused"
    val colorHex: String = "#FF5733",
    val badgeText: String = ""
)

// ─────────────────────────────────────────────
// Redemptions
// ─────────────────────────────────────────────

data class Redemption(
    val id: String = "",
    val offerId: String = "",
    val businessId: String = "",
    val userId: String = "",
    val redeemedAt: Timestamp? = null
)

// ─────────────────────────────────────────────
// Analytics Events
// ─────────────────────────────────────────────

object AnalyticsEventType {
    const val VIEW_CAMPAIGN   = "view_campaign"
    const val CLICK_DIRECTIONS = "click_directions"
    const val VIEW_CATALOG    = "view_catalog"
    const val STORE_CHECKIN   = "store_checkin"
    const val COUPON_REDEEMED = "coupon_redeemed"
}

data class AnalyticsEvent(
    val id: String = "",
    val businessId: String = "",
    val offerId: String = "",
    val type: String = "",
    val userId: String = "",
    val timestamp: Timestamp? = null
)
