package com.modularhub.feature.bookmarks.presentation

import com.modularhub.core.model.Article

data class BookmarksUiState(
    val articles: List<Article> = emptyList(),
    val removingArticleIds: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)
