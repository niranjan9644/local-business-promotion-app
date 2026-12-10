package com.example.localbusinesspromotionapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.FirebaseAuthRepository
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.CardBorder
import com.example.localbusinesspromotionapp.ui.theme.CardWhite
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authRepository = remember { FirebaseAuthRepository() }

    var pushNotifications by remember { mutableStateOf(true) }
    var flashDealAlerts by remember { mutableStateOf(true) }
    var alwaysOnLocation by remember { mutableStateOf(true) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold, color = Color.White) },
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
                .padding(20.dp)
        ) {
            // Section 1: PREFERENCES
            Text(
                text = "PREFERENCES",
                color = TextMutedGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column {
                    // 1. Push Notifications
                    SettingsToggleRow(
                        icon = Icons.Default.Notifications,
                        title = "Push Notifications",
                        checked = pushNotifications,
                        onCheckedChange = { pushNotifications = it }
                    )
                    HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                    // 2. Flash Deal Alerts
                    SettingsToggleRow(
                        icon = Icons.Default.FlashOn,
                        title = "Flash Deal Alerts",
                        checked = flashDealAlerts,
                        onCheckedChange = { flashDealAlerts = it }
                    )
                    HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                    // 3. Always-on Location
                    SettingsToggleRow(
                        icon = Icons.Default.LocationOn,
                        title = "Always-on Location",
                        checked = alwaysOnLocation,
                        onCheckedChange = {
                            alwaysOnLocation = it
                            val modeStr = if (it) "Always" else "While Using App"
                            UserSessionManager.saveUserLocation(context, UserSessionManager.getUserLocation(context))
                            Toast.makeText(context, "Location Tracking set to $modeStr", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: ACCOUNT
            Text(
                text = "ACCOUNT",
                color = TextMutedGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column {
                    // 1. Change Password
                    SettingsNavRow(
                        icon = Icons.Default.Lock,
                        title = "Change Password",
                        onClick = { navController.navigate(Screen.ChangePassword.route) }
                    )
                    HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                    // 2. Linked Accounts
                    SettingsNavRow(
                        icon = Icons.Default.Link,
                        title = "Linked Accounts",
                        onClick = {
                            Toast.makeText(context, "Google Account Linked (alex@localboost.app)", Toast.LENGTH_SHORT).show()
                        }
                    )
                    HorizontalDivider(color = CardBorder, thickness = 0.5.dp)

                    // 3. Delete Account (Warning Red)
                    SettingsNavRow(
                        icon = Icons.Default.DeleteForever,
                        title = "Delete Account",
                        isDestructive = true,
                        onClick = { showDeleteDialog = true }
                    )
                }
            }
        }
    }

    // Delete Account Confirmation Dialog
    var deleteInput by remember { mutableStateOf("") }
    var deletePasswordInput by remember { mutableStateOf("") }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var reAuthErrorMessage by remember { mutableStateOf<String?>(null) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteDialog = false },
            title = { Text("Delete Account Permanently?", fontWeight = FontWeight.Bold, color = Color.Red) },
            text = {
                Column {
                    Text(
                        text = "This action is PERMANENT and CANNOT BE UNDONE. The following data will be permanently deleted:\n" +
                                "• Your profile and authentication credentials\n" +
                                "• Saved deals, vouchers, and saved businesses\n" +
                                "• Redemption history and rewards points\n" +
                                "• Business listings, active campaigns, and inventory (for merchants)\n\n" +
                                "To confirm deletion, please type DELETE below:",
                        color = TextDarkGray,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    androidx.compose.material3.OutlinedTextField(
                        value = deleteInput,
                        onValueChange = { deleteInput = it },
                        placeholder = { Text("Type DELETE to confirm") },
                        singleLine = true,
                        enabled = !isDeletingAccount,
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Red,
                            unfocusedBorderColor = CardBorder
                        )
                    )
                    
                    if (reAuthErrorMessage != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "🔒 Security Verification Required",
                            color = Color.Red,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Please enter your password to confirm identity and complete account deletion:",
                            color = TextMutedGray,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        androidx.compose.material3.OutlinedTextField(
                            value = deletePasswordInput,
                            onValueChange = { deletePasswordInput = it },
                            placeholder = { Text("Enter your account password") },
                            singleLine = true,
                            enabled = !isDeletingAccount,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Red,
                                unfocusedBorderColor = CardBorder
                            )
                        )
                    }

                    if (isDeletingAccount) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color.Red,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Deleting account and data...", fontSize = 12.sp, color = TextMutedGray)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = (deleteInput.trim() == "DELETE") && !isDeletingAccount,
                    onClick = {
                        isDeletingAccount = true
                        reAuthErrorMessage = null
                        scope.launch {
                            val res = authRepository.deleteAccount(password = deletePasswordInput)
                            isDeletingAccount = false
                            if (res.isSuccess) {
                                showDeleteDialog = false
                                deleteInput = ""
                                deletePasswordInput = ""
                                UserSessionManager.clearSession(context)
                                Toast.makeText(context, "Your account has been deleted", Toast.LENGTH_LONG).show()
                                navController.navigate(Screen.Auth.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            } else {
                                val err = res.exceptionOrNull()?.message ?: "Account deletion failed."
                                if (err == "REQUIRES_RECENT_LOGIN" || err.contains("recent authentication", ignoreCase = true)) {
                                    reAuthErrorMessage = "Recent authentication required."
                                } else {
                                    Toast.makeText(context, "Error: $err", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    }
                ) {
                    Text("Delete Permanently", color = if (deleteInput.trim() == "DELETE") Color.Red else Color.Gray, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = {
                        showDeleteDialog = false
                        deleteInput = ""
                        deletePasswordInput = ""
                        reAuthErrorMessage = null
                    }
                ) {
                    Text("Cancel", color = TextDarkGray)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryOrange,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TextDarkGray,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CardWhite,
                checkedTrackColor = PrimaryOrange
            )
        )
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    title: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) Color.Red else PrimaryOrange,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = if (isDestructive) Color.Red else TextDarkGray,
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
