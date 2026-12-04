package com.chronosmed.app.features.doctor.di

import com.chronosmed.app.features.doctor.data.repository.InMemoryDoctorRepositoryImpl
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DoctorModule {
    @Binds
    @Singleton
    abstract fun bindDoctorRepository(impl: InMemoryDoctorRepositoryImpl): DoctorRepository
}
