package com.example.localbusinesspromotionapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange

@Composable
fun CustomerBottomNav(navController: NavController, currentRoute: String?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIcon(Icons.Default.Home, "Home", currentRoute == Screen.CustomerHome.route) {
                navController.navigate(Screen.CustomerHome.route) {
                    popUpTo(Screen.CustomerHome.route) { inclusive = true }
                }
            }
            NavIcon(Icons.Default.Search, "Explore", currentRoute == Screen.ExploreMap.route) {
                navController.navigate(Screen.ExploreMap.route)
            }
            
            // Central Boost Button Spacer
            Spacer(modifier = Modifier.width(56.dp))
            
            NavIcon(Icons.Default.PersonOutline, "Profile", currentRoute == Screen.Profile.route) {
                navController.navigate(Screen.Profile.route)
            }
            NavIcon(Icons.Default.GridView, "More", currentRoute == Screen.AppDirectory.route) {
                navController.navigate(Screen.AppDirectory.route)
            }
        }
        
        // Boost Floating Button (Customer side center button)
        FloatingActionButton(
            onClick = { navController.navigate(Screen.CreateCampaign.route) },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-30).dp)
                .size(64.dp),
            shape = CircleShape,
            containerColor = LocalBoostOrange,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.FlashOn, contentDescription = "Boost")
                Text("Boost", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun BusinessBottomNav(navController: NavController, currentRoute: String?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavIcon(Icons.Default.Home, "Home", currentRoute == Screen.BusinessDashboard.route) {
                navController.navigate(Screen.BusinessDashboard.route) {
                    popUpTo(Screen.BusinessDashboard.route) { inclusive = true }
                }
            }
            NavIcon(Icons.Default.Search, "Explore", currentRoute == Screen.ExploreMap.route) {
                navController.navigate(Screen.ExploreMap.route)
            }
            
            // Central Add Button
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LocalBoostOrange)
                    .clickable { navController.navigate(Screen.CreateCampaign.route) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            
            NavIcon(Icons.Default.Person, "Profile", currentRoute == Screen.Profile.route) {
                navController.navigate(Screen.Profile.route)
            }
            NavIcon(Icons.Default.GridView, "More", currentRoute == Screen.AppDirectory.route) {
                navController.navigate(Screen.AppDirectory.route)
            }
        }
    }
}
