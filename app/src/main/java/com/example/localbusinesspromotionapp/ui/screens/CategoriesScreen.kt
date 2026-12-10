package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.localbusinesspromotionapp.ui.theme.CharcoalObsidian
import com.example.localbusinesspromotionapp.ui.theme.CyberEmerald
import com.example.localbusinesspromotionapp.ui.theme.DeepObsidian
import com.example.localbusinesspromotionapp.ui.theme.ElectricEmber
import com.example.localbusinesspromotionapp.ui.theme.FrostedCardBorder
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostHeaderBg
import com.example.localbusinesspromotionapp.ui.theme.PureWhite
import com.example.localbusinesspromotionapp.ui.theme.SlateGray
import com.example.localbusinesspromotionapp.ui.theme.WarmCreamBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(navController: NavController) {
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf(
        CategoryItem("Cafes & Coffee", "42 nearby", "☕", Screen.Cafes.route),
        CategoryItem("Food & Dining", "88 nearby", "🍕", Screen.Food.route),
        CategoryItem("Grocery & Stores", "31 nearby", "🛒", Screen.Shops.route),
        CategoryItem("Beauty & Salons", "26 nearby", "✂️", Screen.Services.route),
        CategoryItem("Health & Pharmacy", "18 nearby", "🏥", Screen.Services.route),
        CategoryItem("Books & Stationery", "9 nearby", "📚", Screen.Shops.route),
        CategoryItem("Fitness & Gyms", "14 nearby", "🏋️‍♂️", Screen.Services.route),
        CategoryItem("Repair & Services", "22 nearby", "🔧", Screen.Services.route)
    )

    Scaffold(
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.Categories.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WarmCreamBg)
                .padding(padding)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Browse Categories",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = CharcoalObsidian
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search in categories...", color = SlateGray.copy(alpha = 0.5f)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = SlateGray) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CharcoalObsidian,
                        unfocusedTextColor = CharcoalObsidian,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        unfocusedBorderColor = FrostedCardBorder,
                        focusedBorderColor = ElectricEmber
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                val filtered = if (searchQuery.isBlank()) categories else categories.filter { it.title.contains(searchQuery, ignoreCase = true) }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filtered) { cat ->
                        CategoryCard(item = cat, onClick = { navController.navigate(cat.route) })
                    }
                }
            }
        }
    }
}

data class CategoryItem(val title: String, val count: String, val icon: String, val route: String = Screen.CustomerHome.route)

@Composable
fun CategoryCard(item: CategoryItem, onClick: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.dp, FrostedCardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LocalBoostHeaderBg),
                contentAlignment = Alignment.Center
            ) {
                Text(item.icon, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = CharcoalObsidian)
            Text(item.count, color = SlateGray, fontSize = 12.sp)
        }
    }
}
