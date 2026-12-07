package com.chronosmed.app.features.doctor.domain.usecase

import com.chronosmed.app.features.doctor.domain.model.DoctorRecipeEntry
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import javax.inject.Inject

class GetPatientRecipeHistoryUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(patientId: String): List<DoctorRecipeEntry> =
        repository.getPatientRecipeHistory(patientId)
}
