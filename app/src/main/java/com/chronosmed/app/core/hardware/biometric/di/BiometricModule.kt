package com.chronosmed.app.core.hardware.biometric.di

import com.chronosmed.app.core.hardware.biometric.data.repository.DataStoreBiometricPreferencesImpl
import com.chronosmed.app.core.hardware.biometric.domain.repository.BiometricPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BiometricModule {
    @Binds
    @Singleton
    abstract fun bindBiometricPreferencesRepository(
        impl: DataStoreBiometricPreferencesImpl
    ): BiometricPreferencesRepository
}
