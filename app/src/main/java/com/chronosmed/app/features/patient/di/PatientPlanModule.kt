package com.chronosmed.app.features.patient.di

import com.chronosmed.app.features.patient.data.remote.api.PatientPlanApiService
import com.chronosmed.app.features.patient.data.repository.OfflineFirstPatientPlanRepositoryImpl
import com.chronosmed.app.features.patient.domain.repository.PatientPlanRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class PatientPlanModule {

    @Binds
    @Singleton
    abstract fun bindPatientPlanRepository(
        impl: OfflineFirstPatientPlanRepositoryImpl
    ): PatientPlanRepository

    companion object {
        @Provides
        @Singleton
        fun providePatientPlanApiService(retrofit: Retrofit): PatientPlanApiService =
            retrofit.create(PatientPlanApiService::class.java)
    }
}
