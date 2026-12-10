package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import kotlinx.coroutines.delay

import com.example.localbusinesspromotionapp.data.FirebaseAuthRepository

@Composable
fun SplashScreen(navController: NavController) {
    val context = androidx.compose.ui.platform.LocalContext.current

    val navigateToNext = {
        if (com.example.localbusinesspromotionapp.data.local.UserSessionManager.isLoggedIn(context)) {
            navController.navigate(Screen.CustomerHome.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        } else {
            navController.navigate(Screen.Onboarding.route) {
                popUpTo(Screen.Splash.route) { inclusive = true }
            }
        }
    }

    // Animation States
    val infiniteTransition = rememberInfiniteTransition(label = "Radar")
    
    // Pulse animation for rings
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Pulse"
    )

    // Entrance animations
    val contentAlpha = remember { Animatable(0f) }
    val contentScale = remember { Animatable(0.8f) }
    val textOffsetY = remember { Animatable(20f) }

    LaunchedEffect(key1 = true) {
        // Entrance sequence
        contentAlpha.animateTo(1f, animationSpec = tween(1000))
        contentScale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        textOffsetY.animateTo(0f, animationSpec = tween(800))
        
        delay(2500)

        // Route to next destination
        navigateToNext()
    }

    // Soft blinking for "Tap to continue"
    val footerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Blink"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A0A))
            .clickable { navigateToNext() },
        contentAlignment = Alignment.Center
    ) {
        // Radar/Sonar Background Effect with pulsing
        Box(
            modifier = Modifier
                .size(450.dp * pulseScale)
                .alpha(0.5f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            LocalBoostOrange.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            
            // Drawing concentric rings with pulse
            for (i in 1..3) {
                drawCircle(
                    color = LocalBoostOrange.copy(alpha = (0.1f / i) * (2f - pulseScale)),
                    radius = (180.dp.toPx() + (i * 100).dp.toPx()) * pulseScale * 0.8f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Decorative Dots
            drawCircle(
                color = LocalBoostOrange.copy(alpha = 0.4f),
                radius = 3.dp.toPx(),
                center = center.copy(
                    x = center.x - 120.dp.toPx() * pulseScale, 
                    y = center.y + 140.dp.toPx() * pulseScale
                )
            )
            drawCircle(
                color = LocalBoostOrange.copy(alpha = 0.3f),
                radius = 2.dp.toPx(),
                center = center.copy(
                    x = center.x + 150.dp.toPx() * (2f - pulseScale), 
                    y = center.y - 180.dp.toPx() * pulseScale
                )
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(contentScale.value)
                .alpha(contentAlpha.value)
                .offset(y = textOffsetY.value.dp)
        ) {
            // Rounded App Icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(LocalBoostOrange),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(48.dp))

            // Brand Name
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = Color.White)) {
                        append("Local")
                    }
                    withStyle(style = SpanStyle(color = LocalBoostOrange)) {
                        append("|")
                    }
                    withStyle(style = SpanStyle(color = Color.White)) {
                        append("Boost")
                    }
                },
                fontSize = 52.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Slogan
            Text(
                text = "DISCOVER · SUPPORT · GROW LOCAL",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }

        // Footer Section
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Three Dots
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)))
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(LocalBoostOrange))
                Spacer(modifier = Modifier.width(12.dp))
                Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)))
            }
            
            Spacer(modifier = Modifier.height(100.dp))
            
            Text(
                text = "Tap anywhere to continue",
                color = Color.White.copy(alpha = footerAlpha),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "v2.4.1",
                color = Color.White.copy(alpha = 0.15f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Light
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    val navController = rememberNavController()
    com.example.localbusinesspromotionapp.ui.theme.LocalBusinessPromotionAppTheme {
        SplashScreen(navController)
    }
}
