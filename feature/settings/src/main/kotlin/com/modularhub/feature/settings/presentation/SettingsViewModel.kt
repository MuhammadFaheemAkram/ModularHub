package com.modularhub.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.modularhub.domain.usecase.ObserveSettingsUseCase
import com.modularhub.domain.usecase.UpdateDarkModeUseCase
import com.modularhub.domain.usecase.UpdateDynamicColorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettings: ObserveSettingsUseCase,
    private val updateDarkMode: UpdateDarkModeUseCase,
    private val updateDynamicColor: UpdateDynamicColorUseCase,
) : ViewModel() {
    private val actionState = MutableStateFlow(SettingsActionState())

    val uiState: StateFlow<SettingsUiState> = combine(
        observeSettings(),
        actionState,
    ) { settings, action ->
        SettingsUiState(
            darkMode = settings.darkMode,
            dynamicColor = settings.dynamicColor,
            isLoading = false,
            isUpdatingDarkMode = action.isUpdatingDarkMode,
            isUpdatingDynamicColor = action.isUpdatingDynamicColor,
            errorMessage = action.errorMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun onDarkModeChanged(enabled: Boolean) {
        if (actionState.value.isUpdatingDarkMode) return
        viewModelScope.launch {
            actionState.update { it.copy(isUpdatingDarkMode = true, errorMessage = null) }
            try {
                updateDarkMode(enabled)
            } catch (throwable: Throwable) {
                if (throwable is CancellationException) throw throwable
                actionState.update {
                    it.copy(errorMessage = throwable.message ?: "Unable to update dark mode.")
                }
            } finally {
                actionState.update { it.copy(isUpdatingDarkMode = false) }
            }
        }
    }

    fun onDynamicColorChanged(enabled: Boolean) {
        if (actionState.value.isUpdatingDynamicColor) return
        viewModelScope.launch {
            actionState.update { it.copy(isUpdatingDynamicColor = true, errorMessage = null) }
            try {
                updateDynamicColor(enabled)
            } catch (throwable: Throwable) {
                if (throwable is CancellationException) throw throwable
                actionState.update {
                    it.copy(errorMessage = throwable.message ?: "Unable to update dynamic color.")
                }
            } finally {
                actionState.update { it.copy(isUpdatingDynamicColor = false) }
            }
        }
    }

    fun onDismissError() {
        actionState.update { it.copy(errorMessage = null) }
    }
}

private data class SettingsActionState(
    val isUpdatingDarkMode: Boolean = false,
    val isUpdatingDynamicColor: Boolean = false,
    val errorMessage: String? = null,
)
