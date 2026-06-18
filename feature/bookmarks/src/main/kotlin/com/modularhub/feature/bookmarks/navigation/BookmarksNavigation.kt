package com.modularhub.feature.bookmarks.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.modularhub.feature.bookmarks.presentation.BookmarksRoute

const val BOOKMARKS_ROUTE = "bookmarks"

fun NavGraphBuilder.bookmarksScreen(onOpenArticle: (String) -> Unit) {
    composable(BOOKMARKS_ROUTE) {
        BookmarksRoute(onOpenArticle = onOpenArticle)
    }
}
