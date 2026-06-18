package com.modularhub.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.modularhub.feature.articles.navigation.ARTICLES_ROUTE
import com.modularhub.feature.articles.navigation.articleDetailsRoute
import com.modularhub.feature.articles.navigation.articleDetailsScreen
import com.modularhub.feature.articles.navigation.articlesScreen
import com.modularhub.feature.bookmarks.navigation.BOOKMARKS_ROUTE
import com.modularhub.feature.bookmarks.navigation.bookmarksScreen
import com.modularhub.feature.home.navigation.HOME_ROUTE
import com.modularhub.feature.home.navigation.homeScreen
import com.modularhub.feature.settings.navigation.SETTINGS_ROUTE
import com.modularhub.feature.settings.navigation.settingsScreen

@Composable
fun ModularHubNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = HOME_ROUTE,
        modifier = modifier,
    ) {
        homeScreen(
            onOpenArticles = { navController.navigate(ARTICLES_ROUTE) },
            onOpenBookmarks = { navController.navigate(BOOKMARKS_ROUTE) },
            onOpenSettings = { navController.navigate(SETTINGS_ROUTE) },
        )
        articlesScreen(
            onOpenArticle = { articleId ->
                navController.navigate(articleDetailsRoute(articleId))
            },
        )
        articleDetailsScreen(onBack = navController::popBackStack)
        bookmarksScreen(
            onOpenArticle = { articleId ->
                navController.navigate(articleDetailsRoute(articleId))
            },
        )
        settingsScreen()
    }
}
