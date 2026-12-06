package com.chronosmed.app.core.hardware.camera.di

import com.chronosmed.app.core.hardware.camera.data.repository.CameraRepositoryImpl
import com.chronosmed.app.core.hardware.camera.domain.repository.CameraRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CameraModule {

    @Binds
    @Singleton
    abstract fun bindCameraRepository(impl: CameraRepositoryImpl): CameraRepository
}
