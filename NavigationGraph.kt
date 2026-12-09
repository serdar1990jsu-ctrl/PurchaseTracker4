package com.purchasetracker.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.purchasetracker.presentation.ui.backup.BackupScreen
import com.purchasetracker.presentation.ui.excel.ExcelScreen
import com.purchasetracker.presentation.ui.home.HomeScreen
import com.purchasetracker.presentation.ui.material.MaterialScreen
import com.purchasetracker.presentation.ui.payment.PaymentScreen
import com.purchasetracker.presentation.ui.purchase.PurchaseScreen
import com.purchasetracker.presentation.ui.report.ReportScreen
import com.purchasetracker.presentation.ui.settings.SettingsScreen
import com.purchasetracker.presentation.ui.store.StoreDetailScreen
import com.purchasetracker.presentation.ui.store.StoreScreen
import com.purchasetracker.presentation.viewmodel.BackupViewModel
import com.purchasetracker.presentation.viewmodel.ExcelViewModel
import com.purchasetracker.presentation.viewmodel.MainViewModel
import com.purchasetracker.presentation.viewmodel.MaterialViewModel
import com.purchasetracker.presentation.viewmodel.PaymentViewModel
import com.purchasetracker.presentation.viewmodel.PurchaseViewModel
import com.purchasetracker.presentation.viewmodel.ReportViewModel
import com.purchasetracker.presentation.viewmodel.SettingsViewModel
import com.purchasetracker.presentation.viewmodel.StoreViewModel

@Composable
fun AppNavHost(navController: NavHostController, startDestination: String = "home") {
    NavHost(navController, startDestination) {
        composable("home") {
            HomeScreen(
                viewModel = hiltViewModel<MainViewModel>(),
                onNavigateToStores = { navController.navigate("stores") },
                onNavigateToNewPurchase = { navController.navigate("purchase") },
                onNavigateToPayments = { navController.navigate("payments") },
                onNavigateToStoreDetail = { storeId -> navController.navigate("store/$storeId") }
            )
        }

        composable("stores") {
            StoreScreen(
                viewModel = hiltViewModel<StoreViewModel>(),
                onNavigateToDetail = { storeId -> navController.navigate("store/$storeId") },
                onNavigateToNewPurchase = { navController.navigate("purchase") },
                onNavigateToPayment = { navController.navigate("payments") }
            )
        }

        composable(
            route = "store/$storeId",
            arguments = listOf(androidx.navigation.navArgument("storeId") { type = androidx.navigation.NavType.LongType })
        ) { backStackEntry ->
            val storeId = backStackEntry.getLong("storeId")
            StoreDetailScreen(
                storeId = storeId,
                viewModel = hiltViewModel<ReportViewModel>(),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("purchase") {
            PurchaseScreen(
                viewModel = hiltViewModel<PurchaseViewModel>(),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("payments") {
            PaymentScreen(
                viewModel = hiltViewModel<PaymentViewModel>(),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("materials") {
            MaterialScreen(
                viewModel = hiltViewModel<MaterialViewModel>(),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("reports") {
            ReportScreen(
                viewModel = hiltViewModel<ReportViewModel>(),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("excel") {
            ExcelScreen(
                viewModel = hiltViewModel<ExcelViewModel>(),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("backup") {
            BackupScreen(
                viewModel = hiltViewModel<BackupViewModel>(),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("settings") {
            SettingsScreen(
                viewModel = hiltViewModel<SettingsViewModel>(),
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}