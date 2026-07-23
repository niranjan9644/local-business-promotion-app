package com.example.localbusinesspromotionapp.data

import com.example.localbusinesspromotionapp.data.models.HomeFeedResponse
import com.example.localbusinesspromotionapp.data.models.FeaturedOffer
import com.example.localbusinesspromotionapp.data.models.NearbyPlace
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose

class HomeRepository {
    private val db = FirebaseFirestore.getInstance()

    fun getHomeFeedStream(): Flow<HomeFeedResponse> = callbackFlow {
        // Listen to all campaigns across all businesses
        val campaignsSubscription = db.collectionGroup("campaigns")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val offers = snapshot.documents.map { doc ->
                        FeaturedOffer(
                            id = doc.id,
                            title = doc.getString("title") ?: "Special Offer",
                            subtitle = doc.getString("description") ?: "Details inside",
                            badge = doc.getString("discount") ?: "HOT",
                            icon = "🔥",
                            bgColorHex = "#FFF3E0"
                        )
                    }
                    // For now, mock nearby places
                    val nearbyPlaces = listOf(
                        NearbyPlace("2", "Luigi's Pizza", "Best pizza in town", 4.8, "🍕", true)
                    )
                    trySend(HomeFeedResponse(offers, nearbyPlaces))
                }
            }

        awaitClose { campaignsSubscription.remove() }
    }
}
