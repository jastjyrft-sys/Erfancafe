package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WheelDatePicker(
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int,
    onDateChanged: (year: Int, month: Int, day: Int) -> Unit
) {
    val years = (1390..1420).toList()
    val months = (1..12).toList()
    val days = (1..31).toList()

    var selectedYear by remember { mutableStateOf(initialYear) }
    var selectedMonth by remember { mutableStateOf(initialMonth) }
    var selectedDay by remember { mutableStateOf(initialDay) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium)
            .padding(8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Year (Left)
        WheelPickerColumn(
            items = years,
            initialIndex = years.indexOf(initialYear).coerceAtLeast(0),
            onItemSelected = { 
                selectedYear = it
                onDateChanged(selectedYear, selectedMonth, selectedDay)
            },
            modifier = Modifier.weight(1f)
        )
        
        Text("/", fontSize = 24.sp, modifier = Modifier.padding(horizontal = 8.dp))

        // Month (Middle)
        WheelPickerColumn(
            items = months,
            initialIndex = months.indexOf(initialMonth).coerceAtLeast(0),
            onItemSelected = { 
                selectedMonth = it
                onDateChanged(selectedYear, selectedMonth, selectedDay)
            },
            modifier = Modifier.weight(1f)
        )

        Text("/", fontSize = 24.sp, modifier = Modifier.padding(horizontal = 8.dp))

        // Day (Right)
        WheelPickerColumn(
            items = days,
            initialIndex = days.indexOf(initialDay).coerceAtLeast(0),
            onItemSelected = { 
                selectedDay = it
                onDateChanged(selectedYear, selectedMonth, selectedDay)
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun <T> WheelPickerColumn(
    items: List<T>,
    initialIndex: Int,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val coroutineScope = rememberCoroutineScope()
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        val index = listState.firstVisibleItemIndex
        if (index in items.indices) {
            onItemSelected(items[index])
        }
    }

    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = PaddingValues(vertical = 50.dp) // So items can be centered
        ) {
            items(items.size) { index ->
                val isSelected = index == listState.firstVisibleItemIndex
                Text(
                    text = items[index].toString(),
                    fontSize = if (isSelected) 22.sp else 16.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray,
                    modifier = Modifier
                        .padding(vertical = 8.dp)
                        .alpha(if (isSelected) 1f else 0.5f)
                )
            }
        }
    }
}
