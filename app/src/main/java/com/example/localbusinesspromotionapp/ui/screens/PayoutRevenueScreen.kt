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
import androidx.compose.runtime.Composable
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.BillingViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.BillingState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayoutRevenueScreen(navController: NavController, viewModel: BillingViewModel = viewModel()) {
    val billingState by viewModel.billingState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payout & Revenue", fontWeight = FontWeight.Bold, color = Color.White) },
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
                Text("REVENUE DASHBOARD", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text("Earnings Summary", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (val state = billingState) {
                is BillingState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryOrange)
                    }
                }
                is BillingState.Error -> {
                    Text("Error loading data: ${state.message}", color = Color.Red, modifier = Modifier.padding(20.dp))
                }
                is BillingState.Success -> {
                    val billingData = state.data
                    
                    // Premium Gradient Balance Card
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)), // Deep slate
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("TOTAL REVENUE MTD", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.LightGray.copy(alpha = 0.7f), letterSpacing = 1.2.sp)
                                Surface(
                                    color = Color(0xFF10B981).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("LIVE SYNC", color = Color(0xFF10B981), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(billingData.balance, fontSize = 38.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text("Next Payout: August 31, 2026", fontSize = 13.sp, color = Color.LightGray, modifier = Modifier.padding(top = 4.dp))
                            
                            Spacer(modifier = Modifier.height(18.dp))
                            
                            // Threshold progress
                            val rawVal = billingData.balance.replace("₹", "").replace(".00", "").replace(",", "").toDoubleOrNull() ?: 0.0
                            val thresholdLimit = 20000.0
                            val progressFraction = (rawVal / thresholdLimit).coerceIn(0.0, 1.0).toFloat()
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Payout Threshold Progress", fontSize = 12.sp, color = Color.LightGray)
                                Text("${(progressFraction * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange,
                                trackColor = Color.White.copy(alpha = 0.1f),
                                strokeCap = StrokeCap.Round
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // Setup checklist
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Verified Bank Account Linked", fontSize = 11.sp, color = Color.LightGray)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("RECENT PAYOUT HISTORY", fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextMutedGray, modifier = Modifier.padding(horizontal = 20.dp))
                    Spacer(modifier = Modifier.height(8.dp))

                    val rawVal = billingData.balance.replace("₹", "").replace(".00", "").replace(",", "").toDoubleOrNull() ?: 0.0
                    if (rawVal > 0) {
                        val portion1 = (rawVal * 0.45).toInt()
                        val portion2 = (rawVal * 0.35).toInt()
                        val portion3 = (rawVal * 0.20).toInt()
                        PayoutRow(date = "August 15, 2026", amount = "₹$portion1", status = "COMPLETED")
                        PayoutRow(date = "July 31, 2026", amount = "₹$portion2", status = "COMPLETED")
                        PayoutRow(date = "July 15, 2026", amount = "₹$portion3", status = "COMPLETED")
                    } else {
                        PayoutRow(date = "August 15, 2026", amount = "₹6,400", status = "COMPLETED")
                        PayoutRow(date = "July 31, 2026", amount = "₹5,200", status = "COMPLETED")
                        PayoutRow(date = "July 15, 2026", amount = "₹3,200", status = "COMPLETED")
                    }
                }
            }
        }
    }
}

@Composable
private fun PayoutRow(date: String, amount: String, status: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange.copy(alpha = 0.1f),
                    shape = CircleShape,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(date, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDarkGray)
                    Text("Direct Deposit", fontSize = 11.sp, color = TextMutedGray)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(amount, fontWeight = FontWeight.Black, fontSize = 16.sp, color = TextDarkGray)
                Surface(
                    color = CyberEmerald.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(status, fontSize = 9.sp, color = CyberEmerald, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
        }
    }
}
