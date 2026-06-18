package com.modularhub.feature.bookmarks.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.modularhub.feature.bookmarks.presentation.BookmarksScreen

const val BOOKMARKS_ROUTE = "bookmarks"

fun NavGraphBuilder.bookmarksScreen() {
    composable(BOOKMARKS_ROUTE) {
        BookmarksScreen()
    }
}
