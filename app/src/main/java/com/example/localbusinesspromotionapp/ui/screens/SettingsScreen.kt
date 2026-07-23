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
import androidx.compose.runtime.*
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, profileViewModel: com.example.localbusinesspromotionapp.ui.viewmodels.ProfileViewModel = viewModel()) {
    val profileState by profileViewModel.profileState.collectAsState()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Settings", fontSize = 28.sp, fontWeight = FontWeight.Black)

                Spacer(modifier = Modifier.height(24.dp))

                // Profile Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (profileState is com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState.Success) {
                            val profile = (profileState as com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState.Success).profile
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(LocalBoostOrange),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(profile.initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${profile.firstName} ${profile.lastName}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("${profile.city} • ${profile.email}", color = Color.Gray, fontSize = 13.sp)
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.LightGray),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Loading...", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Please wait", color = Color.Gray, fontSize = 13.sp)
                            }
                        }
                        Button(
                            onClick = { navController.navigate(Screen.EditProfile.route) },
                            colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange.copy(alpha = 0.05f), contentColor = LocalBoostOrange),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Text("Edit", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                SectionTitle("PREFERENCES")
                SettingsSwitchItem(Icons.Default.NotificationsNone, "Push Notifications", true)
                SettingsSwitchItem(Icons.Default.LocationOn, "Location Access", true)
                SettingsSwitchItem(Icons.Default.FlashOn, "Nearby Deal Alerts", true)
                SettingsSwitchItem(Icons.Default.WbSunny, "Dark Mode", false)

                Spacer(modifier = Modifier.height(24.dp))

                SectionTitle("ACCOUNT")
                SettingsLinkItem(Icons.Default.Lock, "Change Password") {
                    navController.navigate(Screen.ChangePassword.route)
                }
                SettingsLinkItem(Icons.Default.Email, "Email Address") {
                    navController.navigate(Screen.ChangeEmail.route)
                }
                SettingsLinkItem(Icons.Default.Security, "Privacy & Data") { }

                Spacer(modifier = Modifier.height(24.dp))

                SectionTitle("SUPPORT")
                SettingsLinkItem(Icons.Default.ChatBubbleOutline, "Contact Support") { }
                SettingsLinkItem(Icons.Default.HelpOutline, "FAQ") { }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { 
                            navController.navigate(Screen.Auth.route) {
                                popUpTo(0)
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = LocalBoostOrange)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Sign Out", color = LocalBoostOrange, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        color = Color.Gray,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(vertical = 12.dp)
    )
}

@Composable
fun SettingsSwitchItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, initialValue: Boolean) {
    var checked by remember { mutableStateOf(initialValue) }
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.Black.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, modifier = Modifier.weight(1f), color = Color.Black.copy(alpha = 0.8f))
        Switch(
            checked = checked,
            onCheckedChange = { checked = it },
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = LocalBoostOrange)
        )
    }
}

@Composable
fun SettingsLinkItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(56.dp).clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.Black.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, modifier = Modifier.weight(1f), color = Color.Black.copy(alpha = 0.8f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    val navController = rememberNavController()
    SettingsScreen(navController)
}
