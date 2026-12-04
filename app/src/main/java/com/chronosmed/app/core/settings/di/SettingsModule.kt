package com.chronosmed.app.core.settings.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.chronosmed.app.core.settings.data.repository.DataStoreThemeRepositoryImpl
import com.chronosmed.app.core.settings.domain.repository.ThemeRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "chronosmed_settings")

@Module
@InstallIn(SingletonComponent::class)
abstract class SettingsBindModule {
    @Binds
    @Singleton
    abstract fun bindThemeRepository(impl: DataStoreThemeRepositoryImpl): ThemeRepository
}

@Module
@InstallIn(SingletonComponent::class)
object SettingsProvideModule {
    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.settingsDataStore
}
