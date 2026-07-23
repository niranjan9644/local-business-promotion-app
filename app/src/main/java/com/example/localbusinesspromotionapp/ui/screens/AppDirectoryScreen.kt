package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpCenter
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BookOnline
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.PrimaryBlue

data class DirectoryItemData(val name: String, val route: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDirectoryScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }

    val loyaltyItems = listOf(
        DirectoryItemData("Loyalty Cards", Screen.LoyaltyCards.route, Icons.Default.CreditCard),
        DirectoryItemData("Rewards Catalog", Screen.RewardsCatalog.route, Icons.Default.Redeem),
        DirectoryItemData("Point History", Screen.PointHistory.route, Icons.Default.History),
        DirectoryItemData("Referral Program", Screen.ReferralProgram.route, Icons.Default.GroupAdd)
    )
    val communityItems = listOf(
        DirectoryItemData("Community Feed", Screen.CommunityFeed.route, Icons.Default.RssFeed),
        DirectoryItemData("Business Stories", Screen.BusinessStories.route, Icons.Default.AutoStories),
        DirectoryItemData("Local Events", Screen.LocalEvents.route, Icons.Default.Event),
        DirectoryItemData("Discussion Forum", Screen.DiscussionForum.route, Icons.Default.Forum),
        DirectoryItemData("Followed Businesses", Screen.FollowedBusinesses.route, Icons.Default.Favorite)
    )
    val managementItems = listOf(
        DirectoryItemData("Inventory", Screen.InventoryManagement.route, Icons.Default.Inventory),
        DirectoryItemData("Customer Database", Screen.CustomerDatabase.route, Icons.Default.Groups),
        DirectoryItemData("Promotional Tool", Screen.PromotionalTool.route, Icons.Default.Campaign),
        DirectoryItemData("Business Verification", Screen.BusinessVerification.route, Icons.Default.VerifiedUser),
        DirectoryItemData("Booking Management", Screen.BookingManagement.route, Icons.Default.BookOnline),
        DirectoryItemData("Staff Management", Screen.StaffManagement.route, Icons.Default.Badge),
        DirectoryItemData("Billing & Invoices", Screen.BillingInvoices.route, Icons.AutoMirrored.Filled.ReceiptLong),
        DirectoryItemData("Growth Tips", Screen.BusinessGrowthTips.route, Icons.AutoMirrored.Filled.TrendingUp)
    )
    val shoppingItems = listOf(
        DirectoryItemData("Digital Gift Cards", Screen.DigitalGiftCard.route, Icons.Default.CardGiftcard),
        DirectoryItemData("Cart", Screen.Cart.route, Icons.Default.ShoppingCart),
        DirectoryItemData("Order History", Screen.OrderHistory.route, Icons.AutoMirrored.Filled.ListAlt),
        DirectoryItemData("Payment Methods", Screen.PaymentMethods.route, Icons.Default.Payment),
        DirectoryItemData("QR Scanner", Screen.QRScanner.route, Icons.Default.QrCodeScanner),
        DirectoryItemData("Voucher Wallet", Screen.VoucherWallet.route, Icons.Default.AccountBalanceWallet)
    )
    val supportItems = listOf(
        DirectoryItemData("Help Center", Screen.HelpCenter.route, Icons.AutoMirrored.Filled.HelpCenter),
        DirectoryItemData("Live Chat", Screen.LiveChatSupport.route, Icons.AutoMirrored.Filled.Chat),
        DirectoryItemData("Report Issue", Screen.ReportIssue.route, Icons.Default.Report),
        DirectoryItemData("User Preferences", Screen.UserPreferences.route, Icons.Default.Settings),
        DirectoryItemData("AI Discovery", Screen.DiscoveryAI.route, Icons.Default.AutoAwesome),
        DirectoryItemData("Accessibility", Screen.AccessibilitySettings.route, Icons.Default.Accessibility)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Directory", fontWeight = FontWeight.Bold, color = PrimaryBlue) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryBlue)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav(navController, currentRoute = Screen.AppDirectory.route)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search services...", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryBlue) },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = PrimaryBlue.copy(alpha = 0.5f)
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            val filteredLoyalty = loyaltyItems.filter { it.name.contains(searchQuery, ignoreCase = true) }
            if (filteredLoyalty.isNotEmpty()) {
                item { DirectorySectionHeader("LOYALTY & REWARDS") }
                items(filteredLoyalty) { DirectoryItem(it, navController) }
            }

            val filteredCommunity = communityItems.filter { it.name.contains(searchQuery, ignoreCase = true) }
            if (filteredCommunity.isNotEmpty()) {
                item { DirectorySectionHeader("COMMUNITY") }
                items(filteredCommunity) { DirectoryItem(it, navController) }
            }

            val filteredManagement = managementItems.filter { it.name.contains(searchQuery, ignoreCase = true) }
            if (filteredManagement.isNotEmpty()) {
                item { DirectorySectionHeader("BUSINESS MANAGEMENT") }
                items(filteredManagement) { DirectoryItem(it, navController) }
            }

            val filteredShopping = shoppingItems.filter { it.name.contains(searchQuery, ignoreCase = true) }
            if (filteredShopping.isNotEmpty()) {
                item { DirectorySectionHeader("SHOPPING & TOOLS") }
                items(filteredShopping) { DirectoryItem(it, navController) }
            }

            val filteredSupport = supportItems.filter { it.name.contains(searchQuery, ignoreCase = true) }
            if (filteredSupport.isNotEmpty()) {
                item { DirectorySectionHeader("SUPPORT & SETTINGS") }
                items(filteredSupport) { DirectoryItem(it, navController) }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun DirectorySectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = PrimaryBlue.copy(alpha = 0.7f),
        letterSpacing = 1.sp,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp, start = 4.dp)
    )
}

@Composable
fun DirectoryItem(item: DirectoryItemData, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate(item.route) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = PrimaryBlue,
                modifier = Modifier
                    .size(24.dp)
                    .background(PrimaryBlue.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(4.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = item.name,
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = Color.Black.copy(alpha = 0.8f)
            )
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.LightGray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
