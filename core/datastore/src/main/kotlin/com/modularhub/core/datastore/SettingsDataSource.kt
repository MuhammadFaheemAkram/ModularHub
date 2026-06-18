package com.modularhub.core.datastore

import com.modularhub.core.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsDataSource {
    val settings: Flow<UserSettings>

    suspend fun setDarkMode(enabled: Boolean)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setFirstLaunchComplete()
}
