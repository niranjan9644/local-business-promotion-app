package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray

@Composable
fun OfflineScreen(navController: NavController) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyHeaderGradient)
                    .padding(horizontal = 24.dp, vertical = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.WifiOff, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(64.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text("NETWORK OFFLINE", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Text("No Internet Connection", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("Please check your network settings and try again.", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
            }

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Button(
                        onClick = { navController.navigate(Screen.CustomerHome.route) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("🔄 Retry Connection", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { navController.navigate(Screen.VoucherWallet.route) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Text("🎟️ View Offline Coupons", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)
                    }
                }
            }
        }
    }
}
