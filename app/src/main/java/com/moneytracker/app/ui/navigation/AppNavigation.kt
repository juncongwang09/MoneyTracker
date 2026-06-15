package com.moneytracker.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.moneytracker.app.ui.screen.add.AddTransactionScreen
import com.moneytracker.app.ui.screen.analysis.AnalysisScreen
import com.moneytracker.app.ui.screen.list.TransactionListScreen
import com.moneytracker.app.ui.screen.settings.SettingsScreen
import com.moneytracker.app.ui.viewmodel.MainViewModel

@Composable
fun AppNavigation(viewModel: MainViewModel) {
    val navController = rememberNavController()

    Scaffold(bottomBar = {
        NavigationBar {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDest = navBackStackEntry?.destination

            Screen.bottomNavItems.forEach { screen ->
                NavigationBarItem(
                    icon = { Icon(screen.icon, contentDescription = screen.title) },
                    label = { Text(screen.title) },
                    selected = currentDest?.hierarchy?.any { it.route == screen.route } == true,
                    onClick = {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.List.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Add.route) {
                AddTransactionScreen(
                    viewModel = viewModel,
                    onNavigateToList = {
                        navController.navigate(Screen.List.route) {
                            popUpTo(Screen.Add.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.List.route) {
                TransactionListScreen(
                    viewModel = viewModel,
                    onNavigateToAnalysis = { navController.navigate(Screen.Analysis.route) },
                    onNavigateToAdd = { navController.navigate(Screen.Add.route) },
                    onNavigateToEdit = { t ->
                        viewModel.setEditingTransaction(t)
                        navController.navigate(Screen.Add.route)
                    }
                )
            }
            composable(Screen.Analysis.route) {
                AnalysisScreen(viewModel = viewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
        }
    }
}