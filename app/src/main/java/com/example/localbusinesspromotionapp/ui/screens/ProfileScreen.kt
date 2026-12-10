package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.data.models.UserStats
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.CardBorder
import com.example.localbusinesspromotionapp.ui.theme.CardWhite
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import android.util.Base64
import android.graphics.BitmapFactory
import android.widget.Toast


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = viewModel()
) {
    val profileState by viewModel.profileState.collectAsState()
    val context = LocalContext.current

    val photoBitmap = remember(profileState) {
        val b64 = (profileState as? ProfileState.Success)?.profile?.profilePhotoBase64
            ?: UserSessionManager.getProfilePhoto(context)
        if (!b64.isNullOrEmpty()) {
            try {
                val imageBytes = Base64.decode(b64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
            } catch (_: Exception) { null }
        } else null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", fontWeight = FontWeight.Black, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(NavyHeaderGradient)
            )
        },
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.Profile.route)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
        ) {
            // Header User Info Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyHeaderGradient)
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    when (val state = profileState) {
                        is ProfileState.Loading -> {
                            Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = PrimaryOrange)
                            }
                        }
                        is ProfileState.Success -> {
                            val profile = state.profile
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Avatar: show decoded photo or initials fallback
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryOrange),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (photoBitmap != null) {
                                        Image(
                                            bitmap = photoBitmap!!.asImageBitmap(),
                                            contentDescription = "Profile photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                                        )
                                    } else {
                                        Text(
                                            text = profile.initials.ifBlank { "A" },
                                            color = CardWhite,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column {
                                    Text(
                                        text = "${profile.firstName} ${profile.lastName}".trim().ifBlank { profile.username.ifBlank { "Member" } },
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 22.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = profile.email,
                                        color = Color.White.copy(alpha = 0.75f),
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = com.example.localbusinesspromotionapp.data.local.UserSessionManager.getUserLocation(context),
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                        else -> {}
                    }
                }
            }

            // Stats Row: Deals used | Loyalty pts | Total saved
            item {
                val stats = if (profileState is ProfileState.Success) {
                    (profileState as ProfileState.Success).profile.stats
                } else {
                    UserStats(dealsUsed = 12, loyaltyPts = 350, totalSavedAmount = "₹1,450")
                }

                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, CardBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfileStatItem(
                                value = "${stats.dealsUsed}",
                                label = "Deals used",
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.RedemptionHistory.route) }
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(36.dp)
                                    .background(CardBorder)
                            )
                            ProfileStatItem(
                                value = "${stats.loyaltyPts}",
                                label = "Loyalty pts",
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.LoyaltyCards.route) }
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(36.dp)
                                    .background(CardBorder)
                            )
                            ProfileStatItem(
                                value = stats.totalSavedAmount,
                                label = "Total saved",
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.VoucherWallet.route) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Exactly 7 Menu Items (No section label)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CardWhite),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Column {
                            // 1. Edit Profile
                            ProfileMenuRow(
                                icon = Icons.Default.Edit,
                                title = "Edit Profile",
                                onClick = { navController.navigate(Screen.EditProfile.route) }
                            )
                            HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                            // 2. Favourites
                            ProfileMenuRow(
                                icon = Icons.Default.Favorite,
                                title = "Favourites",
                                onClick = { navController.navigate(Screen.Saved.route) }
                            )
                            HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                            // 3. Redemption History
                            ProfileMenuRow(
                                icon = Icons.Default.ReceiptLong,
                                title = "Redemption History",
                                onClick = { navController.navigate(Screen.RedemptionHistory.route) }
                            )
                            HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                            // 4. Loyalty Points
                            ProfileMenuRow(
                                icon = Icons.Default.CardGiftcard,
                                title = "Loyalty Points",
                                onClick = { navController.navigate(Screen.LoyaltyCards.route) }
                            )
                            HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                            // 5. Notifications
                            ProfileMenuRow(
                                icon = Icons.Default.NotificationsNone,
                                title = "Notifications",
                                onClick = { navController.navigate(Screen.NotificationSettings.route) }
                            )
                            HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                            // 6. Settings
                            ProfileMenuRow(
                                icon = Icons.Default.Settings,
                                title = "Settings",
                                onClick = { navController.navigate(Screen.Settings.route) }
                            )
                            HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                            // 7. Rate LocalBoost
                            ProfileMenuRow(
                                icon = Icons.Default.StarRate,
                                title = "Rate LocalBoost",
                                onClick = {
                                    Toast.makeText(context, "Thank you for rating LocalBoost ⭐⭐⭐⭐⭐", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    }
                }
            }

            // Log Out Button at the bottom of Profile section
            item {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = {
                        com.example.localbusinesspromotionapp.data.local.UserSessionManager.clearSession(context)
                        com.example.localbusinesspromotionapp.data.FirebaseAuthRepository().logout()
                        Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
                        navController.navigate(Screen.Auth.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = CardWhite),
                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.4f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = Color.Red,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Log Out",
                        color = Color.Red,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(28.dp)) }
        }
    }
}

@Composable
private fun ProfileStatItem(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            fontWeight = FontWeight.Black,
            color = PrimaryOrange
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextMutedGray,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Colored Icon Container (Soft Orange background with Primary Orange Icon)
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(PrimaryOrange.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryOrange,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TextDarkGray,
            modifier = Modifier.weight(1f)
        )

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextMutedGray,
            modifier = Modifier.size(20.dp)
        )
    }
}
