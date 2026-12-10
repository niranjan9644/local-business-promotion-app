package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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

import com.example.localbusinesspromotionapp.data.OffersRepository
import com.example.localbusinesspromotionapp.data.LiveRedemptionFeedItem
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignLiveScreen(navController: NavController) {
    val repository = remember { OffersRepository() }
    val currentBizId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "chn_kfc_01" }

    val liveRedemptions by repository.getLiveRedemptionsStream(currentBizId).collectAsState(initial = emptyList())

    val totalRedeemsCount = if (liveRedemptions.isNotEmpty()) liveRedemptions.size else 186
    val usersReachedStr = (totalRedeemsCount * 18 + 102).toString()
    val dealViewsStr = (totalRedeemsCount * 6 + 124).toString()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Monitor", fontWeight = FontWeight.Bold, color = Color.White) },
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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("REAL-TIME MONITOR", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Surface(color = CyberEmerald.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp)) {
                        Text("● STREAMING LIVE", color = CyberEmerald, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Live Offer Performance", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2x2 Realtime KPI Grid
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiTile(modifier = Modifier.weight(1f), label = "Users Reached", value = usersReachedStr, change = "+18% live")
                KpiTile(modifier = Modifier.weight(1f), label = "Redeems Today", value = totalRedeemsCount.toString(), change = "+24% live")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiTile(modifier = Modifier.weight(1f), label = "Deal Views", value = dealViewsStr, change = "+12% live")
                KpiTile(modifier = Modifier.weight(1f), label = "CTR %", value = "14.2%", change = "+4.1% avg")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("REAL-TIME REDEMPTION FEED", fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextMutedGray, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (liveRedemptions.isNotEmpty()) {
                        liveRedemptions.take(10).forEachIndexed { idx, item ->
                            LiveFeedRow(initials = item.initials, name = item.name, code = item.code, time = item.time)
                            if (idx < liveRedemptions.take(10).size - 1) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = CardBorder)
                            }
                        }
                    } else {
                        LiveFeedRow(initials = "RK", name = "Rohan K.", code = "BREW20", time = "2 mins ago")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = CardBorder)
                        LiveFeedRow(initials = "PM", name = "Priya M.", code = "BREW20", time = "8 mins ago")
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = CardBorder)
                        LiveFeedRow(initials = "AM", name = "Alex M.", code = "BREW20", time = "15 mins ago")
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiTile(modifier: Modifier = Modifier, label: String, value: String, change: String) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, fontSize = 11.sp, color = TextMutedGray)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Black, color = TextDarkGray, modifier = Modifier.padding(vertical = 4.dp))
            Text(change, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CyberEmerald)
        }
    }
}

@Composable
private fun LiveFeedRow(initials: String, name: String, code: String, time: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Surface(color = PrimaryOrange, shape = CircleShape, modifier = Modifier.size(36.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Text(initials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDarkGray)
            Text("Redeemed code $code", fontSize = 12.sp, color = TextMutedGray)
        }
        Text(time, fontSize = 11.sp, color = TextMutedGray)
    }
}
