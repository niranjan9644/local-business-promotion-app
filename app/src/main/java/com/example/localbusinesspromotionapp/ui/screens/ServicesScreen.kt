package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Local Services", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LocalBoostBg,
                    titleContentColor = Color.Black
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
        ) {
            item {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Trusted professionals",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Find top-rated services for your everyday needs.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            val serviceItems = listOf(
                NearbyItem("Style Studio", "Hair & Beauty Salon • 1.2km", 4.8, "✂️"),
                NearbyItem("QuickFix Mechanics", "Auto Repair & Service • 3.5km", 4.7, "🔧"),
                NearbyItem("Sparkle Clean", "Home Cleaning Services • 2.0km", 4.9, "✨"),
                NearbyItem("Reliable Plumbers", "24/7 Plumbing • 1.8km", 4.6, "🚰"),
                NearbyItem("Tech Guru", "Computer & Phone Repair • 0.5km", 4.5, "💻")
            )

            items(serviceItems) { item ->
                NearbyRow(item = item, navController = navController)
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
