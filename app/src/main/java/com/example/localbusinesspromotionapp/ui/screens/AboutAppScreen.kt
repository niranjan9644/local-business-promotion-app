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
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutAppScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About LocalBoost", fontWeight = FontWeight.Bold, color = Color.White) },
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
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("⚡ LOCALBOOST PLATFORM", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Version 2.4.0 (Build 48)", fontSize = 14.sp, color = Color.White.copy(alpha = 0.8f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Our Mission", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("LocalBoost connects neighborhood shoppers with exclusive flash deals from independent local stores, empowering small business growth through real-time hyperlocal discovery.", fontSize = 13.sp, color = TextMutedGray, lineHeight = 18.sp)

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Technology Stack", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDarkGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = PrimaryOrange.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                            Text("Jetpack Compose", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        Surface(color = PrimaryOrange.copy(alpha = 0.12f), shape = RoundedCornerShape(8.dp)) {
                            Text("Google Firebase", color = PrimaryOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }
        }
    }
}
