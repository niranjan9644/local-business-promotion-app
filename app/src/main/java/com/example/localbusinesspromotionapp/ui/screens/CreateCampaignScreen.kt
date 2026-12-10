package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.BusinessBottomNav
import com.example.localbusinesspromotionapp.ui.theme.CharcoalObsidian
import com.example.localbusinesspromotionapp.ui.theme.CyberEmerald
import com.example.localbusinesspromotionapp.ui.theme.DeepObsidian
import com.example.localbusinesspromotionapp.ui.theme.ElectricEmber
import com.example.localbusinesspromotionapp.ui.theme.FrostedCardBorder
import com.example.localbusinesspromotionapp.ui.theme.PureWhite
import com.example.localbusinesspromotionapp.ui.theme.SlateGray
import com.example.localbusinesspromotionapp.ui.theme.WarmCreamBg
import com.example.localbusinesspromotionapp.ui.viewmodels.CampaignSubmissionState
import com.example.localbusinesspromotionapp.ui.viewmodels.CreateCampaignViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCampaignScreen(navController: NavController, viewModel: CreateCampaignViewModel = viewModel()) {
    var selectedDiscountType by remember { mutableStateOf("Percentage") }
    var offerTitle by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var discountValue by remember { mutableStateOf("") }
    var buyCondition by remember { mutableStateOf("") }
    var getCondition by remember { mutableStateOf("") }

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
                .background(WarmCreamBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CharcoalObsidian)
                    }
                    Text("Create New Offer", fontSize = 24.sp, fontWeight = FontWeight.Black, color = CharcoalObsidian)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Hero Banner Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(DeepObsidian),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Boost Your Foot Traffic", color = PureWhite, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Text("Target nearby shoppers with flash deals", color = PureWhite.copy(alpha = 0.7f), fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                SectionTitleLabel("OFFER DETAILS")
                CampaignInputField(
                    label = "Offer Title",
                    placeholder = "e.g. 20% off all artisanal coffees",
                    value = offerTitle,
                    onValueChange = { offerTitle = it }
                )
                Spacer(modifier = Modifier.height(16.dp))
                CampaignInputField(
                    label = "Description",
                    placeholder = "Valid Monday through Friday. Show app at checkout.",
                    value = description,
                    onValueChange = { description = it }
                )

                Spacer(modifier = Modifier.height(24.dp))

                SectionTitleLabel("DISCOUNT TYPE")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DiscountTypePill("% Percentage", selectedDiscountType == "Percentage", Modifier.weight(1f)) { selectedDiscountType = "Percentage" }
                    DiscountTypePill("₹ Fixed", selectedDiscountType == "Fixed", Modifier.weight(1f)) { selectedDiscountType = "Fixed" }
                    DiscountTypePill("BOGO", selectedDiscountType == "BOGO", Modifier.weight(1f)) { selectedDiscountType = "BOGO" }
                }

                Spacer(modifier = Modifier.height(20.dp))
                when (selectedDiscountType) {
                    "Percentage" -> CampaignInputField(
                        label = "Discount Percentage",
                        placeholder = "20%",
                        value = discountValue,
                        onValueChange = { discountValue = it }
                    )
                    "Fixed" -> CampaignInputField(
                        label = "Discount Amount",
                        placeholder = "₹100",
                        value = discountValue,
                        onValueChange = { discountValue = it }
                    )
                    "BOGO" -> {
                        CampaignInputField(
                            label = "Buy Condition",
                            placeholder = "e.g., Buy 1 Large Pizza",
                            value = buyCondition,
                            onValueChange = { buyCondition = it }
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        CampaignInputField(
                            label = "Get Condition",
                            placeholder = "e.g., Get 1 Medium Free",
                            value = getCondition,
                            onValueChange = { getCondition = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Live Preview Card
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, FrostedCardBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = ElectricEmber, modifier = Modifier.size(14.dp))
                            Text(" PREVIEW", color = ElectricEmber, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Brew & Bloom Coffee", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CharcoalObsidian)
                        val previewText = when (selectedDiscountType) {
                            "Percentage" -> "${discountValue.ifEmpty { "20%" }} off • Valid 7 Days"
                            "Fixed" -> "${discountValue.ifEmpty { "₹100" }} off • Valid 7 Days"
                            "BOGO" -> "Buy 1 Get 1 Free • Valid 7 Days"
                            else -> ""
                        }
                        Text(previewText, color = SlateGray, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Submission Error
                if (submissionState is CampaignSubmissionState.Error) {
                    Text(
                        (submissionState as CampaignSubmissionState.Error).message,
                        color = Color.Red,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                Button(
                    onClick = {
                        val typeKey = when (selectedDiscountType) {
                            "% Percentage", "Percentage" -> "percent_off"
                            "₹ Fixed", "Fixed" -> "flat_off"
                            "BOGO" -> "bogo"
                            else -> "percent_off"
                        }
                        val numericValue = discountValue.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0
                        viewModel.createCampaign(
                            title = offerTitle.ifBlank { "Special Offer" },
                            description = description.ifBlank { "Limited time offer at our store" },
                            type = typeKey,
                            value = numericValue,
                            radiusKm = 5.0,
                            durationDays = 7,
                            maxRedemptions = 100,
                            colorHex = "#FF5E36",
                            badgeText = when (typeKey) {
                                "percent_off" -> "${numericValue.toInt()}% OFF"
                                "flat_off" -> "₹${numericValue.toInt()} OFF"
                                "bogo" -> "BOGO"
                                else -> "DEAL"
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricEmber),
                    shape = RoundedCornerShape(16.dp),
                    enabled = submissionState !is CampaignSubmissionState.Loading
                ) {
                    if (submissionState is CampaignSubmissionState.Loading) {
                        CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Publish Offer Campaign →", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SectionTitleLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        color = SlateGray,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}

@Composable
private fun CampaignInputField(label: String, placeholder: String, value: String, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CharcoalObsidian)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = SlateGray.copy(alpha = 0.4f)) },
            shape = RoundedCornerShape(14.dp),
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
    }
}

@Composable
private fun DiscountTypePill(text: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) ElectricEmber else PureWhite)
            .border(1.dp, if (isSelected) ElectricEmber else FrostedCardBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isSelected) PureWhite else SlateGray,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}
