package com.example.localbusinesspromotionapp.data

import com.example.localbusinesspromotionapp.data.models.DealDetails
import com.example.localbusinesspromotionapp.data.models.DealItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DealsRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getDeals(): Result<List<DealItem>> = withContext(Dispatchers.IO) {
        try {
            // Mock empty results until Deals are implemented via Firebase
            Result.success(emptyList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDealDetails(): Result<DealDetails> = withContext(Dispatchers.IO) {
        try {
            Result.success(DealDetails(
                id = "1",
                type = "Discount",
                title = "Flash Deal",
                subtitle = "Sub",
                bigTitle = "Big Title",
                description = "Get 50% off",
                bigCode = "DISCOUNT50",
                badges = emptyList(),
                storeName = "Business",
                storeInfo = "Info",
                storeRating = 4.5,
                storeStatus = "Open",
                redeemSteps = emptyList(),
                avgSaving = "$10",
                redeemedCount = 100,
                terms = emptyList(),
                mainColorHex = "#FFFFFF"
            ))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
