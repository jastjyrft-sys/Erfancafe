package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.CafeViewModel
import com.example.data.Expense
import com.example.ui.components.BottomNav
import com.example.ui.theme.*
import com.example.utils.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(navController: NavController, viewModel: CafeViewModel) {
    val expenses by viewModel.allExpenses.collectAsState()
    
    var showAddDialog by remember { mutableStateOf(false) }
    var newExpenseTitle by remember { mutableStateOf("") }
    var newExpenseAmount by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("هزینه‌ها", modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = "افزودن هزینه", tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = { BottomNav(navController) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 16.dp)) {
            
            // Total Expenses Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(containerColor = DebtBackground),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("مجموع هزینه‌ها", color = DebtColor, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("${FormatUtils.formatAmount(expenses.sumOf { it.amount })} تومان", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = DebtColor)
                }
            }

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(expenses) { expense ->
                    ExpenseItem(expense = expense, onDelete = { viewModel.deleteExpense(expense) })
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                }
            }
        }
        
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("ثبت هزینه جدید", fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                text = {
                    Column {
                        OutlinedTextField(
                            value = newExpenseTitle,
                            onValueChange = { newExpenseTitle = it },
                            label = { Text("بابت") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newExpenseAmount,
                            onValueChange = { newExpenseAmount = it.filter { char -> char.isDigit() } },
                            label = { Text("مبلغ (تومان)") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        val parsedAmount = newExpenseAmount.toLongOrNull() ?: 0L
                        if (parsedAmount > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = FormatUtils.toPersianWords(parsedAmount),
                                modifier = Modifier.fillMaxWidth(),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val amount = newExpenseAmount.replace(",", "").toLongOrNull() ?: 0L
                        if (amount > 0 && newExpenseTitle.isNotBlank()) {
                            val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
                            val dateStr = sdf.format(Date())
                            viewModel.insertExpense(amount, newExpenseTitle, dateStr)
                            showAddDialog = false
                            newExpenseTitle = ""
                            newExpenseAmount = ""
                        }
                    }) {
                        Text("ثبت")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("انصراف")
                    }
                }
            )
        }
    }
}

@Composable
fun ExpenseItem(expense: Expense, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(DebtBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MoneyOff, contentDescription = null, tint = DebtColor)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(expense.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(expense.dateString, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("${FormatUtils.formatAmount(expense.amount)} تومان", color = DebtColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = Color.Gray, modifier = Modifier.size(20.dp))
            }
        }
    }
}
