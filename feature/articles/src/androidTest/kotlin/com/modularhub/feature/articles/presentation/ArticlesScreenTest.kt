package com.modularhub.feature.articles.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.modularhub.core.designsystem.theme.ModularHubTheme
import com.modularhub.core.model.Article
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ArticlesScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun articleList_isDisplayedAndNavigatesOnClick() {
        var openedArticleId: String? = null
        val article = article()

        setContent(
            uiState = ArticlesUiState(
                articles = listOf(article),
                hasCachedArticles = true,
                isLoading = false,
            ),
            onOpenArticle = { openedArticleId = it },
        )

        composeRule.onNodeWithText(article.title).assertIsDisplayed()
        composeRule.onNodeWithTag("article:${article.id}").performClick()
        composeRule.runOnIdle { assertEquals(article.id, openedArticleId) }
    }

    @Test
    fun searchField_forwardsUserInput() {
        var query = ""
        setContent(
            uiState = ArticlesUiState(isLoading = false),
            onSearchQueryChanged = { query = it },
        )

        composeRule.onNodeWithText("Search articles").performTextInput("room")

        composeRule.runOnIdle { assertEquals("room", query) }
    }

    @Test
    fun loadingState_isDisplayed() {
        setContent(uiState = ArticlesUiState(isLoading = true))

        composeRule.onNodeWithText("Loading articles…").assertIsDisplayed()
    }

    @Test
    fun errorState_andRetryActionAreDisplayed() {
        setContent(
            uiState = ArticlesUiState(
                isLoading = false,
                errorMessage = "Offline",
            ),
        )

        composeRule.onNodeWithText("Offline").assertIsDisplayed()
        composeRule.onNodeWithText("Try again").assertIsDisplayed()
    }

    @Test
    fun emptySearchState_isDisplayed() {
        setContent(
            uiState = ArticlesUiState(
                searchQuery = "missing",
                hasCachedArticles = true,
                isLoading = false,
            ),
        )

        composeRule.onNodeWithText("No matches").assertIsDisplayed()
    }

    @Test
    fun articleDetails_exposesBookmarkAction() {
        composeRule.setContent {
            ModularHubTheme {
                ArticleDetailsScreen(
                    uiState = ArticleDetailsUiState(
                        article = article(),
                        isLoading = false,
                    ),
                    onBack = {},
                    onToggleBookmark = {},
                )
            }
        }

        composeRule.onNodeWithText("Bookmark article").assertIsDisplayed()
    }

    private fun setContent(
        uiState: ArticlesUiState,
        onSearchQueryChanged: (String) -> Unit = {},
        onOpenArticle: (String) -> Unit = {},
    ) {
        composeRule.setContent {
            ModularHubTheme {
                ArticlesScreen(
                    uiState = uiState,
                    onSearchQueryChanged = onSearchQueryChanged,
                    onRefresh = {},
                    onRetry = {},
                    onOpenArticle = onOpenArticle,
                )
            }
        }
    }

    private fun article() = Article(
        id = "module-boundaries",
        title = "Designing module boundaries",
        description = "Keep feature ownership explicit.",
        author = "ModularHub",
        publishedAt = "2026-06-18",
    )
}
