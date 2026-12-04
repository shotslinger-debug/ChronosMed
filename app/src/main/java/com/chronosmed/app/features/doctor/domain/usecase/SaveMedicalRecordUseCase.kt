package com.chronosmed.app.features.doctor.domain.usecase

import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import javax.inject.Inject

class SaveMedicalRecordUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(record: PatientRecord): Result<Unit> = runCatching {
        require(record.patientName.isNotBlank()) { "El nombre del paciente es obligatorio" }
        require(record.patientEmail.contains("@")) { "Ingresa un correo válido del paciente" }
        require(record.condition.isNotBlank()) { "Indica el padecimiento crónico" }
        require(record.medicationPlan.isNotBlank()) { "Indica el control médico" }
        repository.savePatientRecord(record)
    }
}
