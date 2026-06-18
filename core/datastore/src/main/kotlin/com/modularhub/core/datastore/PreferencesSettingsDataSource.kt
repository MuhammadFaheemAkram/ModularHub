package com.modularhub.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.modularhub.core.model.UserSettings
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class PreferencesSettingsDataSource(
    private val dataStore: DataStore<Preferences>,
) : SettingsDataSource {
    override val settings: Flow<UserSettings> = dataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { preferences ->
            UserSettings(
                darkMode = preferences[DARK_MODE] ?: false,
                dynamicColor = preferences[DYNAMIC_COLOR] ?: true,
                isFirstLaunch = preferences[FIRST_LAUNCH] ?: true,
            )
        }

    override suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[DARK_MODE] = enabled }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[DYNAMIC_COLOR] = enabled }
    }

    override suspend fun setFirstLaunchComplete() {
        dataStore.edit { it[FIRST_LAUNCH] = false }
    }

    private companion object {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val FIRST_LAUNCH = booleanPreferencesKey("first_launch")
    }
}
