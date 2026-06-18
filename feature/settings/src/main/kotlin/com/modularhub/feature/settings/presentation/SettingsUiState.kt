package com.modularhub.feature.settings.presentation

data class SettingsUiState(
    val darkMode: Boolean = false,
    val dynamicColor: Boolean = true,
    val isLoading: Boolean = true,
    val isUpdatingDarkMode: Boolean = false,
    val isUpdatingDynamicColor: Boolean = false,
    val errorMessage: String? = null,
)
