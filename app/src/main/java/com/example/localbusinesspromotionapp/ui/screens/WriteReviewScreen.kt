package com.example.localbusinesspromotionapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.localbusinesspromotionapp.data.local.UserSessionManager
import com.example.localbusinesspromotionapp.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.Timestamp

private val LocalBoostOrange = Color(0xFFFF5733)
private val LocalBoostHeaderBg = Color(0xFFFDF2F0)
private val LocalBoostBg = Color(0xFFF9F7F2)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WriteReviewScreen(navController: NavController) {
    val context = LocalContext.current
    var rating by remember { mutableIntStateOf(5) }
    var reviewText by remember { mutableStateOf("Best cold brew in Chennai! The staff remembered my order from last time.") }
    val selectedChips = remember { mutableStateListOf("Great coffee", "Cozy vibes") }
    var isSubmitting by remember { mutableStateOf(false) }

    val chipsList = listOf(
        "Great coffee",
        "Friendly staff",
        "Cozy vibes",
        "Good value",
        "Fast service",
        "Clean & tidy"
    )

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text("Write a Review", fontSize = 24.sp, fontWeight = FontWeight.Black)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Business Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF141414)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("☕", fontSize = 24.sp)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Brew & Bloom Coffee", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Cafe • 500m away", color = Color.Gray, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    "How was your experience?", 
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(5) { index ->
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = if (index < rating) LocalBoostOrange else Color.LightGray.copy(alpha = 0.5f),
                            modifier = Modifier
                                .size(48.dp)
                                .padding(4.dp)
                                .clickable { rating = index + 1 }
                        )
                    }
                }
                Text(
                    text = when (rating) {
                        1 -> "Terrible — very disappointed"
                        2 -> "Poor — could be much better"
                        3 -> "Average — just okay"
                        4 -> "Good — enjoyed it"
                        else -> "Great — highly recommend!"
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    color = Color.Gray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(32.dp))
                Text("What stood out?", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chipsList.forEach { chip ->
                        val isSelected = selectedChips.contains(chip)
                        ReviewChip(
                            text = chip,
                            isSelected = isSelected,
                            onClick = {
                                if (isSelected) selectedChips.remove(chip) else selectedChips.add(chip)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
                Text("ADD DETAILS", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reviewText,
                    onValueChange = { reviewText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = com.example.localbusinesspromotionapp.ui.theme.TextDarkGray,
                        unfocusedTextColor = com.example.localbusinesspromotionapp.ui.theme.TextDarkGray,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.3f),
                        focusedBorderColor = LocalBoostOrange
                    )
                )

                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        isSubmitting = true
                        val db = FirebaseFirestore.getInstance()
                        val auth = FirebaseAuth.getInstance()
                        val uid = auth.currentUser?.uid ?: ""
                        val userName = UserSessionManager.getUserName(context)

                        val reviewData = hashMapOf(
                            "authorUid" to uid,
                            "authorName" to userName,
                            "businessId" to "chn_001",
                            "businessName" to "Brew & Bloom Coffee",
                            "rating" to rating.toLong(),
                            "text" to reviewText,
                            "chips" to selectedChips.toList(),
                            "createdAt" to Timestamp.now()
                        )

                        db.collection("reviews").add(reviewData)
                            .addOnSuccessListener {
                                isSubmitting = false
                                navController.navigate(Screen.ReviewSuccess.route) {
                                    popUpTo(Screen.WriteReview.route) { inclusive = true }
                                }
                            }
                            .addOnFailureListener { e ->
                                isSubmitting = false
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange),
                    shape = RoundedCornerShape(16.dp),
                    enabled = !isSubmitting
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Submit Review →", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewChip(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        color = if (isSelected) LocalBoostOrange.copy(alpha = 0.1f) else Color.White,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp, 
            if (isSelected) LocalBoostOrange else Color.LightGray.copy(alpha = 0.3f)
        ),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = if (isSelected) LocalBoostOrange else Color.Gray,
            fontSize = 14.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun WriteReviewScreenPreview() {
    val navController = rememberNavController()
    WriteReviewScreen(navController)
}
