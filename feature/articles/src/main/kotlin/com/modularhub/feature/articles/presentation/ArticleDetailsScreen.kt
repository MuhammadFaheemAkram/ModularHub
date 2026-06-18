package com.modularhub.feature.articles.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.modularhub.core.designsystem.component.ModularButton
import com.modularhub.core.designsystem.component.ModularCard
import com.modularhub.core.designsystem.component.ModularEmptyState
import com.modularhub.core.designsystem.component.ModularLoadingState
import com.modularhub.core.designsystem.component.ModularTopBar

@Composable
fun ArticleDetailsScreen(
    uiState: ArticleDetailsUiState,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ModularTopBar(
            title = "Article details",
            navigation = { TextButton(onClick = onBack) { Text("Back") } },
        )
        when {
            uiState.isLoading -> ModularLoadingState(
                modifier = Modifier.fillMaxSize(),
                message = "Loading article…",
            )
            uiState.article == null -> ModularEmptyState(
                title = "Article unavailable",
                message = "This article is no longer in the local knowledge hub.",
                modifier = Modifier.fillMaxSize(),
            )
            else -> Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(uiState.article.title, style = MaterialTheme.typography.headlineMedium)
                Text("By ${uiState.article.author} · ${uiState.article.publishedAt}")
                Text(uiState.article.description)
                ModularCard {
                    ModularButton(
                        text = when {
                            uiState.isUpdatingBookmark -> "Updating…"
                            uiState.isBookmarked -> "Remove bookmark"
                            else -> "Bookmark article"
                        },
                        onClick = onToggleBookmark,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !uiState.isUpdatingBookmark,
                    )
                    uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }
        }
    }
}
