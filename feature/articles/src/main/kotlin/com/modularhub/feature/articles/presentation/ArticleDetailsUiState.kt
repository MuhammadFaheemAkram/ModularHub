package com.modularhub.feature.articles.presentation

import com.modularhub.core.model.Article

data class ArticleDetailsUiState(
    val article: Article? = null,
    val isBookmarked: Boolean = false,
    val isLoading: Boolean = true,
    val isUpdatingBookmark: Boolean = false,
    val errorMessage: String? = null,
)
