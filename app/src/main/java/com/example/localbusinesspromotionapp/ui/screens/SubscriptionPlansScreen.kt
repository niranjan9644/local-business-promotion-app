package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.CardBorder
import com.example.localbusinesspromotionapp.ui.theme.CardWhite
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray

import androidx.compose.runtime.rememberCoroutineScope
import android.widget.Toast
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionPlansScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Subscription Plans", fontWeight = FontWeight.Bold, color = Color.White) },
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
                Text("MERCHANT TIERS", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text("Choose Your Growth Plan", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Free Plan Card
            PlanCard(
                name = "Free Tier", 
                price = "₹0/mo", 
                isRecommended = false, 
                features = listOf("Basic store listing", "1 active coupon", "Community feed access"),
                onSelect = {
                    scope.launch {
                        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
                        val uid = auth.currentUser?.uid
                        if (uid != null) {
                            try {
                                db.collection("businesses").document(uid).update("subscriptionTier", "free").await()
                                Toast.makeText(context, "Downgraded to Free Tier successfully!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            } catch(e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Pro Plan Card (Recommended)
            PlanCard(
                name = "Pro Merchant", 
                price = "₹999/mo", 
                isRecommended = true, 
                features = listOf("Unlimited flash ads", "Real-time analytics monitor", "Priority customer reach", "24/7 support"),
                onSelect = {
                    scope.launch {
                        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
                        val uid = auth.currentUser?.uid
                        if (uid != null) {
                            try {
                                db.collection("businesses").document(uid).update("subscriptionTier", "pro").await()
                                Toast.makeText(context, "Upgraded to Pro Merchant successfully!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            } catch(e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Business Plan Card
            PlanCard(
                name = "Business Platinum", 
                price = "₹2,499/mo", 
                isRecommended = false, 
                features = listOf("Multi-branch management", "Dedicated account manager", "Custom branded push alerts", "Export CSV reports"),
                onSelect = {
                    scope.launch {
                        val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
                        val uid = auth.currentUser?.uid
                        if (uid != null) {
                            try {
                                db.collection("businesses").document(uid).update("subscriptionTier", "platinum").await()
                                Toast.makeText(context, "Upgraded to Business Platinum successfully!", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            } catch(e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun PlanCard(
    name: String, 
    price: String, 
    isRecommended: Boolean, 
    features: List<String>,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isRecommended) Color(0xFFFFF7ED) else CardWhite),
        border = BorderStroke(if (isRecommended) 2.dp else 1.dp, if (isRecommended) PrimaryOrange else CardBorder)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (isRecommended) {
                Surface(color = PrimaryOrange, shape = RoundedCornerShape(8.dp)) {
                    Text("RECOMMENDED", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(name, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDarkGray)
            Text(price, fontWeight = FontWeight.Black, fontSize = 26.sp, color = PrimaryOrange)

            Spacer(modifier = Modifier.height(14.dp))

            features.forEach { feature ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(feature, fontSize = 13.sp, color = TextMutedGray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (isRecommended) PrimaryOrange else TextDarkGray),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isRecommended) "Upgrade to Pro →" else "Select Plan", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
