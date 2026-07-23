package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState
import com.example.localbusinesspromotionapp.data.models.UserProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController, viewModel: ProfileViewModel = viewModel()) {
    val profileState by viewModel.profileState.collectAsState()
    val updateState by viewModel.updateState.collectAsState()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }

    LaunchedEffect(profileState) {
        if (profileState is ProfileState.Success) {
            val profile = (profileState as ProfileState.Success).profile
            firstName = profile.firstName
            lastName = profile.lastName
            username = profile.username
            phone = profile.phone
            city = profile.city
            bio = profile.bio
            gender = profile.gender
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { navController.popBackStack() }) {
                        Text("Save", color = LocalBoostOrange, fontWeight = FontWeight.Bold)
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
        ) {
            // Profile Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color(0xFF141414))
            )

            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .offset(y = (-40).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Photo
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(LocalBoostOrange),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("AK", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(LocalBoostOrange)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Change photo", color = LocalBoostOrange, fontSize = 14.sp, fontWeight = FontWeight.Medium)

                Spacer(modifier = Modifier.height(32.dp))

                // Form Fields
                EditProfileSection("PERSONAL INFO")
                
                EditProfileField("FIRST NAME", firstName) { firstName = it }
                EditProfileField("LAST NAME", lastName) { lastName = it }
                EditProfileField("USERNAME", username, leadingIcon = Icons.Default.PersonOutline) { username = it }
                EditProfileField("PHONE", phone) { phone = it }
                EditProfileField("CITY", city) { city = it }

                Spacer(modifier = Modifier.height(24.dp))
                EditProfileSection("GENDER")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GenderPill(Modifier.weight(1f), "Male", gender == "Male") { gender = "Male" }
                    GenderPill(Modifier.weight(1f), "Female", gender == "Female") { gender = "Female" }
                    GenderPill(Modifier.weight(1f), "Other", gender == "Other") { gender = "Other" }
                }

                Spacer(modifier = Modifier.height(24.dp))
                EditProfileSection("BIO")
                OutlinedTextField(
                    value = bio,
                    onValueChange = { if (it.length <= 120) bio = it },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.3f)
                    ),
                    supportingText = {
                        Text("${bio.length} / 120", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                )

                Spacer(modifier = Modifier.height(40.dp))
                Button(
                    onClick = { 
                        if (profileState is ProfileState.Success) {
                            val currentProfile = (profileState as ProfileState.Success).profile
                            val initials = firstName.take(1).uppercase() + lastName.take(1).uppercase()
                            viewModel.updateProfile(
                                UserProfile(
                                    firstName = firstName,
                                    lastName = lastName,
                                    username = username,
                                    email = currentProfile.email,
                                    phone = phone,
                                    city = city,
                                    bio = bio,
                                    gender = gender,
                                    initials = initials,
                                    stats = currentProfile.stats
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange),
                    shape = RoundedCornerShape(16.dp),
                    enabled = updateState !is ProfileState.Loading
                ) {
                    if (updateState is ProfileState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Save Changes", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }

                LaunchedEffect(updateState) {
                    if (updateState is ProfileState.Success) {
                        navController.popBackStack()
                        viewModel.resetUpdateState()
                    }
                }
                
                if (updateState is ProfileState.Error) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Error: ${(updateState as ProfileState.Error).message}", color = Color.Red)
                }

                Spacer(modifier = Modifier.height(16.dp))
                TextButton(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Delete Account", color = LocalBoostOrange)
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun EditProfileSection(title: String) {
    Text(
        text = title,
        color = Color.Gray,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth()
    )
}

@Composable
fun EditProfileField(label: String, value: String, leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null, onValueChange: (String) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(label, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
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
            trailingIcon = { Icon(Icons.Default.Edit, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(20.dp)) },
            leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = Color.LightGray) } }
        )
    }
}

@Composable
fun GenderPill(modifier: Modifier, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isSelected) LocalBoostOrange else Color.LightGray.copy(alpha = 0.3f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = if (isSelected) LocalBoostOrange else Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EditProfileScreenPreview() {
    val navController = rememberNavController()
    EditProfileScreen(navController)
}
