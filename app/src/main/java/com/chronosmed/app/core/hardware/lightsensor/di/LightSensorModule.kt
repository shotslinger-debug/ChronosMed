package com.chronosmed.app.core.hardware.lightsensor.di

import com.chronosmed.app.core.hardware.lightsensor.data.repository.LightSensorRepositoryImpl
import com.chronosmed.app.core.hardware.lightsensor.domain.repository.LightSensorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class LightSensorModule {
    @Binds
    @Singleton
    abstract fun bindLightSensorRepository(impl: LightSensorRepositoryImpl): LightSensorRepository
}
