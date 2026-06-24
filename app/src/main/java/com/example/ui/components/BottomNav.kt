package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun BottomNav(navController: NavController) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        NavigationBarItem(
            selected = currentRoute == "dashboard",
            onClick = { navController.navigate("dashboard") { popUpTo(navController.graph.startDestinationId) { saveState = true }; launchSingleTop = true; restoreState = true } },
            icon = { Icon(Icons.Filled.Home, contentDescription = "داشبورد") },
            label = { Text("داشبورد") }
        )
        NavigationBarItem(
            selected = currentRoute == "expenses",
            onClick = { navController.navigate("expenses") { popUpTo(navController.graph.startDestinationId) { saveState = true }; launchSingleTop = true; restoreState = true } },
            icon = { Icon(Icons.Filled.MoneyOff, contentDescription = "هزینه‌ها") },
            label = { Text("هزینه‌ها") }
        )
        NavigationBarItem(
            selected = currentRoute == "reports",
            onClick = { navController.navigate("reports") { popUpTo(navController.graph.startDestinationId) { saveState = true }; launchSingleTop = true; restoreState = true } },
            icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "گزارش‌ها") },
            label = { Text("گزارش‌ها") }
        )
        NavigationBarItem(
            selected = currentRoute == "customers" || currentRoute == "add_customer",
            onClick = { navController.navigate("customers") { popUpTo(navController.graph.startDestinationId) { saveState = true }; launchSingleTop = true; restoreState = true } },
            icon = { Icon(Icons.Filled.Person, contentDescription = "مشتریان") },
            label = { Text("مشتریان") }
        )
    }
}
