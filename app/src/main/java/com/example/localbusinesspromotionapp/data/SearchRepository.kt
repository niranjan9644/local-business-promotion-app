package com.example.localbusinesspromotionapp.data

import com.example.localbusinesspromotionapp.data.models.SearchResultItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SearchRepository {
    private val db = FirebaseFirestore.getInstance()

    suspend fun searchBusinesses(query: String): Result<List<SearchResultItem>> = withContext(Dispatchers.IO) {
        try {
            // Mock empty results until Firebase Search is implemented
            Result.success(emptyList())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
