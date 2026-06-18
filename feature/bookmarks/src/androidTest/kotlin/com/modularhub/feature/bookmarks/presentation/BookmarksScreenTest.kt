package com.modularhub.feature.bookmarks.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.modularhub.core.designsystem.theme.ModularHubTheme
import com.modularhub.core.model.Article
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BookmarksScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun savedArticleAndRemoveAction_areDisplayed() {
        var removedId: String? = null
        val article = article()
        composeRule.setContent {
            ModularHubTheme {
                BookmarksScreen(
                    uiState = BookmarksUiState(
                        articles = listOf(article),
                        isLoading = false,
                    ),
                    onOpenArticle = {},
                    onRemoveBookmark = { removedId = it },
                    onDismissError = {},
                )
            }
        }

        composeRule.onNodeWithText(article.title).assertIsDisplayed()
        composeRule.onNodeWithText("Remove bookmark").performClick()
        composeRule.runOnIdle { assertEquals(article.id, removedId) }
    }

    @Test
    fun emptyBookmarksState_isDisplayed() {
        composeRule.setContent {
            ModularHubTheme {
                BookmarksScreen(
                    uiState = BookmarksUiState(isLoading = false),
                    onOpenArticle = {},
                    onRemoveBookmark = {},
                    onDismissError = {},
                )
            }
        }

        composeRule.onNodeWithText("No bookmarks yet").assertIsDisplayed()
    }

    private fun article() = Article(
        id = "saved",
        title = "Saved architecture article",
        description = "Room keeps this available.",
        author = "ModularHub",
        publishedAt = "2026-06-18",
        isBookmarked = true,
    )
}
