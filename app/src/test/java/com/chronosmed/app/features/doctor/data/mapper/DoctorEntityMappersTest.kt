package com.chronosmed.app.features.doctor.data.mapper

import com.chronosmed.app.core.database.entity.SyncStatus
import com.chronosmed.app.features.doctor.domain.model.MeasurementEntry
import com.chronosmed.app.features.doctor.domain.model.PatientRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DoctorEntityMappersTest {

    @Test
    fun `patientRecord maps to entity with PENDING_UPLOAD and back to domain intact`() {
        val original = PatientRecord(
            id = "p-99",
            patientName = "Roberto Méndez Gómez",
            patientEmail = "roberto@correo.mx",
            condition = "Diabetes Tipo 2",
            targetRange = "70–130 mg/dL",
            medicationPlan = "Metformina 850 mg cada 12h",
            trackGlucose = true,
            trackBloodPressure = false,
            latestValueLabel = "Última glucosa: 118 mg/dL"
        )

        val entity = original.toEntity(syncStatus = SyncStatus.PENDING_UPLOAD, updatedAtEpochMs = 5000L)
        assertEquals(SyncStatus.PENDING_UPLOAD.name, entity.syncStatus)
        assertEquals(5000L, entity.updatedAtEpochMs)
        assertEquals(original, entity.toDomain())
    }

    @Test
    fun `measurementEntry maps to entity preserving patientId and period flag`() {
        val entry = MeasurementEntry(
            id = "m-10",
            value = 118.5,
            unit = "mg/dL",
            timestampLabel = "04 Dic · 07:30",
            note = "Ayunas"
        )

        val entity = entry.toEntity(
            patientId = "p-99",
            isCurrentPeriod = true,
            syncStatus = SyncStatus.PENDING_UPLOAD,
            createdAtEpochMs = 9999L
        )

        assertEquals("p-99", entity.patientId)
        assertTrue(entity.isCurrentPeriod)
        assertEquals(SyncStatus.PENDING_UPLOAD.name, entity.syncStatus)
        assertEquals(entry, entity.toDomain())
    }
}
