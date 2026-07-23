package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoyaltyCardsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Loyalty Cards", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Scan at the counter to get your next punch!", color = Color.Gray, fontSize = 14.sp)
            }
            items(listOf(
                LoyaltyCardData("Brew & Bloom", 7, 10, "☕"),
                LoyaltyCardData("Pizzeria Roma", 4, 8, "🍕"),
                LoyaltyCardData("The Salon", 9, 10, "💇‍♀️"),
                LoyaltyCardData("Fresh Mornings", 2, 5, "🥦")
            )) { data ->
                LoyaltyCardItem(data)
            }
        }
    }
}

data class LoyaltyCardData(val shop: String, val current: Int, val total: Int, val icon: String)

@Composable
fun LoyaltyCardItem(data: LoyaltyCardData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(data.icon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(data.shop, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("${data.current} / ${data.total} punches", color = Color.Gray, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                repeat(data.total) { index ->
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = if (index < data.current) LocalBoostOrange else Color.LightGray.copy(alpha = 0.5f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            if (data.current == data.total - 1) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = LocalBoostOrange.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        "One more to go for a free reward!",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        color = LocalBoostOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RewardsCatalogScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rewards Catalog", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp)) {
            Text("Redeem your hard-earned points!", fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(20.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(listOf(
                    RewardItem("Free Coffee", "Brew & Bloom", 500),
                    RewardItem("15% Off Total", "The Salon", 800),
                    RewardItem("Free Topping", "Pizzeria Roma", 200),
                    RewardItem("Store Credit ₹100", "Fresh Mornings", 1000)
                )) { item ->
                    RewardCard(item)
                }
            }
        }
    }
}

data class RewardItem(val title: String, val shop: String, val points: Int)

@Composable
fun RewardCard(item: RewardItem) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(item.shop, color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text("${item.points} pts", color = LocalBoostOrange, fontWeight = FontWeight.Black, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(36.dp),
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Redeem", fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PointHistoryScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Point History", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = LocalBoostOrange),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TOTAL POINTS", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("2,450", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            item { Text("Recent Transactions", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp)) }
            items(listOf(
                Transaction("Brew & Bloom", "+50 pts", "Today", true),
                Transaction("The Salon", "+120 pts", "Yesterday", true),
                Transaction("Pizzeria Roma", "-200 pts", "2 days ago", false),
                Transaction("Fresh Mornings", "+30 pts", "3 days ago", true)
            )) { tx ->
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(12.dp)).padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(tx.shop, fontWeight = FontWeight.Bold)
                        Text(tx.date, color = Color.Gray, fontSize = 12.sp)
                    }
                    Text(tx.amount, color = if (tx.isAdd) Color(0xFF10B981) else Color.Red, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

data class Transaction(val shop: String, val amount: String, val date: String, val isAdd: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferralProgramScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Refer & Earn", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(120.dp).background(LocalBoostOrange.copy(alpha = 0.1f), RoundedCornerShape(40.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("🎁", fontSize = 64.sp)
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text("Invite Friends", fontSize = 28.sp, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Earn 100 points for every friend who joins LocalBoost and makes their first purchase!",
                color = Color.Gray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(40.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("BOOST-REF-2024", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, color = LocalBoostOrange)
                    Text("COPY", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Black, modifier = Modifier.clickable { })
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {},
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Share Invite Link", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
