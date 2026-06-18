package com.modularhub.feature.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.modularhub.feature.home.presentation.HomeScreen

const val HOME_ROUTE = "home"

fun NavGraphBuilder.homeScreen(
    onOpenArticles: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    composable(HOME_ROUTE) {
        HomeScreen(
            onOpenArticles = onOpenArticles,
            onOpenBookmarks = onOpenBookmarks,
            onOpenSettings = onOpenSettings,
        )
    }
}
