package com.example.localbusinesspromotionapp.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import com.example.localbusinesspromotionapp.ui.screens.*

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Auth : Screen("auth")
    object LocationPermission : Screen("location_permission")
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
    object EmailOtpVerification : Screen("email_otp_verification")
    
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
    object CampaignsList : Screen("campaigns_list")
    object CampaignLive : Screen("campaign_live")
    object InventoryList : Screen("inventory_list")
    object AddInventoryItem : Screen("add_inventory_item")
    object RedemptionHistory : Screen("redemption_history")
    object NotificationSettings : Screen("notification_settings")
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
    object Directions : Screen("directions") {
        /** Build a type-safe route string with real coordinates */
        fun createRoute(lat: Double, lng: Double, name: String, address: String): String =
            "directions_nav/${lat}/${lng}/${Uri.encode(name)}/${Uri.encode(address)}"
    }
    object ShareSheet : Screen("share_sheet")
    object ReviewSuccess : Screen("review_success")
    object SubscriptionPlans : Screen("subscription_plans")
    object PayoutRevenue : Screen("payout_revenue")
    object AboutApp : Screen("about_app")
    object TermsConditions : Screen("terms_conditions")
    object NoInternet : Screen("no_internet")
    object Shops : Screen("shops")
    object Cafes : Screen("cafes")
    object FeaturedOffers : Screen("featured_offers")
    object ClaimListing : Screen("claim_listing")

    // Split auth flows — Shopper
    object ShopperSignUp : Screen("shopper_signup")
    object ShopperSignIn : Screen("shopper_signin")
    object ShopperOtpVerify : Screen("shopper_otp_verify")

    // Split auth flows — Business Owner
    object BusinessSignUp : Screen("business_signup")
    object BusinessSignIn : Screen("business_signin")
    object BusinessOtpVerify : Screen("business_otp_verify")
}

private val bottomTabRoutes = setOf(
    Screen.CustomerHome.route,
    Screen.Deals.route,
    Screen.BusinessDashboard.route,
    Screen.Profile.route,
    Screen.Saved.route
)

private val modalSheetRoutes = setOf(
    Screen.ShareSheet.route,
    Screen.WriteReview.route,
    Screen.QRScanner.route,
    Screen.AddInventoryItem.route
)

@Composable
fun SetupNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        enterTransition = {
            val initial = initialState.destination.route ?: ""
            val target = targetState.destination.route ?: ""
            if (initial in bottomTabRoutes && target in bottomTabRoutes) {
                fadeIn(animationSpec = tween(180, easing = LinearEasing))
            } else if (target in modalSheetRoutes) {
                slideInVertically(initialOffsetY = { it }, animationSpec = tween(280, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(280))
            } else {
                slideInHorizontally(initialOffsetX = { (it * 0.35f).toInt() }, animationSpec = tween(280, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(280))
            }
        },
        exitTransition = {
            val initial = initialState.destination.route ?: ""
            val target = targetState.destination.route ?: ""
            if (initial in bottomTabRoutes && target in bottomTabRoutes) {
                fadeOut(animationSpec = tween(180, easing = LinearEasing))
            } else if (target in modalSheetRoutes) {
                fadeOut(animationSpec = tween(280))
            } else {
                slideOutHorizontally(targetOffsetX = { (-it * 0.25f).toInt() }, animationSpec = tween(280, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(280))
            }
        },
        popEnterTransition = {
            val initial = initialState.destination.route ?: ""
            val target = targetState.destination.route ?: ""
            if (initial in bottomTabRoutes && target in bottomTabRoutes) {
                fadeIn(animationSpec = tween(180, easing = LinearEasing))
            } else {
                slideInHorizontally(initialOffsetX = { (-it * 0.25f).toInt() }, animationSpec = tween(280, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(280))
            }
        },
        popExitTransition = {
            val initial = initialState.destination.route ?: ""
            if (initial in modalSheetRoutes) {
                slideOutVertically(targetOffsetY = { it }, animationSpec = tween(280, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(280))
            } else {
                slideOutHorizontally(targetOffsetX = { (it * 0.35f).toInt() }, animationSpec = tween(280, easing = FastOutSlowInEasing)) + fadeOut(animationSpec = tween(280))
            }
        }
    ) {
        composable(Screen.Splash.route) { SplashScreen(navController) }
        composable(Screen.Onboarding.route) { OnboardingScreen(navController) }
        composable(Screen.Auth.route) { AuthScreen(navController) }
        composable(Screen.LocationPermission.route) { LocationPermissionScreen(navController) }
        composable(Screen.BusinessDashboard.route) {
            val context = androidx.compose.ui.platform.LocalContext.current
            val role = com.example.localbusinesspromotionapp.data.local.UserSessionManager.getUserRole(context)
            if (role.equals("customer", ignoreCase = true) || role.equals("shopper", ignoreCase = true)) {
                CustomerConsoleScreen(navController)
            } else {
                BusinessDashboardScreen(navController)
            }
        }
        composable(Screen.CreateCampaign.route) { CreateCampaignScreen(navController) }
        composable(Screen.Analytics.route) { AnalyticsScreen(navController) }
        composable(Screen.CustomerHome.route) { CustomerHomeScreen(navController) }
        composable(Screen.ClaimListing.route) { ClaimListingScreen(navController) }
        composable(Screen.ExploreMap.route) { ExploreMapScreen(navController) }
        composable(Screen.Categories.route) { CategoriesScreen(navController) }
        composable(Screen.SearchResults.route) { SearchResultsScreen(navController) }
        composable(Screen.WriteReview.route) { WriteReviewScreen(navController) }
        composable(Screen.Notifications.route) { NotificationsScreen(navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController) }
        composable(Screen.Deals.route) { DealsScreen(navController) }
        composable(Screen.Saved.route) { SavedScreen(navController) }
        composable(
            route = "offer_details/{offerId}",
            arguments = listOf(navArgument("offerId") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val offerId = backStackEntry.arguments?.getString("offerId") ?: ""
            OfferDetailsScreen(navController, offerId = offerId)
        }
        // Legacy route without arg — keep for backwards compat
        composable(Screen.OfferDetails.route) { OfferDetailsScreen(navController, offerId = "") }
        composable(Screen.Profile.route) { ProfileScreen(navController) }
        composable(Screen.EditProfile.route) { EditProfileScreen(navController) }
        composable(Screen.ChangeEmail.route) { ChangeEmailScreen(navController) }
        composable(Screen.ChangePassword.route) { ChangePasswordScreen(navController) }
        composable(
            route = "search_results/{query}",
            arguments = listOf(navArgument("query") { type = NavType.StringType; defaultValue = "" })
        ) { backStackEntry ->
            val query = backStackEntry.arguments?.getString("query") ?: ""
            SearchResultsScreen(navController, initialQuery = query)
        }
        // Legacy route
        composable(Screen.SearchResults.route) { SearchResultsScreen(navController, initialQuery = "") }
        
        composable(Screen.CampaignsList.route) { CampaignsListScreen(navController) }
        composable(Screen.CampaignLive.route) { CampaignLiveScreen(navController) }
        composable(Screen.InventoryList.route) { InventoryListScreen(navController) }
        composable(Screen.AddInventoryItem.route) { AddInventoryItemScreen(navController) }
        composable(Screen.RedemptionHistory.route) { RedemptionHistoryScreen(navController) }
        composable(Screen.NotificationSettings.route) { NotificationSettingsScreen(navController) }
        // Legacy no-arg directions (backwards compat for existing call sites)
        composable(Screen.Directions.route) { DirectionsScreen(navController) }
        // Parametric directions with real coordinates from business markers/cards
        composable(
            route = "directions_nav/{lat}/{lng}/{name}/{address}",
            arguments = listOf(
                navArgument("lat")     { type = NavType.FloatType; defaultValue = 0f },
                navArgument("lng")     { type = NavType.FloatType; defaultValue = 0f },
                navArgument("name")    { type = NavType.StringType; defaultValue = "" },
                navArgument("address") { type = NavType.StringType; defaultValue = "" }
            )
        ) { entry ->
            DirectionsScreen(
                navController    = navController,
                destLat          = entry.arguments?.getFloat("lat")?.toDouble() ?: 0.0,
                destLng          = entry.arguments?.getFloat("lng")?.toDouble() ?: 0.0,
                businessName     = entry.arguments?.getString("name") ?: "",
                businessAddress  = entry.arguments?.getString("address") ?: ""
            )
        }
        composable(Screen.ShareSheet.route) { ShareSheetScreen(navController) }
        composable(Screen.ReviewSuccess.route) { ReviewSuccessScreen(navController) }
        composable(Screen.SubscriptionPlans.route) { SubscriptionPlansScreen(navController) }
        composable(Screen.PayoutRevenue.route) { PayoutRevenueScreen(navController) }
        composable(Screen.AboutApp.route) { AboutAppScreen(navController) }
        composable(Screen.TermsConditions.route) { TermsConditionsScreen(navController) }
        composable(Screen.NoInternet.route) { OfflineScreen(navController) }
        composable(Screen.HelpCenter.route) { HelpCenterScreen(navController) }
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

        // ── Shopper auth flow ──────────────────────────────────────────────────
        composable(Screen.ShopperSignUp.route) { ShopperSignUpScreen(navController) }
        composable(Screen.ShopperSignIn.route) { ShopperSignInScreen(navController) }
        composable(
            route = "${Screen.ShopperOtpVerify.route}?email={email}&isNewSignup={isNewSignup}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType; defaultValue = "" },
                navArgument("isNewSignup") { type = NavType.BoolType; defaultValue = true }
            )
        ) { entry ->
            val email = entry.arguments?.getString("email") ?: ""
            val isNewSignup = entry.arguments?.getBoolean("isNewSignup") ?: true
            EmailOtpVerificationScreen(
                navController = navController,
                email = email,
                role = "customer",
                isNewSignup = isNewSignup
                // postSuccessRoute omitted → uses default role-based logic (CustomerHome/LocationPermission)
            )
        }

        // ── Business auth flow ─────────────────────────────────────────────────
        composable(Screen.BusinessSignUp.route) { BusinessSignUpScreen(navController) }
        composable(Screen.BusinessSignIn.route) { BusinessSignInScreen(navController) }
        composable(
            route = "${Screen.BusinessOtpVerify.route}?email={email}&isNewSignup={isNewSignup}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType; defaultValue = "" },
                navArgument("isNewSignup") { type = NavType.BoolType; defaultValue = true }
            )
        ) { entry ->
            val email = entry.arguments?.getString("email") ?: ""
            val isNewSignup = entry.arguments?.getBoolean("isNewSignup") ?: true
            EmailOtpVerificationScreen(
                navController = navController,
                email = email,
                role = "business_owner",
                isNewSignup = isNewSignup
                // postSuccessRoute omitted → role-based logic: new biz → LocationPermission → ClaimListing
                //                                               returning biz → BusinessDashboard
            )
        }
        composable(
            route = "${Screen.EmailOtpVerification.route}?email={email}&role={role}&isNewSignup={isNewSignup}",
            arguments = listOf(
                navArgument("email") { type = NavType.StringType; defaultValue = "" },
                navArgument("role") { type = NavType.StringType; defaultValue = "customer" },
                navArgument("isNewSignup") { type = NavType.BoolType; defaultValue = false }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val role = backStackEntry.arguments?.getString("role") ?: "customer"
            val isNewSignup = backStackEntry.arguments?.getBoolean("isNewSignup") ?: false
            EmailOtpVerificationScreen(
                navController = navController,
                email = email,
                role = role,
                isNewSignup = isNewSignup
            )
        }
    }
}
