package com.chronosmed.app.features.doctor.domain.usecase

import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import javax.inject.Inject

class ShareMedicalRecordUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(patientId: String, targetDoctorEmail: String): Result<String> {
        val cleaned = targetDoctorEmail.trim().lowercase()
        if (cleaned.isBlank() || !cleaned.contains("@")) {
            return Result.failure(IllegalArgumentException("Ingresa un correo válido del médico destinatario."))
        }
        return repository.sharePatientRecord(patientId, cleaned)
    }
}
