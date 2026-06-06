package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payment
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ISPViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: ISPViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppHost(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppHost(viewModel: ISPViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "home"

    val bottomTabs = listOf("home", "ping", "payment_history")

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (currentRoute in bottomTabs) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp,
                    modifier = Modifier.testTag("app_bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            if (currentRoute != "home") {
                                navController.navigate("home") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == "home") Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = { Text("Home") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF2A5C9B),
                            selectedTextColor = Color(0xFF2A5C9B),
                            indicatorColor = Color(0xFFEBF3FC)
                        ),
                        modifier = Modifier.testTag("nav_home_tab")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "ping",
                        onClick = {
                            if (currentRoute != "ping") {
                                navController.navigate("ping") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == "ping") Icons.Filled.Speed else Icons.Outlined.Speed,
                                contentDescription = "Ping"
                            )
                        },
                        label = { Text("Ping") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF2A5C9B),
                            selectedTextColor = Color(0xFF2A5C9B),
                            indicatorColor = Color(0xFFEBF3FC)
                        ),
                        modifier = Modifier.testTag("nav_ping_tab")
                    )

                    NavigationBarItem(
                        selected = currentRoute == "payment_history",
                        onClick = {
                            if (currentRoute != "payment_history") {
                                navController.navigate("payment_history") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentRoute == "payment_history") Icons.Filled.Payment else Icons.Outlined.Payment,
                                contentDescription = "Payment History"
                            )
                        },
                        label = { Text("Payment History") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF2A5C9B),
                            selectedTextColor = Color(0xFF2A5C9B),
                            indicatorColor = Color(0xFFEBF3FC)
                        ),
                        modifier = Modifier.testTag("nav_payment_history_tab")
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToRecharge = { navController.navigate("recharge") },
                    onNavigateToPackages = { navController.navigate("packages") },
                    onNavigateToPassword = { navController.navigate("password") },
                    onNavigateToChat = { navController.navigate("chat") },
                    onNavigateToTickets = { navController.navigate("tickets") },
                    onNavigateToPaymentHistory = { navController.navigate("payment_history") },
                    onNavigateToPing = { navController.navigate("ping") }
                )
            }

            composable("ping") {
                PingScreen(viewModel = viewModel)
            }

            composable("payment_history") {
                PaymentHistoryScreen(
                    viewModel = viewModel,
                    onNavigateBack = null
                )
            }

            composable("recharge") {
                RechargeScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("packages") {
                PackagesScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("password") {
                PasswordScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("chat") {
                SupportChatScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToCreateTicket = { navController.navigate("tickets") }
                )
            }

            composable("tickets") {
                TicketsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
