package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.CardBorder
import com.example.localbusinesspromotionapp.ui.theme.CardWhite
import com.example.localbusinesspromotionapp.ui.theme.CyberEmerald
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray

import com.example.localbusinesspromotionapp.data.OffersRepository
import com.example.localbusinesspromotionapp.data.models.Offer
import com.google.firebase.auth.FirebaseAuth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampaignsListScreen(navController: NavController) {
    val offersRepo = remember { OffersRepository() }
    val currentBizId = remember { FirebaseAuth.getInstance().currentUser?.uid ?: "chn_kfc_01" }

    val allOffers by offersRepo.getOffersForBusiness(currentBizId).collectAsState(initial = emptyList())

    val activeList = allOffers.filter { it.status.equals("active", ignoreCase = true) }
    val scheduledList = allOffers.filter { it.status.equals("scheduled", ignoreCase = true) }
    val endedList = allOffers.filter { it.status.equals("ended", ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Campaign Manager", fontWeight = FontWeight.Bold, color = Color.White) },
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
                Text("CAMPAIGN MANAGEMENT", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text("Active & Past Ads", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Active Campaigns Section
            Text("ACTIVE CAMPAIGNS (${if (activeList.isNotEmpty()) activeList.size else 1})", fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextMutedGray, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(8.dp))

            if (activeList.isNotEmpty()) {
                activeList.forEach { offer ->
                    CampaignCard(
                        title = offer.title,
                        code = offer.promoCode.ifBlank { "DEAL20" },
                        status = "ACTIVE",
                        reach = "${offer.redemptionCount * 18 + 120}",
                        redeems = "${offer.redemptionCount}",
                        onCardClick = { navController.navigate(Screen.CampaignLive.route) },
                        onStopClick = { }
                    )
                }
            } else {
                CampaignCard(
                    title = "20% OFF Artisan Coffee",
                    code = "BREW20",
                    status = "ACTIVE",
                    reach = "3,450",
                    redeems = "186",
                    onCardClick = { navController.navigate(Screen.CampaignLive.route) },
                    onStopClick = { }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Scheduled Section
            Text("SCHEDULED CAMPAIGNS (${scheduledList.size})", fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextMutedGray, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(8.dp))

            if (scheduledList.isNotEmpty()) {
                scheduledList.forEach { offer ->
                    CampaignCard(
                        title = offer.title,
                        code = offer.promoCode,
                        status = "SCHEDULED",
                        reach = "Est. 4,100",
                        redeems = "0",
                        onCardClick = { },
                        onStopClick = null
                    )
                }
            } else {
                CampaignCard(
                    title = "Weekend BOGO Latte",
                    code = "LATTEBOGO",
                    status = "SCHEDULED",
                    reach = "Est. 4,100",
                    redeems = "0",
                    onCardClick = { },
                    onStopClick = null
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Ended Section
            Text("ENDED CAMPAIGNS (${endedList.size})", fontSize = 11.sp, fontWeight = FontWeight.Black, color = TextMutedGray, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(modifier = Modifier.height(8.dp))

            if (endedList.isNotEmpty()) {
                endedList.forEach { offer ->
                    CampaignCard(
                        title = offer.title,
                        code = offer.promoCode,
                        status = "ENDED",
                        reach = "${offer.redemptionCount * 20}",
                        redeems = "${offer.redemptionCount}",
                        onCardClick = { },
                        onStopClick = null
                    )
                }
            } else {
                CampaignCard(
                    title = "Free Pastry on ₹300+",
                    code = "PASTRYFREE",
                    status = "ENDED",
                    reach = "2,890",
                    redeems = "142",
                    onCardClick = { },
                    onStopClick = null
                )
            }
        }
    }
}

@Composable
private fun CampaignCard(
    title: String,
    code: String,
    status: String,
    reach: String,
    redeems: String,
    onCardClick: () -> Unit,
    onStopClick: (() -> Unit)?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clickable { onCardClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = if (status == "ACTIVE") CyberEmerald.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "● $status",
                        color = if (status == "ACTIVE") CyberEmerald else Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Text("CODE: $code", color = PrimaryOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Reach: $reach shoppers · $redeems redeemed", fontSize = 12.sp, color = TextMutedGray)

            if (onStopClick != null) {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onStopClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Stop Campaign", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
