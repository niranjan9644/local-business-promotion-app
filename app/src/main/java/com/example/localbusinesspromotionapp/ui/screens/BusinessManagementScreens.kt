package com.example.localbusinesspromotionapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.localbusinesspromotionapp.ui.components.BusinessBottomNav
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostBg
import com.example.localbusinesspromotionapp.ui.theme.LocalBoostOrange
import com.example.localbusinesspromotionapp.data.models.InventoryItemData
import com.example.localbusinesspromotionapp.data.models.CustomerData
import com.example.localbusinesspromotionapp.ui.viewmodels.InventoryViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.InventoryState
import com.example.localbusinesspromotionapp.ui.viewmodels.CustomerDatabaseViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.CustomerDatabaseState
import com.example.localbusinesspromotionapp.data.models.StaffMember
import com.example.localbusinesspromotionapp.data.models.InvoiceData
import com.example.localbusinesspromotionapp.ui.viewmodels.BookingViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.BookingState
import com.example.localbusinesspromotionapp.ui.viewmodels.StaffViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.StaffState
import com.example.localbusinesspromotionapp.ui.viewmodels.BillingViewModel
import com.example.localbusinesspromotionapp.ui.viewmodels.BillingState
import androidx.compose.material.icons.filled.CheckCircle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryManagementScreen(navController: NavController, viewModel: InventoryViewModel = viewModel()) {
    val inventoryState by viewModel.inventoryState.collectAsState()
    val isAddingItem by viewModel.isAddingItem.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventory Management", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = LocalBoostOrange, contentColor = Color.White) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        },
        bottomBar = { BusinessBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = "",
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search inventory...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    shape = RoundedCornerShape(12.dp)
                )
            }

            when (val state = inventoryState) {
                is InventoryState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                }
                is InventoryState.Error -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("Error: ${state.message}", color = Color.Red)
                        }
                    }
                }
                is InventoryState.Success -> {
                    items(state.items) { item ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.name, fontWeight = FontWeight.Bold)
                                    Text("Current: ${item.quantity}", fontSize = 12.sp, color = Color.Gray)
                                }
                                Surface(
                                    color = when(item.status) {
                                        "In Stock" -> Color(0xFF10B981).copy(alpha = 0.1f)
                                        "Low Stock" -> Color(0xFFF59E0B).copy(alpha = 0.1f)
                                        else -> Color.Red.copy(alpha = 0.1f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        item.status,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = when(item.status) {
                                            "In Stock" -> Color(0xFF10B981)
                                            "Low Stock" -> Color(0xFFF59E0B)
                                            else -> Color.Red
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        
        if (showAddDialog) {
            var newItemName by remember { mutableStateOf("") }
            var newItemQuantity by remember { mutableStateOf("") }
            var newItemStatus by remember { mutableStateOf("In Stock") }
            
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("Add Inventory Item", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newItemName,
                            onValueChange = { newItemName = it },
                            label = { Text("Item Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newItemQuantity,
                            onValueChange = { newItemQuantity = it },
                            label = { Text("Quantity") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = newItemStatus,
                            onValueChange = { newItemStatus = it },
                            label = { Text("Status (In Stock, Low Stock, etc)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.addInventoryItem(newItemName, newItemQuantity, newItemStatus)
                            showAddDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange)
                    ) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDatabaseScreen(navController: NavController, viewModel: CustomerDatabaseViewModel = viewModel()) {
    val customersState by viewModel.customersState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customer Database", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { BusinessBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (val state = customersState) {
                is CustomerDatabaseState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                }
                is CustomerDatabaseState.Error -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("Error: ${state.message}", color = Color.Red)
                        }
                    }
                }
                is CustomerDatabaseState.Success -> {
                    items(state.customers) { customer ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.LightGray.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                                    Text(customer.name.first().toString(), fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(customer.name, fontWeight = FontWeight.Bold)
                                    Text(customer.visits, fontSize = 12.sp, color = Color.Gray)
                                }
                                Text(customer.tier, color = LocalBoostOrange, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PromotionalToolScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Promotional Tools", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { BusinessBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(24.dp)) {
            Text("Run a new campaign", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))
            PromoOption("Flash Deal", "Boost visibility for the next 2 hours", "⚡")
            PromoOption("Loyalty Booster", "Offer 2x points this weekend", "⭐")
            PromoOption("Holiday Special", "Create a deal for upcoming holidays", "🎉")
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange), shape = RoundedCornerShape(16.dp)) {
                Text("Launch Marketing Tool", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun PromoOption(title: String, desc: String, icon: String) {
    Card(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(desc, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessVerificationScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Business Verification", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { BusinessBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(24.dp)) {
            Text("Verification Status", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⏳", fontSize = 48.sp)
                    Text("Documents Under Review", fontWeight = FontWeight.Bold)
                    Text("We'll notify you within 48 hours", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentBookingScreen(navController: NavController) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Appointment Booking") }) },
        bottomBar = { BusinessBottomNav(navController, currentRoute = null) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text("Customer-side booking coming soon")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingManagementScreen(navController: NavController, viewModel: BookingViewModel = viewModel()) {
    val bookingsState by viewModel.bookingsState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bookings", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { BusinessBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (val state = bookingsState) {
                is BookingState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                }
                is BookingState.Error -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("Error: ${state.message}", color = Color.Red)
                        }
                    }
                }
                is BookingState.Success -> {
                    items(state.bookings) { booking ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(booking.customer, fontWeight = FontWeight.Bold)
                                    Text("${booking.service} • ${booking.time}", fontSize = 12.sp, color = Color.Gray)
                                    if (booking.status == "Accepted") {
                                        Text("Accepted", color = Color(0xFF10B981), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row {
                                    if (booking.status == "Pending") {
                                        IconButton(onClick = { viewModel.acceptBooking(booking.id) }) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = "Accept", tint = Color(0xFF10B981))
                                        }
                                    }
                                    IconButton(onClick = {}) { Icon(Icons.Default.ChevronRight, contentDescription = "Details") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffManagementScreen(navController: NavController, viewModel: StaffViewModel = viewModel()) {
    val staffState by viewModel.staffState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Staff Management", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { BusinessBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (val state = staffState) {
                is StaffState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                }
                is StaffState.Error -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("Error: ${state.message}", color = Color.Red)
                        }
                    }
                }
                is StaffState.Success -> {
                    items(state.staff) { staff ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.LightGray.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                                    Text(staff.name.first().toString())
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(staff.name, fontWeight = FontWeight.Bold)
                                    Text(staff.role, fontSize = 12.sp, color = Color.Gray)
                                }
                                IconButton(onClick = {}) { Icon(Icons.Default.Settings, contentDescription = "Permissions") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingInvoicesScreen(navController: NavController, viewModel: BillingViewModel = viewModel()) {
    val billingState by viewModel.billingState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Billing & Invoices", fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = { BusinessBottomNav(navController, currentRoute = null) }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(LocalBoostBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            when (val state = billingState) {
                is BillingState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = LocalBoostOrange)
                        }
                    }
                }
                is BillingState.Error -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            Text("Error: ${state.message}", color = Color.Red)
                        }
                    }
                }
                is BillingState.Success -> {
                    item {
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(16.dp)) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Current Balance", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text(state.data.balance, fontSize = 32.sp, fontWeight = FontWeight.Black)
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(onClick = {}, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = LocalBoostOrange), shape = RoundedCornerShape(12.dp)) {
                                    Text("Settle Balance")
                                }
                            }
                        }
                    }
                    item { Text("Recent Invoices", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp)) }
                    items(state.data.invoices) { inv ->
                        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), shape = RoundedCornerShape(12.dp)) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(inv.id, fontWeight = FontWeight.Bold)
                                    Text(inv.amount, fontSize = 12.sp, color = Color.Gray)
                                }
                                Text(inv.status, color = if(inv.status == "Paid") Color(0xFF10B981) else Color.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
