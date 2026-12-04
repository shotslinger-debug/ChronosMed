package com.chronosmed.app.features.doctor.domain.usecase

import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveDoctorPatientsUseCase @Inject constructor(
    private val repository: DoctorRepository
) {
    operator fun invoke(): Flow<List<PatientRecord>> = repository.observePatients()
}
