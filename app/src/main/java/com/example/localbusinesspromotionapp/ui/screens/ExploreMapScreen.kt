package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange

data class MapListItemData(
    val title: String, 
    val category: String, 
    val desc: String, 
    val rating: Double, 
    val icon: String, 
    val badge: String?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreMapScreen(navController: NavController) {
    var selectedCategory by remember { mutableStateOf("All") }

    Scaffold(
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.ExploreMap.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
        ) {
            Box(modifier = Modifier.weight(1.1f)) {
                // Map Area with Grid
                MapGridBackground()
                
                // Map Pins
                MapPinDot(Modifier.align(Alignment.Center).offset(x = (-100).dp, y = (-80).dp))
                MapPinDot(Modifier.align(Alignment.Center).offset(x = 100.dp, y = (-40).dp))
                MapPinDot(Modifier.align(Alignment.Center).offset(x = 20.dp, y = (-120).dp), isHighlighted = true)
                MapPinDot(Modifier.align(Alignment.Center).offset(x = 0.dp, y = 20.dp), isCurrent = true)
                MapPinDot(Modifier.align(Alignment.Center).offset(x = (-80).dp, y = 80.dp))
                MapPinDot(Modifier.align(Alignment.Center).offset(x = 120.dp, y = 40.dp))

                // Floating Map Detail Card
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 80.dp)
                        .width(260.dp)
                        .shadow(8.dp, RoundedCornerShape(20.dp))
                        .background(Color.White, RoundedCornerShape(20.dp))
                        .clickable { navController.navigate(Screen.OfferDetails.route) }
                        .padding(16.dp)
                ) {
                    Column {
                        Text("Brew & Bloom Coffee", fontWeight = FontWeight.Black, fontSize = 15.sp)
                        Text("500m • Open now", color = Color.Gray, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("★ 4.9", color = Color(0xFFFFA000), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(color = Color(0xFFFFF3F0), shape = RoundedCornerShape(4.dp)) {
                                Text("20% off", color = LocalBoostOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }
                    }
                }

                // Search Bar in Map
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier
                        .weight(1f)
                        .clickable { navController.navigate(Screen.SearchResults.route) }) {
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            modifier = Modifier.fillMaxWidth(),
                            enabled = false,
                            placeholder = { Text("Search this area", color = Color.Gray) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledContainerColor = Color.White,
                                disabledBorderColor = Color.LightGray.copy(alpha = 0.5f)
                            ),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { navController.navigate(Screen.Categories.route) },
                        colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp)
                    ) {
                        Text("Filter", fontWeight = FontWeight.Bold)
                    }
                }

                // Map controls
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FloatingActionButton(
                        onClick = { },
                        modifier = Modifier.size(44.dp),
                        containerColor = Color.White,
                        contentColor = Color.Black,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                    FloatingActionButton(
                        onClick = { },
                        modifier = Modifier.size(44.dp),
                        containerColor = Color.White,
                        contentColor = LocalBoostOrange,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.NearMe, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Bottom List Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
                    .padding(top = 20.dp)
            ) {
                // Category Pills
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    items(listOf("All", "Cafes", "Food", "Shops", "Beauty")) { cat ->
                        CategoryPillSmall(
                            label = cat, 
                            isSelected = cat == selectedCategory,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }

                val allItems = listOf(
                    MapListItemData("Brew & Bloom Coffee", "Cafes", "500m • Open now", 4.9, "☕", "20% off"),
                    MapListItemData("Chai & Co.", "Cafes", "0.6km • Open", 4.7, "🍵", "New"),
                    MapListItemData("Fresh Mornings", "Food", "0.8km • Open", 4.5, "🛒", "BOGO active"),
                    MapListItemData("The Salon", "Beauty", "1.2km • Open", 4.7, "💇‍♀️", "15% off"),
                    MapListItemData("Petal Bakery", "Food", "1.3km • Open", 4.8, "🧁", null),
                    MapListItemData("Urban Threads", "Shops", "2.1km • Open", 4.4, "👗", null)
                )
                
                val filteredItems = if (selectedCategory == "All") allItems else allItems.filter { it.category == selectedCategory }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${filteredItems.size} spots nearby", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Sort: Distance", color = LocalBoostOrange, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn {
                    items(filteredItems) { item ->
                        MapListItem(item.title, "${item.category} • ${item.desc}", item.rating, item.icon, item.badge, navController)
                    }
                }
            }
        }
    }
}

@Composable
fun MapGridBackground() {
    Canvas(modifier = Modifier.fillMaxSize().background(Color(0xFFE8F5E9).copy(alpha = 0.6f))) {
        val step = 40.dp.toPx()
        for (x in 0..(size.width / step).toInt()) {
            drawLine(Color.LightGray.copy(alpha = 0.2f), Offset(x * step, 0f), Offset(x * step, size.height), strokeWidth = 1f)
        }
        for (y in 0..(size.height / step).toInt()) {
            drawLine(Color.LightGray.copy(alpha = 0.2f), Offset(0f, y * step), Offset(size.width, y * step), strokeWidth = 1f)
        }
    }
}

@Composable
fun MapPinDot(modifier: Modifier, isCurrent: Boolean = false, isHighlighted: Boolean = false) {
    Box(
        modifier = modifier
            .size(if (isCurrent) 20.dp else 12.dp)
            .clip(CircleShape)
            .background(if (isCurrent) LocalBoostOrange else if (isHighlighted) Color.White else Color.Black.copy(alpha = 0.4f))
            .border(2.dp, if (isHighlighted) LocalBoostOrange else Color.White, CircleShape)
    )
}

@Composable
fun CategoryPillSmall(label: String, isSelected: Boolean, onClick: () -> Unit = {}) {
    Surface(
        color = if (isSelected) LocalBoostOrange else Color.White,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .clickable { onClick() }
            .border(1.dp, if (isSelected) Color.Transparent else Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) Color.White else Color.Black
        )
    }
}

@Composable
fun MapListItem(title: String, desc: String, rating: Double, icon: String, badge: String?, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate(Screen.OfferDetails.route) }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            Text(icon, fontSize = 24.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Black, fontSize = 15.sp)
            Text(desc, color = Color.Gray, fontSize = 12.sp)
            if (badge != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (badge.contains("off") || badge.contains("BOGO")) {
                        Icon(Icons.Default.FlashOn, contentDescription = null, tint = LocalBoostOrange, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(badge, color = LocalBoostOrange, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    } else {
                        Text(badge, color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("★ $rating", color = Color(0xFFFFA000), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("${(rating * 100).toInt()}m", color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExploreMapScreenPreview() {
    val navController = rememberNavController()
    ExploreMapScreen(navController)
}
