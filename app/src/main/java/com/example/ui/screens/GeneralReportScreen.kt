package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.example.data.TransactionType
import com.example.ui.components.BottomNav
import com.example.ui.theme.*
import com.example.utils.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralReportScreen(navController: NavController, viewModel: CafeViewModel) {
    val transactions by viewModel.allTransactions.collectAsState()
    val expenses by viewModel.allExpenses.collectAsState()
    
    val totalIncomes = transactions.filter { it.type == TransactionType.PAYMENT }.sumOf { it.amount }
    val totalExpenses = expenses.sumOf { it.amount }
    val profit = totalIncomes - totalExpenses

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("گزارش کلی سود و زیان", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = { BottomNav(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Income Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = PaymentBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("مجموع درآمدها (پرداختی مشتریان)", color = PaymentColor, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(FormatUtils.formatAmount(totalIncomes), fontWeight = FontWeight.Bold, fontSize = 24.sp, color = PaymentColor)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تومان", fontSize = 14.sp, color = PaymentColor)
                        }
                    }
                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = PaymentColor)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Expense Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DebtBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("مجموع هزینه‌ها", color = DebtColor, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(FormatUtils.formatAmount(totalExpenses), fontWeight = FontWeight.Bold, fontSize = 24.sp, color = DebtColor)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تومان", fontSize = 14.sp, color = DebtColor)
                        }
                    }
                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = DebtColor)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Profit Card
            val profitColor = if (profit >= 0) PaymentColor else DebtColor
            val profitBg = if (profit >= 0) PaymentBackground else DebtBackground
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = profitBg),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(if (profit >= 0) "سود خالص" else "زیان خالص", color = profitColor, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(FormatUtils.formatAmount(Math.abs(profit)), fontWeight = FontWeight.Bold, fontSize = 24.sp, color = profitColor)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تومان", fontSize = 14.sp, color = profitColor)
                        }
                    }
                    Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = profitColor)
                    }
                }
            }
        }
    }
}
