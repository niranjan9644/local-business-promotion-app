package com.example.localbusinesspromotionapp.data

import com.example.localbusinesspromotionapp.data.models.SavedItemModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class SavedRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    suspend fun getSavedItems(context: android.content.Context? = null): Result<List<SavedItemModel>> = withContext(Dispatchers.IO) {
        try {
            val localFavs = if (context != null) com.example.localbusinesspromotionapp.data.local.UserSessionManager.getFavoriteModels(context) else emptyList()
            val uid = auth.currentUser?.uid
            val firestoreList = if (uid != null) {
                try {
                    val snap = db.collection("users").document(uid).collection("saved").get().await()
                    snap.documents.mapNotNull { doc ->
                        val name = doc.getString("name") ?: ""
                        val desc = doc.getString("desc") ?: ""
                        val badge = doc.getString("badge") ?: "FAVOURITE"
                        val icon = doc.getString("icon") ?: "🏪"
                        val iconBgHex = doc.getString("iconBgHex") ?: "#0A1128"
                        SavedItemModel(
                            id = doc.id,
                            name = name,
                            desc = desc,
                            badge = badge,
                            icon = icon,
                            iconBgHex = iconBgHex
                        )
                    }
                } catch (e: Exception) { emptyList() }
            } else emptyList()

            val hasModified = if (context != null) com.example.localbusinesspromotionapp.data.local.UserSessionManager.hasModifiedFavorites(context) else false
            val combined = (localFavs + firestoreList).distinctBy { it.id }
            if (hasModified || combined.isNotEmpty()) {
                Result.success(combined)
            } else {
                val fallbacks = listOf(
                    SavedItemModel("chn_sbx_04", "Starbucks Coffee", "Premium coffees and tea. Nungambakkam, Chennai", "FAVOURITE", "☕", "#0A1128"),
                    SavedItemModel("chn_kfc_01", "KFC (Kentucky Fried Chicken)", "Crispy bucket chicken. Nungambakkam, Chennai", "FAVOURITE", "🍗", "#0A1128")
                )
                Result.success(fallbacks)
            }
        } catch (e: Exception) {
            val localFavs = if (context != null) com.example.localbusinesspromotionapp.data.local.UserSessionManager.getFavoriteModels(context) else emptyList()
            Result.success(localFavs)
        }
    }
}
