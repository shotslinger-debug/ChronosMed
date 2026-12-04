package com.chronosmed.app.core.hardware.haptics.di

import com.chronosmed.app.core.hardware.haptics.data.repository.HapticRepositoryImpl
import com.chronosmed.app.core.hardware.haptics.domain.repository.HapticRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class HapticsModule {
    @Binds
    @Singleton
    abstract fun bindHapticRepository(impl: HapticRepositoryImpl): HapticRepository
}
