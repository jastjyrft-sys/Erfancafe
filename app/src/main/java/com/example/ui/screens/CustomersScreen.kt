package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.navigation.NavController
import com.example.CafeViewModel
import com.example.data.Customer
import com.example.data.TransactionType
import com.example.ui.components.BottomNav
import com.example.ui.theme.*
import com.example.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomersScreen(navController: NavController, viewModel: CafeViewModel) {
    val customers by viewModel.allCustomers.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    
    // Bottom Sheet State
    var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    val filteredCustomers = if (searchQuery.isBlank()) customers else customers.filter { it.name.contains(searchQuery, ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("مشتریان", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.navigate("add_customer") }) {
                        Icon(Icons.Filled.Add, contentDescription = "افزودن مشتری", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = { /* Filter */ }) {
                        Icon(Icons.Filled.FilterList, contentDescription = "فیلتر")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = { BottomNav(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                placeholder = { Text("جستجو در مشتریان...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color.LightGray,
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredCustomers) { customer ->
                    val customerTrans = transactions.filter { it.customerId == customer.id }
                    val debt = customerTrans.filter { it.type == TransactionType.DEBT }.sumOf { it.amount }
                    val payment = customerTrans.filter { it.type == TransactionType.PAYMENT }.sumOf { it.amount }
                    val balance = debt - payment
                    
                    CustomerItem(
                        customer = customer,
                        balance = balance,
                        onClick = { 
                            selectedCustomer = customer
                            showBottomSheet = true 
                        }
                    )
                    Divider(color = Color.LightGray.copy(alpha = 0.3f))
                }
            }
        }
        
        if (showBottomSheet && selectedCustomer != null) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {
                CustomerActionMenu(
                    customer = selectedCustomer!!,
                    navController = navController,
                    onDismiss = { showBottomSheet = false }
                )
            }
        }
    }
}

@Composable
fun CustomerItem(customer: Customer, balance: Long, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                if (customer.phone.isNotEmpty()) {
                    Text(customer.phone, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                }
            }
        }
        
        Column(horizontalAlignment = Alignment.End) {
            if (balance > 0) {
                Text("${FormatUtils.formatAmount(balance)} تومان", color = DebtColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            } else {
                Text("۰ تومان", color = PaymentColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun CustomerActionMenu(customer: Customer, navController: NavController, onDismiss: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(modifier = Modifier.height(16.dp))
        
        ListItem(
            headlineContent = { Text("ثبت قرض") },
            leadingContent = { Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = DebtColor) },
            modifier = Modifier.clickable { 
                onDismiss()
                navController.navigate("add_transaction/DEBT?customerId=${customer.id}") 
            }
        )
        ListItem(
            headlineContent = { Text("ثبت پرداخت") },
            leadingContent = { Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = PaymentColor) },
            modifier = Modifier.clickable { 
                onDismiss()
                navController.navigate("add_transaction/PAYMENT?customerId=${customer.id}")
            }
        )
        ListItem(
            headlineContent = { Text("مشاهده ریز حساب") },
            leadingContent = { Icon(Icons.Filled.Receipt, contentDescription = null) },
            modifier = Modifier.clickable { 
                onDismiss()
                navController.navigate("customer_details/${customer.id}")
            }
        )
        ListItem(
            headlineContent = { Text("ویرایش اطلاعات") },
            leadingContent = { Icon(Icons.Filled.Edit, contentDescription = null) },
            modifier = Modifier.clickable { /* TODO */ }
        )
        ListItem(
            headlineContent = { Text("حذف مشتری", color = DebtColor) },
            leadingContent = { Icon(Icons.Filled.Delete, contentDescription = null, tint = DebtColor) },
            modifier = Modifier.clickable { /* TODO */ }
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}
