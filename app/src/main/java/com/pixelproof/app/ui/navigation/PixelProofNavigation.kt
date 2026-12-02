package com.pixelproof.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pixelproof.app.ui.history.HistoryScreen
import com.pixelproof.app.ui.login.LoginScreen
import com.pixelproof.app.ui.result.ResultScreen
import com.pixelproof.app.ui.scan.ScanScreen
import com.pixelproof.app.ui.settings.SettingsScreen
import com.pixelproof.app.ui.theme.Bg
import com.pixelproof.app.ui.theme.Lime
import com.pixelproof.app.ui.theme.Muted
import com.pixelproof.app.ui.theme.OnLime
import com.pixelproof.app.ui.theme.Panel

object Routes {
    const val LOGIN = "login"
    const val SCAN = "scan"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val RESULT = "result/{id}"
    fun result(id: Long) = "result/$id"
}

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.SCAN, "Scan", Icons.Default.Search),
    BottomItem(Routes.HISTORY, "History", Icons.Default.DateRange),
    BottomItem(Routes.SETTINGS, "Settings", Icons.Default.Settings)
)

@Composable
fun PixelProofNavigation(
    sharedUri: String?,
    onSharedHandled: () -> Unit,
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val settings by mainViewModel.settings.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val startDestination = remember { if (mainViewModel.isLoggedIn()) Routes.SCAN else Routes.LOGIN }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomItems.any { it.route == currentRoute }

    // When an image is shared from WhatsApp, jump to the Scan screen.
    LaunchedEffect(sharedUri, settings.loggedIn) {
        if (sharedUri != null && settings.loggedIn) {
            navController.navigate(Routes.SCAN) {
                popUpTo(Routes.SCAN)
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        containerColor = Bg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Panel) {
                    bottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.SCAN) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OnLime,
                                selectedTextColor = Lime,
                                indicatorColor = Lime,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(onLoggedIn = {
                    navController.navigate(Routes.SCAN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                })
            }
            composable(Routes.SCAN) {
                ScanScreen(
                    sharedUri = sharedUri,
                    onSharedHandled = onSharedHandled,
                    onOpenResult = { id -> navController.navigate(Routes.result(id)) },
                    onSeeAll = {
                        navController.navigate(Routes.HISTORY) {
                            popUpTo(Routes.SCAN) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(onOpenResult = { id -> navController.navigate(Routes.result(id)) })
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                })
            }
            composable(
                route = Routes.RESULT,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) {
                ResultScreen(
                    onBack = { navController.popBackStack() },
                    onScanAnother = { navController.popBackStack(Routes.SCAN, inclusive = false) }
                )
            }
        }
    }
}
