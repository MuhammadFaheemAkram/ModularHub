package com.modularhub.feature.settings.presentation

import app.cash.turbine.test
import com.modularhub.core.testing.FakeSettingsRepository
import com.modularhub.core.testing.MainDispatcherRule
import com.modularhub.domain.usecase.ObserveSettingsUseCase
import com.modularhub.domain.usecase.UpdateDarkModeUseCase
import com.modularhub.domain.usecase.UpdateDynamicColorUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `observes and persists appearance settings`() = runTest {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(
            observeSettings = ObserveSettingsUseCase(repository),
            updateDarkMode = UpdateDarkModeUseCase(repository),
            updateDynamicColor = UpdateDynamicColorUseCase(repository),
        )

        viewModel.uiState.test {
            assertTrue(awaitItem().isLoading)
            advanceUntilIdle()

            val defaults = expectMostRecentItem()
            assertFalse(defaults.isLoading)
            assertFalse(defaults.darkMode)
            assertTrue(defaults.dynamicColor)

            viewModel.onDarkModeChanged(true)
            advanceUntilIdle()
            assertTrue(expectMostRecentItem().darkMode)

            viewModel.onDynamicColorChanged(false)
            advanceUntilIdle()
            assertFalse(expectMostRecentItem().dynamicColor)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
