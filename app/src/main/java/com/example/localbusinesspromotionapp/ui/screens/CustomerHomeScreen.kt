package com.example.localbusinesspromotionapp.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.localbusinesspromotionapp.navigation.Screen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.CircularProgressIndicator
import com.example.localbusinesspromotionapp.ui.components.CategoryPill
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.viewmodels.CustomerHomeViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.HomeFeedState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeScreen(
    navController: NavController,
    viewModel: CustomerHomeViewModel = viewModel(),
    profileViewModel: com.example.localbusinesspromotionapp.ui.viewmodels.ProfileViewModel = viewModel()
) {
    val feedState by viewModel.feedState.collectAsState()
    val profileState by profileViewModel.profileState.collectAsState()

    Scaffold(
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = Screen.CustomerHome.route)
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
        ) {
            item {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Logo and Profile
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(style = SpanStyle(color = Color.Black)) { append("Local") }
                                withStyle(style = SpanStyle(color = LocalBoostOrange)) { append("|") }
                                withStyle(style = SpanStyle(color = Color.Black)) { append("Boost") }
                            },
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black
                        )
                        
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LocalBoostOrange),
                            contentAlignment = Alignment.Center
                        ) {
                            val initials = if (profileState is com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState.Success) {
                                (profileState as com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState.Success).profile.initials
                            } else {
                                ""
                            }
                            Text(initials, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    
                    val name = if (profileState is com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState.Success) {
                        (profileState as com.example.localbusinesspromotionapp.ui.viewmodels.ProfileState.Success).profile.firstName
                    } else {
                        "there"
                    }
                    Text("Good morning, $name 👋", color = Color.Black, fontSize = 16.sp)
                    Text(
                        "Find local gems\nnearby",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 40.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = "",
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search businesses, offers...", color = Color.Gray.copy(alpha = 0.5f)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.LightGray) },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                            focusedBorderColor = LocalBoostOrange
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Categories
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(listOf("All", "🍕 Food", "✂️ Services", "🛒 Shops", "☕ Cafes")) { cat ->
                            CategoryPill(
                                name = cat, 
                                isSelected = cat == "All",
                                onClick = {
                                    when (cat) {
                                        "🍕 Food" -> navController.navigate(Screen.Food.route)
                                        "✂️ Services" -> navController.navigate(Screen.Services.route)
                                        "🛒 Shops" -> navController.navigate(Screen.Shops.route)
                                        "☕ Cafes" -> navController.navigate(Screen.Cafes.route)
                                    }
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Featured Offers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Featured Offers", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "See all →", 
                            color = LocalBoostOrange, 
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { navController.navigate(Screen.FeaturedOffers.route) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    when (feedState) {
                        is HomeFeedState.Loading -> {
                            Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = LocalBoostOrange)
                            }
                        }
                        is HomeFeedState.Error -> {
                            Text("Error: ${(feedState as HomeFeedState.Error).message}", color = Color.Red, modifier = Modifier.padding(16.dp))
                        }
                        is HomeFeedState.Success -> {
                            val data = (feedState as HomeFeedState.Success).data
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                items(data.featuredOffers) { offer ->
                                    FeaturedCard(
                                        title = offer.title,
                                        subtitle = offer.subtitle,
                                        badge = offer.badge,
                                        icon = offer.icon,
                                        bg = Color(android.graphics.Color.parseColor(offer.bgColorHex)),
                                        navController = navController
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Nearby
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Nearby", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Map view →", 
                            color = LocalBoostOrange, 
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { navController.navigate(Screen.ExploreMap.route) }
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            when (feedState) {
                is HomeFeedState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                }
                is HomeFeedState.Success -> {
                    val data = (feedState as HomeFeedState.Success).data
                    items(data.nearbyPlaces) { place ->
                        NearbyRow(NearbyItem(place.name, place.description, place.rating, place.icon), navController)
                    }
                }
                else -> {}
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun FeaturedCard(title: String, subtitle: String, badge: String, icon: String, bg: Color, navController: NavController) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable { navController.navigate(Screen.OfferDetails.route) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 48.sp)
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, color = Color.Black, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = LocalBoostBg,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = badge,
                        color = LocalBoostOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

data class NearbyItem(val name: String, val desc: String, val rating: Double, val icon: String)

@Composable
fun NearbyRow(item: NearbyItem, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate(Screen.OfferDetails.route) }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(LocalBoostOrange.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Text(item.icon, fontSize = 24.sp)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(item.desc, color = Color.Black, fontSize = 13.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("★ ${item.rating}", color = LocalBoostOrange, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Open now", color = Color.Black, fontSize = 11.sp)
        }
    }
    HorizontalDivider(modifier = Modifier.padding(horizontal = 20.dp), color = Color.LightGray.copy(alpha = 0.2f))
}

@Preview(showBackground = true)
@Composable
fun CustomerHomeScreenPreview() {
    com.example.localbusinesspromotionapp.ui.theme.LocalBusinessPromotionAppTheme {
        val navController = rememberNavController()
        CustomerHomeScreen(navController)
    }
}
