package com.modularhub.feature.bookmarks.data

import com.modularhub.core.database.BookmarkDao
import com.modularhub.core.database.asExternalModel
import com.modularhub.core.model.Article
import com.modularhub.domain.repository.BookmarksRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DefaultBookmarksRepository(
    private val bookmarkDao: BookmarkDao,
    private val currentTimeMillis: () -> Long = System::currentTimeMillis,
) : BookmarksRepository {
    override fun observeBookmarks(): Flow<List<Article>> = bookmarkDao.observeBookmarkedArticles()
        .map { articles -> articles.map { it.asExternalModel() } }

    override fun observeIsBookmarked(articleId: String): Flow<Boolean> =
        bookmarkDao.observeIsBookmarked(articleId)

    override suspend fun toggleBookmark(articleId: String) {
        bookmarkDao.toggleBookmark(articleId, currentTimeMillis())
    }

    override suspend fun removeBookmark(articleId: String) {
        bookmarkDao.removeBookmark(articleId)
    }
}
