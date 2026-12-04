package com.chronosmed.app.features.doctor.domain.usecase

import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import javax.inject.Inject

class GetPatientEvolutionUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    suspend operator fun invoke(
        patientId: String
    ): Pair<List<MeasurementEntry>, List<MeasurementEntry>> =
        repository.getPatientEvolution(patientId)
}
