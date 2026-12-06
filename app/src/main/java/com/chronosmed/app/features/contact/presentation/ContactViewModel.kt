package com.chronosmed.app.features.contact.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chronosmed.app.features.contact.domain.usecase.SendContactMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val sendContactMessageUseCase: SendContactMessageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactUiState())
    val uiState: StateFlow<ContactUiState> = _uiState.asStateFlow()

    fun updateSubject(value: String) {
        _uiState.update {
            it.copy(subject = value, errorMessage = null, successMessage = null)
        }
    }

    fun updateMessage(value: String) {
        _uiState.update {
            it.copy(message = value, errorMessage = null, successMessage = null)
        }
    }

    fun sendMessage() {
        val current = _uiState.value
        if (current.isSending) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSending = true,
                    errorMessage = null,
                    successMessage = null,
                    intentWarning = null
                )
            }
            sendContactMessageUseCase(
                subject = current.subject,
                message = current.message
            ).onSuccess {
                _uiState.update {
                    it.copy(
                        isSending = false,
                        subject = "",
                        message = "",
                        successMessage = "Mensaje enviado correctamente."
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isSending = false,
                        errorMessage = error.message ?: "No se pudo enviar el mensaje."
                    )
                }
            }
        }
    }

    fun reportIntentUnavailable(channelLabel: String) {
        _uiState.update {
            it.copy(
                intentWarning = "No se encontró una aplicación compatible para abrir $channelLabel."
            )
        }
    }

    fun clearIntentWarning() {
        _uiState.update { it.copy(intentWarning = null) }
    }
}
