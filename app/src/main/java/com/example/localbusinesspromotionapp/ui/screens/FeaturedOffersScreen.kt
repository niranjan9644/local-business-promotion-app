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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeaturedOffersScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Featured Offers", fontWeight = FontWeight.Black, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(NavyHeaderGradient)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
        ) {
            item {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Don't miss out",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextDarkGray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "The best deals and special offers hand-picked for you today.",
                        color = TextMutedGray,
                        fontSize = 14.sp
                    )
                }
            }

            val featuredItems = listOf(
                Business(id = "biz2", name = "Brew & Bloom Coffee", category = "Cafe · 20% OFF", icon = "☕", ratingAvg = 4.9, ratingCount = 142, address = "500m away"),
                Business(id = "biz42", name = "Fresh Mornings Market", category = "Grocery · BOGO", icon = "🥬", ratingAvg = 4.5, ratingCount = 110, address = "0.8km away"),
                Business(id = "biz31", name = "Style & Cut Salon", category = "Salon · 15% OFF", icon = "✂️", ratingAvg = 4.8, ratingCount = 76, address = "1.2km away"),
                Business(id = "biz1", name = "Pizzeria Roma", category = "Restaurant · Free Bread", icon = "🍕", ratingAvg = 4.6, ratingCount = 88, address = "0.7km away")
            )

            items(featuredItems) { business ->
                ReferenceBusinessRow(business = business, navController = navController)
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
