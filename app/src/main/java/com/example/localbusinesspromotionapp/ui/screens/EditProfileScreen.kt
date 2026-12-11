package com.example.localbusinesspromotionapp.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.data.models.UserProfile
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState
import com.example.localbusinesspromotionapp.ui.viewmodels.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.SetOptions
import com.example.localbusinesspromotionapp.utils.LiveLocationTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

// ── Photo helpers ────────────────────────────────────────────────────────────

/** Compress + scale a URI to a Base64 JPEG string (≤ ~80 KB). */
fun uriToBase64(context: android.content.Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val original = BitmapFactory.decodeStream(inputStream)
        inputStream.close()

        // Scale down so longest side ≤ 400 px
        val maxDim = 400
        val scale = maxDim.toFloat() / maxOf(original.width, original.height)
        val scaled = if (scale < 1f) {
            val m = Matrix()
            m.setScale(scale, scale)
            Bitmap.createBitmap(original, 0, 0, original.width, original.height, m, true)
        } else original

        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    } catch (e: Exception) {
        null
    }
}

/** Decode a Base64 string back to a Bitmap for display. */
fun base64ToBitmap(base64: String): Bitmap? {
    return try {
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) {
        null
    }
}

// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController, viewModel: ProfileViewModel = viewModel()) {
    val profileState by viewModel.profileState.collectAsState()
    val updateState  by viewModel.updateState.collectAsState()
    val context      = LocalContext.current
    val scope        = rememberCoroutineScope()

    var firstName by remember { mutableStateOf("") }
    var lastName  by remember { mutableStateOf("") }
    var username  by remember { mutableStateOf("") }
    var phone     by remember { mutableStateOf("") }
    var city      by remember { mutableStateOf("") }
    var bio       by remember { mutableStateOf("") }
    var gender    by remember { mutableStateOf("") }

    // Photo states
    var localSelectedBitmap   by remember { mutableStateOf<Bitmap?>(null) }
    var selectedBase64        by remember { mutableStateOf<String?>(null) }
    var isUploadingPhoto      by remember { mutableStateOf(false) }
    var photoStatus           by remember { mutableStateOf("Tap photo to change") }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }

    val currentPhotoB64 = (profileState as? ProfileState.Success)?.profile?.profilePhotoBase64
    val remotePhotoBitmap = remember(currentPhotoB64) {
        if (!currentPhotoB64.isNullOrEmpty()) base64ToBitmap(currentPhotoB64) else null
    }
    val photoBitmap = localSelectedBitmap ?: remotePhotoBitmap

    // Delete account dialog
    var showDeleteDialog  by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }

    // Business Store Location (GPS)
    val userRole = remember { UserSessionManager.getUserRole(context) }
    val isBusinessOwner = userRole == "business" || userRole == "business_owner"
    var storeAddress   by remember { mutableStateOf("") }
    var storeLat       by remember { mutableStateOf(0.0) }
    var storeLng       by remember { mutableStateOf(0.0) }
    var isDetectingGps by remember { mutableStateOf(false) }
    var gpsStatus      by remember { mutableStateOf("") }

    fun fetchStoreGps() {
        isDetectingGps = true
        gpsStatus = "Detecting GPS…"
        LiveLocationTracker.requestFreshLocation(context) { res ->
            isDetectingGps = false
            if (res.latitude != 0.0 || res.longitude != 0.0) {
                storeLat = res.latitude
                storeLng = res.longitude
                if (res.addressName.isNotBlank() && res.addressName != "Locating...") {
                    storeAddress = res.addressName
                    if (city.isBlank()) city = res.addressName
                }
                gpsStatus = "GPS updated ✓"
            } else {
                gpsStatus = "Could not detect GPS. Check location settings."
            }
        }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchStoreGps()
        } else {
            gpsStatus = "Location permission denied."
            Toast.makeText(context, "Allow location permission to detect store GPS.", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(isBusinessOwner) {
        if (isBusinessOwner) {
            val uid = FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                try {
                    val snap = FirebaseFirestore.getInstance().collection("businesses").document(uid).get().await()
                    if (snap.exists()) {
                        storeAddress = snap.getString("address") ?: ""
                        storeLat = snap.getDouble("lat") ?: 0.0
                        storeLng = snap.getDouble("lng") ?: 0.0
                    }
                } catch (_: Exception) {}
            }
        }
    }

    // Load existing profile fields on state update
    LaunchedEffect(profileState) {
        if (profileState is ProfileState.Success) {
            val p = (profileState as ProfileState.Success).profile
            firstName = p.firstName
            lastName  = p.lastName
            username  = p.username
            phone     = p.phone
            city      = p.city
            bio       = p.bio
            gender    = p.gender
        }
    }

    fun performSave() {
        if (profileState is ProfileState.Success) {
            val cur = (profileState as ProfileState.Success).profile
            val initials = (firstName.take(1) + lastName.take(1)).uppercase().ifEmpty { "A" }
            val finalPhotoB64 = selectedBase64 ?: cur.profilePhotoBase64

            viewModel.updateProfile(
                UserProfile(
                    firstName = firstName,
                    lastName  = lastName,
                    username  = username,
                    email     = cur.email,
                    phone     = phone,
                    city      = city,
                    bio       = bio,
                    gender    = gender,
                    initials  = initials,
                    profilePhotoBase64 = finalPhotoB64,
                    stats     = cur.stats
                )
            )
            if (isBusinessOwner && (storeAddress.isNotBlank() || storeLat != 0.0 || storeLng != 0.0)) {
                val uid = FirebaseAuth.getInstance().currentUser?.uid
                if (uid != null) {
                    val bizUpdates = hashMapOf<String, Any>(
                        "address" to storeAddress.trim(),
                        "lat" to storeLat,
                        "lng" to storeLng
                    )
                    if (storeLat != 0.0 || storeLng != 0.0) {
                        bizUpdates["geoPoint"] = GeoPoint(storeLat, storeLng)
                    }
                    FirebaseFirestore.getInstance()
                        .collection("businesses")
                        .document(uid)
                        .set(bizUpdates, SetOptions.merge())
                }
            }
        }
    }

    // Camera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap == null) return@rememberLauncherForActivityResult
        scope.launch {
            isUploadingPhoto = true
            photoStatus = "Saving…"

            val maxDim = 400
            val scale = maxDim.toFloat() / maxOf(bitmap.width, bitmap.height)
            val scaled = if (scale < 1f) {
                val m = Matrix()
                m.setScale(scale, scale)
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
            } else bitmap

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
            val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)

            localSelectedBitmap = scaled
            selectedBase64 = base64

            viewModel.updatePhotoBase64(base64) { success ->
                isUploadingPhoto = false
                if (success) {
                    photoStatus = "Photo saved ✓"
                    Toast.makeText(context, "Profile photo updated!", Toast.LENGTH_SHORT).show()
                } else {
                    photoStatus = "Save failed. Try again."
                }
            }
        }
    }

    // Image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult

        scope.launch {
            isUploadingPhoto = true
            photoStatus = "Saving…"

            val base64 = withContext(Dispatchers.Default) { uriToBase64(context, uri) }

            if (base64 == null) {
                photoStatus = "Could not process image. Try another."
                isUploadingPhoto = false
                return@launch
            }

            // Show immediate preview
            localSelectedBitmap = withContext(Dispatchers.Default) { base64ToBitmap(base64) }
            selectedBase64 = base64

            // Save to Firestore via ViewModel
            viewModel.updatePhotoBase64(base64) { success ->
                isUploadingPhoto = false
                if (success) {
                    photoStatus = "Photo saved ✓"
                    Toast.makeText(context, "Profile photo updated!", Toast.LENGTH_SHORT).show()
                } else {
                    photoStatus = "Save failed. Try again."
                }
            }
        }
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            shape = RoundedCornerShape(20.dp),
            title = {
                Text("Change Profile Photo", fontWeight = FontWeight.Black, fontSize = 18.sp)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPhotoSourceDialog = false
                                cameraLauncher.launch(null)
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF3F4F6)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("📷", fontSize = 22.sp)
                            Column {
                                Text("Take Photo", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Use phone camera", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showPhotoSourceDialog = false
                                imagePickerLauncher.launch("image/*")
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF3F4F6)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("🖼️", fontSize = 22.sp)
                            Column {
                                Text("Choose from Gallery", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("Select existing photo", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoSourceDialog = false }) {
                    Text("Cancel", color = Color.Gray, fontWeight = FontWeight.Bold)
                }
            }
        )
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
                    TextButton(onClick = { performSave() }) {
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
            // Dark header banner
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
                // ── Profile Photo ──────────────────────────────────────────
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(LocalBoostOrange)
                            .clickable { showPhotoSourceDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoBitmap != null) {
                            Image(
                                bitmap = photoBitmap!!.asImageBitmap(),
                                contentDescription = "Profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(24.dp))
                            )
                        } else {
                            val initials = (firstName.take(1) + lastName.take(1))
                                .uppercase().ifEmpty { "?" }
                            Text(initials, color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Black)
                        }

                        // Upload spinner overlay
                        if (isUploadingPhoto) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                            }
                        }
                    }

                    // Camera badge
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(LocalBoostOrange)
                            .border(2.dp, Color.White, CircleShape)
                            .clickable { showPhotoSourceDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = photoStatus,
                    color = if (photoStatus == "Photo saved ✓") Color(0xFF10B981) else LocalBoostOrange,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(32.dp))

                // ── Form Fields ───────────────────────────────────────────
                EditProfileSection("PERSONAL INFO")
                EditProfileField("FIRST NAME", firstName) { firstName = it }
                EditProfileField("LAST NAME", lastName)   { lastName  = it }
                EditProfileField("USERNAME", username, leadingIcon = Icons.Default.PersonOutline) { username = it }
                EditProfileField("PHONE", phone) { phone = it }
                EditProfileField("CITY", city)   { city  = it }

                if (isBusinessOwner) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EditProfileSection("STORE LOCATION (GPS)")
                        TextButton(
                            onClick = {
                                if (LiveLocationTracker.hasLocationPermission(context)) {
                                    fetchStoreGps()
                                } else {
                                    gpsPermissionLauncher.launch(
                                        arrayOf(
                                            android.Manifest.permission.ACCESS_FINE_LOCATION,
                                            android.Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            enabled = !isDetectingGps
                        ) {
                            Text(
                                if (isDetectingGps) "Detecting…" else "🎯 Use Current GPS",
                                color = LocalBoostOrange,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                    EditProfileField("STORE ADDRESS", storeAddress) { storeAddress = it }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (storeAddress.isBlank()) {
                                    gpsStatus = "Enter an address first."
                                } else {
                                    isDetectingGps = true
                                    gpsStatus = "Finding address…"
                                    scope.launch(Dispatchers.IO) {
                                        try {
                                            @Suppress("DEPRECATION")
                                            val list = android.location.Geocoder(context, java.util.Locale.getDefault())
                                                .getFromLocationName(storeAddress, 1)
                                            withContext(Dispatchers.Main) {
                                                isDetectingGps = false
                                                val first = list?.firstOrNull()
                                                if (first != null) {
                                                    storeLat = first.latitude
                                                    storeLng = first.longitude
                                                    gpsStatus = "Address pinned ✓"
                                                } else {
                                                    gpsStatus = "Address not found. Try GPS."
                                                }
                                            }
                                        } catch (_: Exception) {
                                            withContext(Dispatchers.Main) {
                                                isDetectingGps = false
                                                gpsStatus = "Could not look up address."
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !isDetectingGps
                        ) {
                            Text("🔍 Find Address", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (storeLat != 0.0 || storeLng != 0.0 || gpsStatus.isNotEmpty()) {
                        Text(
                            text = buildString {
                                if (storeLat != 0.0 || storeLng != 0.0) {
                                    append("Coordinates: ${"%.5f".format(storeLat)}, ${"%.5f".format(storeLng)}")
                                }
                                if (gpsStatus.isNotEmpty()) {
                                    if (isNotEmpty()) append(" · ")
                                    append(gpsStatus)
                                }
                            },
                            fontSize = 11.sp,
                            color = if (gpsStatus.contains("✓")) Color(0xFF10B981) else Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                EditProfileSection("GENDER")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GenderPill(Modifier.weight(1f), "Male",   gender == "Male")   { gender = "Male"   }
                    GenderPill(Modifier.weight(1f), "Female", gender == "Female") { gender = "Female" }
                    GenderPill(Modifier.weight(1f), "Other",  gender == "Other")  { gender = "Other"  }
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
                        Text("${bio.length} / 120", modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End)
                    }
                )

                Spacer(modifier = Modifier.height(40.dp))
                Button(
                    onClick = { performSave() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange),
                    shape = RoundedCornerShape(16.dp),
                    enabled = updateState !is ProfileState.Loading && !isUploadingPhoto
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

                // ── Delete Account ────────────────────────────────────────
                TextButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "🗑️  Delete Account",
                        color = Color(0xFFEF4444),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // ── Delete Account Confirmation Dialog ───────────────────────────────
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteDialog = false },
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    "Delete Account?",
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = Color(0xFFEF4444)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "This will permanently delete:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text("• Your profile and all personal data", fontSize = 13.sp, color = Color.Gray)
                    Text("• Your deals history and loyalty points", fontSize = 13.sp, color = Color.Gray)
                    Text("• Your profile photo", fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "This action cannot be undone.",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEF4444),
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        isDeletingAccount = true
                        scope.launch {
                            try {
                                val user = FirebaseAuth.getInstance().currentUser
                                if (user != null) {
                                    try {
                                        FirebaseFirestore.getInstance()
                                            .collection("users").document(user.uid)
                                            .delete().await()
                                    } catch (_: Exception) {}
                                    try { user.delete().await() } catch (_: Exception) {}
                                }
                            } catch (_: Exception) {}
                            
                            // Clear local session & sign out in all cases
                            UserSessionManager.clearSession(context)
                            try { FirebaseAuth.getInstance().signOut() } catch (_: Exception) {}

                            showDeleteDialog = false
                            isDeletingAccount = false
                            Toast.makeText(context, "Account deleted successfully.", Toast.LENGTH_SHORT).show()
                            navController.navigate(Screen.Auth.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isDeletingAccount
                ) {
                    if (isDeletingAccount) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text("Yes, Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteDialog = false },
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isDeletingAccount
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun EditProfileSection(title: String) {
    Text(
        text = title, color = Color.Gray, fontSize = 11.sp,
        fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
        modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth()
    )
}

@Composable
fun EditProfileField(
    label: String, value: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onValueChange: (String) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Text(label, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp))
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextDarkGray, unfocusedTextColor = TextDarkGray,
                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.3f),
                focusedBorderColor = LocalBoostOrange
            ),
            trailingIcon = {
                Icon(Icons.Default.Edit, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
            },
            leadingIcon = leadingIcon?.let { { Icon(it, contentDescription = null, tint = Color.LightGray) } }
        )
    }
}

@Composable
fun GenderPill(modifier: Modifier, label: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(48.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp), color = Color.White,
        border = androidx.compose.foundation.BorderStroke(
            1.dp, if (isSelected) LocalBoostOrange else Color.LightGray.copy(alpha = 0.3f)
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = if (isSelected) LocalBoostOrange else Color.Gray, fontWeight = FontWeight.Medium)
        }
    }
}
