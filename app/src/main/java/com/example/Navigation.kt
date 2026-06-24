package com.example

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*

@Composable
fun AppNavigation(viewModel: CafeViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController) }
        composable("dashboard") { DashboardScreen(navController, viewModel) }
        composable("customers") { CustomersScreen(navController, viewModel) }
        composable("expenses") { ExpensesScreen(navController, viewModel) }
        composable("reports") { GeneralReportScreen(navController, viewModel) }
        composable("add_customer") { AddCustomerScreen(navController, viewModel) }
        
        composable(
            "add_transaction/{type}?customerId={customerId}",
            arguments = listOf(
                navArgument("type") { type = NavType.StringType },
                navArgument("customerId") { 
                    type = NavType.IntType 
                    defaultValue = -1 
                }
            )
        ) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "DEBT"
            val customerId = backStackEntry.arguments?.getInt("customerId") ?: -1
            AddTransactionScreen(navController, viewModel, type, customerId)
        }
        
        composable(
            "customer_details/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            CustomerDetailsScreen(navController, viewModel, id)
        }
    }
}
