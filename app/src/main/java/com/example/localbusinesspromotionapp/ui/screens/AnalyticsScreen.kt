package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.BusinessBottomNav
import com.example.localbusinesspromotionapp.ui.components.LocalBoostCard
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.ui.viewmodels.AnalyticsViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.AnalyticsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(navController: NavController, viewModel: AnalyticsViewModel = viewModel()) {
    val analyticsState by viewModel.analyticsState.collectAsState()
    Scaffold(
        bottomBar = {
            BusinessBottomNav(navController, currentRoute = Screen.Analytics.route)
        },
        topBar = {
            TopAppBar(
                title = { Text("Analytics", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filter")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (val state = analyticsState) {
                is AnalyticsState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = LocalBoostOrange)
                    }
                }
                is AnalyticsState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Error: ${state.message}", color = Color.Red)
                    }
                }
                is AnalyticsState.Success -> {
                    val data = state.data
                    
                    Text("Overview Performance", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    
                    LocalBoostCard(modifier = Modifier.height(200.dp)) {
                        AnalyticsGraphPlaceholder()
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("Total Views", data.totalViews, Icons.Default.Visibility, Modifier.weight(1f))
                        StatCard("Total Clicks", data.totalClicks, Icons.Default.TouchApp, Modifier.weight(1f))
                    }

                    Text("Top Performing Campaigns", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    
                    data.topCampaigns.forEach { campaign ->
                        CampaignStatItem(campaign.name, campaign.clicks)
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsGraphPlaceholder() {
    val primary = com.example.localbusinesspromotionapp.ui.theme.PrimaryOrange
    val gradientColor = primary.copy(alpha = 0.2f)
    Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        val width = size.width
        val height = size.height

        // Draw horizontal grid lines
        val gridLinesCount = 4
        for (i in 0..gridLinesCount) {
            val y = height * (i.toFloat() / gridLinesCount)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.3f),
                start = Offset(0f, y),
                end = Offset(width, y),
                strokeWidth = 2f
            )
        }

        // Define data points
        val points = listOf(
            Offset(0f, height * 0.85f),
            Offset(width * 0.2f, height * 0.65f),
            Offset(width * 0.4f, height * 0.72f),
            Offset(width * 0.6f, height * 0.35f),
            Offset(width * 0.8f, height * 0.48f),
            Offset(width, height * 0.15f)
        )

        // Draw area path with gradient fill
        val areaPath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        drawPath(
            path = areaPath,
            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                colors = listOf(gradientColor, Color.Transparent),
                startY = height * 0.15f,
                endY = height
            )
        )

        // Draw line path
        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
        }
        drawPath(
            path = linePath,
            color = primary,
            style = Stroke(width = 8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )

        // Draw points with halo
        points.forEach { pt ->
            // Glowing outer circle
            drawCircle(
                color = primary.copy(alpha = 0.3f),
                radius = 16f,
                center = pt
            )
            // Core circle
            drawCircle(
                color = Color.White,
                radius = 8f,
                center = pt
            )
            drawCircle(
                color = primary,
                radius = 6f,
                center = pt
            )
        }
    }
}

@Composable
fun CampaignStatItem(name: String, stats: String) {
    LocalBoostCard {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, fontWeight = FontWeight.SemiBold)
            Text(stats, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    LocalBoostCard(modifier = modifier) {
        Column {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(text = title, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AnalyticsScreenPreview() {
    val navController = rememberNavController()
    AnalyticsScreen(navController)
}
