package com.modularhub.feature.bookmarks.presentation

import app.cash.turbine.test
import com.modularhub.core.testing.FakeBookmarksRepository
import com.modularhub.core.testing.MainDispatcherRule
import com.modularhub.core.testing.testArticle
import com.modularhub.domain.usecase.ObserveBookmarksUseCase
import com.modularhub.domain.usecase.RemoveBookmarkUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookmarksViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `observes saved articles then removes one`() = runTest {
        val repository = FakeBookmarksRepository().apply {
            setBookmarks(listOf(testArticle(isBookmarked = true)))
        }
        val viewModel = BookmarksViewModel(
            observeBookmarks = ObserveBookmarksUseCase(repository),
            removeBookmark = RemoveBookmarkUseCase(repository),
        )

        viewModel.uiState.test {
            assertTrue(awaitItem().isLoading)
            advanceUntilIdle()
            val loaded = expectMostRecentItem()
            assertFalse(loaded.isLoading)
            assertEquals(1, loaded.articles.size)

            viewModel.onRemoveBookmark("test-article")
            advanceUntilIdle()

            assertTrue(expectMostRecentItem().articles.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `empty repository produces empty state`() = runTest {
        val repository = FakeBookmarksRepository()
        val viewModel = BookmarksViewModel(
            ObserveBookmarksUseCase(repository),
            RemoveBookmarkUseCase(repository),
        )

        viewModel.uiState.test {
            awaitItem()
            advanceUntilIdle()
            val state = expectMostRecentItem()
            assertFalse(state.isLoading)
            assertTrue(state.articles.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
