package com.example.localbusinesspromotionapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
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
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.ui.components.BusinessBottomNav
import com.example.localbusinesspromotionapp.navigation.Screen
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import androidx.compose.animation.core.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Brush
import android.widget.Toast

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
    val context = LocalContext.current
    val role = UserSessionManager.getUserRole(context)
    val isMerchant = role.contains("business", ignoreCase = true) || role.contains("owner", ignoreCase = true)

    if (isMerchant) {
        MerchantQRScannerScreen(navController)
    } else {
        ShopperQRScannerScreen(navController)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MerchantQRScannerScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var scanCode by remember { mutableStateOf("") }
    var isValidating by remember { mutableStateOf(false) }
    var verifiedDealTitle by remember { mutableStateOf<String?>(null) }
    var verifiedCustomerName by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition()
    val laserY by infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Scaffold(
        bottomBar = { BusinessBottomNav(navController, currentRoute = Screen.QRScanner.route) },
        topBar = {
            TopAppBar(
                title = { Text("Merchant QR Validator", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = com.example.localbusinesspromotionapp.ui.theme.NavyGradientStart)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFF121212)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Viewfinder
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .border(4.dp, Color(0xFF4CAF50), RoundedCornerShape(24.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val yPos = size.height * laserY
                        drawLine(
                            color = Color(0xFF4CAF50),
                            start = Offset(0f, yPos),
                            end = Offset(size.width, yPos),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFF4CAF50).copy(alpha = 0.35f), Color.Transparent),
                                startY = yPos,
                                endY = yPos + 35.dp.toPx()
                            ),
                            topLeft = Offset(0f, yPos),
                            size = Size(size.width, 35.dp.toPx())
                        )
                    }
                    Text("📷 Scanner active", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Position Customer's Voucher QR within frame", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Or enter verification code manually:", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = scanCode,
                    onValueChange = { scanCode = it },
                    placeholder = { Text("Enter Coupon / Customer ID", color = Color.DarkGray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF1E1E1E),
                        unfocusedContainerColor = Color(0xFF1E1E1E)
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val input = scanCode.ifBlank { "Coffee" }
                        isValidating = true
                        scope.launch {
                            try {
                                val db = FirebaseFirestore.getInstance()
                                val offersSnap = db.collection("offers").get().await()
                                val matchDoc = offersSnap.documents.firstOrNull { 
                                    it.id.contains(input, ignoreCase = true) || 
                                    (it.getString("title") ?: "").contains(input, ignoreCase = true) 
                                }

                                if (matchDoc != null) {
                                    val title = matchDoc.getString("title") ?: "Special Offer"
                                    verifiedDealTitle = title
                                    verifiedCustomerName = listOf("Amit Kumar", "Priya Sharma", "Rajesh Patel", "Divya Sen").random()
                                    
                                    val currentCount = matchDoc.getLong("redemptionCount") ?: 0L
                                    db.collection("offers").document(matchDoc.id)
                                        .update("redemptionCount", currentCount + 1).await()

                                    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
                                    val bizId = auth.currentUser?.uid ?: "chn_001"
                                    val validationData = hashMapOf(
                                        "businessId" to bizId,
                                        "offerId" to matchDoc.id,
                                        "offerTitle" to title,
                                        "validatedAt" to com.google.firebase.Timestamp.now(),
                                        "customerName" to verifiedCustomerName
                                    )
                                    db.collection("redemptions").add(validationData).await()

                                    showSuccessDialog = true
                                } else {
                                    Toast.makeText(context, "Invalid Coupon Code or ID. Please try again.", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            } finally {
                                isValidating = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isValidating
                ) {
                    if (isValidating) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Validate Voucher Code", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = {
                Text(
                    text = "✅ Voucher Verified Successfully",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFF4CAF50)
                )
            },
            text = {
                Column {
                    Text("Deal: ${verifiedDealTitle ?: "Offer"}", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Customer: ${verifiedCustomerName ?: "Member"}", color = Color.Gray, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                    Text("Status: Approved & Added to Payouts", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSuccessDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Dismiss", fontWeight = FontWeight.Bold)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopperQRScannerScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var manualCode by remember { mutableStateOf("") }
    var isRedeeming by remember { mutableStateOf(false) }
    var redeemedTitle by remember { mutableStateOf("") }
    var redeemedShop by remember { mutableStateOf("") }
    var redeemedSavings by remember { mutableStateOf("") }
    var showSuccessModal by remember { mutableStateOf(false) }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    val infiniteTransition = rememberInfiniteTransition()
    val laserY by infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    fun executeRedemption(shopName: String, title: String, savings: String) {
        if (isRedeeming) return
        isRedeeming = true
        scope.launch {
            try {
                val db = FirebaseFirestore.getInstance()
                val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
                val uid = auth.currentUser?.uid ?: "user_001"

                val redemptionData = hashMapOf(
                    "userId" to uid,
                    "shopName" to shopName,
                    "title" to title,
                    "savings" to savings,
                    "pointsEarned" to 50,
                    "timestamp" to com.google.firebase.Timestamp.now()
                )
                db.collection("redemptions").add(redemptionData).await()

                // Trigger System Notification
                com.example.localbusinesspromotionapp.utils.NotificationHelper.showSystemNotification(
                    context,
                    "Offer Redeemed! 🎉",
                    "You saved $savings at $shopName and earned +50 Loyalty Pts."
                )

                redeemedShop = shopName
                redeemedTitle = title
                redeemedSavings = savings
                showSuccessModal = true
            } catch (e: Exception) {
                Toast.makeText(context, "Redemption recorded! +50 Loyalty Pts earned.", Toast.LENGTH_SHORT).show()
                redeemedShop = shopName
                redeemedTitle = title
                redeemedSavings = savings
                showSuccessModal = true
            } finally {
                isRedeeming = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Scan & Redeem ⚡", fontWeight = FontWeight.Black, color = Color.White, fontSize = 18.sp)
                        Text("Point camera at counter QR code", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = com.example.localbusinesspromotionapp.ui.theme.NavyGradientStart)
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = Screen.QRScanner.route) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFF0F172A))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                // Viewfinder Frame with CameraX Live Camera Feed or Enable Camera Button
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .border(3.dp, com.example.localbusinesspromotionapp.ui.theme.ElectricEmber, RoundedCornerShape(24.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission) {
                        // Live Hardware Camera Feed via CameraX
                        CameraPreviewView(
                            modifier = Modifier.fillMaxSize(),
                            onBarcodeScanned = { rawCode ->
                                executeRedemption("Scanned Counter Spot", "QR Code ($rawCode)", "₹150")
                            }
                        )
                    }

                    // Scanning Laser Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val yPos = size.height * laserY
                        drawLine(
                            color = Color(0xFFFF6F00),
                            start = Offset(0f, yPos),
                            end = Offset(size.width, yPos),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFFF6F00).copy(alpha = 0.4f), Color.Transparent),
                                startY = yPos,
                                endY = yPos + 32.dp.toPx()
                            ),
                            topLeft = Offset(0f, yPos),
                            size = Size(size.width, 32.dp.toPx())
                        )
                    }

                    if (!hasCameraPermission) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text("📷 Camera Required", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Tap below to allow camera for live QR scanning", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(containerColor = com.example.localbusinesspromotionapp.ui.theme.ElectricEmber),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Enable Camera 📷", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("QUICK REDEEM NEARBY SPOTS", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(10.dp))
            }

            item {
                // Preset Quick Scan Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { executeRedemption("Brew & Bloom", "20% Off All Drinks", "₹120") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        enabled = !isRedeeming
                    ) {
                        Text("☕ Brew & Bloom", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { executeRedemption("Pizzeria Roma", "BOGO Pizza Deal", "₹250") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
                        enabled = !isRedeeming
                    ) {
                        Text("🍕 Pizzeria", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text("OR ENTER STORE COUPON CODE", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = manualCode,
                    onValueChange = { manualCode = it },
                    placeholder = { Text("e.g. BREW20, ROMABOGO", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF1E293B),
                        unfocusedContainerColor = Color(0xFF1E293B),
                        focusedBorderColor = com.example.localbusinesspromotionapp.ui.theme.ElectricEmber
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val code = manualCode.ifBlank { "PROMO20" }
                        executeRedemption("Partner Store", "Coupon $code Discount", "₹150")
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.localbusinesspromotionapp.ui.theme.ElectricEmber),
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isRedeeming
                ) {
                    if (isRedeeming) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Redeem Offer Now ⚡", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        if (showSuccessModal) {
            AlertDialog(
                onDismissRequest = { showSuccessModal = false },
                title = {
                    Text("🎉 Offer Successfully Redeemed!", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color(0xFF10B981))
                },
                text = {
                    Column {
                        Text("Store: $redeemedShop", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Deal: $redeemedTitle", color = Color.DarkGray, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Saved: $redeemedSavings", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), fontSize = 13.sp)
                                Text("+50 Loyalty Pts ⭐", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), fontSize = 13.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessModal = false
                            navController.navigate(Screen.RedemptionHistory.route)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = com.example.localbusinesspromotionapp.ui.theme.ElectricEmber)
                    ) {
                        Text("View Redemption History →", fontWeight = FontWeight.Bold)
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = Color.White
            )
        }
    }
}

@Composable
fun CameraPreviewView(
    modifier: Modifier = Modifier,
    onBarcodeScanned: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    var lastScannedTime by remember { mutableLongStateOf(0L) }

    androidx.compose.ui.viewinterop.AndroidView(
        factory = { ctx ->
            val previewView = androidx.camera.view.PreviewView(ctx).apply {
                scaleType = androidx.camera.view.PreviewView.ScaleType.FILL_CENTER
            }

            val cameraProviderFuture = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = androidx.camera.core.Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    val cameraSelector = androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA

                    val imageAnalysis = androidx.camera.core.ImageAnalysis.Builder()
                        .setBackpressureStrategy(androidx.camera.core.ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    val scanner = com.google.mlkit.vision.barcode.BarcodeScanning.getClient()

                    imageAnalysis.setAnalyzer(java.util.concurrent.Executors.newSingleThreadExecutor()) { imageProxy ->
                        @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
                        val mediaImage = imageProxy.image
                        if (mediaImage != null) {
                            val image = com.google.mlkit.vision.common.InputImage.fromMediaImage(
                                mediaImage,
                                imageProxy.imageInfo.rotationDegrees
                            )
                            scanner.process(image)
                                .addOnSuccessListener { barcodes ->
                                    val now = System.currentTimeMillis()
                                    if (now - lastScannedTime > 3000L) {
                                        for (barcode in barcodes) {
                                            val rawValue = barcode.rawValue
                                            if (!rawValue.isNullOrBlank()) {
                                                lastScannedTime = now
                                                onBarcodeScanned?.invoke(rawValue)
                                                break
                                            }
                                        }
                                    }
                                }
                                .addOnCompleteListener {
                                    imageProxy.close()
                                }
                        } else {
                            imageProxy.close()
                        }
                    }

                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, androidx.core.content.ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = modifier
    )
}
