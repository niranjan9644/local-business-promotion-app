package com.example.localbusinesspromotionapp.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.CircularProgressIndicator
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.viewmodels.BusinessDashboardViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.BusinessDashboardState
import com.example.localbusinesspromotionapp.ui.components.BusinessBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessDashboardScreen(navController: NavController, viewModel: BusinessDashboardViewModel = viewModel()) {
    val dashboardState by viewModel.dashboardState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Business Center", fontSize = 14.sp, color = Color.Black)
                        if (dashboardState is BusinessDashboardState.Success) {
                            Text((dashboardState as BusinessDashboardState.Success).data.businessName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        } else {
                            Text("Loading...", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Notifications.route) }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = PrimaryBlue)
                    }
                    IconButton(onClick = { /* Profile */ }) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(LocalBoostOrange.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            val initials = if (dashboardState is BusinessDashboardState.Success) {
                                (dashboardState as BusinessDashboardState.Success).data.initials
                            } else {
                                ""
                            }
                            Text(initials, color = LocalBoostOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            BusinessBottomNav(navController, currentRoute = Screen.BusinessDashboard.route)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            when (val state = dashboardState) {
                is BusinessDashboardState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PrimaryBlue)
                        }
                    }
                }
                is BusinessDashboardState.Error -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("Error: ${state.message}", color = Color.Red)
                        }
                    }
                }
                is BusinessDashboardState.Success -> {
                    val data = state.data
                    
                    // Stats Overview
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                modifier = Modifier.weight(1f),
                                title = data.monthlySales.title,
                                value = data.monthlySales.value,
                                percentage = data.monthlySales.percentage,
                                icon = Icons.Default.TrendingUp,
                                color = Color(0xFF4CAF50)
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                title = data.newLeads.title,
                                value = data.newLeads.value,
                                percentage = data.newLeads.percentage,
                                icon = Icons.Default.Groups,
                                color = PrimaryBlue
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatCard(
                                modifier = Modifier.weight(1f),
                                title = data.storeVisits.title,
                                value = data.storeVisits.value,
                                percentage = data.storeVisits.percentage,
                                icon = Icons.Default.Groups,
                                color = LocalBoostOrange
                            )
                            StatCard(
                                modifier = Modifier.weight(1f),
                                title = data.avgRating.title,
                                value = data.avgRating.value,
                                percentage = data.avgRating.percentage,
                                icon = Icons.Default.Star,
                                color = Color(0xFFFFC107)
                            )
                        }
                    }

                    // Quick Actions
                    item {
                        Text(
                            "QUICK ACTIONS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            letterSpacing = 1.sp
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QuickActionItem(
                                modifier = Modifier.weight(1f),
                                title = "Boost Ad",
                                icon = Icons.Default.Campaign,
                                containerColor = LocalBoostOrange.copy(alpha = 0.1f),
                                contentColor = LocalBoostOrange,
                                onClick = { navController.navigate(Screen.CreateCampaign.route) }
                            )
                            QuickActionItem(
                                modifier = Modifier.weight(1f),
                                title = "Analytics",
                                icon = Icons.Default.Analytics,
                                containerColor = PrimaryBlue.copy(alpha = 0.1f),
                                contentColor = PrimaryBlue,
                                onClick = { navController.navigate(Screen.Analytics.route) }
                            )
                            QuickActionItem(
                                modifier = Modifier.weight(1f),
                                title = "Add Item",
                                icon = Icons.Default.Add,
                                containerColor = Color(0xFFE8F5E9),
                                contentColor = Color(0xFF4CAF50),
                                onClick = { /* Manage Inventory */ }
                            )
                        }
                    }

                    // Active Campaign
                    if (data.activeCampaign != null) {
                        item {
                            DashboardSectionHeader("Active Campaign")
                            ActiveCampaignCard(
                                title = data.activeCampaign.title,
                                status = data.activeCampaign.status,
                                reach = data.activeCampaign.reach,
                                daysLeft = data.activeCampaign.daysLeft
                            )
                        }
                    }

                    // Recent Reviews
                    if (data.recentReview != null) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DashboardSectionHeader("Recent Reviews")
                                Text("See All", color = PrimaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            ReviewCard(
                                name = data.recentReview.name,
                                comment = data.recentReview.comment,
                                rating = data.recentReview.rating
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    percentage: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                }
                Text(percentage, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            Text(title, fontSize = 12.sp, color = Color.Black)
        }
    }
}

@Composable
fun QuickActionItem(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(containerColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = contentColor)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Black)
    }
}

@Composable
fun DashboardSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun ActiveCampaignCard(title: String, status: String, reach: String, daysLeft: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4CAF50))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(status, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(reach, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Text(daysLeft, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun ReviewCard(name: String, comment: String, rating: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.LightGray.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text(name.take(1), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row {
                        repeat(rating) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(comment, fontSize = 13.sp, color = Color.Black)
            }
        }
    }
}
