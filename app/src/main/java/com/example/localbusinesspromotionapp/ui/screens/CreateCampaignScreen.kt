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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.localbusinesspromotionapp.ui.components.BusinessBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.viewmodels.CreateCampaignViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.CampaignSubmissionState
import com.example.localbusinesspromotionapp.data.models.CreateCampaignRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCampaignScreen(navController: NavController, viewModel: CreateCampaignViewModel = viewModel()) {
    var selectedDiscountType by remember { mutableStateOf("Percentage") }
    var offerTitle by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var discountValue by remember { mutableStateOf("") }
    var buyCondition by remember { mutableStateOf("") }
    var getCondition by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }

    val submissionState by viewModel.submissionState.collectAsState()

    LaunchedEffect(submissionState) {
        if (submissionState is CampaignSubmissionState.Success) {
            viewModel.resetState()
            navController.popBackStack()
        }
    }

    Scaffold(
        bottomBar = {
            BusinessBottomNav(navController, currentRoute = Screen.CreateCampaign.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text("Create an Offer", fontSize = 24.sp, fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Hero Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(LocalBoostOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Boost Your Business", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("Attract more customers with deals", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                SectionTitle("OFFER DETAILS")
                SignUpField(
                    label = "Offer Title", 
                    placeholder = "e.g. 20% off all coffees",
                    value = offerTitle,
                    onValueChange = { offerTitle = it }
                )
                Spacer(modifier = Modifier.height(16.dp))
                SignUpField(
                    label = "Description", 
                    placeholder = "Get 20% off any large coffee Monday to Friday. Valid with LocalBoost app only.",
                    value = description,
                    onValueChange = { description = it }
                )

                Spacer(modifier = Modifier.height(24.dp))

                SectionTitle("DISCOUNT TYPE")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TypePill("% Percentage", selectedDiscountType == "Percentage", Modifier.weight(1f)) { selectedDiscountType = "Percentage" }
                    TypePill("₹ Fixed", selectedDiscountType == "Fixed", Modifier.weight(1f)) { selectedDiscountType = "Fixed" }
                    TypePill("BOGO", selectedDiscountType == "BOGO", Modifier.weight(1f)) { selectedDiscountType = "BOGO" }
                }

                Spacer(modifier = Modifier.height(24.dp))
                when (selectedDiscountType) {
                    "Percentage" -> SignUpField(
                        label = "Discount Value", 
                        placeholder = "20%",
                        value = discountValue,
                        onValueChange = { discountValue = it }
                    )
                    "Fixed" -> SignUpField(
                        label = "Discount Amount", 
                        placeholder = "₹100",
                        value = discountValue,
                        onValueChange = { discountValue = it }
                    )
                    "BOGO" -> {
                        SignUpField(
                            label = "Buy Condition", 
                            placeholder = "e.g., Buy 1 Large Pizza",
                            value = buyCondition,
                            onValueChange = { buyCondition = it }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        SignUpField(
                            label = "Get Condition", 
                            placeholder = "e.g., Get 1 Medium Free",
                            value = getCondition,
                            onValueChange = { getCondition = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                SectionTitle("VALIDITY")
                SignUpField(
                    label = "Start Date", 
                    placeholder = "07 May 2026",
                    value = startDate,
                    onValueChange = { startDate = it }
                )
                Spacer(modifier = Modifier.height(16.dp))
                SignUpField(
                    label = "End Date", 
                    placeholder = "14 May 2026",
                    value = endDate,
                    onValueChange = { endDate = it }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Preview Box
                Surface(
                    color = LocalBoostOrange.copy(alpha = 0.03f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, LocalBoostOrange.copy(alpha = 0.1f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = LocalBoostOrange, modifier = Modifier.size(12.dp))
                            Text(" Preview", color = LocalBoostOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Brew & Bloom Coffee", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        val previewText = when (selectedDiscountType) {
                            "Percentage" -> "${discountValue.ifEmpty { "20%" }} off • Valid until ${endDate.ifEmpty { "14 May" }}"
                            "Fixed" -> "${discountValue.ifEmpty { "₹100" }} off • Valid until ${endDate.ifEmpty { "14 May" }}"
                            "BOGO" -> "Buy 1 Get 1 Free • Valid until ${endDate.ifEmpty { "14 May" }}"
                            else -> ""
                        }
                        Text(previewText, color = Color.Gray, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        val request = CreateCampaignRequest(
                            offerTitle = offerTitle,
                            description = description,
                            discountType = selectedDiscountType,
                            discountValue = discountValue,
                            buyCondition = buyCondition,
                            getCondition = getCondition,
                            startDate = startDate,
                            endDate = endDate
                        )
                        viewModel.createCampaign(request)
                    },
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange),
                    shape = RoundedCornerShape(16.dp),
                    enabled = submissionState !is CampaignSubmissionState.Loading
                ) {
                    if (submissionState is CampaignSubmissionState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Publish Offer →", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                if (submissionState is CampaignSubmissionState.Error) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        (submissionState as CampaignSubmissionState.Error).message,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun TypePill(text: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) Color.White else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp, 
            if (isSelected) LocalBoostOrange else Color.LightGray.copy(alpha = 0.3f)
        ),
        modifier = modifier.clickable { onClick() }
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(
                text = text, 
                color = if (isSelected) LocalBoostOrange else Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CreateCampaignScreenPreview() {
    val navController = rememberNavController()
    CreateCampaignScreen(navController)
}
