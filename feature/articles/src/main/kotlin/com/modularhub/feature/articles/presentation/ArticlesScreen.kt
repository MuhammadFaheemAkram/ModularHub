package com.modularhub.feature.articles.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.modularhub.core.designsystem.component.ModularButton
import com.modularhub.core.designsystem.component.ModularCard
import com.modularhub.core.designsystem.component.ModularEmptyState
import com.modularhub.core.designsystem.component.ModularErrorState
import com.modularhub.core.designsystem.component.ModularLoadingState
import com.modularhub.core.designsystem.component.ModularTextField
import com.modularhub.core.designsystem.component.ModularTopBar
import com.modularhub.core.model.Article

@Composable
fun ArticlesScreen(
    uiState: ArticlesUiState,
    onSearchQueryChanged: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onOpenArticle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ModularTopBar(
            title = "Articles",
            actions = {
                if (uiState.isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.testTag("articles:refreshing"),
                    )
                } else {
                    TextButton(onClick = onRefresh) { Text("Refresh") }
                }
            },
        )
        ModularTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChanged,
            label = "Search articles",
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
        )
        if (uiState.errorMessage != null && uiState.hasCachedArticles) {
            InlineRefreshError(message = uiState.errorMessage, onRetry = onRetry)
        }
        Box(modifier = Modifier.weight(1f)) {
            when {
                uiState.isLoading -> ModularLoadingState(
                    modifier = Modifier.fillMaxSize(),
                    message = "Loading articles…",
                )
                uiState.errorMessage != null && !uiState.hasCachedArticles -> ModularErrorState(
                    message = uiState.errorMessage,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize(),
                )
                uiState.articles.isEmpty() -> ModularEmptyState(
                    title = if (uiState.searchQuery.isBlank()) "No articles yet" else "No matches",
                    message = if (uiState.searchQuery.isBlank()) {
                        "Refresh to check for new knowledge."
                    } else {
                        "Try a different title, topic, or author."
                    },
                    modifier = Modifier.fillMaxSize(),
                )
                else -> ArticleList(
                    articles = uiState.articles,
                    onOpenArticle = onOpenArticle,
                )
            }
        }
    }
}

@Composable
private fun ArticleList(
    articles: List<Article>,
    onOpenArticle: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 20.dp,
            top = 4.dp,
            end = 20.dp,
            bottom = 20.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(items = articles, key = Article::id) { article ->
            ModularCard(
                modifier = Modifier
                    .testTag("article:${article.id}")
                    .clickable { onOpenArticle(article.id) },
            ) {
                Text(article.title, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = article.description,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("By ${article.author}", style = MaterialTheme.typography.bodySmall)
                    if (article.isBookmarked) {
                        Text("Bookmarked", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineRefreshError(message: String, onRetry: () -> Unit) {
    ModularCard(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
        Text(message, style = MaterialTheme.typography.bodyMedium)
        ModularButton(text = "Retry", onClick = onRetry)
    }
}
