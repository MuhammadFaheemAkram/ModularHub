package com.modularhub.core.model

data class Article(
    val id: String,
    val title: String,
    val description: String,
    val author: String,
    val publishedAt: String,
    val isBookmarked: Boolean = false,
)

data class Bookmark(
    val articleId: String,
    val createdAtEpochMillis: Long,
)

data class UserSettings(
    val darkMode: Boolean = false,
    val dynamicColor: Boolean = true,
    val isFirstLaunch: Boolean = true,
)
