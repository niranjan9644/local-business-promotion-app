package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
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
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DigitalGiftCardScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Digital Gift Cards", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(24.dp)) {
            Text("Send a gift to someone special", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(24.dp))
            Card(modifier = Modifier.fillMaxWidth().height(200.dp), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = LocalBoostOrange)) {
                Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                    Text("Local|Boost", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.TopStart))
                    Text("₹500", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black, modifier = Modifier.align(Alignment.BottomEnd))
                    Text("GIFT CARD", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomStart))
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            OutlinedTextField(value = "", onValueChange = {}, label = { Text("Recipient Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange), shape = RoundedCornerShape(16.dp)) {
                Text("Buy & Send Gift Card", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Cart", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(listOf(
                CartItemData("Caffe Latte", "Brew & Bloom", "₹220", 2),
                CartItemData("Margherita Pizza", "Pizzeria Roma", "₹450", 1)
            )) { item ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Bold)
                            Text(item.shop, fontSize = 12.sp, color = Color.Gray)
                            Text(item.price, color = LocalBoostOrange, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {}) { Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = Color.Gray) }
                            Text("${item.quantity}", fontWeight = FontWeight.Bold)
                            IconButton(onClick = {}) { Icon(Icons.Default.Add, contentDescription = "Increase", tint = LocalBoostOrange) }
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", color = Color.Gray)
                            Text("₹890.00", fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("GST (5%)", color = Color.Gray)
                            Text("₹44.50", fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total", fontWeight = FontWeight.Black)
                            Text("₹934.50", fontWeight = FontWeight.Black, color = LocalBoostOrange, fontSize = 18.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange), shape = RoundedCornerShape(16.dp)) {
                    Text("Proceed to Checkout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

data class CartItemData(val name: String, val shop: String, val price: String, val quantity: Int)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderHistoryScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order History", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(listOf(
                OrderData("#LB-98231", "12 May, 2024", "₹450.00", "Delivered"),
                OrderData("#LB-98210", "10 May, 2024", "₹220.00", "Delivered"),
                OrderData("#LB-98189", "05 May, 2024", "₹1,250.00", "Cancelled")
            )) { order ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(order.id, fontWeight = FontWeight.Bold)
                            Text(order.status, color = if(order.status == "Delivered") Color(0xFF10B981) else Color.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Text(order.date, fontSize = 12.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(order.amount, fontWeight = FontWeight.Black, color = LocalBoostOrange)
                    }
                }
            }
        }
    }
}

data class OrderData(val id: String, val date: String, val amount: String, val status: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment Methods", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(24.dp)) {
            Text("Saved Methods", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("💳", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("HDFC Bank **** 4291", fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    IconButton(onClick = {}) { Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Gray) }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("📱", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("arjun.kumar@okaxis", fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                    IconButton(onClick = {}) { Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Gray) }
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange), shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add New Payment Method", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun QRScannerScreen(navController: NavController) {
    Scaffold(
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(280.dp).border(4.dp, LocalBoostOrange, RoundedCornerShape(24.dp)))
                Spacer(modifier = Modifier.height(40.dp))
                Text("Position QR code within frame", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Scan at the shop to redeem your offer", color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(48.dp))
                IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.size(64.dp).background(Color.White.copy(alpha = 0.1f), CircleShape)) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
            }
        }
    }
}
