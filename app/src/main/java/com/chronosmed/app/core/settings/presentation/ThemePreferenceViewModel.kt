package com.chronosmed.app.core.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chronosmed.app.core.settings.domain.model.ThemeMode
import com.chronosmed.app.core.settings.domain.usecase.UpdateThemePreferenceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class ThemePreferenceViewModel @Inject constructor(
    private val updateThemePreferenceUseCase: UpdateThemePreferenceUseCase
) : ViewModel() {

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            updateThemePreferenceUseCase(mode)
        }
    }
}
