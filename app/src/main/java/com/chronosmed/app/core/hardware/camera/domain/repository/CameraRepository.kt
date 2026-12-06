package com.chronosmed.app.core.hardware.camera.domain.repository

interface CameraRepository {
    suspend fun captureMedicationPhoto(): Result<String>
    fun releaseCamera()
}
