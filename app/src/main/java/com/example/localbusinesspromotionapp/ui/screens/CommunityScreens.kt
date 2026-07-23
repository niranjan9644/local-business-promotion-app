package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityFeedScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Community Feed", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Text("Stories from businesses near you", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listOf("Brew & Bloom", "The Salon", "Roma Pizzeria", "Fresh Morning")) { name ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier.size(64.dp).clip(CircleShape).background(LocalBoostOrange.copy(alpha = 0.1f)).border(2.dp, LocalBoostOrange, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(name.first().toString(), fontWeight = FontWeight.Black, color = LocalBoostOrange)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(name.split(" ").first(), fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                }
            }
            
            items(listOf(
                FeedPost("Brew & Bloom", "New seasonal latte is here! ☕️ Come try our Honey Lavender special today.", "2h ago", 24, true),
                FeedPost("Pizzeria Roma", "Weekend happy hour starts at 4 PM. All pizzas at 20% off!", "5h ago", 45, false),
                FeedPost("The Salon", "We have a last minute cancellation for a haircut at 3 PM today. Book now and get a free deep conditioning treatment!", "1d ago", 12, false)
            )) { post ->
                PostCard(post)
            }
        }
    }
}

data class FeedPost(val author: String, val content: String, val time: String, val likes: Int, val isLiked: Boolean)

@Composable
fun PostCard(post: FeedPost) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.LightGray.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                    Text(post.author.first().toString(), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(post.author, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(post.time, color = Color.Gray, fontSize = 10.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(post.content, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = null, tint = if (post.isLiked) LocalBoostOrange else Color.Gray, modifier = Modifier.size(20.dp))
                Text(" ${post.likes}", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.width(24.dp))
                Icon(Icons.Default.Share, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.weight(1f))
                Text("View More", color = LocalBoostOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun BusinessStoriesScreen(navController: NavController) {
    Scaffold(
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Stories Feature", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                Spacer(modifier = Modifier.height(8.dp))
                Text("Full screen immersive stories coming soon!", color = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalEventsScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Local Events", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(listOf(
                EventData("Jazz Night", "Brew & Bloom", "Tomorrow, 7:00 PM", "Free Entry"),
                EventData("Pizza Making Workshop", "Pizzeria Roma", "Sat, 11:00 AM", "₹499 per person"),
                EventData("Neighborhood Cleanup", "Central Park", "Sun, 9:00 AM", "Community Event")
            )) { event ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Box(modifier = Modifier.size(60.dp).background(LocalBoostOrange.copy(alpha = 0.1f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(event.date.split(",").first().take(3).uppercase(), fontWeight = FontWeight.Black, color = LocalBoostOrange, fontSize = 12.sp)
                                Text(event.date.split(" ").last().split(":").first(), fontWeight = FontWeight.Black, fontSize = 18.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(event.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(event.location, color = Color.Gray, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(event.price, color = LocalBoostOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

data class EventData(val title: String, val location: String, val date: String, val price: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscussionForumScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Discussion Forum", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp)) {
            Text("Top Topics in Your Area", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            listOf(
                "Best coffee spot for working?",
                "New gym opening soon?",
                "Community park maintenance",
                "Weekend market recommendations"
            ).forEach { topic ->
                Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(topic, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Text("12 replies", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowedBusinessesScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Following", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { CustomerBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(listOf("Brew & Bloom", "Pizzeria Roma", "The Salon", "Fresh Mornings")) { shop ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(LocalBoostOrange.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                            Text(shop.first().toString(), fontWeight = FontWeight.Bold, color = LocalBoostOrange)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(shop, fontWeight = FontWeight.Bold)
                            Text("Following since Jan 2024", color = Color.Gray, fontSize = 10.sp)
                        }
                        OutlinedButton(onClick = {}, modifier = Modifier.height(32.dp), contentPadding = PaddingValues(horizontal = 12.dp), shape = RoundedCornerShape(8.dp)) {
                            Text("Unfollow", fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}
