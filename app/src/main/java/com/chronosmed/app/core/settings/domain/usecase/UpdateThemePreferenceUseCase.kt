package com.chronosmed.app.core.settings.domain.usecase

import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.core.settings.domain.repository.ThemeRepository
import javax.inject.Inject

class UpdateThemePreferenceUseCase @Inject constructor(
    private val repository: ThemeRepository
) {
    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}
