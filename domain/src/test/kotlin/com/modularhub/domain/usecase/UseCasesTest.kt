package com.modularhub.domain.usecase

import app.cash.turbine.test
import com.modularhub.core.common.DataResult
import com.modularhub.core.testing.FakeArticlesRepository
import com.modularhub.core.testing.FakeBookmarksRepository
import com.modularhub.core.testing.FakeSettingsRepository
import com.modularhub.core.testing.testArticle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCasesTest {
    @Test
    fun `observe articles forwards repository updates`() = runTest {
        val repository = FakeArticlesRepository()
        val article = testArticle()
        repository.setArticles(listOf(article))

        ObserveArticlesUseCase(repository)().test {
            assertEquals(listOf(article), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `refresh articles returns repository result`() = runTest {
        val repository = FakeArticlesRepository()
        val expected = DataResult.Error(IllegalStateException("offline"))
        repository.refreshResult = expected

        val result = RefreshArticlesUseCase(repository)()

        assertSame(expected, result)
        assertEquals(1, repository.refreshCount)
    }

    @Test
    fun `observe bookmarks forwards saved articles`() = runTest {
        val repository = FakeBookmarksRepository()
        val article = testArticle(isBookmarked = true)
        repository.setBookmarks(listOf(article))

        ObserveBookmarksUseCase(repository)().test {
            assertEquals(listOf(article), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggle bookmark delegates the requested article`() = runTest {
        val repository = FakeBookmarksRepository()
        val useCase = ToggleBookmarkUseCase(repository)

        repository.observeIsBookmarked("article-1").test {
            assertFalse(awaitItem())
            useCase("article-1")
            assertTrue(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `settings use cases observe and update preferences`() = runTest {
        val repository = FakeSettingsRepository()

        ObserveSettingsUseCase(repository)().test {
            val defaults = awaitItem()
            assertFalse(defaults.darkMode)
            assertTrue(defaults.dynamicColor)
            assertTrue(defaults.isFirstLaunch)

            UpdateDarkModeUseCase(repository)(true)
            assertTrue(awaitItem().darkMode)

            UpdateDynamicColorUseCase(repository)(false)
            assertFalse(awaitItem().dynamicColor)

            CompleteFirstLaunchUseCase(repository)()
            assertFalse(awaitItem().isFirstLaunch)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
