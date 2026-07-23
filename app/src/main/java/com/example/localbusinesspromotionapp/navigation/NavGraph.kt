package com.example.localbusinesspromotionapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import com.example.localbusinesspromotionapp.ui.screens.*

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Auth : Screen("auth")
    object BusinessDashboard : Screen("business_dashboard")
    object CreateCampaign : Screen("create_campaign")
    object Analytics : Screen("analytics")
    object CustomerHome : Screen("customer_home")
    object ExploreMap : Screen("explore_map")
    object Categories : Screen("categories")
    object SearchResults : Screen("search_results")
    object WriteReview : Screen("write_review")
    object Notifications : Screen("notifications")
    object Settings : Screen("settings")
    object Deals : Screen("deals")
    object Saved : Screen("saved")
    object OfferDetails : Screen("offer_details")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
    object ChangeEmail : Screen("change_email")
    object ChangePassword : Screen("change_password")
    
    // New Screens
    object LoyaltyCards : Screen("loyalty_cards")
    object RewardsCatalog : Screen("rewards_catalog")
    object PointHistory : Screen("point_history")
    object ReferralProgram : Screen("referral_program")
    object CommunityFeed : Screen("community_feed")
    object BusinessStories : Screen("business_stories")
    object LocalEvents : Screen("local_events")
    object DiscussionForum : Screen("discussion_forum")
    object FollowedBusinesses : Screen("followed_businesses")
    object InventoryManagement : Screen("inventory_management")
    object CustomerDatabase : Screen("customer_database")
    object PromotionalTool : Screen("promotional_tool")
    object BusinessVerification : Screen("business_verification")
    object AppointmentBooking : Screen("appointment_booking")
    object BookingManagement : Screen("booking_management")
    object StaffManagement : Screen("staff_management")
    object BillingInvoices : Screen("billing_invoices")
    object DigitalGiftCard : Screen("digital_gift_card")
    object Cart : Screen("cart")
    object OrderHistory : Screen("order_history")
    object PaymentMethods : Screen("payment_methods")
    object QRScanner : Screen("qr_scanner")
    object HelpCenter : Screen("help_center")
    object LiveChatSupport : Screen("live_chat_support")
    object BusinessGrowthTips : Screen("business_growth_tips")
    object ReportIssue : Screen("report_issue")
    object UserPreferences : Screen("user_preferences")
    object DiscoveryAI : Screen("discovery_ai")
    object VoucherWallet : Screen("voucher_wallet")
    object AccessibilitySettings : Screen("accessibility_settings")
    object AppDirectory : Screen("app_directory")
    object Food : Screen("food")
    object Services : Screen("services")
    object Shops : Screen("shops")
    object Cafes : Screen("cafes")
    object FeaturedOffers : Screen("featured_offers")
}

@Composable
fun SetupNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = { slideInHorizontally(initialOffsetX = { 1000 }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)) },
        exitTransition = { slideOutHorizontally(targetOffsetX = { -1000 }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)) },
        popEnterTransition = { slideInHorizontally(initialOffsetX = { -1000 }, animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)) },
        popExitTransition = { slideOutHorizontally(targetOffsetX = { 1000 }, animationSpec = tween(300)) + fadeOut(animationSpec = tween(300)) }
    ) {
        composable(Screen.Splash.route) { SplashScreen(navController) }
        composable(Screen.Onboarding.route) { OnboardingScreen(navController) }
        composable(Screen.Auth.route) { AuthScreen(navController) }
        composable(Screen.BusinessDashboard.route) { BusinessDashboardScreen(navController) }
        composable(Screen.CreateCampaign.route) { CreateCampaignScreen(navController) }
        composable(Screen.Analytics.route) { AnalyticsScreen(navController) }
        composable(Screen.CustomerHome.route) { CustomerHomeScreen(navController) }
        composable(Screen.ExploreMap.route) { ExploreMapScreen(navController) }
        composable(Screen.Categories.route) { CategoriesScreen(navController) }
        composable(Screen.SearchResults.route) { SearchResultsScreen(navController) }
        composable(Screen.WriteReview.route) { WriteReviewScreen(navController) }
        composable(Screen.Notifications.route) { NotificationsScreen(navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController) }
        composable(Screen.Deals.route) { DealsScreen(navController) }
        composable(Screen.Saved.route) { SavedScreen(navController) }
        composable(Screen.OfferDetails.route) { OfferDetailsScreen(navController) }
        composable(Screen.Profile.route) { ProfileScreen(navController) }
        composable(Screen.EditProfile.route) { EditProfileScreen(navController) }
        composable(Screen.ChangeEmail.route) { ChangeEmailScreen(navController) }
        composable(Screen.ChangePassword.route) { ChangePasswordScreen(navController) }
        
        // New Screen Routes
        composable(Screen.LoyaltyCards.route) { LoyaltyCardsScreen(navController) }
        composable(Screen.RewardsCatalog.route) { RewardsCatalogScreen(navController) }
        composable(Screen.PointHistory.route) { PointHistoryScreen(navController) }
        composable(Screen.ReferralProgram.route) { ReferralProgramScreen(navController) }
        composable(Screen.CommunityFeed.route) { CommunityFeedScreen(navController) }
        composable(Screen.BusinessStories.route) { BusinessStoriesScreen(navController) }
        composable(Screen.LocalEvents.route) { LocalEventsScreen(navController) }
        composable(Screen.DiscussionForum.route) { DiscussionForumScreen(navController) }
        composable(Screen.FollowedBusinesses.route) { FollowedBusinessesScreen(navController) }
        composable(Screen.InventoryManagement.route) { InventoryManagementScreen(navController) }
        composable(Screen.CustomerDatabase.route) { CustomerDatabaseScreen(navController) }
        composable(Screen.PromotionalTool.route) { PromotionalToolScreen(navController) }
        composable(Screen.BusinessVerification.route) { BusinessVerificationScreen(navController) }
        composable(Screen.AppointmentBooking.route) { AppointmentBookingScreen(navController) }
        composable(Screen.BookingManagement.route) { BookingManagementScreen(navController) }
        composable(Screen.StaffManagement.route) { StaffManagementScreen(navController) }
        composable(Screen.BillingInvoices.route) { BillingInvoicesScreen(navController) }
        composable(Screen.DigitalGiftCard.route) { DigitalGiftCardScreen(navController) }
        composable(Screen.Cart.route) { CartScreen(navController) }
        composable(Screen.OrderHistory.route) { OrderHistoryScreen(navController) }
        composable(Screen.PaymentMethods.route) { PaymentMethodsScreen(navController) }
        composable(Screen.QRScanner.route) { QRScannerScreen(navController) }
        composable(Screen.HelpCenter.route) { HelpCenterScreen(navController) }
        composable(Screen.LiveChatSupport.route) { LiveChatSupportScreen(navController) }
        composable(Screen.BusinessGrowthTips.route) { BusinessGrowthTipsScreen(navController) }
        composable(Screen.ReportIssue.route) { ReportIssueScreen(navController) }
        composable(Screen.UserPreferences.route) { UserPreferencesScreen(navController) }
        composable(Screen.DiscoveryAI.route) { DiscoveryAIScreen(navController) }
        composable(Screen.VoucherWallet.route) { VoucherWalletScreen(navController) }
        composable(Screen.AccessibilitySettings.route) { AccessibilitySettingsScreen(navController) }
        composable(Screen.AppDirectory.route) { AppDirectoryScreen(navController) }
        composable(Screen.Food.route) { FoodScreen(navController) }
        composable(Screen.Services.route) { ServicesScreen(navController) }
        composable(Screen.Shops.route) { ShopsScreen(navController) }
        composable(Screen.Cafes.route) { CafesScreen(navController) }
        composable(Screen.FeaturedOffers.route) { FeaturedOffersScreen(navController) }
    }
}
