package com.example.localbusinesspromotionapp.ui.screens

import android.annotation.SuppressLint
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.*
import com.example.localbusinesspromotionapp.ui.viewmodels.ClaimListingState
import com.example.localbusinesspromotionapp.ui.viewmodels.ClaimListingViewModel
import com.google.android.gms.location.LocationServices

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimListingScreen(
    navController: NavController,
    viewModel: ClaimListingViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    var businessName by remember { mutableStateOf("") }
    var category     by remember { mutableStateOf("Food") }
    var description  by remember { mutableStateOf("") }
    var address      by remember { mutableStateOf("") }
    var hours        by remember { mutableStateOf("") }

    var userLat by remember { mutableStateOf(12.9716) }
    var userLng by remember { mutableStateOf(77.5946) }

    val ctx = androidx.compose.ui.platform.LocalContext.current

    // Strict role guard: ClaimListingScreen ("Register Your Business") is strictly for Business Owners only!
    val currentRole = com.example.localbusinesspromotionapp.data.local.UserSessionManager.getUserRole(ctx)
    val isBusinessAccount = currentRole.contains("business", ignoreCase = true)

    LaunchedEffect(Unit) {
        if (!isBusinessAccount) {
            navController.navigate(Screen.CustomerHome.route) {
                popUpTo(Screen.ClaimListing.route) { inclusive = true }
            }
        } else {
            try {
                LocationServices.getFusedLocationProviderClient(ctx)
                    .lastLocation.addOnSuccessListener { loc ->
                        loc?.let { userLat = it.latitude; userLng = it.longitude }
                    }
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(state) {
        when (state) {
            is ClaimListingState.Claimed, is ClaimListingState.Created -> {
                navController.navigate(Screen.BusinessDashboard.route) {
                    popUpTo(Screen.ClaimListing.route) { inclusive = true }
                }
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Register Your Business",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        navController.navigate(Screen.BusinessDashboard.route) {
                            popUpTo(Screen.ClaimListing.route) { inclusive = true }
                        }
                    }) {
                        Text("Skip →", color = PrimaryOrange, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyGradientStart,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = BackgroundCream
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Header Text
            Text(
                "We may have already found your business",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = NavyGradientStart,
                lineHeight = 28.sp
            )
            Text(
                "Enter your business name below. If we find it in our map data, you can claim it and add your full details — no need to start from scratch.",
                fontSize = 14.sp,
                color = TextMutedGray,
                lineHeight = 20.sp
            )

            // Search input field
            OutlinedTextField(
                value = businessName,
                onValueChange = { businessName = it; viewModel.reset() },
                label = { Text("Business name") },
                placeholder = { Text("e.g. Brew & Bloom Coffee") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = CardBorder
                )
            )

            // Search button
            val isSearching = state is ClaimListingState.Searching
            Button(
                onClick = { viewModel.search(businessName, userLat, userLng) },
                enabled = businessName.isNotBlank() && !isSearching,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyGradientStart,
                    disabledContainerColor = NavyGradientStart.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Searching…", color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.White,
                        modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Find My Business", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            // Divider + Direct Create Button
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorder)
                Text("  OR  ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMutedGray)
                HorizontalDivider(modifier = Modifier.weight(1f), color = CardBorder)
            }

            OutlinedButton(
                onClick = { viewModel.skipToNewListing() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Create new business listing from scratch →", color = TextDarkGray, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            // Results UI
            AnimatedVisibility(
                visible = state is ClaimListingState.MatchFound,
                enter = fadeIn() + expandVertically(),
                exit  = fadeOut() + shrinkVertically()
            ) {
                val match = (state as? ClaimListingState.MatchFound)?.business
                if (match != null) {
                    ClaimMatchCard(
                        business = match,
                        onClaim = { viewModel.claimListing(match.id) },
                        onNotMine = { viewModel.reset() }
                    )
                }
            }

            AnimatedVisibility(
                visible = state is ClaimListingState.NoMatch || state is ClaimListingState.Error,
                enter = fadeIn() + expandVertically(),
                exit  = fadeOut() + shrinkVertically()
            ) {
                NewListingForm(
                    name = businessName,
                    category = category,
                    description = description,
                    address = address,
                    hours = hours,
                    onNameChange = { businessName = it },
                    onCategoryChange = { category = it },
                    onDescriptionChange = { description = it },
                    onAddressChange = { address = it },
                    onHoursChange = { hours = it },
                    onSubmit = {
                        viewModel.createNewListing(
                            name = businessName,
                            category = category,
                            description = description,
                            address = address,
                            hours = hours,
                            icon = ""
                        )
                    },
                    isLoading = isSearching,
                    errorMsg = (state as? ClaimListingState.Error)?.message
                )
            }
        }
    }
}

@Composable
private fun ClaimMatchCard(
    business: Business,
    onClaim: () -> Unit,
    onNotMine: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

            Surface(
                color = PrimaryOrange.copy(alpha = 0.12f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Place, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(14.dp))
                    Text("Is this your business?", color = PrimaryOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Text(business.name, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = NavyGradientStart)
            if (business.category.isNotBlank()) {
                Text(business.category, fontSize = 13.sp, color = TextMutedGray)
            }
            if (business.address.isNotBlank()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = TextMutedGray, modifier = Modifier.size(14.dp))
                    Text(business.address, fontSize = 13.sp, color = TextMutedGray, lineHeight = 18.sp)
                }
            }

            Text(
                "This listing was imported from OpenStreetMap. Claim it to add your photos, hours, deals, and full business details.",
                fontSize = 13.sp,
                color = TextDarkGray,
                lineHeight = 19.sp
            )

            HorizontalDivider(color = CardBorder)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onNotMine,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Text("Not mine", color = TextDarkGray, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onClaim,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Claim listing", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun NewListingForm(
    name: String,
    category: String,
    description: String,
    address: String,
    hours: String,
    onNameChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onHoursChange: (String) -> Unit,
    onSubmit: () -> Unit,
    isLoading: Boolean,
    errorMsg: String?
) {
    val categories = listOf("Food", "Cafes", "Shops", "Health", "Services")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(20.dp))
                Text(
                    "Create a new listing from scratch",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = NavyGradientStart
                )
            }

            if (!errorMsg.isNullOrBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        errorMsg,
                        modifier = Modifier.padding(12.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontSize = 13.sp
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text("Business name") },
                placeholder = { Text("e.g. Brew & Bloom Coffee") },
                leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = CardBorder
                )
            )

            // Category Selection Chips
            Text("Select Category", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDarkGray)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = cat == category
                    Surface(
                        color = if (isSelected) PrimaryOrange else BackgroundCream,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, if (isSelected) PrimaryOrange else CardBorder),
                        modifier = Modifier.clickable { onCategoryChange(cat) }
                    ) {
                        Text(
                            text = cat,
                            color = if (isSelected) Color.White else TextDarkGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = { Text("Short description") },
                placeholder = { Text("Artisan Espresso & Pastries") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = CardBorder
                )
            )

            OutlinedTextField(
                value = address,
                onValueChange = onAddressChange,
                label = { Text("Address") },
                placeholder = { Text("Central District, Chennai") },
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = CardBorder
                )
            )

            OutlinedTextField(
                value = hours,
                onValueChange = onHoursChange,
                label = { Text("Opening hours (e.g. 9AM – 9PM)") },
                placeholder = { Text("9:00 AM - 9:00 PM") },
                leadingIcon = { Icon(Icons.Default.Schedule, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = CardBorder
                )
            )

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = onSubmit,
                enabled = !isLoading && name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Creating…", color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        "Create business listing",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
