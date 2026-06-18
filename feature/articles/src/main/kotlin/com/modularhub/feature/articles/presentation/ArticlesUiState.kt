package com.modularhub.feature.articles.presentation

import com.modularhub.core.model.Article

data class ArticlesUiState(
    val searchQuery: String = "",
    val articles: List<Article> = emptyList(),
    val hasCachedArticles: Boolean = false,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
)
