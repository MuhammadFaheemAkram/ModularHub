package com.modularhub.feature.settings.data

import com.modularhub.core.datastore.SettingsDataSource
import com.modularhub.core.model.UserSettings
import com.modularhub.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class DefaultSettingsRepository(
    private val dataSource: SettingsDataSource,
) : SettingsRepository {
    override fun observeSettings(): Flow<UserSettings> = dataSource.settings

    override suspend fun updateDarkMode(enabled: Boolean) = dataSource.setDarkMode(enabled)

    override suspend fun updateDynamicColor(enabled: Boolean) = dataSource.setDynamicColor(enabled)

    override suspend fun completeFirstLaunch() = dataSource.setFirstLaunchComplete()
}
