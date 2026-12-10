package com.example.localbusinesspromotionapp.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import com.example.localbusinesspromotionapp.R
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.ElectricEmber
import com.example.localbusinesspromotionapp.ui.theme.FrostedCardBorder
import com.example.localbusinesspromotionapp.ui.theme.NavyGradientStart
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PureWhite
import com.example.localbusinesspromotionapp.ui.theme.SlateGray
import com.example.localbusinesspromotionapp.ui.theme.WarmCreamBg
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthState
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthViewModel

/* ─────────────────────────────────────────────────────────────────
   SHOPPER SIGN UP
───────────────────────────────────────────────────────────────── */

@Composable
fun ShopperSignUpScreen(
    navController: NavController,
    viewModel: AuthViewModel = viewModel()
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf("") }

    val authState by viewModel.authState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.SignUpSuccess -> {
                val profile = state.profile
                navController.navigate(
                    "${Screen.ShopperOtpVerify.route}?email=${profile.email}&isNewSignup=true"
                ) { popUpTo(Screen.ShopperSignUp.route) { inclusive = true } }
            }
            is AuthState.Error -> localError = state.message
            else -> {}
        }
    }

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
                    Text("Customer Portal", fontSize = 13.sp, color = PureWhite.copy(alpha = 0.7f))
                }
            }
        }

        // Ultra-Premium Auth Container Card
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
                // Segmented Tab Selector [ Sign In | Sign Up ]
                AuthTabSelector(
                    selectedTab = 1,
                    onTabSelected = { tab ->
                        if (tab == 0) {
                            viewModel.resetState()
                            navController.navigate(Screen.ShopperSignIn.route) {
                                popUpTo(Screen.ShopperSignUp.route) { inclusive = true }
                            }
                        }
                    },
                    activeColor = ElectricEmber
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "Join LocalBoost 🎉",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF111827)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Create your account to unlock local promotions", fontSize = 13.sp, color = SlateGray)

                Spacer(modifier = Modifier.height(24.dp))

                AuthInputField("FULL NAME", "Arjun Kumar", fullName, { fullName = it })
                Spacer(modifier = Modifier.height(14.dp))
                AuthInputField("EMAIL ADDRESS", "arjun@example.com", email, { email = it }, keyboardType = KeyboardType.Email)
                Spacer(modifier = Modifier.height(14.dp))
                AuthInputField("PHONE NUMBER", "+91 98765 43210", phone, { phone = it }, keyboardType = KeyboardType.Phone)
                Spacer(modifier = Modifier.height(14.dp))
                AuthInputField("PASSWORD", "••••••••", password, { password = it }, isPassword = true)
                Spacer(modifier = Modifier.height(14.dp))
                AuthInputField("CONFIRM PASSWORD", "••••••••", confirmPassword, { confirmPassword = it }, isPassword = true)

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        localError = ""
                        when {
                            fullName.isBlank() || email.isBlank() || password.isBlank() ->
                                localError = "Please fill in all required fields."
                            password != confirmPassword ->
                                localError = "Passwords do not match."
                            password.length < 6 ->
                                localError = "Password must be at least 6 characters."
                            else -> viewModel.signUp(fullName, email, password, isCustomer = true)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricEmber),
                    shape = RoundedCornerShape(16.dp),
                    enabled = authState !is AuthState.Loading
                ) {
                    if (authState is AuthState.Loading) {
                        CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Create Account →", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                    }
                }

                if (localError.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    AuthErrorBanner(localError)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Role Switcher Footer Link
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = buildAnnotatedString {
                    append("Registering a business instead? ")
                    withStyle(SpanStyle(color = ElectricEmber, fontWeight = FontWeight.Bold)) { append("Merchant Sign Up →") }
                },
                fontSize = 14.sp, color = SlateGray,
                modifier = Modifier.clickable {
                    viewModel.resetState()
                    navController.navigate(Screen.BusinessSignUp.route)
                }
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/* ─────────────────────────────────────────────────────────────────
   SHOPPER SIGN IN
───────────────────────────────────────────────────────────────── */

@Composable
fun ShopperSignInScreen(
    navController: NavController,
    viewModel: AuthViewModel = viewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf("") }

    val authState by viewModel.authState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(authState) {
        when (val state = authState) {
            is AuthState.SignInSuccess -> {
                val profile = state.profile
                if (profile.emailVerified) {
                    UserSessionManager.saveSession(context, profile.email, profile.name, "customer")
                    navController.navigate(Screen.CustomerHome.route) { popUpTo(0) { inclusive = true } }
                } else {
                    viewModel.resendEmailOtp(profile.email)
                    navController.navigate(
                        "${Screen.ShopperOtpVerify.route}?email=${profile.email}&isNewSignup=false"
                    ) { popUpTo(Screen.ShopperSignIn.route) { inclusive = true } }
                }
            }
            is AuthState.Error -> localError = state.message
            else -> {}
        }
    }

    val googleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val signInResult = com.example.localbusinesspromotionapp.data.GoogleAuthManager.parseSignInResult(result.data)
        signInResult.onSuccess { account ->
            viewModel.signInWithGoogle(
                idToken = account.idToken,
                email = account.email,
                name = account.displayName,
                photoUrl = account.photoUrl,
                role = "customer"
            )
        }.onFailure { err ->
            if (err is com.google.android.gms.common.api.ApiException && err.statusCode == 12501) {
                android.util.Log.d("ShopperSignIn", "User cancelled Google Sign-In")
            } else {
                Toast.makeText(context, err.message ?: "Google Sign-In failed", Toast.LENGTH_SHORT).show()
            }
        }
    }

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
                    Text("Customer Portal", fontSize = 13.sp, color = PureWhite.copy(alpha = 0.7f))
                }
            }
        }

        // Ultra-Premium Auth Container Card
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
                // Segmented Tab Selector [ Sign In | Sign Up ]
                AuthTabSelector(
                    selectedTab = 0,
                    onTabSelected = { tab ->
                        if (tab == 1) {
                            viewModel.resetState()
                            navController.navigate(Screen.ShopperSignUp.route) {
                                popUpTo(Screen.ShopperSignIn.route) { inclusive = true }
                            }
                        }
                    },
                    activeColor = ElectricEmber
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "Welcome back 👋",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF111827)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Sign in to discover local deals & rewards", fontSize = 13.sp, color = SlateGray)

                Spacer(modifier = Modifier.height(24.dp))

                AuthInputField("EMAIL ADDRESS", "arjun@example.com", email, { email = it }, keyboardType = KeyboardType.Email)
                Spacer(modifier = Modifier.height(16.dp))
                AuthInputField("PASSWORD", "••••••••", password, { password = it }, isPassword = true)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        "Forgot password?",
                        color = ElectricEmber, fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp).clickable {
                            navController.navigate(Screen.ChangePassword.route)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        localError = ""
                        if (email.isBlank() || password.isBlank()) {
                            localError = "Please enter your email and password."
                        } else {
                            viewModel.signIn(email, password)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricEmber),
                    shape = RoundedCornerShape(16.dp),
                    enabled = authState !is AuthState.Loading
                ) {
                    if (authState is AuthState.Loading) {
                        CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Sign In →", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                GoogleSSOButton(onClick = {
                    googleLauncher.launch(com.example.localbusinesspromotionapp.data.GoogleAuthManager.getGoogleSignInIntent(context))
                })

                if (localError.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    AuthErrorBanner(localError)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Role Switcher Footer Link
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = buildAnnotatedString {
                    append("Are you a Business Owner? ")
                    withStyle(SpanStyle(color = ElectricEmber, fontWeight = FontWeight.Bold)) { append("Merchant Portal →") }
                },
                fontSize = 14.sp, color = SlateGray,
                modifier = Modifier.clickable {
                    viewModel.resetState()
                    navController.navigate(Screen.BusinessSignIn.route)
                }
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/* ─────────────────────────────────────────────────────────────────
   SHARED SUB-COMPOSABLES
───────────────────────────────────────────────────────────────── */

@Composable
internal fun AuthTabSelector(
    selectedTab: Int, // 0 = Sign In, 1 = Sign Up
    onTabSelected: (Int) -> Unit,
    activeColor: Color = ElectricEmber
) {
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
                    .background(if (selectedTab == 0) PureWhite else Color.Transparent)
                    .clickable { onTabSelected(0) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sign In",
                    fontWeight = if (selectedTab == 0) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 14.sp,
                    color = if (selectedTab == 0) activeColor else SlateGray
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (selectedTab == 1) PureWhite else Color.Transparent)
                    .clickable { onTabSelected(1) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Sign Up",
                    fontWeight = if (selectedTab == 1) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 14.sp,
                    color = if (selectedTab == 1) activeColor else SlateGray
                )
            }
        }
    }
}

@Composable
internal fun AuthRoleHeaderTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(40.dp))
    }
}

@Composable
internal fun AuthErrorBanner(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Red.copy(alpha = 0.1f))
            .border(1.dp, Color.Red.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(message, color = Color.Red, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun GoogleSSOButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, FrostedCardBorder)
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_google_logo),
            contentDescription = "Google Logo",
            tint = Color.Unspecified,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text("Continue with Google", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = SlateGray)
    }
}
