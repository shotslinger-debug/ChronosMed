package com.chronosmed.app.features.doctor.data.repository

import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class InMemoryDoctorRepositoryImpl @Inject constructor() : DoctorRepository {

    private val patientsFlow = MutableStateFlow(
        listOf(
            PatientRecord(
                id = "p1",
                patientName = "Carlos Mendoza Ruiz",
                patientEmail = "carlos.mendoza@correo.mx",
                condition = "Diabetes Tipo 2 + Hipertensión",
                targetRange = "70–130 mg/dL",
                medicationPlan = "Metformina 850 mg (08:00 y 20:00) · Losartán 50 mg (09:00)",
                trackGlucose = true,
                trackBloodPressure = true,
                latestValueLabel = "Última glucosa: 138 mg/dL"
            ),
            PatientRecord(
                id = "p2",
                patientName = "María Elena Torres",
                patientEmail = "maria.torres@correo.mx",
                condition = "Hipotensión Ortostática",
                targetRange = "100–120 / 65–80 mmHg",
                medicationPlan = "Hidratación + Control matutino de presión arterial",
                trackGlucose = false,
                trackBloodPressure = true,
                latestValueLabel = "Última presión: 108/70 mmHg"
            )
        )
    )

    override fun observePatients(): Flow<List<PatientRecord>> = patientsFlow.asStateFlow()

    override suspend fun savePatientRecord(record: PatientRecord) {
        patientsFlow.update { current ->
            val exists = current.any { it.id == record.id }
            if (exists) {
                current.map { if (it.id == record.id) record else it }
            } else {
                current + record
            }
        }
    }

    override suspend fun getPatientEvolution(
        patientId: String
    ): Pair<List<MeasurementEntry>, List<MeasurementEntry>> {
        return if (patientId == "p2") {
            val current = listOf(
                MeasurementEntry("m1", 102.0, "mmHg", "26 Nov · 08:00", "Sin mareos"),
                MeasurementEntry("m2", 104.0, "mmHg", "27 Nov · 08:10", "En reposo"),
                MeasurementEntry("m3", 106.0, "mmHg", "28 Nov · 08:05", "Estable"),
                MeasurementEntry("m4", 105.0, "mmHg", "29 Nov · 08:15", "Estable"),
                MeasurementEntry("m5", 108.0, "mmHg", "30 Nov · 08:00", "Buena respuesta"),
                MeasurementEntry("m6", 110.0, "mmHg", "01 Dic · 08:05", "Sin síntomas"),
                MeasurementEntry("m7", 108.0, "mmHg", "02 Dic · 08:02", "Control matutino")
            )
            val previous = listOf(
                MeasurementEntry("p1", 94.0, "mmHg", "19 Nov", "Mareo leve"),
                MeasurementEntry("p2", 96.0, "mmHg", "21 Nov", "Reposo"),
                MeasurementEntry("p3", 95.0, "mmHg", "23 Nov", "Estable")
            )
            current to previous
        } else {
            val current = listOf(
                MeasurementEntry("c1", 122.0, "mg/dL", "26 Nov · 08:05", "Ayunas"),
                MeasurementEntry("c2", 126.0, "mg/dL", "27 Nov · 08:12", "Ayunas"),
                MeasurementEntry("c3", 124.0, "mg/dL", "28 Nov · 08:00", "Ayunas"),
                MeasurementEntry("c4", 134.0, "mg/dL", "29 Nov · 08:15", "Ayunas"),
                MeasurementEntry("c5", 130.0, "mg/dL", "30 Nov · 08:08", "Ayunas"),
                MeasurementEntry("c6", 142.0, "mg/dL", "01 Dic · 08:20", "Cena tarde"),
                MeasurementEntry("c7", 146.0, "mg/dL", "02 Dic · 08:04", "Ayunas")
            )
            val previous = listOf(
                MeasurementEntry("pr1", 121.0, "mg/dL", "19 Nov", "Ayunas"),
                MeasurementEntry("pr2", 124.0, "mg/dL", "21 Nov", "Ayunas"),
                MeasurementEntry("pr3", 123.0, "mg/dL", "23 Nov", "Ayunas"),
                MeasurementEntry("pr4", 126.0, "mg/dL", "25 Nov", "Ayunas")
            )
            current to previous
        }
    }
}
