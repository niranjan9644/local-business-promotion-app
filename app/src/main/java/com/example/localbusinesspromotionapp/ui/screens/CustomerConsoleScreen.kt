package com.example.localbusinesspromotionapp.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.BusinessesRepository
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.data.models.Offer
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.CardBorder
import com.example.localbusinesspromotionapp.ui.theme.CardWhite
import com.example.localbusinesspromotionapp.ui.theme.ChampagneGold
import com.example.localbusinesspromotionapp.ui.theme.LiveEmerald
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.NavyIconTile
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray
import com.example.localbusinesspromotionapp.ui.viewmodels.CustomerHomeFeedState
import com.example.localbusinesspromotionapp.ui.viewmodels.CustomerHomeViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileViewModel

val GoldAccent = ChampagneGold

data class LoyaltyTierInfo(
    val name: String,
    val currentPoints: Int,
    val nextTierName: String?,
    val nextTierPoints: Int,
    val progress: Float,
    val perkDescription: String
)

fun calculateLoyaltyTier(points: Int): LoyaltyTierInfo {
    return when {
        points >= 2000 -> LoyaltyTierInfo(
            name = "Gold Tier",
            currentPoints = points,
            nextTierName = null,
            nextTierPoints = 2000,
            progress = 1.0f,
            perkDescription = "VIP Status: Early access to 1-hour flash deals & 2x reward points"
        )
        points >= 500 -> LoyaltyTierInfo(
            name = "Silver Tier",
            currentPoints = points,
            nextTierName = "Gold Tier",
            nextTierPoints = 2000,
            progress = (points - 500) / 1500f,
            perkDescription = "1.2x points on redemptions & exclusive weekend coupon vouchers"
        )
        else -> LoyaltyTierInfo(
            name = "Bronze Tier",
            currentPoints = points,
            nextTierName = "Silver Tier",
            nextTierPoints = 500,
            progress = points / 500f,
            perkDescription = "Standard local business promotion rewards & cashback offers"
        )
    }
}

/**
 * Dedicated Customer Console Screen — rendered ONLY for Customer/Shopper accounts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerConsoleScreen(
    navController: NavController,
    profileViewModel: ProfileViewModel = viewModel(),
    homeViewModel: CustomerHomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val profileState by profileViewModel.profileState.collectAsState()
    val feedState by homeViewModel.feedState.collectAsState()

    val profileName = if (profileState is ProfileState.Success) {
        val prof = (profileState as ProfileState.Success).profile
        if (prof.firstName.isNotBlank()) prof.firstName else prof.username.substringBefore(" ")
    } else ""

    val rawUserName = UserSessionManager.getUserName(context)
    val displayName = when {
        profileName.isNotBlank() -> profileName
        rawUserName.isNotBlank() -> rawUserName.substringBefore(" ")
        else -> "Member"
    }

    val totalSaved = if (profileState is ProfileState.Success) (profileState as ProfileState.Success).profile.stats.totalSavedAmount else "₹1,450"
    val redeemedCount = if (profileState is ProfileState.Success) (profileState as ProfileState.Success).profile.stats.dealsUsed else 12
    val reviewsCount = if (profileState is ProfileState.Success) (profileState as ProfileState.Success).profile.stats.reviewsCount else 8
    val points = if (profileState is ProfileState.Success) (profileState as ProfileState.Success).profile.stats.loyaltyPts else 350

    val tierInfo = calculateLoyaltyTier(points)
    val recentlyViewedIds = UserSessionManager.getRecentlyViewedBusinesses(context)
    val bizRepo = BusinessesRepository()
    val recentlyViewedBiz = recentlyViewedIds.mapNotNull { bizRepo.getHardcodedBusinessById(it) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Your LocalBoost", fontWeight = FontWeight.Black, color = Color.White) },
                actions = {
                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldAccent),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable { navController.navigate(Screen.Saved.route) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.ConfirmationNumber,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("COUPONS", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(NavyHeaderGradient)
            )
        },
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.BusinessDashboard.route)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
        ) {
            // 1. Customer Console Navy Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyHeaderGradient)
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Column {
                        Text(
                            text = "CUSTOMER CONSOLE",
                            color = PrimaryOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Welcome back, $displayName 👋",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "Track your savings, rewards, and active vouchers",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // 2. Personal Stats 2x2 Grid
            item {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("YOUR ACTIVITY & STATS", color = TextMutedGray, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ConsoleStatTile(modifier = Modifier.weight(1f), title = "Total Saved", value = totalSaved, icon = Icons.Default.TrendingUp, tint = LiveEmerald)
                        ConsoleStatTile(modifier = Modifier.weight(1f), title = "Redeemed", value = "$redeemedCount Deals", icon = Icons.Default.ConfirmationNumber, tint = PrimaryOrange)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        ConsoleStatTile(modifier = Modifier.weight(1f), title = "Reviews Written", value = "$reviewsCount Reviews", icon = Icons.Default.RateReview, tint = TextDarkGray)
                        ConsoleStatTile(modifier = Modifier.weight(1f), title = "Loyalty Points", value = "$points Pts", icon = Icons.Default.Star, tint = GoldAccent)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 3. Loyalty Tier Progress Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, if (tierInfo.name == "Gold Tier") GoldAccent else CardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = if (tierInfo.name == "Gold Tier") GoldAccent else PrimaryOrange, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(tierInfo.name, fontWeight = FontWeight.Black, fontSize = 16.sp, color = TextDarkGray)
                                }
                                Text("${tierInfo.currentPoints} Pts", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PrimaryOrange)
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            LinearProgressIndicator(
                                progress = { tierInfo.progress.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (tierInfo.name == "Gold Tier") GoldAccent else PrimaryOrange,
                                trackColor = CardBorder
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            if (tierInfo.nextTierName != null) {
                                Text(
                                    text = "${tierInfo.nextTierPoints - tierInfo.currentPoints} points remaining to reach ${tierInfo.nextTierName}",
                                    fontSize = 12.sp,
                                    color = TextMutedGray,
                                    fontWeight = FontWeight.Medium
                                )
                            } else {
                                Text(
                                    text = "Maximum Loyalty Tier Reached!",
                                    fontSize = 12.sp,
                                    color = GoldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Perk: ${tierInfo.perkDescription}",
                                fontSize = 12.sp,
                                color = TextDarkGray,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // 4. Quick Actions Hub (2x3 Uniform Grid)
                    Text("QUICK ACTIONS", color = TextMutedGray, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Row 1
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PremiumQuickActionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.LocalOffer,
                            title = "Flash Deals",
                            subtitle = "1-hr discounts nearby",
                            badgeText = "DEALS 🔥",
                            badgeColor = PrimaryOrange,
                            iconBgColor = Color(0xFFFF6F00),
                            onClick = { navController.navigate(Screen.Deals.route) }
                        )
                        PremiumQuickActionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Favorite,
                            title = "Saved Places",
                            subtitle = "My favourite spots",
                            badgeText = "SAVED ❤️",
                            badgeColor = Color(0xFFE91E63),
                            iconBgColor = Color(0xFF0A1128),
                            onClick = { navController.navigate(Screen.Saved.route) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Row 2
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PremiumQuickActionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.QrCodeScanner,
                            title = "Scan & Redeem",
                            subtitle = "Instant counter check-in",
                            badgeText = "SCAN ⚡",
                            badgeColor = LiveEmerald,
                            iconBgColor = Color(0xFF10B981),
                            onClick = { navController.navigate(Screen.QRScanner.route) }
                        )
                        PremiumQuickActionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.Map,
                            title = "Live Radar",
                            subtitle = "Interactive deal map",
                            badgeText = "LIVE 📍",
                            badgeColor = Color(0xFF3B82F6),
                            iconBgColor = Color(0xFF1E293B),
                            onClick = { navController.navigate(Screen.ExploreMap.route) }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Row 3
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PremiumQuickActionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.ConfirmationNumber,
                            title = "My Vouchers",
                            subtitle = "Active coupon wallet",
                            badgeText = "COUPONS 🎟️",
                            badgeColor = GoldAccent,
                            iconBgColor = Color(0xFFD97706),
                            onClick = { navController.navigate(Screen.RewardsCatalog.route) }
                        )
                        PremiumQuickActionCard(
                            modifier = Modifier.weight(1f),
                            icon = Icons.Default.RateReview,
                            title = "Write Review",
                            subtitle = "Rate local places",
                            badgeText = "POINTS ⭐",
                            badgeColor = LiveEmerald,
                            iconBgColor = Color(0xFF0F172A),
                            onClick = { navController.navigate(Screen.WriteReview.route) }
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // 5. Active Coupons Preview Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Active Coupon Wallet", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)
                        Text(
                            "View all →",
                            color = PrimaryOrange,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { navController.navigate(Screen.Saved.route) }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate(Screen.Saved.route) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = PrimaryOrange.copy(alpha = 0.15f), shape = RoundedCornerShape(8.dp)) {
                                    Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.padding(8.dp).size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("20% OFF Artisan Coffee & Pastries", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDarkGray)
                                    Text("Brew & Bloom Coffee · Code: BREW20", fontSize = 12.sp, color = TextMutedGray)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Valid for 3 days", fontSize = 11.sp, color = LiveEmerald, fontWeight = FontWeight.Bold)
                                Text("1 per user", fontSize = 11.sp, color = TextMutedGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // 6. Monthly Savings Summary Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("THIS MONTH'S SAVINGS", fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextMutedGray, letterSpacing = 1.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(totalSaved, fontSize = 24.sp, fontWeight = FontWeight.Black, color = TextDarkGray)
                                Text("$redeemedCount redemptions in July 2026", fontSize = 12.sp, color = TextMutedGray)
                            }
                            Surface(
                                color = LiveEmerald.copy(alpha = 0.12f),
                                shape = CircleShape
                            ) {
                                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = LiveEmerald, modifier = Modifier.padding(14.dp).size(28.dp))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // 7. Referral Program Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyIconTile)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = PrimaryOrange, shape = CircleShape) {
                                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color.White, modifier = Modifier.padding(8.dp).size(20.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("INVITE FRIENDS, GET 100 PTS", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.2.sp)
                                    Text("Earn 100 bonus points each", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                "Share your link. When your friend signs up & completes their first deal redemption, 100 points will be credited to both accounts!",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                lineHeight = 17.sp
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { navController.navigate(Screen.ShareSheet.route) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Share Referral Link", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }

                    // 8. Recommended Deals Section
                    if (feedState is CustomerHomeFeedState.Success) {
                        val offers = (feedState as CustomerHomeFeedState.Success).featuredOffers
                        if (offers.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(28.dp))
                            Text("RECOMMENDED DEALS FOR YOU", fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextMutedGray, letterSpacing = 1.2.sp)
                            Spacer(modifier = Modifier.height(12.dp))

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                items(offers) { offer ->
                                    ConsoleOfferCard(offer = offer, onClick = { navController.navigate("offer_details/${offer.id}") })
                                }
                            }
                        }
                    }

                    // 9. Recently Viewed Businesses Section
                    if (recentlyViewedBiz.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(28.dp))
                        Text("RECENTLY VIEWED BUSINESSES", fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextMutedGray, letterSpacing = 1.2.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(recentlyViewedBiz) { biz ->
                                ConsoleBizCard(business = biz, onClick = { navController.navigate("offer_details/${biz.id}") })
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun ConsoleStatTile(modifier: Modifier, title: String, value: String, icon: ImageVector, tint: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = TextMutedGray, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Black, color = TextDarkGray)
        }
    }
}

@Composable
private fun PremiumQuickActionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeColor: Color = PrimaryOrange,
    iconBgColor: Color = NavyIconTile,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(115.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }

                if (!badgeText.isNullOrBlank()) {
                    Surface(
                        color = badgeColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badgeText,
                            color = badgeColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDarkGray,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = TextMutedGray,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ConsoleOfferCard(offer: Offer, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(color = PrimaryOrange.copy(alpha = 0.12f), shape = RoundedCornerShape(6.dp)) {
                Text(offer.badgeText.ifBlank { "DEAL" }, color = PrimaryOrange, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(offer.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDarkGray, maxLines = 2)
            Spacer(modifier = Modifier.height(4.dp))
            Text(offer.businessName, fontSize = 12.sp, color = TextMutedGray, maxLines = 1)
        }
    }
}

@Composable
private fun ConsoleBizCard(business: Business, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(180.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(business.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDarkGray, maxLines = 1)
            Spacer(modifier = Modifier.height(4.dp))
            Text(business.category, fontSize = 12.sp, color = TextMutedGray)
        }
    }
}
