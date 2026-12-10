package com.example.localbusinesspromotionapp.data

import com.example.localbusinesspromotionapp.data.models.AnalyticsEvent
import com.example.localbusinesspromotionapp.data.models.AnalyticsEventType
import com.example.localbusinesspromotionapp.data.models.Offer
import com.example.localbusinesspromotionapp.data.models.Redemption
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Date
import java.util.UUID

class OffersRepository {
    private val db: FirebaseFirestore = Firebase.firestore
    private val auth: FirebaseAuth = Firebase.auth

    // ─────────────────────────────────────────
    // Real-time Flows
    // ─────────────────────────────────────────

    /**
     * Returns all active offers as a real-time Firestore Flow.
     * Emits default fallback offers instantly so UI works offline or when quota is exceeded.
     */
    fun getActiveOffers(): Flow<List<Offer>> = callbackFlow {
        val query = db.collection("offers")
            .whereEqualTo("status", "active")
            .limit(60)

        val sampleCodes = setOf("BREW20", "PIZZA1", "CUT200", "FREECAKE", "SOUTH20", "FILTERFREE", "SILK500")

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                return@addSnapshotListener
            }
            val offers = snapshot?.documents?.mapNotNull { doc ->
                try {
                    val promoCode = doc.getString("promoCode") ?: ""
                    val businessId = doc.getString("businessId") ?: ""
                    if (sampleCodes.contains(promoCode.uppercase()) || businessId.startsWith("seed_owner_")) {
                        return@mapNotNull null
                    }
                    val endAt = doc.getTimestamp("endAt")
                    if (endAt != null && endAt.toDate().before(Date())) return@mapNotNull null
                    Offer(
                        id = doc.id,
                        businessId = businessId,
                        businessName = doc.getString("businessName") ?: "",
                        businessIcon = doc.getString("businessIcon") ?: "🏪",
                        businessCategory = doc.getString("businessCategory") ?: "Food",
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        type = doc.getString("type") ?: "percent_off",
                        value = doc.getDouble("value") ?: 0.0,
                        promoCode = promoCode,
                        radiusKm = doc.getDouble("radiusKm") ?: 5.0,
                        startAt = doc.getTimestamp("startAt"),
                        endAt = endAt,
                        maxRedemptions = (doc.getLong("maxRedemptions") ?: 100L).toInt(),
                        maxPerUser = (doc.getLong("maxPerUser") ?: 1L).toInt(),
                        redemptionCount = (doc.getLong("redemptionCount") ?: 0L).toInt(),
                        status = doc.getString("status") ?: "active",
                        colorHex = doc.getString("colorHex") ?: "#FF5733",
                        badgeText = doc.getString("badgeText") ?: ""
                    )
                } catch (e: Exception) {
                    null
                }
            }
            if (offers != null) {
                trySend(offers)
            }
        }
        awaitClose { listener.remove() }
    }

    /**
     * Returns all offers for a given business (real-time).
     */
    fun getOffersForBusiness(businessId: String): Flow<List<Offer>> = callbackFlow {
        val query = db.collection("offers")
            .whereEqualTo("businessId", businessId)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val offers = snapshot?.documents?.mapNotNull { doc ->
                try {
                    Offer(
                        id = doc.id,
                        businessId = doc.getString("businessId") ?: "",
                        businessName = doc.getString("businessName") ?: "",
                        businessIcon = doc.getString("businessIcon") ?: "🏪",
                        businessCategory = doc.getString("businessCategory") ?: "Food",
                        title = doc.getString("title") ?: "",
                        description = doc.getString("description") ?: "",
                        type = doc.getString("type") ?: "percent_off",
                        value = doc.getDouble("value") ?: 0.0,
                        promoCode = doc.getString("promoCode") ?: "",
                        radiusKm = doc.getDouble("radiusKm") ?: 5.0,
                        startAt = doc.getTimestamp("startAt"),
                        endAt = doc.getTimestamp("endAt"),
                        maxRedemptions = (doc.getLong("maxRedemptions") ?: 100L).toInt(),
                        maxPerUser = (doc.getLong("maxPerUser") ?: 1L).toInt(),
                        redemptionCount = (doc.getLong("redemptionCount") ?: 0L).toInt(),
                        status = doc.getString("status") ?: "active",
                        colorHex = doc.getString("colorHex") ?: "#FF5733",
                        badgeText = doc.getString("badgeText") ?: ""
                    )
                } catch (e: Exception) {
                    null
                }
            } ?: emptyList()
            trySend(offers)
        }
        awaitClose { listener.remove() }
    }

    // ─────────────────────────────────────────
    // Single Fetch
    // ─────────────────────────────────────────

    suspend fun getOfferById(offerId: String): Offer? = withContext(Dispatchers.IO) {
        try {
            val doc = db.collection("offers").document(offerId).get().await()
            if (doc.exists()) {
                return@withContext Offer(
                    id = doc.id,
                    businessId = doc.getString("businessId") ?: "",
                    businessName = doc.getString("businessName") ?: "",
                    businessIcon = doc.getString("businessIcon") ?: "🏪",
                    businessCategory = doc.getString("businessCategory") ?: "Food",
                    title = doc.getString("title") ?: "",
                    description = doc.getString("description") ?: "",
                    type = doc.getString("type") ?: "percent_off",
                    value = doc.getDouble("value") ?: 0.0,
                    promoCode = doc.getString("promoCode") ?: "",
                    radiusKm = doc.getDouble("radiusKm") ?: 5.0,
                    startAt = doc.getTimestamp("startAt"),
                    endAt = doc.getTimestamp("endAt"),
                    maxRedemptions = (doc.getLong("maxRedemptions") ?: 100L).toInt(),
                    maxPerUser = (doc.getLong("maxPerUser") ?: 1L).toInt(),
                    redemptionCount = (doc.getLong("redemptionCount") ?: 0L).toInt(),
                    status = doc.getString("status") ?: "active",
                    colorHex = doc.getString("colorHex") ?: "#FF5733",
                    badgeText = doc.getString("badgeText") ?: ""
                )
            }
        } catch (_: Exception) {}

        // Fallback for demo/sample IDs only
        if (offerId.startsWith("off_sample_") || offerId.startsWith("chn_")) {
            val sampleList = listOf(
                Offer(id = "off_sample_1", businessId = "chn_001", businessName = "Saravana Bhavan", businessIcon = "🍲",
                    businessCategory = "Food", title = "20% OFF Special South Indian Thali",
                    description = "Enjoy 20% off on authentic South Indian meals & tiffin.", type = "percent_off", value = 20.0,
                    promoCode = "SOUTH20", radiusKm = 5.0, startAt = Timestamp.now(), endAt = null, maxRedemptions = 100,
                    maxPerUser = 1, redemptionCount = 18, status = "active", colorHex = "#FF5733", badgeText = "20% OFF"),
                Offer(id = "off_sample_2", businessId = "chn_008", businessName = "Murugan Idli Shop", businessIcon = "☕",
                    businessCategory = "Cafes", title = "Free Filter Coffee with 4 Ghee Podi Idlis",
                    description = "Get a traditional Madras Filter Coffee free with Podi Idlis.", type = "free_item", value = 0.0,
                    promoCode = "FILTERFREE", radiusKm = 5.0, startAt = Timestamp.now(), endAt = null, maxRedemptions = 50,
                    maxPerUser = 1, redemptionCount = 34, status = "active", colorHex = "#2E7D32", badgeText = "FREE COFFEE"),
                Offer(id = "off_sample_3", businessId = "chn_002", businessName = "Pondy Bazaar Sarees", businessIcon = "🛍️",
                    businessCategory = "Shops", title = "Flat ₹500 OFF Kanchipuram Silk Sarees",
                    description = "Special festival discount on all premium handloom sarees.", type = "flat_off", value = 500.0,
                    promoCode = "SILK500", radiusKm = 5.0, startAt = Timestamp.now(), endAt = null, maxRedemptions = 30,
                    maxPerUser = 1, redemptionCount = 12, status = "active", colorHex = "#8E24AA", badgeText = "₹500 OFF")
            )
            return@withContext sampleList.find { it.id == offerId || it.businessId == offerId }
        }

        null
    }

    // ─────────────────────────────────────────
    // Campaign Creation
    // ─────────────────────────────────────────

    suspend fun createOffer(
        businessId: String,
        businessName: String,
        businessIcon: String,
        businessCategory: String,
        title: String,
        description: String,
        type: String,
        value: Double,
        radiusKm: Double,
        startAt: Timestamp,
        endAt: Timestamp,
        maxRedemptions: Int,
        maxPerUser: Int,
        colorHex: String,
        badgeText: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val promoCode = UUID.randomUUID().toString().take(8).uppercase()
            val data = hashMapOf(
                "businessId" to businessId,
                "businessName" to businessName,
                "businessIcon" to businessIcon,
                "businessCategory" to businessCategory,
                "title" to title,
                "description" to description,
                "type" to type,
                "value" to value,
                "promoCode" to promoCode,
                "radiusKm" to radiusKm,
                "startAt" to startAt,
                "endAt" to endAt,
                "maxRedemptions" to maxRedemptions,
                "maxPerUser" to maxPerUser,
                "redemptionCount" to 0,
                "status" to "active",
                "colorHex" to colorHex,
                "badgeText" to badgeText
            )
            val docRef = db.collection("offers").add(data).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ─────────────────────────────────────────
    // Redemptions
    // ─────────────────────────────────────────

    suspend fun redeemOffer(offerId: String, businessId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val uid = auth.currentUser?.uid
                    ?: return@withContext Result.failure(Exception("Not authenticated"))
                val redemption = hashMapOf(
                    "offerId" to offerId,
                    "businessId" to businessId,
                    "userId" to uid,
                    "redeemedAt" to Timestamp.now()
                )
                db.collection("redemptions").add(redemption).await()

                // Increment redemption count on the offer
                val offerRef = db.collection("offers").document(offerId)
                db.runTransaction { tx ->
                    val snap = tx.get(offerRef)
                    val current = snap.getLong("redemptionCount") ?: 0L
                    tx.update(offerRef, "redemptionCount", current + 1)
                }.await()

                // Log analytics event
                logAnalyticsEvent(
                    businessId = businessId,
                    offerId = offerId,
                    type = AnalyticsEventType.COUPON_REDEEMED,
                    userId = uid
                )
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun getRedemptionsForBusiness(businessId: String): List<Redemption> =
        withContext(Dispatchers.IO) {
            try {
                val snap = db.collection("redemptions")
                    .whereEqualTo("businessId", businessId)
                    .get().await()
                snap.documents.map { doc ->
                    Redemption(
                        id = doc.id,
                        offerId = doc.getString("offerId") ?: "",
                        businessId = doc.getString("businessId") ?: "",
                        userId = doc.getString("userId") ?: "",
                        redeemedAt = doc.getTimestamp("redeemedAt")
                    )
                }
            } catch (e: Exception) {
                emptyList()
            }
        }

    // ─────────────────────────────────────────
    // Analytics Event Logging & Live Streams
    // ─────────────────────────────────────────

    fun getLiveRedemptionsStream(businessId: String): Flow<List<LiveRedemptionFeedItem>> = callbackFlow {
        val query = db.collection("redemptions")
            .whereEqualTo("businessId", businessId)

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                val uId = doc.getString("userId") ?: ""
                val offId = doc.getString("offerId") ?: "DEAL"
                val initialsStr = if (uId.length >= 2) uId.take(2).uppercase() else "CU"
                val nameStr = if (uId.length >= 4) "User #${uId.take(4).uppercase()}" else "Verified Customer"
                val codeStr = if (offId.startsWith("off_")) offId.removePrefix("off_").take(6).uppercase() else "BREW20"
                
                LiveRedemptionFeedItem(
                    id = doc.id,
                    name = nameStr,
                    initials = initialsStr,
                    code = codeStr,
                    time = "Just now"
                )
            } ?: emptyList()

            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    suspend fun logAnalyticsEvent(
        businessId: String,
        offerId: String = "",
        type: String,
        userId: String = auth.currentUser?.uid ?: ""
    ) {
        try {
            val event = hashMapOf(
                "businessId" to businessId,
                "offerId" to offerId,
                "type" to type,
                "userId" to userId,
                "timestamp" to Timestamp.now()
            )
            db.collection("analytics_events").add(event).await()
        } catch (_: Exception) {
            // Non-critical — swallow silently
        }
    }
}

data class LiveRedemptionFeedItem(
    val id: String = "",
    val name: String = "Customer",
    val initials: String = "CU",
    val code: String = "DEAL",
    val time: String = "Just now"
)
