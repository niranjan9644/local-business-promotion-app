package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import com.example.localbusinesspromotionapp.navigation.Screen
import com.example.localbusinesspromotionapp.ui.components.CustomerBottomNav
import com.example.localbusinesspromotionapp.ui.viewmodels.SearchViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.SearchState
import com.example.localbusinesspromotionapp.data.models.SearchResultItem

private val LocalBoostOrange = Color(0xFFFF5733)
private val LocalBoostHeaderBg = Color(0xFFFDF2F0)
private val LocalBoostBg = Color(0xFFF9F7F2)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsScreen(navController: NavController, viewModel: SearchViewModel = viewModel()) {
    val searchState by viewModel.searchState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    Scaffold(
        bottomBar = {
            CustomerBottomNav(navController, currentRoute = null) // Generic bottom nav
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalBoostBg)
                .padding(padding)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Search Bar with Back
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.updateQuery(it) },
                        modifier = Modifier.weight(1f),
                        trailingIcon = { Icon(Icons.Default.FilterList, contentDescription = null, tint = LocalBoostOrange) },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                            focusedBorderColor = LocalBoostOrange
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { viewModel.performSearch() })
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Filters
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listOf("Nearest", "Top Rated", "Offers only", "Open now")) { filter ->
                        FilterChip(
                            selected = filter == "Nearest",
                            onClick = { },
                            label = { Text(filter) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = LocalBoostOrange,
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                
                when (val state = searchState) {
                    is SearchState.Idle -> {
                        Text("Type a search query to find local spots", color = Color.Gray, fontSize = 14.sp)
                    }
                    is SearchState.Loading -> {
                        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.5f), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                    is SearchState.Error -> {
                        Text("Error: ${state.message}", color = Color.Red, modifier = Modifier.padding(16.dp))
                    }
                    is SearchState.Success -> {
                        Text(
                            "${state.results.size} results • sorted by distance",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            items(state.results) { res ->
                                SearchResultRow(res)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultRow(res: SearchResultItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LocalBoostOrange.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                Text(res.icon, fontSize = 28.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(res.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(res.desc, color = Color.Gray, fontSize = 12.sp)
                
                if (res.badge != null || res.isBoosted) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (res.badge != null) {
                            Text(res.badge, color = LocalBoostOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        if (res.isBoosted) {
                            Text("Boosted", color = Color(0xFF10B981), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("★ ${res.rating}", color = LocalBoostOrange, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(res.dist, color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SearchResultsScreenPreview() {
    val navController = rememberNavController()
    SearchResultsScreen(navController)
}
