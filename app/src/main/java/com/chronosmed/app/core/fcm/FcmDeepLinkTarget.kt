package com.chronosmed.app.core.fcm

import android.content.Intent

sealed interface FcmDeepLinkTarget {
    data object PatientPlan : FcmDeepLinkTarget
    data class DoctorEvolution(val patientId: String?) : FcmDeepLinkTarget
}

object FcmDeepLinkParser {
    const val EXTRA_TARGET = "chronosmed_fcm_target"
    const val EXTRA_PATIENT_ID = "chronosmed_fcm_patient_id"

    const val TARGET_PATIENT_PLAN = "PATIENT_PLAN"
    const val TARGET_DOCTOR_EVOLUTION = "DOCTOR_EVOLUTION"

    fun fromDataPayload(data: Map<String, String>): FcmDeepLinkTarget {
        val rawScreen = data["screen"]?.trim()?.lowercase()
        val rawTarget = data["target"]?.trim()?.uppercase()
        val rawRole = data["role"]?.trim()?.uppercase()
        val patientId = data["patientId"]?.trim()?.takeIf { it.isNotBlank() }

        return when {
            rawScreen == "doctor_evolution" ||
                rawTarget == TARGET_DOCTOR_EVOLUTION ||
                rawRole == "DOCTOR" ->
                FcmDeepLinkTarget.DoctorEvolution(patientId = patientId)
            rawScreen == "patient_plan" ||
                rawTarget == TARGET_PATIENT_PLAN ||
                rawRole == "PACIENTE" ->
                FcmDeepLinkTarget.PatientPlan
            patientId != null ->
                FcmDeepLinkTarget.DoctorEvolution(patientId = patientId)
            else ->
                FcmDeepLinkTarget.PatientPlan
        }
    }

    fun applyToIntent(intent: Intent, target: FcmDeepLinkTarget): Intent = intent.apply {
        when (target) {
            FcmDeepLinkTarget.PatientPlan -> {
                putExtra(EXTRA_TARGET, TARGET_PATIENT_PLAN)
                removeExtra(EXTRA_PATIENT_ID)
            }
            is FcmDeepLinkTarget.DoctorEvolution -> {
                putExtra(EXTRA_TARGET, TARGET_DOCTOR_EVOLUTION)
                putExtra(EXTRA_PATIENT_ID, target.patientId)
            }
        }
    }

    fun fromIntent(intent: Intent?): FcmDeepLinkTarget? {
        if (intent == null) return null
        val target = intent.getStringExtra(EXTRA_TARGET) ?: return null
        return when (target) {
            TARGET_DOCTOR_EVOLUTION -> FcmDeepLinkTarget.DoctorEvolution(
                patientId = intent.getStringExtra(EXTRA_PATIENT_ID)
            )
            TARGET_PATIENT_PLAN -> FcmDeepLinkTarget.PatientPlan
            else -> null
        }
    }
}
