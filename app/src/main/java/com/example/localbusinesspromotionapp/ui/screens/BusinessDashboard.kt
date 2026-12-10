package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.BusinessBottomNav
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
import com.example.localbusinesspromotionapp.ui.viewmodels.BusinessDashboardViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileViewModel
import kotlinx.coroutines.delay

/**
 * Dedicated Business Owner Console Screen — rendered ONLY for Business Owner accounts.
 */
@Composable
fun BusinessDashboardScreen(
    navController: NavController,
    viewModel: BusinessDashboardViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val profileState by profileViewModel.profileState.collectAsState()
    val dashboardState by viewModel.dashboardState.collectAsState()

    var showWelcomeBanner by remember { mutableStateOf(false) }
    var welcomeBizName by remember { mutableStateOf("") }

    val profileName = if (profileState is ProfileState.Success) {
        val prof = (profileState as ProfileState.Success).profile
        if (prof.username.isNotBlank()) prof.username else prof.firstName
    } else ""

    val rawUserName = UserSessionManager.getUserName(context)
    val userName = when {
        profileName.isNotBlank() -> profileName
        rawUserName.isNotBlank() -> rawUserName
        else -> "Owner"
    }

    LaunchedEffect(profileState) {
        val shouldShowToday = com.example.localbusinesspromotionapp.data.local.UserSessionManager.shouldShowWelcomeToday(context)
        if (shouldShowToday && profileState is ProfileState.Success) {
            val prof = (profileState as ProfileState.Success).profile
            welcomeBizName = if (prof.firstName.isBlank()) prof.username else prof.firstName
            showWelcomeBanner = true
            com.example.localbusinesspromotionapp.data.local.UserSessionManager.markWelcomeShownToday(context)
            com.example.localbusinesspromotionapp.data.FirebaseAuthRepository().markWelcomeSeen(prof.uid, "business")
        }
    }

    LaunchedEffect(showWelcomeBanner) {
        if (showWelcomeBanner) {
            delay(6000)
            showWelcomeBanner = false
        }
    }

    Scaffold(
        bottomBar = {
            BusinessBottomNav(navController, currentRoute = Screen.BusinessDashboard.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
        ) {
            // 1. Console Header Bar (Navy Gradient)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyHeaderGradient)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .size(36.dp)
                            .clickable { navController.popBackStack() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Business Owner Console",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }


            }

            // Welcome banner if newly onboarded merchant
            AnimatedVisibility(
                visible = showWelcomeBanner,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Surface(
                    color = LiveEmerald,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showWelcomeBanner = false }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "🎉 Welcome aboard, ${if (welcomeBizName.isBlank()) "Partner" else welcomeBizName}! 👋 Let's get your first campaign live.",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showWelcomeBanner = false }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = Color.White)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                // 2. Merchant Profile Card
                item {
                    val dashboardData = (dashboardState as? com.example.localbusinesspromotionapp.ui.viewmodels.BusinessDashboardState.Success)?.data
                    val bizName = dashboardData?.businessName ?: "Brew & Bloom Coffee"
                    val initials = dashboardData?.initials ?: userName.take(1).uppercase()
                    val ratingText = dashboardData?.avgRating?.value ?: "4.6"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyIconTile),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PrimaryOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initials, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        bizName,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = ChampagneGold.copy(alpha = 0.2f),
                                        shape = RoundedCornerShape(4.dp),
                                        border = BorderStroke(1.dp, ChampagneGold)
                                    ) {
                                        Text(
                                            "PRO",
                                            color = ChampagneGold,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "Owner: $userName",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(LiveEmerald)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "Verified • $ratingText ★ Rating",
                                        color = LiveEmerald,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }

                            Surface(
                                color = Color.White.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.clickable { navController.navigate(Screen.CustomerHome.route) }
                            ) {
                                Text(
                                    "Customer Feed →",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // 3. 2x2 Performance Metrics Grid
                item {
                    val dashboardData = (dashboardState as? com.example.localbusinesspromotionapp.ui.viewmodels.BusinessDashboardState.Success)?.data
                    val salesRevenue = dashboardData?.monthlySales?.value ?: "₹0"
                    val redemptions = dashboardData?.newLeads?.value ?: "0"
                    val activeCampaignCount = if (dashboardData?.activeCampaign != null) "1 Active" else "0 Active"
                    val storeImpressions = dashboardData?.storeVisits?.value ?: "0"

                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            ConsoleKpiCard(
                                modifier = Modifier.weight(1f),
                                value = salesRevenue,
                                valueColor = LiveEmerald,
                                label = "TOTAL SALES REVENUE"
                            )
                            ConsoleKpiCard(
                                modifier = Modifier.weight(1f),
                                value = redemptions,
                                valueColor = PrimaryOrange,
                                label = "VOUCHER REDEMPTIONS"
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            ConsoleKpiCard(
                                modifier = Modifier.weight(1f),
                                value = activeCampaignCount,
                                valueColor = PrimaryOrange,
                                label = "ACTIVE FLASH DEALS"
                            )
                            ConsoleKpiCard(
                                modifier = Modifier.weight(1f),
                                value = storeImpressions,
                                valueColor = Color(0xFF4B32A6),
                                label = "STORE IMPRESSIONS"
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // 4. Prominent Primary Action Button (+ Create New Flash Deal →)
                        Button(
                            onClick = { navController.navigate(Screen.CreateCampaign.route) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                        ) {
                            Text(
                                "+ Create New Flash Deal →",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // 5. 2x2 Quick Actions Grid
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            ConsoleActionGridCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.BarChart,
                                title = "Analytics & Reach",
                                subtext = "1,240 views this week",
                                onClick = { navController.navigate(Screen.Analytics.route) }
                            )
                            ConsoleActionGridCard(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.QrCodeScanner,
                                title = "QR Voucher Scanner",
                                subtext = "Validate customer deals",
                                onClick = { navController.navigate(Screen.QRScanner.route) }
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        ConsoleActionGridCard(
                            modifier = Modifier.fillMaxWidth(),
                            icon = Icons.Default.AttachMoney,
                            title = "Payouts & Revenue",
                            subtext = "₹35,490 earned",
                            onClick = { navController.navigate(Screen.PayoutRevenue.route) }
                        )

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsoleKpiCard(
    modifier: Modifier,
    value: String,
    valueColor: Color,
    label: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 18.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = valueColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black,
                color = TextMutedGray,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
private fun ConsoleActionGridCard(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    subtext: String,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryOrange,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TextDarkGray
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtext,
                fontSize = 11.sp,
                color = TextMutedGray
            )
        }
    }
}
