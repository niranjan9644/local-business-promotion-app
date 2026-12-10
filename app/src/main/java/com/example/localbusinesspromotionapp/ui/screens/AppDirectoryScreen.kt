package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.CharcoalObsidian
import com.example.localbusinesspromotionapp.ui.theme.CyberEmerald
import com.example.localbusinesspromotionapp.ui.theme.DeepObsidian
import com.example.localbusinesspromotionapp.ui.theme.ElectricEmber
import com.example.localbusinesspromotionapp.ui.theme.FrostedCardBorder
import com.example.localbusinesspromotionapp.ui.theme.PureWhite
import com.example.localbusinesspromotionapp.ui.theme.SlateGray
import com.example.localbusinesspromotionapp.ui.theme.WarmCreamBg

data class DirectoryItemData(val name: String, val route: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDirectoryScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }

    val allCategories = listOf(
        "Loyalty & Rewards" to listOf(
            DirectoryItemData("Loyalty Cards", Screen.LoyaltyCards.route, Icons.Default.CreditCard),
            DirectoryItemData("Rewards Catalog", Screen.RewardsCatalog.route, Icons.Default.Redeem),
            DirectoryItemData("Point History", Screen.PointHistory.route, Icons.Default.History),
            DirectoryItemData("Referral Program", Screen.ReferralProgram.route, Icons.Default.GroupAdd)
        ),
        "Community & Social" to listOf(
            DirectoryItemData("Community Feed", Screen.CommunityFeed.route, Icons.Default.RssFeed),
            DirectoryItemData("Business Stories", Screen.BusinessStories.route, Icons.Default.AutoStories),
            DirectoryItemData("Local Events", Screen.LocalEvents.route, Icons.Default.Event),
            DirectoryItemData("Discussion Forum", Screen.DiscussionForum.route, Icons.Default.Forum),
            DirectoryItemData("Followed Businesses", Screen.FollowedBusinesses.route, Icons.Default.Favorite)
        ),
        "Merchant Management" to listOf(
            DirectoryItemData("Inventory", Screen.InventoryManagement.route, Icons.Default.Inventory),
            DirectoryItemData("Customer Database", Screen.CustomerDatabase.route, Icons.Default.Groups),
            DirectoryItemData("Promotional Tool", Screen.PromotionalTool.route, Icons.Default.Campaign),
            DirectoryItemData("Business Verification", Screen.BusinessVerification.route, Icons.Default.VerifiedUser),
            DirectoryItemData("Booking Management", Screen.BookingManagement.route, Icons.Default.BookOnline),
            DirectoryItemData("Staff Management", Screen.StaffManagement.route, Icons.Default.Badge),
            DirectoryItemData("Billing & Invoices", Screen.BillingInvoices.route, Icons.AutoMirrored.Filled.ReceiptLong),
            DirectoryItemData("Growth Tips", Screen.BusinessGrowthTips.route, Icons.AutoMirrored.Filled.TrendingUp)
        ),
        "Shopping & Wallet" to listOf(
            DirectoryItemData("Digital Gift Cards", Screen.DigitalGiftCard.route, Icons.Default.CardGiftcard),
            DirectoryItemData("Cart", Screen.Cart.route, Icons.Default.ShoppingCart),
            DirectoryItemData("Order History", Screen.OrderHistory.route, Icons.AutoMirrored.Filled.ListAlt),
            DirectoryItemData("Payment Methods", Screen.PaymentMethods.route, Icons.Default.Payment),
            DirectoryItemData("QR Scanner", Screen.QRScanner.route, Icons.Default.QrCodeScanner),
            DirectoryItemData("Voucher Wallet", Screen.VoucherWallet.route, Icons.Default.AccountBalanceWallet)
        ),
        "Support & Utility" to listOf(
            DirectoryItemData("Help Center", Screen.HelpCenter.route, Icons.AutoMirrored.Filled.HelpCenter),
            DirectoryItemData("Live Chat", Screen.LiveChatSupport.route, Icons.AutoMirrored.Filled.Chat),
            DirectoryItemData("Report Issue", Screen.ReportIssue.route, Icons.Default.Report),
            DirectoryItemData("User Preferences", Screen.UserPreferences.route, Icons.Default.Settings),
            DirectoryItemData("AI Discovery", Screen.DiscoveryAI.route, Icons.Default.AutoAwesome),
            DirectoryItemData("Accessibility", Screen.AccessibilitySettings.route, Icons.Default.Accessibility)
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Directory (50 Screens)", fontWeight = FontWeight.Black, color = PureWhite) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepObsidian)
            )
        },
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.AppDirectory.route)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCreamBg)
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search 50 screens...", color = SlateGray.copy(alpha = 0.5f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SlateGray) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CharcoalObsidian,
                        unfocusedTextColor = CharcoalObsidian,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        unfocusedBorderColor = FrostedCardBorder,
                        focusedBorderColor = ElectricEmber
                    ),
                    singleLine = true
                )
            }

            allCategories.forEach { (catName, items) ->
                val filteredItems = if (searchQuery.isBlank()) items else items.filter { it.name.contains(searchQuery, ignoreCase = true) }
                if (filteredItems.isNotEmpty()) {
                    item {
                        Text(
                            text = catName.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = SlateGray,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    items(filteredItems) { itemData ->
                        DirectoryCardRow(itemData = itemData) {
                            navController.navigate(itemData.route)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun DirectoryCardRow(itemData: DirectoryItemData, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, FrostedCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DeepObsidian.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(itemData.icon, contentDescription = null, tint = ElectricEmber, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(itemData.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CharcoalObsidian, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SlateGray.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
        }
    }
}
