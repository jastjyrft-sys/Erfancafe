package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun DashboardScreen(navController: NavController, viewModel: CafeViewModel) {
    val customers by viewModel.allCustomers.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()

    // Calculations
    val totalDebtAll = transactions.filter { it.type == TransactionType.DEBT }.sumOf { it.amount }
    val totalPaymentAll = transactions.filter { it.type == TransactionType.PAYMENT }.sumOf { it.amount }
    val remainingDebtAll = totalDebtAll - totalPaymentAll

    val debtsToday = transactions.filter { it.type == TransactionType.DEBT /* and date == today */ }.sumOf { it.amount }
    val paymentsToday = transactions.filter { it.type == TransactionType.PAYMENT /* and date == today */ }.sumOf { it.amount }

    // Find customer with max debt
    val customerBalances = customers.map { customer ->
        val customerTrans = transactions.filter { it.customerId == customer.id }
        val d = customerTrans.filter { it.type == TransactionType.DEBT }.sumOf { it.amount }
        val p = customerTrans.filter { it.type == TransactionType.PAYMENT }.sumOf { it.amount }
        customer to (d - p)
    }
    val highestDebtCustomer = customerBalances.maxByOrNull { it.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text("کافه عرفان", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("بر مفت کشان شرم باد", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = { BottomNav(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("یکشنبه ۲۰ اردیبهشت ۱۴۰۴", color = MaterialTheme.colorScheme.secondary, fontSize = 14.sp)
                }
            }

            // Highest Debt Card
            item {
                if (highestDebtCustomer != null && highestDebtCustomer.second > 0) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = DebtBackground),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = DebtColor, modifier = Modifier.size(32.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text("مشتری با بیشترین بدهی", color = DebtColor, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(highestDebtCustomer.first.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row {
                                    Text("تومان", fontSize = 12.sp, color = DebtColor, modifier = Modifier.align(Alignment.Bottom))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(FormatUtils.formatAmount(highestDebtCustomer.second), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = DebtColor)
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("در حال حاضر بدهی ثبت نشده است", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Today's Debt Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BlueCardBg),
                    border = BorderStroke(1.dp, BlueCardBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Receipt, contentDescription = null, tint = BlueCardText)
                        Column(horizontalAlignment = Alignment.End) {
                            Text("قرض امروز", color = BlueCardText, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("تومان", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(FormatUtils.formatAmount(debtsToday), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            // Today's Payment Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = GreenCardBg),
                    border = BorderStroke(1.dp, GreenCardBorder),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AddCircleOutline, contentDescription = null, tint = GreenCardText)
                        Column(horizontalAlignment = Alignment.End) {
                            Text("پرداختی امروز", color = GreenCardText, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("تومان", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(FormatUtils.formatAmount(paymentsToday), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = YellowCardBg),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.FileCopy, contentDescription = null, tint = YellowCardText)
                        Column(horizontalAlignment = Alignment.End) {
                            Text("کل بدهی‌ها", color = YellowCardText, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text("تومان", fontSize = 12.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(FormatUtils.formatAmount(remainingDebtAll), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(
                        onClick = { navController.navigate("add_transaction/PAYMENT?customerId=-1") },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PaymentColor, contentColor = Color.White),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(Icons.Filled.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ثبت پرداخت", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { navController.navigate("add_transaction/DEBT?customerId=-1") },
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Icon(Icons.Filled.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ثبت قرض", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
