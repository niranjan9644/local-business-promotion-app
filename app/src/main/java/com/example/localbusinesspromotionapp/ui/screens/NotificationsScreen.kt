package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.MoreVert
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Mark all read */ }) {
                        Icon(Icons.Default.DoneAll, contentDescription = "Mark all read", tint = LocalBoostOrange)
                    }
                    IconButton(onClick = { /* More */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.Notifications.route)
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

            item { NotificationSectionHeader("TODAY") }
            item {
                NotificationItem(
                    icon = "⚡",
                    title = "Flash deal nearby!",
                    desc = "Brew & Bloom: 20% off all drinks for the next 2 hours.",
                    time = "9:30 AM",
                    isUnread = true,
                    iconBg = Color(0xFFFFF7ED)
                )
            }
            item {
                NotificationItem(
                    icon = "★",
                    title = "New review reply",
                    desc = "Pizzeria Roma replied to your review: \"Thanks for the kind words!\"",
                    time = "8:14 AM",
                    isUnread = true,
                    iconBg = Color(0xFFFEF9C3)
                )
            }
            item {
                NotificationItem(
                    icon = "📍",
                    title = "3 new spots near you",
                    desc = "A bookstore, a salon and a bakery just joined LocalBoost!",
                    time = "7:02 AM",
                    isUnread = false,
                    iconBg = Color(0xFFE0F2FE)
                )
            }

            item { NotificationSectionHeader("YESTERDAY") }
            item {
                NotificationItem(
                    icon = "🎉",
                    title = "Offer redeemed!",
                    desc = "You saved ₹120 using the Fresh Mornings BOGO deal.",
                    time = "6:45 PM",
                    isUnread = false,
                    iconBg = Color(0xFFF0FDF4)
                )
            }
            item {
                NotificationItem(
                    icon = "💬",
                    title = "The Salon is boosting",
                    desc = "Weekend special — 15% off all hair services this weekend.",
                    time = "2:10 PM",
                    isUnread = false,
                    iconBg = Color(0xFFF5F3FF)
                )
            }
            item {
                NotificationItem(
                    icon = "🛒",
                    title = "Fresh Mornings restocked",
                    desc = "Your saved store has new arrivals in the organic section.",
                    time = "11:00 AM",
                    isUnread = false,
                    iconBg = Color(0xFFECFDF5)
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun NotificationSectionHeader(text: String) {
    Text(
        text = text,
        color = Color.Gray,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
fun NotificationItem(icon: String, title: String, desc: String, time: String, isUnread: Boolean, iconBg: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isUnread) Color.White else Color.Transparent)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 20.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = title,
                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = if (isUnread) Color.Black else Color.DarkGray
                )
                Text(time, color = Color.Gray, fontSize = 11.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(
                    text = desc,
                    color = Color.Gray,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f),
                    lineHeight = 18.sp
                )
                if (isUnread) {
                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp, top = 4.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(LocalBoostOrange)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationsScreenPreview() {
    val navController = rememberNavController()
    NotificationsScreen(navController)
}
