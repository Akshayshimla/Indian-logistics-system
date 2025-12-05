package com.inls.di

import android.content.Context
import android.content.SharedPreferences
import com.inls.BuildConfig
import com.inls.data.repository.AuthRepository
import com.inls.data.repository.AuthRepositoryImpl
import com.inls.data.repository.LocalAuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthBindings {
    
    @Binds
    @Singleton
    @Named("FirebaseAuthRepository")
    abstract fun bindFirebaseAuthRepository(firebaseAuthRepository: AuthRepositoryImpl): AuthRepository
    
    @Binds
    @Singleton
    @Named("LocalAuthRepository")
    abstract fun bindLocalAuthRepository(localAuthRepository: LocalAuthRepository): AuthRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {
    
    @Provides
    @Singleton
    fun provideAuthRepository(
        @Named("FirebaseAuthRepository") firebaseAuthRepository: AuthRepository,
        @Named("LocalAuthRepository") localAuthRepository: AuthRepository
    ): AuthRepository {
        // Use local repository for debug builds, Firebase for production
        return if (BuildConfig.DEBUG) {
            localAuthRepository
        } else {
            firebaseAuthRepository
        }
    }
    
    @Provides
    @Singleton
    fun provideSharedPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences {
        return context.getSharedPreferences("inls_preferences", Context.MODE_PRIVATE)
    }
}
