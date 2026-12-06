package com.chronosmed.app.core.fcm.di

import com.chronosmed.app.core.fcm.data.remote.api.DeviceTokenApiService
import com.chronosmed.app.core.fcm.data.repository.FcmDeviceRepositoryImpl
import com.chronosmed.app.core.fcm.domain.repository.DeviceTokenRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class FcmModule {

    @Binds
    @Singleton
    abstract fun bindDeviceTokenRepository(
        impl: FcmDeviceRepositoryImpl
    ): DeviceTokenRepository

    companion object {
        @Provides
        @Singleton
        fun provideDeviceTokenApiService(retrofit: Retrofit): DeviceTokenApiService =
            retrofit.create(DeviceTokenApiService::class.java)
    }
}
