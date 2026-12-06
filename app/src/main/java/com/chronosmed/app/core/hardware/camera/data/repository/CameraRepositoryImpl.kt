package com.chronosmed.app.core.hardware.camera.data.repository

import com.chronosmed.app.core.hardware.camera.data.datasource.CameraDataSource
import com.chronosmed.app.core.hardware.camera.domain.repository.CameraRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class CameraRepositoryImpl @Inject constructor(
    private val dataSource: CameraDataSource
) : CameraRepository {

    override suspend fun captureMedicationPhoto(): Result<String> = try {
        Result.success(dataSource.takePicture())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (error: Exception) {
        Result.failure(error)
    }

    override fun releaseCamera() {
        dataSource.release()
    }
}
