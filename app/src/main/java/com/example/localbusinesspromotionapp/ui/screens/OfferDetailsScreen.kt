package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.data.models.Offer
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
import com.example.localbusinesspromotionapp.ui.viewmodels.OfferDetailState
import com.example.localbusinesspromotionapp.ui.viewmodels.OfferDetailViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.RedemptionState
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfferDetailsScreen(
    navController: NavController,
    offerId: String = "",
    viewModel: OfferDetailViewModel = viewModel()
) {
    val offerState by viewModel.offerState.collectAsState()
    val redemptionState by viewModel.redemptionState.collectAsState()
    var showSuccessDialog by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(offerId) {
        viewModel.loadOffer(offerId)
    }

    LaunchedEffect(redemptionState) {
        if (redemptionState is RedemptionState.Success) {
            showSuccessDialog = true
        }
    }

    // Success Modal Dialog
    if (showSuccessDialog) {
        val promoCode = (offerState as? OfferDetailState.Success)?.offer?.promoCode ?: ""
        AlertDialog(
            onDismissRequest = {
                showSuccessDialog = false
                viewModel.resetRedemptionState()
            },
            title = { Text("Offer Claimed! 🎉", fontWeight = FontWeight.Bold, color = CharcoalObsidian) },
            text = {
                Column {
                    Text("Show this code at checkout:", color = SlateGray)
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = ElectricEmber.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            promoCode,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            color = ElectricEmber,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(promoCode))
                        showSuccessDialog = false
                        viewModel.resetRedemptionState()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricEmber),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Copy Code")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    viewModel.resetRedemptionState()
                }) { Text("Close", color = SlateGray) }
            }
        )
    }

    Scaffold(
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        when (val state = offerState) {
            is OfferDetailState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricEmber)
                }
            }
            is OfferDetailState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("😕", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(state.message, color = SlateGray, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { navController.popBackStack() },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricEmber)
                        ) {
                            Text("Go Back")
                        }
                    }
                }
            }
            is OfferDetailState.Success -> {
                RedesignedOfferDetailContent(
                    offer = state.offer,
                    business = state.business,
                    navController = navController,
                    padding = padding,
                    isRedeeming = redemptionState is RedemptionState.Loading,
                    onClaim = { viewModel.redeemOffer(state.offer.id, state.offer.businessId) }
                )
            }
        }
    }
}

@Composable
private fun RedesignedOfferDetailContent(
    offer: Offer,
    business: Business?,
    navController: NavController,
    padding: PaddingValues,
    isRedeeming: Boolean,
    onClaim: () -> Unit
) {
    val destName = when {
        !business?.name.isNullOrBlank() -> business!!.name
        offer.businessName.isNotBlank() -> offer.businessName
        else -> "Local Business"
    }
    val iconEmoji = getIconEmoji(business?.icon ?: offer.businessIcon, business?.category ?: offer.businessCategory)
    val geo = com.example.localbusinesspromotionapp.data.BusinessesRepository.resolveGeoPoint(
        business?.id ?: offer.businessId, destName, business?.address ?: "", business?.geoPoint
    )
    val destLat = geo.latitude
    val destLng = geo.longitude
    val destAddress = if (!business?.address.isNullOrBlank()) business!!.address else resolveCityName(destLat, destLng)

    val expiryText = offer.endAt?.toDate()?.let {
        "Valid until " + SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(it)
    } ?: "No expiry set"

    val dealValueText = when (offer.type) {
        "percent_off" -> "${offer.value.toInt()}% OFF"
        "flat_off" -> "₹${offer.value.toInt()} OFF"
        "bogo" -> "BOGO"
        "free_item" -> "FREE"
        else -> offer.badgeText.ifBlank { "DEAL" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCreamBg)
            .padding(padding)
            .verticalScroll(rememberScrollState())
    ) {
        // Deep Obsidian Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .background(DeepObsidian),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(iconEmoji, fontSize = 56.sp)
                Spacer(modifier = Modifier.height(8.dp))
                if (offer.badgeText.isNotBlank()) {
                    Surface(color = ElectricEmber, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            offer.badgeText,
                            color = PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }
                Text(dealValueText, color = PureWhite, fontSize = 40.sp, fontWeight = FontWeight.Black)
                Text(destName, color = PureWhite.copy(alpha = 0.7f), fontSize = 14.sp)
            }

            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
            }

            val context = LocalContext.current
            val targetBizId = business?.id ?: offer.businessId
            var isFav by remember(targetBizId) {
                mutableStateOf(com.example.localbusinesspromotionapp.data.local.UserSessionManager.isFavorite(context, targetBizId))
            }

            IconButton(
                onClick = {
                    val newFav = com.example.localbusinesspromotionapp.data.local.UserSessionManager.toggleFavorite(
                        context, targetBizId, destName, destAddress, iconEmoji
                    )
                    isFav = newFav
                },
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
            ) {
                Icon(
                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favourite",
                    tint = if (isFav) ElectricEmber else PureWhite
                )
            }
        }

        Column(modifier = Modifier.padding(20.dp)) {
            // Main Offer Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, FrostedCardBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(offer.title, fontSize = 20.sp, fontWeight = FontWeight.Black, color = CharcoalObsidian, lineHeight = 24.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(offer.description, color = SlateGray, fontSize = 14.sp)

                    Spacer(modifier = Modifier.height(16.dp))

                    if (offer.promoCode.isNotBlank()) {
                        Surface(
                            color = ElectricEmber.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Promo Code", color = SlateGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(offer.promoCode, color = ElectricEmber, fontSize = 22.sp, fontWeight = FontWeight.Black)
                                }
                                Surface(color = ElectricEmber, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        "COPY",
                                        color = PureWhite,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    HorizontalDivider(color = FrostedCardBorder)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = SlateGray, modifier = Modifier.size(14.dp))
                        Text(" $expiryText", color = SlateGray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        Text("${offer.redemptionCount} claimed", color = CyberEmerald, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Business Info Card with Live Directions Button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        navController.navigate(
                            Screen.Directions.createRoute(destLat, destLng, destName, destAddress)
                        )
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, FrostedCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(DeepObsidian),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(iconEmoji, fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(destName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CharcoalObsidian)
                        Text(destAddress, color = SlateGray, fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            navController.navigate(
                                Screen.Directions.createRoute(destLat, destLng, destName, destAddress)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricEmber),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Directions", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // How to Redeem Section
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, FrostedCardBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("How to redeem", color = CharcoalObsidian, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(14.dp))
                    RedeemStepItem(1, "Tap Claim Offer", "Press the button below to reserve your coupon")
                    RedeemStepItem(2, "Show Code at Checkout", "Present your promo code to the store cashier")
                    RedeemStepItem(3, "Enjoy Instant Savings!", "Your discount is applied directly at payment")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Terms
            Text("TERMS & CONDITIONS", color = SlateGray, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(8.dp))
            val terms = listOf(
                "Offer valid for one use per customer",
                "Cannot be combined with other promotional offers",
                "Valid only during store operating hours",
                "Merchant reserves the right to modify offer terms"
            )
            terms.forEach { term ->
                Row(modifier = Modifier.padding(vertical = 3.dp)) {
                    Text("• ", color = SlateGray)
                    Text(term, color = SlateGray, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Claim CTA Button
            Button(
                onClick = onClaim,
                modifier = Modifier.fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricEmber),
                shape = RoundedCornerShape(18.dp),
                enabled = !isRedeeming
            ) {
                if (isRedeeming) {
                    CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                } else {
                    Text("Claim Offer →", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun RedeemStepItem(num: Int, title: String, desc: String) {
    Row(modifier = Modifier.padding(vertical = 6.dp)) {
        Box(
            modifier = Modifier.size(26.dp).clip(CircleShape).background(ElectricEmber),
            contentAlignment = Alignment.Center
        ) {
            Text(num.toString(), color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CharcoalObsidian)
            Text(desc, color = SlateGray, fontSize = 12.sp)
        }
    }
}
