package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.CafeViewModel
import com.example.data.TransactionType
import com.example.ui.theme.DebtColor
import com.example.ui.theme.PaymentColor
import com.example.utils.FormatUtils
import com.example.ui.components.WheelDatePicker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(navController: NavController, viewModel: CafeViewModel, typeString: String, initialCustomerId: Int) {
    val isDebt = typeString == "DEBT"
    val title = if (isDebt) "ثبت قرض" else "ثبت پرداخت"
    
    val customers by viewModel.allCustomers.collectAsState()
    var selectedCustomerId by remember { mutableStateOf(if (initialCustomerId > 0) initialCustomerId else (customers.firstOrNull()?.id ?: 0)) }
    var amountText by remember { mutableStateOf("") }
    
    var selectedYear by remember { mutableStateOf(1403) }
    var selectedMonth by remember { mutableStateOf(1) }
    var selectedDay by remember { mutableStateOf(1) }
    
    var description by remember { mutableStateOf("") }
    
    // Dropdown state
    var expanded by remember { mutableStateOf(false) }

    // Make sure we select the first one if we load late
    LaunchedEffect(customers) {
        if (selectedCustomerId == 0 && customers.isNotEmpty()) {
            selectedCustomerId = customers.first().id
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center) },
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
            modifier = Modifier.padding(padding).fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            
            // Customer Dropdown
            Text("انتخاب مشتری", modifier = Modifier.fillMaxWidth(), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    readOnly = true,
                    value = customers.find { it.id == selectedCustomerId }?.name ?: "در حال بارگذاری...",
                    onValueChange = {},
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    customers.forEach { customer ->
                        DropdownMenuItem(
                            text = { Text(customer.name) },
                            onClick = {
                                selectedCustomerId = customer.id
                                expanded = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Amount
            Text("مبلغ ${if(isDebt) "قرض" else "پرداخت"} (تومان)", modifier = Modifier.fillMaxWidth(), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { char -> char.isDigit() } },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("مبلغ را وارد کنید") },
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            
            val parsedAmount = amountText.toLongOrNull() ?: 0L
            if (parsedAmount > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = FormatUtils.toPersianWords(parsedAmount),
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Date
            Text("تاریخ", modifier = Modifier.fillMaxWidth(), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            WheelDatePicker(
                initialYear = selectedYear,
                initialMonth = selectedMonth,
                initialDay = selectedDay,
                onDateChanged = { y, m, d ->
                    selectedYear = y
                    selectedMonth = m
                    selectedDay = d
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Description
            Text("توضیحات (اختیاری)", modifier = Modifier.fillMaxWidth(), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                placeholder = { Text("توضیحات را وارد کنید...") },
                shape = RoundedCornerShape(12.dp),
                maxLines = 4
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    val amount = amountText.toLongOrNull() ?: 0L
                    if (selectedCustomerId > 0 && amount > 0) {
                        val dateString = "$selectedYear/${selectedMonth.toString().padStart(2, '0')}/${selectedDay.toString().padStart(2, '0')}"
                        viewModel.insertTransaction(
                            customerId = selectedCustomerId,
                            amount = amount,
                            type = if (isDebt) TransactionType.DEBT else TransactionType.PAYMENT,
                            dateString = dateString,
                            description = description
                        )
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onBackground)
            ) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.background)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
