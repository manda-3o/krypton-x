package com.mandazo.kryptonx

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mandazo.kryptonx.ui.AppViewModel
import com.mandazo.kryptonx.ui.screens.*
import com.mandazo.kryptonx.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KryptonXTheme {
                KryptonApp(viewModel)
            }
        }
    }
}

data class NavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

val navItems = listOf(
    NavItem("dashboard", "Home", Icons.Filled.Home),
    NavItem("dev", "Dev", Icons.Filled.Code),
    NavItem("network", "Réseau", Icons.Filled.Wifi),
    NavItem("moto", "Moto", Icons.Filled.TwoWheeler),
    NavItem("clients", "Clients", Icons.Filled.Business),
    NavItem("vault", "Vault", Icons.Filled.Lock),
)

@Composable
fun KryptonApp(vm: AppViewModel) {
    val navController = rememberNavController()

    Scaffold(
        containerColor = BgColor,
        bottomBar = {
            NavigationBar(containerColor = PanelColor) {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination
                navItems.forEach { item ->
                    val selected = currentRoute?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Cyan,
                            selectedTextColor = Cyan,
                            unselectedIconColor = TextDim,
                            unselectedTextColor = TextDim,
                            indicatorColor = ElevatedColor
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            composable("dashboard") { DashboardScreen(vm) }
            composable("dev") { DevScreen(vm) }
            composable("network") { NetworkScreen() }
            composable("moto") { MotoScreen(vm) }
            composable("clients") { ClientsScreen(vm) }
            composable("vault") { VaultScreen(vm) }
        }
    }
}
