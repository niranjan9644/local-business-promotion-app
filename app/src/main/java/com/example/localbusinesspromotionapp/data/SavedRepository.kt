package com.example.localbusinesspromotionapp.data

import com.example.localbusinesspromotionapp.data.models.SavedItemModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SavedRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun getSavedItems(): Result<List<SavedItemModel>> = withContext(Dispatchers.IO) {
        try {
            // Mock returning empty for now
            Result.success(emptyList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
