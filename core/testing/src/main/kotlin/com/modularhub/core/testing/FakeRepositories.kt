package com.modularhub.core.testing

import com.modularhub.core.common.DataResult
import com.modularhub.core.model.Article
import com.modularhub.core.model.UserSettings
import com.modularhub.domain.repository.ArticlesRepository
import com.modularhub.domain.repository.BookmarksRepository
import com.modularhub.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeArticlesRepository : ArticlesRepository {
    private val articles = MutableStateFlow<List<Article>>(emptyList())

    var refreshResult: DataResult<Unit> = DataResult.Success(Unit)
    var refreshCount: Int = 0
        private set

    override fun observeArticles(): Flow<List<Article>> = articles

    override fun observeArticle(articleId: String): Flow<Article?> =
        articles.map { values -> values.firstOrNull { it.id == articleId } }

    override suspend fun refreshArticles(): DataResult<Unit> {
        refreshCount += 1
        return refreshResult
    }

    fun setArticles(values: List<Article>) {
        articles.value = values
    }
}

class FakeBookmarksRepository : BookmarksRepository {
    private val bookmarks = MutableStateFlow<List<Article>>(emptyList())
    private val bookmarkedIds = MutableStateFlow<Set<String>>(emptySet())

    override fun observeBookmarks(): Flow<List<Article>> = bookmarks

    override fun observeIsBookmarked(articleId: String): Flow<Boolean> =
        bookmarkedIds.map { articleId in it }

    override suspend fun toggleBookmark(articleId: String) {
        bookmarkedIds.value = if (articleId in bookmarkedIds.value) {
            bookmarkedIds.value - articleId
        } else {
            bookmarkedIds.value + articleId
        }
    }

    override suspend fun removeBookmark(articleId: String) {
        bookmarkedIds.value = bookmarkedIds.value - articleId
        bookmarks.value = bookmarks.value.filterNot { it.id == articleId }
    }

    fun setBookmarks(values: List<Article>) {
        bookmarks.value = values
        bookmarkedIds.value = values.mapTo(mutableSetOf()) { it.id }
    }
}

class FakeSettingsRepository(
    initialSettings: UserSettings = UserSettings(),
) : SettingsRepository {
    private val settings = MutableStateFlow(initialSettings)

    override fun observeSettings(): Flow<UserSettings> = settings

    override suspend fun updateDarkMode(enabled: Boolean) {
        settings.value = settings.value.copy(darkMode = enabled)
    }

    override suspend fun updateDynamicColor(enabled: Boolean) {
        settings.value = settings.value.copy(dynamicColor = enabled)
    }

    override suspend fun completeFirstLaunch() {
        settings.value = settings.value.copy(isFirstLaunch = false)
    }
}

fun testArticle(
    id: String = "test-article",
    isBookmarked: Boolean = false,
): Article = Article(
    id = id,
    title = "Testing modular architecture",
    description = "A deterministic article for tests.",
    author = "ModularHub",
    publishedAt = "2026-06-18",
    isBookmarked = isBookmarked,
)
