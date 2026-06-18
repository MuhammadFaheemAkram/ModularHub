package com.modularhub.feature.settings.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.modularhub.core.designsystem.theme.ModularHubTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appearanceToggles_displayStateAndForwardChanges() {
        var darkMode = false
        var dynamicColor = true
        composeRule.setContent {
            ModularHubTheme {
                SettingsScreen(
                    uiState = SettingsUiState(
                        darkMode = false,
                        dynamicColor = true,
                        isLoading = false,
                    ),
                    onDarkModeChanged = { darkMode = it },
                    onDynamicColorChanged = { dynamicColor = it },
                    onDismissError = {},
                )
            }
        }

        composeRule.onNodeWithTag("dark-mode-toggle").assertIsOff().performClick()
        composeRule.onNodeWithTag("dynamic-color-toggle").assertIsOn().performClick()
        composeRule.runOnIdle {
            assertTrue(darkMode)
            assertFalse(dynamicColor)
        }
    }

    @Test
    fun loadingState_isDisplayed() {
        composeRule.setContent {
            ModularHubTheme {
                SettingsScreen(
                    uiState = SettingsUiState(),
                    onDarkModeChanged = {},
                    onDynamicColorChanged = {},
                    onDismissError = {},
                )
            }
        }

        composeRule.onNodeWithText("Loading settings…").assertIsDisplayed()
    }
}
