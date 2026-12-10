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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.models.ChangePasswordRequest
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.ElectricEmber
import com.example.localbusinesspromotionapp.ui.theme.FrostedCardBorder
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PureWhite
import com.example.localbusinesspromotionapp.ui.theme.SlateGray
import com.example.localbusinesspromotionapp.ui.theme.WarmCreamBg
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthState
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthViewModel

@Composable
fun ChangePasswordScreen(
    navController: NavController,
    viewModel: AuthViewModel = viewModel()
) {
    var selectedMode by remember { mutableIntStateOf(0) } // 0 = Forgot Password (Email Reset), 1 = Update Password
    var email by remember { mutableStateOf("") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf("") }

    val authState by viewModel.changePasswordState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCreamBg)
            .verticalScroll(rememberScrollState())
    ) {
        // Deep Navy Header Gradient Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyHeaderGradient)
                .padding(top = 36.dp, bottom = 28.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PureWhite)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("⚡ LocalBoost", fontSize = 22.sp, fontWeight = FontWeight.Black, color = PureWhite)
                    Text("Password & Security Center", fontSize = 13.sp, color = PureWhite.copy(alpha = 0.7f))
                }
            }
        }

        // Ultra-Premium Container Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            border = BorderStroke(1.dp, FrostedCardBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Segmented Mode Switcher [ Reset via Email | Update Password ]
                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(4.dp)
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedMode == 0) PureWhite else Color.Transparent)
                                .clickable {
                                    selectedMode = 0
                                    localError = ""
                                    viewModel.resetState()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Forgot Password",
                                fontWeight = if (selectedMode == 0) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = if (selectedMode == 0) ElectricEmber else SlateGray
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selectedMode == 1) PureWhite else Color.Transparent)
                                .clickable {
                                    selectedMode = 1
                                    localError = ""
                                    viewModel.resetState()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Update Password",
                                fontWeight = if (selectedMode == 1) FontWeight.ExtraBold else FontWeight.Medium,
                                fontSize = 13.sp,
                                color = if (selectedMode == 1) ElectricEmber else SlateGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (selectedMode == 0) {
                    /* ─────────────────────────────────────────────────────────────
                       MODE 0: FORGOT PASSWORD (EMAIL RESET)
                    ───────────────────────────────────────────────────────────── */
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(ElectricEmber.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = ElectricEmber, modifier = Modifier.size(30.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        "Reset Your Password 🔑",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF111827)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Enter your registered email address below. We'll send an official password reset link immediately.",
                        fontSize = 13.sp,
                        color = SlateGray,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    AuthInputField(
                        label = "REGISTERED EMAIL ADDRESS",
                        placeholder = "arjun@example.com",
                        value = email,
                        onValueChange = { email = it },
                        keyboardType = KeyboardType.Email
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            localError = ""
                            if (email.isBlank() || !email.contains("@")) {
                                localError = "Please enter a valid registered email address."
                            } else {
                                viewModel.sendForgotPasswordReset(email)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricEmber),
                        shape = RoundedCornerShape(16.dp),
                        enabled = authState !is AuthState.Loading
                    ) {
                        if (authState is AuthState.Loading) {
                            CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Send Reset Link & Email ✉️", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                        }
                    }

                    if (authState is AuthState.PasswordResetSent) {
                        Spacer(modifier = Modifier.height(20.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                            border = BorderStroke(1.dp, Color(0xFFA5D6A7))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MarkEmailRead, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Password Reset Email Sent!", fontWeight = FontWeight.Black, color = Color(0xFF2E7D32), fontSize = 15.sp)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "An official reset link has been dispatched to $email.\n\nOpen your email inbox, tap the link to reset your password, and then return to sign in.",
                                    fontSize = 13.sp,
                                    color = Color(0xFF1B5E20),
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        viewModel.resetState()
                                        navController.navigate(Screen.Auth.route) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(44.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Return to Sign In →", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                                }
                            }
                        }
                    }

                    if (localError.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        AuthErrorBanner(localError)
                    }

                    if (authState is AuthState.Error) {
                        Spacer(modifier = Modifier.height(14.dp))
                        AuthErrorBanner((authState as AuthState.Error).message)
                    }

                } else {
                    /* ─────────────────────────────────────────────────────────────
                       MODE 1: UPDATE PASSWORD (LOGGED IN USER)
                    ───────────────────────────────────────────────────────────── */
                    Text(
                        "Update Password 🔐",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF111827)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Choose a strong new password to protect your account.",
                        fontSize = 13.sp,
                        color = SlateGray
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    PasswordInputField("CURRENT PASSWORD", currentPassword, onValueChange = { currentPassword = it })
                    Spacer(modifier = Modifier.height(14.dp))
                    PasswordInputField("NEW PASSWORD", newPassword, onValueChange = { newPassword = it }, showStrength = true)
                    Spacer(modifier = Modifier.height(14.dp))
                    PasswordInputField(
                        "CONFIRM NEW PASSWORD",
                        confirmPassword,
                        onValueChange = { confirmPassword = it },
                        isConfirmed = confirmPassword == newPassword && confirmPassword.isNotEmpty()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    RequirementItem("At least 8 characters", newPassword.length >= 8)
                    RequirementItem("Contains uppercase letter", newPassword.any { it.isUpperCase() })
                    RequirementItem("Contains number", newPassword.any { it.isDigit() })
                    RequirementItem("Contains special character (@, #, $...)", newPassword.any { !it.isLetterOrDigit() })

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            localError = ""
                            when {
                                currentPassword.isBlank() || newPassword.isBlank() ->
                                    localError = "Please enter your current and new password."
                                newPassword != confirmPassword ->
                                    localError = "Passwords do not match."
                                newPassword.length < 8 ->
                                    localError = "Password must be at least 8 characters."
                                else -> viewModel.changePassword(ChangePasswordRequest(currentPassword, newPassword))
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricEmber),
                        shape = RoundedCornerShape(16.dp),
                        enabled = authState !is AuthState.Loading
                    ) {
                        if (authState is AuthState.Loading) {
                            CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                        } else {
                            Text("Update Password →", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                        }
                    }

                    if (localError.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        AuthErrorBanner(localError)
                    }

                    if (authState is AuthState.Error) {
                        Spacer(modifier = Modifier.height(14.dp))
                        AuthErrorBanner((authState as AuthState.Error).message)
                    } else if (authState is AuthState.Success) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                        ) {
                            Text(
                                "Password updated successfully!",
                                color = Color(0xFF2E7D32),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(14.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TextButton(
                        onClick = {
                            selectedMode = 0
                            viewModel.resetState()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Forgot current password? Reset via email →", color = ElectricEmber, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun PasswordInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    showStrength: Boolean = false,
    isConfirmed: Boolean = false
) {
    Column {
        Text(
            label,
            color = SlateGray,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite,
                unfocusedBorderColor = FrostedCardBorder,
                focusedBorderColor = ElectricEmber
            ),
            trailingIcon = {
                if (isConfirmed) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF2E7D32))
                } else {
                    Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = SlateGray)
                }
            },
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            singleLine = true
        )
        if (showStrength && value.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (value.length >= 8) 1.0f else 0.4f },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = if (value.length >= 8) Color(0xFF2E7D32) else Color(0xFFFFA000),
                trackColor = Color.LightGray.copy(alpha = 0.2f),
                strokeCap = StrokeCap.Round
            )
            Text(
                if (value.length >= 8) "Strength: Strong 💪" else "Strength: Medium",
                color = if (value.length >= 8) Color(0xFF2E7D32) else Color(0xFFFFA000),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun RequirementItem(text: String, isMet: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
        Icon(
            imageVector = if (isMet) Icons.Default.Check else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isMet) Color(0xFF2E7D32) else SlateGray.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text,
            color = if (isMet) Color(0xFF2E7D32) else SlateGray,
            fontSize = 13.sp,
            fontWeight = if (isMet) FontWeight.Bold else FontWeight.Normal
        )
    }
}
