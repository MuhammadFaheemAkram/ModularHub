package com.modularhub.feature.articles.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.modularhub.core.testing.FakeArticlesRepository
import com.modularhub.core.testing.FakeBookmarksRepository
import com.modularhub.core.testing.MainDispatcherRule
import com.modularhub.core.testing.testArticle
import com.modularhub.domain.usecase.ObserveArticleUseCase
import com.modularhub.domain.usecase.ObserveIsBookmarkedUseCase
import com.modularhub.domain.usecase.ToggleBookmarkUseCase
import com.modularhub.feature.articles.navigation.ARTICLE_ID_ARGUMENT
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArticleDetailsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `bookmark action toggles observed bookmark state`() = runTest {
        val articlesRepository = FakeArticlesRepository().apply {
            setArticles(listOf(testArticle()))
        }
        val bookmarksRepository = FakeBookmarksRepository()
        val viewModel = ArticleDetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf(ARTICLE_ID_ARGUMENT to "test-article")),
            observeArticle = ObserveArticleUseCase(articlesRepository),
            observeIsBookmarked = ObserveIsBookmarkedUseCase(bookmarksRepository),
            toggleBookmark = ToggleBookmarkUseCase(bookmarksRepository),
        )

        viewModel.uiState.test {
            awaitItem()
            advanceUntilIdle()
            assertFalse(expectMostRecentItem().isBookmarked)

            viewModel.onToggleBookmark()
            advanceUntilIdle()

            assertTrue(expectMostRecentItem().isBookmarked)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
