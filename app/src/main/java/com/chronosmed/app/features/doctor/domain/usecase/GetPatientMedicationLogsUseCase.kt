package com.chronosmed.app.features.doctor.domain.usecase

import com.chronosmed.app.features.doctor.domain.model.DoctorMedicationLog
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import javax.inject.Inject

class GetPatientMedicationLogsUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(patientId: String): List<DoctorMedicationLog> =
        repository.getPatientMedicationLogs(patientId)
}
