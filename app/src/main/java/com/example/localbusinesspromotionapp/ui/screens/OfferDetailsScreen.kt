package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostDarkBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.viewmodels.DealsViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.DealDetailsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferDetailsScreen(navController: NavController, viewModel: DealsViewModel = viewModel()) {
    val detailsState by viewModel.dealDetailsState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchDealDetails()
    }
    Scaffold(
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = null)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            when (val state = detailsState) {
                is DealDetailsState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize().padding(100.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LocalBoostOrange)
                    }
                }
                is DealDetailsState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("Error: ${state.message}", color = Color.Red)
                    }
                }
                is DealDetailsState.Success -> {
                    val deal = state.details
                    val mainColor = Color(android.graphics.Color.parseColor(deal.mainColorHex))
                    
                    // Header Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(LocalBoostDarkBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                color = mainColor,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    deal.type, 
                                    color = Color.White, 
                                    fontSize = 12.sp, 
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Text(deal.title, color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.Black)
                            Text(deal.subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                        }
                        
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }

                    Column(modifier = Modifier.padding(24.dp)) {
                        // Deal Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(deal.bigTitle, fontSize = 24.sp, fontWeight = FontWeight.Black, lineHeight = 28.sp)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(deal.description, color = Color.Gray, fontSize = 13.sp)
                                    }
                                    Text(deal.bigCode, color = mainColor, fontSize = 28.sp, fontWeight = FontWeight.Black)
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    deal.badges.forEach { badge ->
                                        BadgePill(badge.text, Color(android.graphics.Color.parseColor(badge.bgHex)), Color(android.graphics.Color.parseColor(badge.textHex)))
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(20.dp))
                                HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                                        Text(" Valid today only", color = Color.Gray, fontSize = 12.sp)
                                    }
                                    Text("Claim offer →", color = mainColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Store Info
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE1F5FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color(0xFF0288D1))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(deal.storeName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(deal.storeInfo, color = Color.Gray, fontSize = 12.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("★ ${deal.storeRating}", color = Color(0xFFFFA000), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(deal.storeStatus, color = Color(0xFF4CAF50), fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // Redeem Section
                        Surface(
                            color = mainColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("How to redeem", color = mainColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                deal.redeemSteps.forEach { step ->
                                    RedeemStep(step.num, step.title, step.description, mainColor)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // Stats
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Avg. saving", color = Color.Gray, fontSize = 12.sp)
                                Text(deal.avgSaving, fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color(0xFF1B5E20))
                                Text("per visit", color = Color.Gray, fontSize = 11.sp)
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Redeemed by", color = Color.Gray, fontSize = 12.sp)
                                Text("${deal.redeemedCount}", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color(0xFF1B5E20))
                                Text("people today", color = Color.Gray, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                        
                        // Terms
                        Text("TERMS & CONDITIONS", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        deal.terms.forEach { term ->
                            Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                Text("• ", color = Color.Gray)
                                Text(term, color = Color.Gray, fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = { },
                            modifier = Modifier.fillMaxWidth().height(64.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = mainColor),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text("Claim Free Item →", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun BadgePill(text: String, bg: Color, textColor: Color) {
    Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
        Text(text, color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}

@Composable
fun RedeemStep(num: Int, title: String, desc: String, color: Color = Color(0xFF4CAF50)) {
    Row(modifier = Modifier.padding(vertical = 8.dp)) {
        Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
            Text(num.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(desc, color = Color.Gray, fontSize = 12.sp, lineHeight = 16.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OfferDetailsScreenPreview() {
    val navController = rememberNavController()
    OfferDetailsScreen(navController)
}
