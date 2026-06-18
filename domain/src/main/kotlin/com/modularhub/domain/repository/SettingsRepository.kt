package com.modularhub.domain.repository

import com.modularhub.core.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<UserSettings>

    suspend fun updateDarkMode(enabled: Boolean)

    suspend fun updateDynamicColor(enabled: Boolean)

    suspend fun completeFirstLaunch()
}
