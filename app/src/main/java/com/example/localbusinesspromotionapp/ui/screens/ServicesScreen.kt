package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.data.models.Business
import com.example.localbusinesspromotionapp.ui.theme.BackgroundCream
import com.example.localbusinesspromotionapp.ui.theme.NavyHeaderGradient
import com.example.localbusinesspromotionapp.ui.theme.TextDarkGray
import com.example.localbusinesspromotionapp.ui.theme.TextMutedGray

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(navController: NavController) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val city = remember { com.example.localbusinesspromotionapp.data.local.UserSessionManager.getUserLocation(context) }
    val bizRepo = remember { com.example.localbusinesspromotionapp.data.BusinessesRepository() }
    val serviceItems = remember(city) {
        bizRepo.hardcodedBusinessesForCity(city).filter {
            it.category.equals("Services", ignoreCase = true) || it.category.contains("Salon", ignoreCase = true) || it.category.contains("Health", ignoreCase = true)
        }.ifEmpty { bizRepo.hardcodedBusinessesForCity("Chennai").filter { it.category.equals("Services", ignoreCase = true) } }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Local Services", fontWeight = FontWeight.Black, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                modifier = Modifier.background(NavyHeaderGradient)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundCream)
                .padding(padding)
        ) {
            item {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Trusted professionals",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextDarkGray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Find top-rated hair salons, spa centers, and repair services near you.",
                        color = TextMutedGray,
                        fontSize = 14.sp
                    )
                }
            }

            items(serviceItems) { business ->
                ReferenceBusinessRow(business = business, navController = navController)
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
