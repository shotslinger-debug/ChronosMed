package com.chronosmed.app.core.navigation

object AppDestination {
    const val AUTH = "auth"
    const val DOCTOR = "doctor"
    const val DOCTOR_EVOLUTION_ARG = "patientId"
    const val DOCTOR_EVOLUTION = "doctor/evolution?$DOCTOR_EVOLUTION_ARG={$DOCTOR_EVOLUTION_ARG}"
    const val PATIENT = "patient"
    const val CONTACT = "contact"

    fun doctorEvolutionRoute(patientId: String? = null): String =
        if (patientId.isNullOrBlank()) {
            "doctor/evolution"
        } else {
            "doctor/evolution?$DOCTOR_EVOLUTION_ARG=$patientId"
        }
}
