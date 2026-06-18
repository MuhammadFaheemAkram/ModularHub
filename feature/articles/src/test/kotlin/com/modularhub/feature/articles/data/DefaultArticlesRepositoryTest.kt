package com.modularhub.feature.articles.data

import app.cash.turbine.test
import com.modularhub.core.common.DataResult
import com.modularhub.core.database.ArticleDao
import com.modularhub.core.database.ArticleEntity
import com.modularhub.core.database.ArticleWithBookmark
import com.modularhub.core.network.FakeArticlesApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultArticlesRepositoryTest {
    @Test
    fun `refresh caches API articles and exposes mapped flow`() = runTest {
        val dao = FakeArticleDao()
        val repository = DefaultArticlesRepository(
            api = FakeArticlesApiService(delayMillis = 0),
            articleDao = dao,
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        assertEquals(DataResult.Success(Unit), repository.refreshArticles())

        repository.observeArticles().test {
            val articles = awaitItem()
            assertEquals(4, articles.size)
            assertEquals("module-boundaries", articles.first().id)
            assertTrue(articles.none { it.isBookmarked })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `refresh exposes simulated API failure`() = runTest {
        val repository = DefaultArticlesRepository(
            api = FakeArticlesApiService(delayMillis = 0, shouldFail = { true }),
            articleDao = FakeArticleDao(),
            ioDispatcher = StandardTestDispatcher(testScheduler),
        )

        assertTrue(repository.refreshArticles() is DataResult.Error)
    }
}

private class FakeArticleDao : ArticleDao {
    private val articles = MutableStateFlow<List<ArticleWithBookmark>>(emptyList())

    override fun observeArticles(): Flow<List<ArticleWithBookmark>> = articles

    override fun observeArticle(articleId: String): Flow<ArticleWithBookmark?> =
        articles.map { values -> values.firstOrNull { it.article.id == articleId } }

    override suspend fun upsertArticles(articles: List<ArticleEntity>) {
        this.articles.value = articles.map { ArticleWithBookmark(it, isBookmarked = false) }
    }
}
