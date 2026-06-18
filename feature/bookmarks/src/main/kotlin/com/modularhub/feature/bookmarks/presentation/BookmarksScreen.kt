package com.modularhub.feature.bookmarks.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.modularhub.core.designsystem.component.ModularButton
import com.modularhub.core.designsystem.component.ModularCard
import com.modularhub.core.designsystem.component.ModularEmptyState
import com.modularhub.core.designsystem.component.ModularLoadingState
import com.modularhub.core.designsystem.component.ModularTopBar
import com.modularhub.core.model.Article

@Composable
fun BookmarksScreen(
    uiState: BookmarksUiState,
    onOpenArticle: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ModularTopBar(title = "Bookmarks")
        if (uiState.errorMessage != null) {
            ModularCard(modifier = Modifier.padding(20.dp)) {
                Text(uiState.errorMessage)
                TextButton(onClick = onDismissError) { Text("Dismiss") }
            }
        }
        when {
            uiState.isLoading -> ModularLoadingState(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                message = "Loading bookmarks…",
            )
            uiState.articles.isEmpty() -> ModularEmptyState(
                title = "No bookmarks yet",
                message = "Save an article to find it here.",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            )
            else -> BookmarkList(
                articles = uiState.articles,
                removingIds = uiState.removingArticleIds,
                onOpenArticle = onOpenArticle,
                onRemoveBookmark = onRemoveBookmark,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BookmarkList(
    articles: List<Article>,
    removingIds: Set<String>,
    onOpenArticle: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(articles, key = Article::id) { article ->
            ModularCard(modifier = Modifier.testTag("bookmark:${article.id}")) {
                Text(article.title, style = MaterialTheme.typography.titleLarge)
                Text(article.description, maxLines = 2)
                Text("By ${article.author}", style = MaterialTheme.typography.bodySmall)
                ModularButton(
                    text = "Open article",
                    onClick = { onOpenArticle(article.id) },
                    modifier = Modifier.fillMaxWidth(),
                )
                ModularButton(
                    text = if (article.id in removingIds) "Removing…" else "Remove bookmark",
                    onClick = { onRemoveBookmark(article.id) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = article.id !in removingIds,
                )
            }
        }
    }
}
