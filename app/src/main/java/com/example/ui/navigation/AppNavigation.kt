package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.auth.AppLockPinScreen
import com.example.ui.screens.auth.ForgotPasswordScreen
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.auth.SignUpScreen
import com.example.ui.screens.bills.AddEditBillScreen
import com.example.ui.screens.bills.BillsListScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.expenses.AddExpenseScreen
import com.example.ui.screens.expenses.AddWasooliScreen
import com.example.ui.screens.expenses.ExpensesAndWasooliScreen
import com.example.ui.screens.farmers.AddEditFarmerScreen
import com.example.ui.screens.farmers.FarmerDetailLedgerScreen
import com.example.ui.screens.farmers.FarmerSettlementBillScreen
import com.example.ui.screens.farmers.FarmersListScreen
import com.example.ui.screens.seasons.AddEditSeasonScreen
import com.example.ui.screens.seasons.SeasonDetailScreen
import com.example.ui.screens.seasons.SeasonsListScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.theme.FarmGreenContainer
import com.example.ui.theme.FarmGreenPrimary
import com.example.ui.viewmodel.AuthUiState
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.MainViewModel

sealed class Screen(val route: String, val title: String? = null, val icon: ImageVector? = null) {
    // Auth
    data object Login : Screen("login")
    data object SignUp : Screen("signup")
    data object ForgotPassword : Screen("forgot_password")
    data object AppLock : Screen("app_lock")

    // Bottom Navigation
    data object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    data object Bills : Screen("bills", "Crop Bills", Icons.Default.Receipt)
    data object Farmers : Screen("farmers", "Farmers", Icons.Default.People)
    data object Expenses : Screen("expenses", "Expenses", Icons.Default.TrendingDown)
    data object Seasons : Screen("seasons", "Seasons", Icons.Default.CalendarMonth)

    // Sub-screens
    data object AddBill : Screen("add_bill")
    data object EditBill : Screen("edit_bill/{billId}") {
        fun createRoute(billId: String) = "edit_bill/$billId"
    }

    data object AddFarmer : Screen("add_farmer")
    data object EditFarmer : Screen("edit_farmer/{farmerId}") {
        fun createRoute(farmerId: String) = "edit_farmer/$farmerId"
    }
    data object FarmerDetail : Screen("farmer_detail/{farmerId}") {
        fun createRoute(farmerId: String) = "farmer_detail/$farmerId"
    }
    data object FarmerSettlementBill : Screen("farmer_settlement_bill/{farmerId}?seasonId={seasonId}") {
        fun createRoute(farmerId: String, seasonId: String? = null) =
            if (seasonId != null) "farmer_settlement_bill/$farmerId?seasonId=$seasonId"
            else "farmer_settlement_bill/$farmerId"
    }

    data object AddExpense : Screen("add_expense?farmerId={farmerId}") {
        fun createRoute(farmerId: String? = null) = if (farmerId != null) "add_expense?farmerId=$farmerId" else "add_expense"
    }
    data object AddWasooli : Screen("add_wasooli?farmerId={farmerId}") {
        fun createRoute(farmerId: String? = null) = if (farmerId != null) "add_wasooli?farmerId=$farmerId" else "add_wasooli"
    }

    data object AddSeason : Screen("add_season")
    data object SeasonDetail : Screen("season_detail/{seasonId}") {
        fun createRoute(seasonId: String) = "season_detail/$seasonId"
    }

    data object Settings : Screen("settings")
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.Bills,
    Screen.Farmers,
    Screen.Expenses,
    Screen.Seasons
)

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    mainViewModel: MainViewModel,
    navController: NavHostController = rememberNavController()
) {
    val authState by authViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val mainMessage by mainViewModel.message.collectAsState()
    val authSuccessMessage by authViewModel.successMessage.collectAsState()

    LaunchedEffect(mainMessage) {
        val msg = mainMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            mainViewModel.clearMessage()
        }
    }

    LaunchedEffect(authSuccessMessage) {
        val msg = authSuccessMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            authViewModel.clearMessages()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isBottomBarVisible = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (isBottomBarVisible) {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.material3.HorizontalDivider(
                        thickness = 1.dp,
                        color = com.example.ui.theme.CleanBorder
                    )
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        bottomNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    item.icon?.let {
                                        Icon(imageVector = it, contentDescription = item.title)
                                    }
                                },
                                label = {
                                    Text(
                                        text = item.title ?: "",
                                        fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = com.example.ui.theme.CleanPrimary,
                                    selectedTextColor = com.example.ui.theme.CleanPrimary,
                                    indicatorColor = com.example.ui.theme.CleanHeaderBg,
                                    unselectedIconColor = com.example.ui.theme.CleanTextSub,
                                    unselectedTextColor = com.example.ui.theme.CleanTextSub
                                ),
                                modifier = Modifier.testTag("nav_item_${item.route}")
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = when (authState) {
                is AuthUiState.Locked -> Screen.AppLock.route
                is AuthUiState.Authenticated -> {
                    val auth = authState as AuthUiState.Authenticated
                    mainViewModel.setUserIdAndFarm(auth.userId, auth.farmName)
                    Screen.Dashboard.route
                }
                else -> Screen.Login.route
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Auth Flow
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                    onNavigateToForgot = { navController.navigate(Screen.ForgotPassword.route) }
                )
            }

            composable(Screen.SignUp.route) {
                SignUpScreen(
                    viewModel = authViewModel,
                    onNavigateBackToLogin = { navController.popBackStack() }
                )
            }

            composable(Screen.ForgotPassword.route) {
                ForgotPasswordScreen(
                    viewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AppLock.route) {
                AppLockPinScreen(
                    viewModel = authViewModel,
                    onUnlocked = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.AppLock.route) { inclusive = true }
                        }
                    }
                )
            }

            // Main Screens
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = mainViewModel,
                    onNavigateToAddBill = { navController.navigate(Screen.AddBill.route) },
                    onNavigateToAddFarmer = { navController.navigate(Screen.AddFarmer.route) },
                    onNavigateToAddExpense = { navController.navigate(Screen.AddExpense.createRoute()) },
                    onNavigateToFarmerDetail = { id -> navController.navigate(Screen.FarmerDetail.createRoute(id)) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.Bills.route) {
                BillsListScreen(
                    viewModel = mainViewModel,
                    onNavigateToAddBill = { navController.navigate(Screen.AddBill.route) },
                    onNavigateToEditBill = { id -> navController.navigate(Screen.EditBill.createRoute(id)) }
                )
            }

            composable(Screen.Farmers.route) {
                FarmersListScreen(
                    viewModel = mainViewModel,
                    onNavigateToAddFarmer = { navController.navigate(Screen.AddFarmer.route) },
                    onNavigateToFarmerDetail = { id -> navController.navigate(Screen.FarmerDetail.createRoute(id)) }
                )
            }

            composable(Screen.Expenses.route) {
                ExpensesAndWasooliScreen(
                    viewModel = mainViewModel,
                    onNavigateToAddExpense = { navController.navigate(Screen.AddExpense.createRoute()) },
                    onNavigateToAddWasooli = { navController.navigate(Screen.AddWasooli.createRoute()) }
                )
            }

            composable(Screen.Seasons.route) {
                SeasonsListScreen(
                    viewModel = mainViewModel,
                    onNavigateToAddSeason = { navController.navigate(Screen.AddSeason.route) },
                    onNavigateToSeasonDetail = { id -> navController.navigate(Screen.SeasonDetail.createRoute(id)) }
                )
            }

            // Sub-destinations
            composable(Screen.AddBill.route) {
                AddEditBillScreen(
                    viewModel = mainViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.EditBill.route,
                arguments = listOf(navArgument("billId") { type = NavType.StringType })
            ) { backStackEntry ->
                val billId = backStackEntry.arguments?.getString("billId")
                AddEditBillScreen(
                    viewModel = mainViewModel,
                    billId = billId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AddFarmer.route) {
                AddEditFarmerScreen(
                    viewModel = mainViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.EditFarmer.route,
                arguments = listOf(navArgument("farmerId") { type = NavType.StringType })
            ) { backStackEntry ->
                val farmerId = backStackEntry.arguments?.getString("farmerId")
                AddEditFarmerScreen(
                    viewModel = mainViewModel,
                    farmerId = farmerId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.FarmerDetail.route,
                arguments = listOf(navArgument("farmerId") { type = NavType.StringType })
            ) { backStackEntry ->
                val farmerId = backStackEntry.arguments?.getString("farmerId") ?: ""
                FarmerDetailLedgerScreen(
                    viewModel = mainViewModel,
                    farmerId = farmerId,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEditFarmer = { navController.navigate(Screen.EditFarmer.createRoute(farmerId)) },
                    onNavigateToAddExpense = { id -> navController.navigate(Screen.AddExpense.createRoute(id)) },
                    onNavigateToAddWasooli = { id -> navController.navigate(Screen.AddWasooli.createRoute(id)) },
                    onNavigateToSettlementBill = { id -> navController.navigate(Screen.FarmerSettlementBill.createRoute(id)) }
                )
            }

            composable(
                route = Screen.FarmerSettlementBill.route,
                arguments = listOf(
                    navArgument("farmerId") { type = NavType.StringType },
                    navArgument("seasonId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val farmerId = backStackEntry.arguments?.getString("farmerId") ?: ""
                val seasonId = backStackEntry.arguments?.getString("seasonId")
                FarmerSettlementBillScreen(
                    viewModel = mainViewModel,
                    farmerId = farmerId,
                    initialSeasonId = seasonId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.AddExpense.route,
                arguments = listOf(navArgument("farmerId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val farmerId = backStackEntry.arguments?.getString("farmerId")
                AddExpenseScreen(
                    viewModel = mainViewModel,
                    presetFarmerId = farmerId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.AddWasooli.route,
                arguments = listOf(navArgument("farmerId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val farmerId = backStackEntry.arguments?.getString("farmerId")
                AddWasooliScreen(
                    viewModel = mainViewModel,
                    presetFarmerId = farmerId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.AddSeason.route) {
                AddEditSeasonScreen(
                    viewModel = mainViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.SeasonDetail.route,
                arguments = listOf(navArgument("seasonId") { type = NavType.StringType })
            ) { backStackEntry ->
                val seasonId = backStackEntry.arguments?.getString("seasonId") ?: ""
                SeasonDetailScreen(
                    viewModel = mainViewModel,
                    seasonId = seasonId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    mainViewModel = mainViewModel,
                    authViewModel = authViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
