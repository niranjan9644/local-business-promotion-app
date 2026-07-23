package com.example.localbusinesspromotionapp.data

import android.content.Context
import com.example.localbusinesspromotionapp.data.local.AppDatabase
import com.example.localbusinesspromotionapp.data.local.toEntity
import com.example.localbusinesspromotionapp.data.models.AddInventoryItemRequest
import com.example.localbusinesspromotionapp.data.models.AddInventoryItemResponse
import com.example.localbusinesspromotionapp.data.models.CustomerData
import com.example.localbusinesspromotionapp.data.models.InventoryItemData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * A Firebase-backed implementation of BusinessRepository.
 * Currently mirrors the exact signatures of BusinessRepository to allow seamless swapping once a Firebase project is attached.
 */
class FirebaseBusinessRepository(context: Context) {
    private val db: FirebaseFirestore = Firebase.firestore
    private val auth: FirebaseAuth = Firebase.auth
    private val appDao = AppDatabase.getDatabase(context).appDao()

    // Assuming the user is a business owner, their UID is the businessId
    private val businessId: String
        get() = auth.currentUser?.uid ?: "MOCK_BUSINESS_ID"

    // ---------------------------------------------------------
    // Room-backed Flows (Single Source of Truth)
    // ---------------------------------------------------------

    fun getInventoryStream(): Flow<List<InventoryItemData>> {
        return appDao.getInventoryStream().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun refreshInventory() = withContext(Dispatchers.IO) {
        try {
            val snapshot = db.collection("businesses").document(businessId).collection("inventory").get().await()
            val items = snapshot.documents.map { doc ->
                InventoryItemData(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    quantity = doc.getString("quantity") ?: "0",
                    status = doc.getString("status") ?: "Unknown"
                )
            }
            appDao.insertInventoryItems(items.map { it.toEntity() })
        } catch (e: Exception) {
            // Log error or fallback
        }
    }

    suspend fun addInventoryItem(request: AddInventoryItemRequest): Result<AddInventoryItemResponse> = withContext(Dispatchers.IO) {
        try {
            val newItemData = hashMapOf(
                "name" to request.name,
                "quantity" to request.quantity,
                "status" to request.status
            )
            val docRef = db.collection("businesses").document(businessId).collection("inventory").add(newItemData).await()
            
            val addedItem = InventoryItemData(
                id = docRef.id,
                name = request.name,
                quantity = request.quantity,
                status = request.status
            )
            
            // Sync to local DB
            appDao.insertInventoryItems(listOf(addedItem.toEntity()))
            
            Result.success(AddInventoryItemResponse(true, "Success", addedItem))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCustomersStream(): Flow<List<CustomerData>> {
        return appDao.getCustomersStream().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun refreshCustomers() = withContext(Dispatchers.IO) {
        try {
            // In a real app, customers might be queried via a joint collection (e.g. `bookings` mapped to `users`)
            val snapshot = db.collection("businesses").document(businessId).collection("customers").get().await()
            val customers = snapshot.documents.map { doc ->
                CustomerData(
                    id = doc.id,
                    name = doc.getString("name") ?: "",
                    visits = doc.getString("visits") ?: "0",
                    tier = doc.getString("tier") ?: "Standard",
                    lastVisit = doc.getString("lastVisit") ?: ""
                )
            }
            appDao.insertCustomers(customers.map { it.toEntity() })
        } catch (e: Exception) {
            // Log error
        }
    }
}
