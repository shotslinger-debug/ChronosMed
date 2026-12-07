package com.chronosmed.app.features.doctor.di

import com.chronosmed.app.features.doctor.data.remote.api.DoctorApiService
import com.chronosmed.app.features.doctor.data.repository.RoomDoctorRepositoryImpl
import com.chronosmed.app.features.doctor.domain.repository.DoctorRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class DoctorModule {
    @Binds
    @Singleton
    abstract fun bindDoctorRepository(impl: RoomDoctorRepositoryImpl): DoctorRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DoctorProvideModule {
    @Provides
    @Singleton
    fun provideDoctorApiService(retrofit: Retrofit): DoctorApiService =
        retrofit.create(DoctorApiService::class.java)
}
