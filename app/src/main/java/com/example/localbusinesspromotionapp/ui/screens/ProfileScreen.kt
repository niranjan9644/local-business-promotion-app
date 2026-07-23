package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.localbusinesspromotionapp.navigation.Screen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, viewModel: ProfileViewModel = viewModel()) {
    val profileState by viewModel.profileState.collectAsState()
    Scaffold(
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.Profile.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Info
                when (val state = profileState) {
                    is ProfileState.Loading -> {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                    is ProfileState.Error -> {
                        Text("Error: ${state.message}", color = Color.Red, modifier = Modifier.padding(vertical = 40.dp))
                    }
                    is ProfileState.Success -> {
                        val profile = state.profile
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(LocalBoostOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(profile.initials, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("${profile.firstName} ${profile.lastName}", fontSize = 28.sp, fontWeight = FontWeight.Black)
                        Text("${profile.email} • ${profile.city}", color = Color.Gray, fontSize = 14.sp)

                        Spacer(modifier = Modifier.height(32.dp))

                        // Stats
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem(profile.stats.savedCount.toString(), "Saved")
                            VerticalDivider(modifier = Modifier.width(1.dp).height(40.dp).align(Alignment.CenterVertically), color = Color.LightGray.copy(alpha = 0.3f))
                            StatItem(profile.stats.reviewsCount.toString(), "Reviews")
                            VerticalDivider(modifier = Modifier.width(1.dp).height(40.dp).align(Alignment.CenterVertically), color = Color.LightGray.copy(alpha = 0.3f))
                            StatItem(profile.stats.offersCount.toString(), "Offers")
                        }
                    }
                    else -> {}
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Options
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileMenuItem(Icons.Default.PersonOutline, "Edit Profile") { 
                        navController.navigate(Screen.EditProfile.route)
                    }
                    ProfileMenuItem(Icons.Default.Settings, "Settings") {
                        navController.navigate(Screen.Settings.route)
                    }
                    ProfileMenuItem(Icons.Default.GridView, "App Directory (All Screens)") {
                        navController.navigate(Screen.AppDirectory.route)
                    }
                    ProfileMenuItem(Icons.Default.NotificationsNone, "Notifications") {
                        navController.navigate(Screen.Notifications.route)
                    }
                    ProfileMenuItem(Icons.Default.FavoriteBorder, "Saved Places") {
                        navController.navigate(Screen.Saved.route)
                    }
                    ProfileMenuItem(Icons.Default.LocationOn, "Location Settings") { }
                    ProfileMenuItem(Icons.Default.FlashOn, "Register a Business") {
                        navController.navigate(Screen.BusinessDashboard.route)
                    }
                    ProfileMenuItem(Icons.Default.HelpOutline, "Help & Support") { }
                    ProfileMenuItem(Icons.AutoMirrored.Filled.Logout, "Sign Out", isDestructive = true) { 
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Black, color = LocalBoostOrange)
        Text(label, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ProfileMenuItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, isDestructive: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon, 
            contentDescription = null, 
            tint = if (isDestructive) LocalBoostOrange else Color.Black.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label, 
            modifier = Modifier.weight(1f),
            color = if (isDestructive) LocalBoostOrange else Color.Black.copy(alpha = 0.8f),
            fontWeight = if (isDestructive) FontWeight.Bold else FontWeight.Medium
        )
        if (!isDestructive) {
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    val navController = rememberNavController()
    ProfileScreen(navController)
}
