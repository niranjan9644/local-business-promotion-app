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
fun CafesScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cafes & Coffee", fontWeight = FontWeight.Bold) },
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
                        "Your daily brew",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Discover the best coffee spots and relaxing cafes.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            val cafeItems = listOf(
                NearbyItem("Brew & Bloom", "Artisan Coffee • 500m", 4.9, "☕"),
                NearbyItem("The Daily Grind", "Espresso Bar • 1.2km", 4.7, "☕"),
                NearbyItem("Morning Glory", "Cafe & Breakfast • 2.0km", 4.6, "🥐"),
                NearbyItem("Matcha Magic", "Specialty Teas • 1.5km", 4.8, "🍵"),
                NearbyItem("Bean & Leaf", "Coffee Roasters • 3.2km", 4.5, "☕")
            )

            items(cafeItems) { item ->
                NearbyRow(item = item, navController = navController)
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
