package com.modularhub.domain.usecase

import com.modularhub.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateDarkModeUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(enabled: Boolean) = repository.updateDarkMode(enabled)
}
