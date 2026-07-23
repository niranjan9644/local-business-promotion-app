package com.example.localbusinesspromotionapp.data

import android.app.Application
import com.example.localbusinesspromotionapp.data.local.AppDatabase
import com.example.localbusinesspromotionapp.data.local.toEntity
import com.example.localbusinesspromotionapp.data.models.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class BusinessRepository(application: Application) {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val appDao = AppDatabase.getDatabase(application).appDao()

    private val businessId: String
        get() = auth.currentUser?.uid ?: "mock_business_id"

    // ---------------------------------------------------------
    // Inventory
    // ---------------------------------------------------------
    fun getInventoryStream(): Flow<List<InventoryItemData>> = kotlinx.coroutines.flow.callbackFlow {
        val subscription = db.collection("businesses").document(businessId).collection("inventory")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val items = snapshot.documents.map { doc ->
                        InventoryItemData(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            quantity = doc.getString("quantity") ?: "0",
                            status = doc.getString("status") ?: "Unknown"
                        )
                    }
                    trySend(items)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun refreshInventory() {
        // Obsolete: Replaced by real-time stream
    }

    suspend fun addInventoryItem(request: AddInventoryItemRequest): Result<AddInventoryItemResponse> = withContext(Dispatchers.IO) {
        try {
            val newItemData = hashMapOf(
                "name" to request.name,
                "quantity" to request.quantity,
                "status" to request.status
            )
            val docRef = db.collection("businesses").document(businessId).collection("inventory").add(newItemData).await()
            val addedItem = InventoryItemData(docRef.id, request.name, request.quantity, request.status)
            Result.success(AddInventoryItemResponse(true, "Success", addedItem))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ---------------------------------------------------------
    // Customers
    // ---------------------------------------------------------
    fun getCustomersStream(): Flow<List<CustomerData>> = kotlinx.coroutines.flow.callbackFlow {
        val subscription = db.collection("businesses").document(businessId).collection("customers")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val customers = snapshot.documents.map { doc ->
                        CustomerData(
                            id = doc.id,
                            name = doc.getString("name") ?: "",
                            visits = doc.getString("visits") ?: "0",
                            tier = doc.getString("tier") ?: "Standard",
                            lastVisit = doc.getString("lastVisit") ?: ""
                        )
                    }
                    trySend(customers)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun refreshCustomers() {
        // Obsolete: Replaced by real-time stream
    }

    // ---------------------------------------------------------
    // Bookings & Staff (Mocked for now since not fully DB backed yet)
    // ---------------------------------------------------------
    suspend fun getBookingsStream(): Flow<List<BookingData>> {
        // Fallback for bookings
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }
    
    suspend fun refreshBookings() { }

    suspend fun acceptBooking(bookingId: String): Result<Boolean> {
        return Result.success(true)
    }

    suspend fun getStaffStream(): Flow<List<StaffMember>> {
        return kotlinx.coroutines.flow.flowOf(emptyList())
    }

    suspend fun refreshStaff() { }

    // ---------------------------------------------------------
    // Dashboard Stats
    // ---------------------------------------------------------
    suspend fun getBusinessDashboard(): Result<BusinessDashboardData> = withContext(Dispatchers.IO) {
        try {
            val doc = db.collection("businesses").document(businessId).get().await()
            val name = doc.getString("name") ?: "Your Business"
            val dashboard = BusinessDashboardData(
                businessName = name,
                initials = name.take(1),
                monthlySales = StatModel("Monthly Sales", "$0", "+0%"),
                newLeads = StatModel("New Leads", "0", "+0%"),
                storeVisits = StatModel("Store Visits", "0", "+0%"),
                avgRating = StatModel("Avg Rating", "0.0", "+0%"),
                activeCampaign = null,
                recentReview = null
            )
            Result.success(dashboard)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAnalytics(): Result<AnalyticsData> = withContext(Dispatchers.IO) {
        Result.success(AnalyticsData("1,200", "500", emptyList()))
    }

    suspend fun createCampaign(request: CreateCampaignRequest): Result<CreateCampaignResponse> = withContext(Dispatchers.IO) {
        try {
            val campaign = hashMapOf(
                "title" to request.offerTitle,
                "description" to request.description,
                "discount" to request.discountValue,
                "targetAudience" to "All",
                "duration" to request.endDate
            )
            db.collection("businesses").document(businessId).collection("campaigns").add(campaign).await()
            Result.success(CreateCampaignResponse(true, "Campaign created!"))
        } catch(e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBillingData(): Result<BillingData> = withContext(Dispatchers.IO) {
        Result.success(BillingData("$0.00", emptyList()))
    }
}
