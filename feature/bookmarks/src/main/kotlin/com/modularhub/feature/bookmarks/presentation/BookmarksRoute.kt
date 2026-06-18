package com.modularhub.feature.bookmarks.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun BookmarksRoute(
    onOpenArticle: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookmarksViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BookmarksScreen(
        uiState = uiState,
        onOpenArticle = onOpenArticle,
        onRemoveBookmark = viewModel::onRemoveBookmark,
        onDismissError = viewModel::onDismissError,
        modifier = modifier,
    )
}
