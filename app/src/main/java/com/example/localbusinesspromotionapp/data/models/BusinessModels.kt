package com.example.localbusinesspromotionapp.data.models

data class BusinessDashboardData(
    val businessName: String,
    val initials: String,
    val monthlySales: StatModel,
    val newLeads: StatModel,
    val storeVisits: StatModel,
    val avgRating: StatModel,
    val activeCampaign: CampaignModel?,
    val recentReview: ReviewModel?,
    val subscriptionTier: String = "free"
)

data class StatModel(
    val title: String,
    val value: String,
    val percentage: String
)

data class CampaignModel(
    val title: String,
    val status: String,
    val reach: String,
    val daysLeft: String
)

data class ReviewModel(
    val name: String,
    val comment: String,
    val rating: Int
)

data class CreateCampaignRequest(
    val offerTitle: String,
    val description: String,
    val discountType: String,
    val discountValue: String?,
    val buyCondition: String?,
    val getCondition: String?,
    val startDate: String,
    val endDate: String
)

data class CreateCampaignResponse(
    val success: Boolean,
    val message: String
)

data class AnalyticsData(
    val totalViews: String,
    val totalClicks: String,
    val topCampaigns: List<CampaignPerformance>
)

data class CampaignPerformance(
    val name: String,
    val clicks: String
)

data class InventoryItemData(val id: String, val name: String, val quantity: String, val status: String)

data class AddInventoryItemRequest(
    val name: String,
    val quantity: String,
    val status: String
)

data class AddInventoryItemResponse(
    val success: Boolean,
    val message: String,
    val newItem: InventoryItemData
)

data class CustomerData(val id: String, val name: String, val visits: String, val tier: String, val lastVisit: String)

data class BookingData(
    val id: String,
    val customer: String,
    val service: String,
    val time: String,
    val status: String = "Pending"
)



data class StaffMember(val name: String, val role: String)

data class InvoiceData(val id: String, val amount: String, val status: String)

data class BillingData(val balance: String, val invoices: List<InvoiceData>)
