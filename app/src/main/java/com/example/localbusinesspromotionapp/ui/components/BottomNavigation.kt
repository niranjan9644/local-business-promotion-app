package com.example.localbusinesspromotionapp.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.FirebaseAuthRepository
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.CharcoalObsidian
import com.example.localbusinesspromotionapp.ui.theme.ElectricEmber
import com.example.localbusinesspromotionapp.ui.theme.FrostedCardBorder
import com.example.localbusinesspromotionapp.ui.theme.PureWhite
import com.example.localbusinesspromotionapp.ui.theme.SlateGray

/**
 * Modern 4-Tab Bottom Navigation Bar: Home, Deals, Console (Role-Gated), Profile
 */
@Composable
fun CustomerBottomNav(navController: NavController, currentRoute: String?) {
    LocalBoostBottomNav(navController = navController, currentRoute = currentRoute, isMerchant = false)
}

@Composable
fun BusinessBottomNav(navController: NavController, currentRoute: String?) {
    LocalBoostBottomNav(navController = navController, currentRoute = currentRoute, isMerchant = true)
}

@Composable
fun LocalBoostBottomNav(
    navController: NavController,
    currentRoute: String?,
    isMerchant: Boolean = false
) {
    val authRepo = remember { FirebaseAuthRepository() }
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shadowElevation = 16.dp,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 1: Home
            BottomNavItem(
                label = "Home",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                isSelected = currentRoute == Screen.CustomerHome.route || currentRoute == Screen.BusinessDashboard.route,
                onClick = {
                    val target = if (isMerchant) Screen.BusinessDashboard.route else Screen.CustomerHome.route
                    navController.navigate(target) {
                        popUpTo(target) { inclusive = true }
                    }
                }
            )

            // Tab 2: Deals
            BottomNavItem(
                label = "Deals",
                selectedIcon = Icons.Filled.LocalOffer,
                unselectedIcon = Icons.Outlined.LocalOffer,
                isSelected = currentRoute == Screen.Deals.route,
                onClick = {
                    navController.navigate(Screen.Deals.route) {
                        popUpTo(Screen.CustomerHome.route)
                    }
                }
            )

            // Tab 3: Console (Role-Gated — Merchants only)
            BottomNavItem(
                label = "Console",
                selectedIcon = Icons.Filled.BusinessCenter,
                unselectedIcon = Icons.Outlined.BusinessCenter,
                isSelected = currentRoute == Screen.BusinessDashboard.route || currentRoute == Screen.CreateCampaign.route || currentRoute == Screen.Analytics.route,
                onClick = {
                    navController.navigate(Screen.BusinessDashboard.route) {
                        popUpTo(Screen.CustomerHome.route)
                    }
                }
            )

            // Tab 4: Profile
            BottomNavItem(
                label = "Profile",
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                isSelected = currentRoute == Screen.Profile.route,
                onClick = {
                    navController.navigate(Screen.Profile.route) {
                        popUpTo(Screen.CustomerHome.route)
                    }
                }
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) ElectricEmber else SlateGray,
        animationSpec = tween(300),
        label = "IconColor"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = if (isSelected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = iconColor
        )
        if (isSelected) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(ElectricEmber)
            )
        }
    }
}
