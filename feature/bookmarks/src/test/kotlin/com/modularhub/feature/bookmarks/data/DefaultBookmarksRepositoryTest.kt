package com.modularhub.feature.bookmarks.data

import app.cash.turbine.test
import com.modularhub.core.database.ArticleEntity
import com.modularhub.core.database.ArticleWithBookmark
import com.modularhub.core.database.BookmarkDao
import com.modularhub.core.database.BookmarkEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultBookmarksRepositoryTest {
    @Test
    fun `toggle bookmark delegates transaction with injected clock`() = runTest {
        val dao = FakeBookmarkDao()
        val repository = DefaultBookmarksRepository(dao, currentTimeMillis = { 42L })

        repository.toggleBookmark("article-1")

        assertEquals(BookmarkEntity("article-1", 42L), dao.bookmark)
    }

    @Test
    fun `observe bookmarks maps database models`() = runTest {
        val dao = FakeBookmarkDao()
        val repository = DefaultBookmarksRepository(dao)
        dao.emitBookmarkedArticle()

        repository.observeBookmarks().test {
            val article = awaitItem().single()
            assertEquals("article-1", article.id)
            assertTrue(article.isBookmarked)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

private class FakeBookmarkDao : BookmarkDao {
    private val articles = MutableStateFlow<List<ArticleWithBookmark>>(emptyList())
    var bookmark: BookmarkEntity? = null

    override fun observeBookmarkedArticles(): Flow<List<ArticleWithBookmark>> = articles

    override fun observeIsBookmarked(articleId: String): Flow<Boolean> =
        articles.map { values -> values.any { it.article.id == articleId } }

    override suspend fun isBookmarked(articleId: String): Boolean =
        bookmark?.articleId == articleId

    override suspend fun insertBookmark(bookmark: BookmarkEntity) {
        this.bookmark = bookmark
    }

    override suspend fun removeBookmark(articleId: String) {
        bookmark = null
    }

    fun emitBookmarkedArticle() {
        articles.value = listOf(
            ArticleWithBookmark(
                article = ArticleEntity(
                    id = "article-1",
                    title = "Architecture",
                    description = "Module boundaries",
                    author = "ModularHub",
                    publishedAt = "2026-06-18",
                ),
                isBookmarked = true,
            ),
        )
    }
}
