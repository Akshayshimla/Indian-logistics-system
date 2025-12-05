package com.inls.di

import android.content.Context
import com.inls.data.biometric.BiometricManager
import com.inls.data.biometric.BiometricManagerImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BiometricModule {

    @Binds
    @Singleton
    abstract fun bindBiometricManager(
        biometricManagerImpl: BiometricManagerImpl
    ): BiometricManager
}

@Module
@InstallIn(SingletonComponent::class)
object BiometricProviderModule {

    @Provides
    @Singleton
    fun provideBiometricManagerImpl(
        @ApplicationContext context: Context
    ): BiometricManagerImpl {
        return BiometricManagerImpl(context)
    }
}
