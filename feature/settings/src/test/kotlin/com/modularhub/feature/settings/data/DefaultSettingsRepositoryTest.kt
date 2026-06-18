package com.modularhub.feature.settings.data

import app.cash.turbine.test
import com.modularhub.core.datastore.SettingsDataSource
import com.modularhub.core.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultSettingsRepositoryTest {
    @Test
    fun `settings writes are delegated to DataStore source`() = runTest {
        val dataSource = FakeSettingsDataSource()
        val repository = DefaultSettingsRepository(dataSource)

        repository.observeSettings().test {
            assertFalse(awaitItem().darkMode)
            repository.updateDarkMode(true)
            assertTrue(awaitItem().darkMode)
            repository.updateDynamicColor(false)
            assertFalse(awaitItem().dynamicColor)
            repository.completeFirstLaunch()
            assertFalse(awaitItem().isFirstLaunch)
            cancelAndIgnoreRemainingEvents()
        }
    }
}

private class FakeSettingsDataSource : SettingsDataSource {
    private val state = MutableStateFlow(UserSettings())
    override val settings: Flow<UserSettings> = state

    override suspend fun setDarkMode(enabled: Boolean) {
        state.value = state.value.copy(darkMode = enabled)
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        state.value = state.value.copy(dynamicColor = enabled)
    }

    override suspend fun setFirstLaunchComplete() {
        state.value = state.value.copy(isFirstLaunch = false)
    }
}
