package com.inls.di

import android.content.Context
import com.inls.data.receiver.OtpReceiver
import com.inls.data.service.NotificationService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dagger Hilt module for providing service-related dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {
    
    /**
     * Provides the NotificationService singleton instance.
     */
    @Provides
    @Singleton
    fun provideNotificationService(
        @ApplicationContext context: Context
    ): NotificationService = NotificationService(context)
    
    /**
     * Provides the OtpReceiver singleton instance.
     */
    @Provides
    @Singleton
    fun provideOtpReceiver(): OtpReceiver = OtpReceiver()
}
