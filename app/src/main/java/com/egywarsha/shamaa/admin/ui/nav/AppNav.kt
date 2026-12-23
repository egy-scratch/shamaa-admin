package com.egywarsha.shamaa.admin.ui.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.egywarsha.shamaa.admin.data.Profile
import com.egywarsha.shamaa.admin.ui.screens.NotificationsScreen
import com.egywarsha.shamaa.admin.ui.screens.OverviewScreen
import com.egywarsha.shamaa.admin.ui.screens.ProviderDetailScreen
import com.egywarsha.shamaa.admin.ui.screens.ProvidersScreen
import com.egywarsha.shamaa.admin.ui.screens.ReportsScreen
import com.egywarsha.shamaa.admin.ui.screens.RequestDetailScreen
import com.egywarsha.shamaa.admin.ui.screens.RequestsScreen
import com.egywarsha.shamaa.admin.ui.screens.SettingsScreen
import com.egywarsha.shamaa.admin.ui.screens.VerificationScreen
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab("overview", "نظرة عامة", Icons.Outlined.Dashboard),
    Tab("providers", "المزوّدين", Icons.Outlined.Storefront),
    Tab("requests", "الطلبات", Icons.Outlined.ReceiptLong),
    Tab("reports", "التقارير", Icons.Outlined.BarChart),
    Tab("settings", "الإعدادات", Icons.Outlined.Settings),
)

@Composable
fun AppNav(profile: Profile) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "overview"
    val showBar = tabs.any { it.route == route }
    val c = LocalShamaaColors.current

    Scaffold(
        containerColor = c.base,
        bottomBar = {
            if (showBar) {
                NavigationBar(containerColor = c.nav, tonalElevation = 0.dp) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                if (route != tab.route) {
                                    nav.navigate(tab.route) {
                                        popUpTo("overview") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, tab.label, modifier = Modifier.size(22.dp)) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = c.gold,
                                selectedTextColor = c.gold,
                                indicatorColor = c.wash,
                                unselectedIconColor = c.text3,
                                unselectedTextColor = c.text3,
                            ),
                        )
                    }
                }
            }
        },
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad).background(c.base)) {
            NavHost(navController = nav, startDestination = "overview") {
                composable("overview") {
                    OverviewScreen(
                        profile = profile,
                        onOpenNotifications = { nav.navigate("notifications") },
                        onOpenVerification = { nav.navigate("verification") },
                        onOpenRequest = { id -> nav.navigate("request/$id") },
                        onOpenProviders = { nav.navigate("providers") },
                    )
                }
                composable("providers") { ProvidersScreen(onOpen = { id -> nav.navigate("provider/$id") }) }
                composable("requests") { RequestsScreen(onOpen = { id -> nav.navigate("request/$id") }) }
                composable("reports") { ReportsScreen() }
                composable("settings") { SettingsScreen(profile = profile) }
                composable("verification") {
                    VerificationScreen(
                        onBack = { nav.popBackStack() },
                        onOpenProvider = { id -> nav.navigate("provider/$id") },
                    )
                }
                composable("notifications") { NotificationsScreen(onBack = { nav.popBackStack() }) }
                composable(
                    "provider/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    ProviderDetailScreen(
                        id = entry.arguments?.getString("id") ?: "",
                        onBack = { nav.popBackStack() },
                        onOpenRequest = { id -> nav.navigate("request/$id") },
                    )
                }
                composable(
                    "request/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.StringType }),
                ) { entry ->
                    RequestDetailScreen(
                        id = entry.arguments?.getString("id") ?: "",
                        onBack = { nav.popBackStack() },
                        onOpenProvider = { id -> nav.navigate("provider/$id") },
                    )
                }
            }
        }
    }
}
