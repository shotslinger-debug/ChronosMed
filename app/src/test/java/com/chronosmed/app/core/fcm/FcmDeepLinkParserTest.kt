package com.chronosmed.app.core.fcm

import org.junit.Assert.assertEquals
import org.junit.Test

class FcmDeepLinkParserTest {

    @Test
    fun fromDataPayload_routesDoctorEvolutionWithPatientId() {
        val target = FcmDeepLinkParser.fromDataPayload(
            mapOf(
                "target" to "DOCTOR_EVOLUTION",
                "patientId" to "patient-42"
            )
        )

        assertEquals(FcmDeepLinkTarget.DoctorEvolution("patient-42"), target)
    }

    @Test
    fun fromDataPayload_routesPatientPlanForPacienteRole() {
        val target = FcmDeepLinkParser.fromDataPayload(
            mapOf("role" to "PACIENTE")
        )

        assertEquals(FcmDeepLinkTarget.PatientPlan, target)
    }

    @Test
    fun fromDataPayload_supportsBackendScreenKeys() {
        assertEquals(
            FcmDeepLinkTarget.DoctorEvolution("rec-99"),
            FcmDeepLinkParser.fromDataPayload(
                mapOf("screen" to "doctor_evolution", "patientId" to "rec-99")
            )
        )
        assertEquals(
            FcmDeepLinkTarget.PatientPlan,
            FcmDeepLinkParser.fromDataPayload(
                mapOf("screen" to "patient_plan", "recordId" to "rec-99")
            )
        )
    }
}
