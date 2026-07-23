package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Food & Dining", fontWeight = FontWeight.Bold) },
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
                        "Delicious spots nearby",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Find the best restaurants, cafes, and bakeries in your area.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            val foodItems = listOf(
                NearbyItem("Pizzeria Roma", "Authentic Italian Pizza • 0.7km", 4.6, "🍕"),
                NearbyItem("Brew & Bloom Coffee", "Artisan Coffee & Pastries • 500m", 4.9, "☕"),
                NearbyItem("Petal Bakery", "Fresh Cakes & Bread • 1.3km", 4.8, "🧁"),
                NearbyItem("Sushi Master", "Japanese Cuisine • 1.5km", 4.7, "🍣"),
                NearbyItem("Burger Joint", "Gourmet Burgers • 2.1km", 4.5, "🍔"),
                NearbyItem("Taco Fiesta", "Mexican Street Food • 0.9km", 4.4, "🌮")
            )

            items(foodItems) { item ->
                NearbyRow(item = item, navController = navController)
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
