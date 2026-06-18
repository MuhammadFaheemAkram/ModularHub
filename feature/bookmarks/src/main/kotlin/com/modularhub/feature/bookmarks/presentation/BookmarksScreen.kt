package com.modularhub.feature.bookmarks.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.modularhub.core.designsystem.component.ModularEmptyState
import com.modularhub.core.designsystem.component.ModularTopBar

@Composable
fun BookmarksScreen(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize()) {
        ModularTopBar(title = "Bookmarks")
        ModularEmptyState(
            title = "No bookmarks yet",
            message = "Room-backed bookmarks arrive in Phase 4.",
            modifier = Modifier.weight(1f),
        )
    }
}
