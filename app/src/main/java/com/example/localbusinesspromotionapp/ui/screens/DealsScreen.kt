package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.CircularProgressIndicator
import com.example.localbusinesspromotionapp.ui.viewmodels.DealsViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.DealsState
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CategoryPill
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav

private val LocalBoostOrange = Color(0xFFFF5733)
private val LocalBoostHeaderBg = Color(0xFFFDF2F0)
private val LocalBoostBg = Color(0xFFF9F7F2)
private val LocalBoostDarkBg = Color(0xFF141414)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealsScreen(navController: NavController, viewModel: DealsViewModel = viewModel()) {
    val dealsState by viewModel.dealsState.collectAsState()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Deals", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { /* Search */ }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LocalBoostDarkBg,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.Deals.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
        ) {
            // Hero Section (Simplified since we have a TopAppBar)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LocalBoostDarkBg)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text("14 offers active near you", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
            }

            Column(modifier = Modifier.padding(20.dp)) {
                // Category Filters
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listOf("All", "Food", "Beauty", "Grocery", "Health")) { cat ->
                        CategoryPill(name = cat, isSelected = cat == "All")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                when (val state = dealsState) {
                    is DealsState.Loading -> {
                        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.5f), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                    is DealsState.Error -> {
                        Text("Error: ${state.message}", color = Color.Red, modifier = Modifier.padding(16.dp))
                    }
                    is DealsState.Success -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(state.deals) { deal ->
                                DealCard(
                                    name = deal.storeName,
                                    info = deal.storeInfo,
                                    deal = deal.dealString,
                                    badge = deal.badge,
                                    sideColor = Color(android.graphics.Color.parseColor(deal.colorHex)),
                                    expiresAt = deal.expiresAt,
                                    navController = navController
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DealCard(name: String, info: String, deal: String, badge: String, sideColor: Color, expiresAt: String, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate(Screen.OfferDetails.route) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(modifier = Modifier.width(6.dp).fillMaxHeight().background(sideColor))
            Column(modifier = Modifier.padding(16.dp).weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(info, color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = sideColor.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = sideColor, modifier = Modifier.size(10.dp))
                        Text(text = " $badge", color = sideColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Text(" $expiresAt", color = Color.Gray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("Get offer →", color = LocalBoostOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier.padding(16.dp).fillMaxHeight(),
                contentAlignment = Alignment.TopEnd
            ) {
                Text(
                    text = deal, 
                    fontSize = 36.sp, 
                    fontWeight = FontWeight.Black, 
                    color = sideColor,
                    style = LocalTextStyle.current.copy(letterSpacing = (-1).sp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DealsScreenPreview() {
    val navController = rememberNavController()
    DealsScreen(navController)
}
