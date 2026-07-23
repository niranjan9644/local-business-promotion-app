package com.example.localbusinesspromotionapp.network

import com.example.localbusinesspromotionapp.data.models.ChangePasswordRequest
import com.example.localbusinesspromotionapp.data.models.LoginRequest
import com.example.localbusinesspromotionapp.data.models.LoginResponse
import com.example.localbusinesspromotionapp.data.models.HomeFeedResponse
import com.example.localbusinesspromotionapp.data.models.UserProfile
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Query
import retrofit2.http.Path

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/change-password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Response<Unit>

    @GET("home/feed")
    suspend fun getHomeFeed(): Response<HomeFeedResponse>
    
    @GET("profile")
    suspend fun getProfile(): Response<UserProfile>

    @PUT("profile")
    suspend fun updateProfile(@Body profile: UserProfile): Response<UserProfile>

    @GET("deals")
    suspend fun getDeals(): Response<List<com.example.localbusinesspromotionapp.data.models.DealItem>>

    @GET("deals/featured")
    suspend fun getDealDetails(): Response<com.example.localbusinesspromotionapp.data.models.DealDetails>

    @GET("saved")
    suspend fun getSavedPlaces(): Response<List<com.example.localbusinesspromotionapp.data.models.SavedItemModel>>

    @GET("search")
    suspend fun searchBusinesses(@Query("q") query: String): Response<List<com.example.localbusinesspromotionapp.data.models.SearchResultItem>>

    @GET("business/dashboard")
    suspend fun getBusinessDashboard(): Response<com.example.localbusinesspromotionapp.data.models.BusinessDashboardData>

    @POST("business/campaign")
    suspend fun createCampaign(@Body request: com.example.localbusinesspromotionapp.data.models.CreateCampaignRequest): Response<com.example.localbusinesspromotionapp.data.models.CreateCampaignResponse>

    @GET("business/analytics")
    suspend fun getAnalytics(): Response<com.example.localbusinesspromotionapp.data.models.AnalyticsData>

    @GET("business/inventory")
    suspend fun getInventory(): Response<List<com.example.localbusinesspromotionapp.data.models.InventoryItemData>>

    @POST("business/inventory")
    suspend fun addInventoryItem(@Body request: com.example.localbusinesspromotionapp.data.models.AddInventoryItemRequest): Response<com.example.localbusinesspromotionapp.data.models.AddInventoryItemResponse>

    @GET("business/customers")
    suspend fun getCustomers(): Response<List<com.example.localbusinesspromotionapp.data.models.CustomerData>>

    @GET("business/bookings")
    suspend fun getBookings(): Response<List<com.example.localbusinesspromotionapp.data.models.BookingData>>

    @PUT("business/bookings/{id}/accept")
    suspend fun acceptBooking(@Path("id") id: String): Response<Unit>

    @GET("business/staff")
    suspend fun getStaff(): Response<List<com.example.localbusinesspromotionapp.data.models.StaffMember>>

    @GET("business/billing")
    suspend fun getBilling(): Response<com.example.localbusinesspromotionapp.data.models.BillingData>
}
