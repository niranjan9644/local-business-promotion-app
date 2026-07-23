package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthState
import com.example.localbusinesspromotionapp.data.models.LoginRequest

// Design System Colors (matching image)
private val LocalBoostOrange = Color(0xFFFF5733)
private val LocalBoostHeaderBg = Color(0xFFFDF2F0)
private val LocalBoostBg = Color(0xFFF9F7F2)

@Composable
fun AuthScreen(navController: NavController, viewModel: AuthViewModel = viewModel()) {
    var isSignUpMode by remember { mutableStateOf(false) }
    var isCustomer by remember { mutableStateOf(true) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf("") }
    
    val authState by viewModel.authState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LocalBoostBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            // Logo
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = Color.Black)) { append("Local") }
                    withStyle(style = SpanStyle(color = LocalBoostOrange)) { append("|") }
                    withStyle(style = SpanStyle(color = Color.Black)) { append("Boost") }
                },
                fontSize = 42.sp,
                fontWeight = FontWeight.Black
            )
            
            Text(
                text = if (isSignUpMode) "Create a new account" else "Sign in to your account",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (isSignUpMode) {
                // Toggle Switch for Role
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, Color.LightGray.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(2.dp)
                            .background(if (isCustomer) LocalBoostOrange else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable { isCustomer = true },
                        contentAlignment = Alignment.Center
                    ) { Text("Customer", color = if (isCustomer) Color.White else Color.Gray, fontWeight = FontWeight.Bold) }
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(2.dp)
                            .background(if (!isCustomer) LocalBoostOrange else Color.Transparent, RoundedCornerShape(10.dp))
                            .clickable { isCustomer = false },
                        contentAlignment = Alignment.Center
                    ) { Text("Business Owner", color = if (!isCustomer) Color.White else Color.Gray, fontWeight = FontWeight.Bold) }
                }
                Spacer(modifier = Modifier.height(24.dp))
                
                SignUpField(label = "FULL NAME", placeholder = "Arjun Kumar", value = fullName, onValueChange = { fullName = it })
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Common Fields
            SignUpField(label = "EMAIL", placeholder = "arjun@email.com", value = email, onValueChange = { email = it })
            Spacer(modifier = Modifier.height(16.dp))
            SignUpField(label = "PASSWORD", placeholder = if (isSignUpMode) "Create a strong password" else "Enter password", value = password, onValueChange = { password = it }, isPassword = true)
            
            if (isSignUpMode) {
                Spacer(modifier = Modifier.height(16.dp))
                SignUpField(label = "CONFIRM PASSWORD", placeholder = "Repeat password", value = confirmPassword, onValueChange = { confirmPassword = it }, isPassword = true)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action Button
            Button(
                onClick = {
                    localError = ""
                    if (isSignUpMode) {
                        if (password != confirmPassword) {
                            localError = "Passwords do not match."
                            return@Button
                        }
                        if (password.length < 6) {
                            localError = "Password must be at least 6 characters."
                            return@Button
                        }
                        viewModel.signUp(fullName, email, password, isCustomer)
                    } else {
                        viewModel.signIn(email, password)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange),
                shape = RoundedCornerShape(16.dp),
                enabled = authState !is AuthState.Loading
            ) {
                if (authState is AuthState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(if (isSignUpMode) "Create Account →" else "Sign In →", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            // Error handling
            if (localError.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(localError, color = Color.Red, fontSize = 14.sp)
            } else if (authState is AuthState.Error) {
                Spacer(modifier = Modifier.height(8.dp))
                Text((authState as AuthState.Error).message, color = Color.Red, fontSize = 14.sp)
            }
            
            // State handling routing
            LaunchedEffect(authState) {
                when (authState) {
                    is AuthState.SignUpSuccess -> {
                        if (isCustomer) {
                            navController.navigate(Screen.CustomerHome.route) { popUpTo(Screen.Auth.route) { inclusive = true } }
                        } else {
                            navController.navigate(Screen.BusinessDashboard.route) { popUpTo(Screen.Auth.route) { inclusive = true } }
                        }
                    }
                    is AuthState.SignInSuccess -> {
                        val role = (authState as AuthState.SignInSuccess).role
                        if (role == "business") {
                            navController.navigate(Screen.BusinessDashboard.route) { popUpTo(Screen.Auth.route) { inclusive = true } }
                        } else {
                            navController.navigate(Screen.CustomerHome.route) { popUpTo(Screen.Auth.route) { inclusive = true } }
                        }
                    }
                    else -> {}
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Footer Toggle
            Row(horizontalArrangement = Arrangement.Center) {
                Text(if (isSignUpMode) "Already have an account? " else "Don't have an account? ", color = Color.Gray, fontSize = 14.sp)
                Text(
                    if (isSignUpMode) "Sign In" else "Sign Up", 
                    color = LocalBoostOrange, 
                    fontSize = 14.sp, 
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        isSignUpMode = !isSignUpMode
                        viewModel.resetState()
                        localError = ""
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpField(label: String, placeholder: String, value: String, onValueChange: (String) -> Unit, isPassword: Boolean = false) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = Color.Gray.copy(alpha = 0.5f)) },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                focusedBorderColor = LocalBoostOrange
            ),
            singleLine = true,
            visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AuthScreenPreview() {
    val navController = rememberNavController()
    AuthScreen(navController)
}
