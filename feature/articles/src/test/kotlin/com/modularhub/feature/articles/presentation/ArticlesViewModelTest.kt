package com.modularhub.feature.articles.presentation

import app.cash.turbine.test
import com.modularhub.core.common.DataResult
import com.modularhub.core.testing.FakeArticlesRepository
import com.modularhub.core.testing.MainDispatcherRule
import com.modularhub.core.testing.testArticle
import com.modularhub.domain.usecase.ObserveArticlesUseCase
import com.modularhub.domain.usecase.RefreshArticlesUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArticlesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial refresh exposes loading then cached articles`() = runTest {
        val repository = FakeArticlesRepository().apply {
            setArticles(listOf(testArticle()))
        }
        val viewModel = viewModel(repository)

        viewModel.uiState.test {
            assertTrue(awaitItem().isLoading)
            advanceUntilIdle()

            val loaded = expectMostRecentItem()
            assertFalse(loaded.isLoading)
            assertEquals(1, loaded.articles.size)
            assertEquals(1, repository.refreshCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `search filters by title author and description ignoring case`() = runTest {
        val repository = FakeArticlesRepository().apply {
            setArticles(
                listOf(
                    testArticle("room").copy(title = "Room as source of truth"),
                    testArticle("flows").copy(author = "Flow Expert"),
                ),
            )
        }
        val viewModel = viewModel(repository)

        viewModel.uiState.test {
            awaitItem()
            advanceUntilIdle()
            assertEquals(2, expectMostRecentItem().articles.size)

            viewModel.onSearchQueryChanged("FLOW expert")
            advanceUntilIdle()

            val filtered = expectMostRecentItem()
            assertEquals("FLOW expert", filtered.searchQuery)
            assertEquals(listOf("flows"), filtered.articles.map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `failed initial refresh exposes error state`() = runTest {
        val repository = FakeArticlesRepository().apply {
            refreshResult = DataResult.Error(IllegalStateException("Offline"))
        }
        val viewModel = viewModel(repository)

        viewModel.uiState.test {
            awaitItem()
            advanceUntilIdle()

            val failed = expectMostRecentItem()
            assertFalse(failed.isLoading)
            assertFalse(failed.hasCachedArticles)
            assertEquals("Offline", failed.errorMessage)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `retry refreshes after an error`() = runTest {
        val repository = FakeArticlesRepository().apply {
            refreshResult = DataResult.Error(IllegalStateException("Offline"))
        }
        val viewModel = viewModel(repository)

        viewModel.uiState.test {
            awaitItem()
            advanceUntilIdle()
            assertEquals("Offline", expectMostRecentItem().errorMessage)

            repository.refreshResult = DataResult.Success(Unit)
            repository.setArticles(listOf(testArticle()))
            viewModel.onRetry()
            advanceUntilIdle()

            val recovered = expectMostRecentItem()
            assertEquals(null, recovered.errorMessage)
            assertEquals(1, recovered.articles.size)
            assertEquals(2, repository.refreshCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun viewModel(repository: FakeArticlesRepository) = ArticlesViewModel(
        observeArticles = ObserveArticlesUseCase(repository),
        refreshArticles = RefreshArticlesUseCase(repository),
    )
}
