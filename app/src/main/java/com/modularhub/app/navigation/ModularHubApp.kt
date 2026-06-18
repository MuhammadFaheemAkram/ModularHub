package com.modularhub.app.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.modularhub.feature.articles.navigation.ARTICLES_ROUTE
import com.modularhub.feature.bookmarks.navigation.BOOKMARKS_ROUTE
import com.modularhub.feature.home.navigation.HOME_ROUTE
import com.modularhub.feature.settings.navigation.SETTINGS_ROUTE

private data class TopLevelDestination(val route: String, val label: String)

private val topLevelDestinations = listOf(
    TopLevelDestination(HOME_ROUTE, "Home"),
    TopLevelDestination(ARTICLES_ROUTE, "Articles"),
    TopLevelDestination(BOOKMARKS_ROUTE, "Bookmarks"),
    TopLevelDestination(SETTINGS_ROUTE, "Settings"),
)

@Composable
fun ModularHubApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any {
                            it.route == destination.route
                        } == true,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(HOME_ROUTE) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Text(destination.label.take(1)) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { innerPadding ->
        ModularHubNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding),
        )
    }
}
