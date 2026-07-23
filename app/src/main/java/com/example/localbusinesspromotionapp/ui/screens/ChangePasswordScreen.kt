package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.AuthState
import com.example.localbusinesspromotionapp.data.models.ChangePasswordRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(navController: NavController, viewModel: AuthViewModel = viewModel()) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val authState by viewModel.changePasswordState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Change Password", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = LocalBoostBg)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(LocalBoostOrange.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = LocalBoostOrange)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Choose a strong password to keep your account secure. It must be different from your last 3 passwords.",
                color = Color.Gray,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(32.dp))
            PasswordInputField("CURRENT PASSWORD", currentPassword, onValueChange = { currentPassword = it })
            
            Spacer(modifier = Modifier.height(24.dp))
            PasswordInputField("NEW PASSWORD", newPassword, onValueChange = { newPassword = it }, showStrength = true)
            
            Spacer(modifier = Modifier.height(24.dp))
            PasswordInputField("CONFIRM NEW PASSWORD", confirmPassword, onValueChange = { confirmPassword = it }, isConfirmed = confirmPassword == newPassword && confirmPassword.isNotEmpty())

            Spacer(modifier = Modifier.height(32.dp))
            RequirementItem("At least 8 characters", newPassword.length >= 8)
            RequirementItem("Contains uppercase letter", newPassword.any { it.isUpperCase() })
            RequirementItem("Contains number", newPassword.any { it.isDigit() })
            RequirementItem("Contains special character (@, #, $...)", newPassword.any { !it.isLetterOrDigit() })

            Spacer(modifier = Modifier.height(32.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3F0))
            ) {
                Row(modifier = Modifier.padding(16.dp)) {
                    VerticalDivider(modifier = Modifier.width(4.dp).height(40.dp), color = LocalBoostOrange)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        "Tip: Use a mix of words, numbers and symbols. Avoid using your name or birthday.",
                        color = Color(0xFFD84315),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
            Button(
                onClick = { 
                    viewModel.changePassword(ChangePasswordRequest(currentPassword, newPassword))
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange),
                shape = RoundedCornerShape(16.dp),
                enabled = authState !is AuthState.Loading
            ) {
                if (authState is AuthState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Update Password", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
            
            if (authState is AuthState.Error) {
                Spacer(modifier = Modifier.height(8.dp))
                Text((authState as AuthState.Error).message, color = Color.Red, fontSize = 14.sp)
            } else if (authState is AuthState.Success) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Password changed successfully!", color = Color(0xFF4CAF50), fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                onClick = { },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Forgot current password?", color = LocalBoostOrange)
            }
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun PasswordInputField(label: String, value: String, onValueChange: (String) -> Unit, showStrength: Boolean = false, isConfirmed: Boolean = false) {
    Column {
        Text(label, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.3f),
                focusedBorderColor = LocalBoostOrange
            ),
            trailingIcon = {
                if (isConfirmed) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.LightGray)
                } else {
                    Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = Color.LightGray)
                }
            },
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
        )
        if (showStrength && value.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { 0.5f },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = Color(0xFFFFA000),
                trackColor = Color.LightGray.copy(alpha = 0.2f),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Text("Strength: Medium", color = Color(0xFFFFA000), fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

@Composable
fun RequirementItem(text: String, isMet: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Icon(
            imageVector = if (isMet) Icons.Default.Check else Icons.Default.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isMet) Color(0xFF4CAF50) else Color.LightGray,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, color = if (isMet) Color(0xFF4CAF50) else Color.Gray, fontSize = 13.sp)
    }
}

@Preview(showBackground = true)
@Composable
fun ChangePasswordScreenPreview() {
    val navController = rememberNavController()
    ChangePasswordScreen(navController)
}
