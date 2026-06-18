package com.modularhub.domain.repository

import com.modularhub.core.model.Article
import kotlinx.coroutines.flow.Flow

interface BookmarksRepository {
    fun observeBookmarks(): Flow<List<Article>>

    fun observeIsBookmarked(articleId: String): Flow<Boolean>

    suspend fun toggleBookmark(articleId: String)

    suspend fun removeBookmark(articleId: String)
}
