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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.ElectricEmber
import com.example.localbusinesspromotionapp.ui.theme.FrostedCardBorder
import com.example.localbusinesspromotionapp.ui.theme.NavyGradientStart
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PureWhite
import com.example.localbusinesspromotionapp.ui.theme.SlateGray
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.WarmCreamBg

/**
 * Auth Choice Landing Screen — shown after onboarding or from sign out.
 */
@Composable
fun AuthScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCreamBg)
            .verticalScroll(rememberScrollState())
    ) {
        // Deep Navy Header Gradient Hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyHeaderGradient)
                .padding(top = 50.dp, bottom = 40.dp, start = 24.dp, end = 24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "⚡ LocalBoost",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hyperlocal Promotions & Merchant Discovery",
                    color = PureWhite.copy(alpha = 0.75f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Select your portal to continue",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextDarkGray
            )
            Spacer(modifier = Modifier.height(20.dp))

            // Shopper Card
            AuthRoleCard(
                icon = Icons.Default.ShoppingBag,
                title = "I'm a Shopper",
                badgeText = "CUSTOMER PORTAL 🛍️",
                subtitle = "Discover local deals, earn rewards, and explore nearby businesses",
                buttonLabel = "Continue as Shopper →",
                buttonColor = ElectricEmber,
                onClick = { navController.navigate(Screen.ShopperSignIn.route) }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Business Card
            AuthRoleCard(
                icon = Icons.Default.Storefront,
                title = "I'm a Business Owner",
                badgeText = "MERCHANT CONSOLE 🏬",
                subtitle = "List your business, run flash campaigns, and grow your local footprint",
                buttonLabel = "Continue as Business Owner →",
                buttonColor = NavyGradientStart,
                onClick = { navController.navigate(Screen.BusinessSignIn.route) }
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Quick Direct Links
            Text(
                text = buildAnnotatedString {
                    append("New customer? ")
                    withStyle(SpanStyle(color = ElectricEmber, fontWeight = FontWeight.Bold)) {
                        append("Create Shopper Account")
                    }
                },
                fontSize = 14.sp,
                color = SlateGray,
                modifier = Modifier.clickable { navController.navigate(Screen.ShopperSignUp.route) }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = buildAnnotatedString {
                    append("New business owner? ")
                    withStyle(SpanStyle(color = ElectricEmber, fontWeight = FontWeight.Bold)) {
                        append("Register Business Account")
                    }
                },
                fontSize = 14.sp,
                color = SlateGray,
                modifier = Modifier.clickable { navController.navigate(Screen.BusinessSignUp.route) }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun AuthRoleCard(
    icon: ImageVector,
    title: String,
    badgeText: String,
    subtitle: String,
    buttonLabel: String,
    buttonColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, FrostedCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = buttonColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = badgeText,
                    color = buttonColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(buttonColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = buttonColor, modifier = Modifier.size(32.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF111827))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                subtitle,
                fontSize = 13.sp,
                color = SlateGray,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(buttonLabel, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PureWhite)
            }
        }
    }
}

/**
 * Shared input field used by Shopper and Business auth screens.
 */
@Composable
internal fun AuthInputField(
    label: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    imeAction: ImeAction = ImeAction.Next
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            color = SlateGray,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = SlateGray.copy(alpha = 0.5f), fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite,
                focusedBorderColor = ElectricEmber,
                unfocusedBorderColor = FrostedCardBorder
            ),
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation()
                                   else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction)
        )
    }
}
