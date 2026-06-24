package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.data.TransactionType
import com.example.ui.theme.DebtColor
import com.example.ui.theme.PaymentColor
import com.example.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDetailsScreen(navController: NavController, viewModel: CafeViewModel, customerId: Int) {
    val customers by viewModel.allCustomers.collectAsState()
    val allTransactions by viewModel.allTransactions.collectAsState()
    
    val customer = customers.find { it.id == customerId }
    val transactions = allTransactions.filter { it.customerId == customerId }
    
    var selectedTab by remember { mutableStateOf(TransactionType.DEBT) }
    
    val totalDebt = transactions.filter { it.type == TransactionType.DEBT }.sumOf { it.amount }
    val totalPayment = transactions.filter { it.type == TransactionType.PAYMENT }.sumOf { it.amount }
    val remaining = totalDebt - totalPayment

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ریز حساب - ${customer?.name ?: ""}", fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = { Spacer(modifier = Modifier.width(48.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Overall Status
            Text("وضعیت بدهی", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (remaining > 0) {
                    Text(FormatUtils.formatAmount(remaining), fontWeight = FontWeight.Bold, fontSize = 24.sp, color = DebtColor)
                } else if (remaining < 0) {
                    Text(FormatUtils.formatAmount(-remaining), fontWeight = FontWeight.Bold, fontSize = 24.sp, color = PaymentColor)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("(بستانکار)", fontSize = 14.sp, color = PaymentColor)
                } else {
                    Text("۰", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = PaymentColor)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text("تومان", fontSize = 14.sp)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Tabs
            Row(modifier = Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(24.dp))
                        .background(if (selectedTab == TransactionType.DEBT) MaterialTheme.colorScheme.onBackground else Color.Transparent)
                        .clickable { selectedTab = TransactionType.DEBT },
                    contentAlignment = Alignment.Center
                ) {
                    Text("قرض‌ها", color = if (selectedTab == TransactionType.DEBT) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(24.dp))
                        .background(if (selectedTab == TransactionType.PAYMENT) MaterialTheme.colorScheme.onBackground else Color.Transparent)
                        .clickable { selectedTab = TransactionType.PAYMENT },
                    contentAlignment = Alignment.Center
                ) {
                    Text("پرداخت‌ها", color = if (selectedTab == TransactionType.PAYMENT) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val displayedList = transactions.filter { it.type == selectedTab }
            
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(displayedList) { transaction ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(transaction.dateString, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(if (selectedTab == TransactionType.DEBT) "قرض" else "پرداخت", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            if (transaction.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(transaction.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        
                        Text("${FormatUtils.formatAmount(transaction.amount)} تومان", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                    Divider(color = Color.LightGray.copy(alpha = 0.3f))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Summary footer
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("جمع قرض‌ها", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${FormatUtils.formatAmount(totalDebt)} تومان", color = DebtColor, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("جمع پرداخت‌ها", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${FormatUtils.formatAmount(totalPayment)} تومان", color = PaymentColor, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("مانده بدهی", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("${FormatUtils.formatAmount(remaining)} تومان", color = DebtColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}
