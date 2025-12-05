package com.inls.di

import com.inls.data.mock.MockAuthRepository
import com.inls.data.repository.AuthRepository
import com.inls.data.repository.KycRepository
import com.inls.data.repository.NotificationRepository
import com.inls.data.repository.SettingsRepository
import com.inls.data.repository.ShipmentRepository
import com.inls.data.repository.SupportRepository
import com.inls.data.repository.VehicleRepository
import com.inls.data.repository.impl.KycRepositoryImpl
import com.inls.data.repository.impl.NotificationRepositoryImpl
import com.inls.data.repository.impl.SettingsRepositoryImpl
import com.inls.data.repository.impl.ShipmentRepositoryImpl
import com.inls.data.repository.impl.SupportRepositoryImpl
import com.inls.data.repository.impl.VehicleRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing repository implementations
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    /**
     * Binds the MockAuthRepository implementation to the AuthRepository interface
     * Only used in debug builds
     */
    @Binds
    @Singleton
    @javax.inject.Named("MockAuthRepository")
    abstract fun bindMockAuthRepository(mockAuthRepository: MockAuthRepository): AuthRepository
    
    /**
     * Binds the NotificationRepositoryImpl implementation to the NotificationRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindNotificationRepository(notificationRepositoryImpl: NotificationRepositoryImpl): NotificationRepository
    
    /**
     * Binds the SettingsRepositoryImpl implementation to the SettingsRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(settingsRepositoryImpl: SettingsRepositoryImpl): SettingsRepository
    
    /**
     * Binds the SupportRepositoryImpl implementation to the SupportRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindSupportRepository(supportRepositoryImpl: SupportRepositoryImpl): SupportRepository
    
    /**
     * Binds the KycRepositoryImpl implementation to the KycRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindKycRepository(kycRepositoryImpl: KycRepositoryImpl): KycRepository
    
    /**
     * Binds the VehicleRepositoryImpl implementation to the VehicleRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindVehicleRepository(vehicleRepositoryImpl: VehicleRepositoryImpl): VehicleRepository
    
    /**
     * Binds the ShipmentRepositoryImpl implementation to the ShipmentRepository interface
     */
    @Binds
    @Singleton
    abstract fun bindShipmentRepository(shipmentRepositoryImpl: ShipmentRepositoryImpl): ShipmentRepository
}
