package com.chronosmed.app.core.hardware.camera.domain.usecase

import com.chronosmed.app.core.hardware.camera.domain.repository.CameraRepository
import javax.inject.Inject

class CaptureMedicationPhotoUseCase @Inject constructor(
    private val repository: CameraRepository
) {
    suspend operator fun invoke(): Result<String> = repository.captureMedicationPhoto()

    fun release() {
        repository.releaseCamera()
    }
}
