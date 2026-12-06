package com.chronosmed.app.features.contact.di

import com.chronosmed.app.features.contact.data.remote.api.ContactApiService
import com.chronosmed.app.features.contact.data.repository.RemoteContactRepositoryImpl
import com.chronosmed.app.features.contact.domain.repository.ContactRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class ContactModule {

    @Binds
    @Singleton
    abstract fun bindContactRepository(impl: RemoteContactRepositoryImpl): ContactRepository

    companion object {
        @Provides
        @Singleton
        fun provideContactApiService(retrofit: Retrofit): ContactApiService =
            retrofit.create(ContactApiService::class.java)
    }
}
