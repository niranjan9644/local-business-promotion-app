package com.example.localbusinesspromotionapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.maskEmail
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.CardBorder
import com.example.localbusinesspromotionapp.ui.theme.CardWhite
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthState
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailOtpVerificationScreen(
    navController: NavController,
    email: String,
    role: String = "customer",
    isNewSignup: Boolean = false,
    // Optional override: if set, navigates here after successful OTP verification
    postSuccessRoute: String? = null,
    viewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    var otpValues by remember { mutableStateOf(List(6) { "" }) }
    var inlineError by remember { mutableStateOf("") }
    var timerSeconds by remember { mutableIntStateOf(30) }
    var isTimerActive by remember { mutableStateOf(true) }
    var isRateLocked by remember { mutableStateOf(false) }
    var currentOtpCode by remember { mutableStateOf("") }

    val authState by viewModel.authState.collectAsState()
    val focusRequesters = remember { List(6) { FocusRequester() } }

    // Resend Timer Countdown (30s)
    LaunchedEffect(isTimerActive, timerSeconds) {
        if (isTimerActive && timerSeconds > 0) {
            delay(1000L)
            timerSeconds--
        } else if (timerSeconds == 0) {
            isTimerActive = false
        }
    }

    // Handle ViewModel States
    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.EmailOtpVerified -> {
                inlineError = ""
                Toast.makeText(context, "Email verified successfully!", Toast.LENGTH_SHORT).show()

                // Mark session as logged in ONLY NOW after OTP is verified
                com.example.localbusinesspromotionapp.data.local.UserSessionManager.saveSession(
                    context = context,
                    email = email,
                    role = role
                )

                val target = postSuccessRoute ?: when {
                    isNewSignup -> Screen.LocationPermission.route
                    else -> Screen.CustomerHome.route
                }
                navController.navigate(target) {
                    // Clear all auth screens from the back stack
                    popUpTo(0) { inclusive = false }
                }
            }
            is AuthState.EmailOtpSent -> {
                inlineError = ""
                timerSeconds = 30
                isTimerActive = true
                otpValues = List(6) { "" }
                Toast.makeText(context, "New 6-digit OTP code sent to your email!", Toast.LENGTH_SHORT).show()
            }
            is AuthState.OtpError -> {
                inlineError = state.message
            }
            is AuthState.TooManyRequests -> {
                inlineError = state.message
                isRateLocked = true
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Email Verification", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(NavyHeaderGradient)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Main Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Envelope Icon
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(PrimaryOrange.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = PrimaryOrange,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("Enter Verification Code", fontSize = 20.sp, fontWeight = FontWeight.Black, color = TextDarkGray)
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Enter the 6-digit code sent to your email",
                        fontSize = 13.sp,
                        color = TextMutedGray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = maskEmail(email),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Info Banner for Testing & Guidance
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PrimaryOrange.copy(alpha = 0.08f))
                            .border(1.dp, PrimaryOrange.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📩 6-digit OTP code is generated & stored in Firestore (collection 'emailOtps'). Check your inbox or enter your 6-digit code below.",
                            color = TextDarkGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 6-Digit PIN Boxes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (i in 0 until 6) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (inlineError.isNotBlank()) Color.Red else PrimaryOrange,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { focusRequesters[i].requestFocus() },
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.text.BasicTextField(
                                    value = otpValues[i],
                                    onValueChange = { newValue: String ->
                                        val digitsOnly = newValue.filter { it.isDigit() }
                                        if (digitsOnly.length == 6) {
                                            otpValues = digitsOnly.map { it.toString() }
                                            focusRequesters[5].requestFocus()
                                        } else if (digitsOnly.length <= 1) {
                                            val newOtp = otpValues.toMutableList()
                                            newOtp[i] = digitsOnly
                                            otpValues = newOtp
                                            inlineError = ""

                                            if (digitsOnly.isNotEmpty() && i < 5) {
                                                focusRequesters[i + 1].requestFocus()
                                            }
                                        }
                                    },
                                    modifier = Modifier.focusRequester(focusRequesters[i]),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = if (i == 5) ImeAction.Done else ImeAction.Next
                                    ),
                                    textStyle = androidx.compose.ui.text.TextStyle(
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center,
                                        color = Color(0xFF12122B)
                                    )
                                )
                            }
                        }
                    }

                    // Inline Error Display
                    if (inlineError.isNotBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Red.copy(alpha = 0.1f))
                                .border(1.dp, Color.Red.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = inlineError,
                                color = Color.Red,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // Submit Verification Button
                    Button(
                        onClick = {
                            val code = otpValues.joinToString("")
                            if (code.length != 6) {
                                inlineError = "Please enter all 6 digits of the OTP code."
                                return@Button
                            }
                            viewModel.verifyEmailOtp(email, code)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        enabled = authState !is AuthState.Loading && !isRateLocked
                    ) {
                        if (authState is AuthState.Loading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Verify Code →", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Resend OTP Section
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Didn't receive code? ", fontSize = 13.sp, color = TextMutedGray)
                        TextButton(
                            onClick = {
                                if (!isTimerActive && !isRateLocked) {
                                    otpValues = List(6) { "" }
                                    inlineError = ""
                                    viewModel.resendEmailOtp(email)
                                }
                            },
                            enabled = !isTimerActive && !isRateLocked
                        ) {
                            Text(
                                text = if (isTimerActive) "Resend in ${timerSeconds}s" else "Resend Code",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isTimerActive || isRateLocked) TextMutedGray else PrimaryOrange
                            )
                        }
                    }
                }
            }
        }
    }
}
