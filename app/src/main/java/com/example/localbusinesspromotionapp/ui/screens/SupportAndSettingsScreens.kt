package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help Center", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("How can we help you?", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search help articles...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
            item { Text("Common Questions", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp)) }
            items(listOf(
                "How to redeem points?",
                "Business verification process",
                "Payment issues",
                "Account security"
            )) { faq ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(12.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(faq, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveChatSupportScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Chat", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = LocalBoostOrange)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Connecting to support agent...")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessGrowthTipsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Growth Tips", fontWeight = FontWeight.Black) },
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
                "Optimize your business profile",
                "How to run a successful flash deal",
                "Engagement tips for stories",
                "Understanding your customer data"
            )) { tip ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(tip, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Learn how to increase your visibility and attract more customers.", color = Color.Gray, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("READ ARTICLE →", color = LocalBoostOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportIssueScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report an Issue", fontWeight = FontWeight.Black) },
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
            Text("Describe the problem", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = "",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth().height(150.dp),
                placeholder = { Text("What went wrong?") },
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange), shape = RoundedCornerShape(16.dp)) {
                Text("Submit Report", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPreferencesScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Preferences", fontWeight = FontWeight.Black) },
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
            Text("Tailor your experience", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            PreferenceSwitch("Notification Alerts", true)
            PreferenceSwitch("Location Services", true)
            PreferenceSwitch("Personalized Deals", false)
            PreferenceSwitch("Dark Mode", false)
        }
    }
}

@Composable
fun PreferenceSwitch(label: String, initialValue: Boolean) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontWeight = FontWeight.Medium)
        Switch(checked = initialValue, onCheckedChange = {}, colors = SwitchDefaults.colors(checkedThumbColor = LocalBoostOrange, checkedTrackColor = LocalBoostOrange.copy(alpha = 0.5f)))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoveryAIScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Discovery", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(80.dp).background(LocalBoostOrange.copy(alpha = 0.1f), RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                Text("✨", fontSize = 40.sp)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("AI Recommended for you", fontWeight = FontWeight.Black, fontSize = 18.sp)
            Text("Based on your preferences, we suggest trying these today.", color = Color.Gray, textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
            Spacer(modifier = Modifier.height(32.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Brew & Bloom", fontWeight = FontWeight.Bold)
                    Text("Because you like: Coffee & Quiet spots", color = Color.Gray, fontSize = 10.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoucherWalletScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Voucher Wallet", fontWeight = FontWeight.Black) },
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
                "FREE-COFFEE-MARCH",
                "PIZZA-BOGO-50",
                "SALON-DISCOUNT-10"
            )) { code ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("🎫", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(code, fontWeight = FontWeight.Black, color = LocalBoostOrange)
                            Text("Valid until 31 May", fontSize = 10.sp, color = Color.Gray)
                        }
                        Text("USE", fontWeight = FontWeight.Bold, color = LocalBoostOrange)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccessibilitySettingsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Accessibility", fontWeight = FontWeight.Black) },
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
            Text("Customize visibility settings", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))
            PreferenceSwitch("High Contrast Mode", false)
            PreferenceSwitch("Large Text", false)
            PreferenceSwitch("Screen Reader Support", false)
        }
    }
}
