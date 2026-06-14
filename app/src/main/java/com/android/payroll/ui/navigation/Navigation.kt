package com.android.payroll.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.android.payroll.ui.screens.CreatePayrollScreen
import com.android.payroll.ui.screens.PayrollDetailScreen
import com.android.payroll.ui.screens.PayrollListScreen
import com.android.payroll.ui.viewmodel.CreatePayrollViewModel
import com.android.payroll.ui.viewmodel.PayrollDetailViewModel
import com.android.payroll.ui.viewmodel.PayrollListViewModel

sealed class Screen(val route: String) {
    object PayrollList : Screen("payroll_list")
    object CreatePayroll : Screen("create_payroll")
    object AddToPayroll : Screen("add_to_payroll/{payrollId}") {
        fun createRoute(payrollId: String) = "add_to_payroll/$payrollId"
    }
    object PayrollDetail : Screen("payroll_detail/{payrollId}") {
        fun createRoute(payrollId: String) = "payroll_detail/$payrollId"
    }
}

@Composable
fun PayrollNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = Screen.PayrollList.route
    ) {
        composable(Screen.PayrollList.route) { backStackEntry ->
            val viewModel: PayrollListViewModel = hiltViewModel(backStackEntry)
            PayrollListScreen(
                viewModel = viewModel,
                onPayrollClick = { payrollId ->

                    navController.navigate(Screen.PayrollDetail.createRoute(payrollId))
                },
                onCreatePayrollClick = {
                    navController.navigate(Screen.CreatePayroll.route)
                }
            )
        }

        composable(Screen.CreatePayroll.route) { backStackEntry ->
            val viewModel: CreatePayrollViewModel = hiltViewModel(backStackEntry)
            CreatePayrollScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onPayrollCreated = {
                    // Navigate back to the payroll list and recreate it so it reloads from repository
                    navController.navigate(Screen.PayrollList.route) {
                        popUpTo(Screen.PayrollList.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.AddToPayroll.route) { backStackEntry ->
            val viewModel: CreatePayrollViewModel = hiltViewModel(backStackEntry)
            CreatePayrollScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onPayrollCreated = {
                    // After adding to an existing payroll, navigate back to the payroll list and reload it
                    navController.navigate(Screen.PayrollList.route) {
                        popUpTo(Screen.PayrollList.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.PayrollDetail.route) { backStackEntry ->
            val viewModel: PayrollDetailViewModel = hiltViewModel(backStackEntry)
            PayrollDetailScreen(
                viewModel = viewModel,
                onAddEmployeeClick = { payrollId ->
                    navController.navigate(Screen.AddToPayroll.createRoute(payrollId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

