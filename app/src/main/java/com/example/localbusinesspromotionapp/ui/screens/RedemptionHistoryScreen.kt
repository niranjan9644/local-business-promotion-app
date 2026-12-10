package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.CardBorder
import com.example.localbusinesspromotionapp.ui.theme.CardWhite
import com.example.localbusinesspromotionapp.ui.theme.CyberEmerald
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RedemptionHistoryScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Redemption History", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = com.example.localbusinesspromotionapp.ui.theme.NavyGradientStart)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyHeaderGradient)
                    .padding(20.dp)
            ) {
                Text("SAVINGS LOG", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text("Past Redemptions", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            RedemptionLogCard(store = "Brew & Bloom Coffee", offer = "20% OFF Artisan Coffee", saved = "₹80", date = "July 27, 2026")
            RedemptionLogCard(store = "Pizzeria Roma", offer = "Buy 1 Medium Pizza Get 1 Free", saved = "₹350", date = "July 24, 2026")
            RedemptionLogCard(store = "Style & Cut Salon", offer = "₹150 OFF Hair Styling", saved = "₹150", date = "July 20, 2026")
            RedemptionLogCard(store = "Organic Market", offer = "15% OFF Grocery Order", saved = "₹220", date = "July 15, 2026")

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                border = BorderStroke(1.dp, Color(0xFFBFDBFE))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("TOTAL SAVED THIS MONTH", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E40AF))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("₹1,240", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color(0xFF1E3A8A))
                    Text("Across 14 redeemed local coupons", fontSize = 12.sp, color = Color(0xFF3B82F6))
                }
            }
        }
    }
}

@Composable
private fun RedemptionLogCard(store: String, offer: String, saved: String, date: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(store, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDarkGray)
                Text(offer, fontSize = 12.sp, color = TextMutedGray, modifier = Modifier.padding(vertical = 2.dp))
                Text(date, fontSize = 11.sp, color = TextMutedGray)
            }
            Text("+$saved", fontWeight = FontWeight.Black, fontSize = 16.sp, color = CyberEmerald)
        }
    }
}
