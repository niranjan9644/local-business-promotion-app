package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.viewmodels.SavedViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.SavedState
import com.example.localbusinesspromotionapp.data.models.SavedItemModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(navController: NavController, viewModel: SavedViewModel = viewModel()) {
    val savedState by viewModel.savedState.collectAsState()
    Scaffold(
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.Saved.route)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Saved Places", fontSize = 28.sp, fontWeight = FontWeight.Black)
                Text("Your favourite local spots", color = Color.Gray, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(24.dp))

                when (val state = savedState) {
                    is SavedState.Loading -> {
                        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.5f), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                    is SavedState.Error -> {
                        Text("Error: ${state.message}", color = Color.Red, modifier = Modifier.padding(16.dp))
                    }
                    is SavedState.Success -> {
                        if (state.savedPlaces.isEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White)
                            ) {
                                Column(
                                    modifier = Modifier.padding(32.dp).fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("❤️", fontSize = 44.sp)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("No Saved Places Yet", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("Tap the ❤️ icon on any business card to save your favourite local spots here for instant access!", color = Color.Gray, fontSize = 13.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                }
                            }
                        } else {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(state.savedPlaces) { item ->
                                    SavedBusinessRow(item, onRemoveClick = {
                                        com.example.localbusinesspromotionapp.data.local.UserSessionManager.toggleFavorite(context, item.id)
                                        viewModel.fetchSavedPlaces()
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SavedBusinessRow(item: SavedItemModel, onRemoveClick: () -> Unit = {}) {
    val bgColor = try {
        Color(android.graphics.Color.parseColor(item.iconBgHex))
    } catch (_: Exception) {
        Color(0xFF0A1128)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(item.icon, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(item.desc, color = Color.Gray, fontSize = 12.sp)
                if (item.badge != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.badge, 
                        color = if (item.badge.contains("BOGO")) Color(0xFF10B981) else LocalBoostOrange, 
                        fontSize = 11.sp, 
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            IconButton(onClick = onRemoveClick) {
                Icon(Icons.Default.Favorite, contentDescription = "Remove Favourite", tint = LocalBoostOrange)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SavedScreenPreview() {
    val navController = rememberNavController()
    SavedScreen(navController)
}
