package com.chronosmed.app.core.settings.domain.usecase

import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.core.settings.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveThemePreferenceUseCase @Inject constructor(
    private val repository: ThemeRepository
) {
    operator fun invoke(): Flow<ThemeMode> = repository.observeThemeMode()
}
