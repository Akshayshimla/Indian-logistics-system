package com.inls.di

import android.content.Context
import com.inls.data.local.db.INLSDatabase
import com.inls.data.local.db.seeder.DatabaseSeeder
import com.inls.data.local.db.seeder.SuperAdminDataSeeder
import com.inls.data.repository.UserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): INLSDatabase = INLSDatabase.getInstance(context)

    @Provides
    @Singleton
    fun provideSuperAdminDataSeeder(database: INLSDatabase): SuperAdminDataSeeder {
        return SuperAdminDataSeeder(database)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        database: INLSDatabase,
        superAdminDataSeeder: SuperAdminDataSeeder
    ): UserRepository {
        return UserRepository(database, superAdminDataSeeder)
    }

    @Provides
    @Singleton
    fun provideDatabaseSeeder(
        database: INLSDatabase,
        userRepository: UserRepository,
        superAdminDataSeeder: SuperAdminDataSeeder
    ): DatabaseSeeder {
        val databaseSeeder = DatabaseSeeder(database, lazy { userRepository }, superAdminDataSeeder)
        // Set the databaseSeeder in UserRepository to break the circular dependency
        userRepository.setDatabaseSeeder(databaseSeeder)
        return databaseSeeder
    }

    @Provides
    @Singleton
    fun provideUserDao(database: INLSDatabase) = database.userDao()

    @Provides
    @Singleton
    fun provideLoginSessionDao(database: INLSDatabase) = database.loginSessionDao()

    @Provides
    @Singleton
    fun provideUnionDao(database: INLSDatabase) = database.unionDao()

    @Provides
    @Singleton
    fun provideTripDao(database: INLSDatabase) = database.tripDao()

    @Provides
    @Singleton
    fun provideDisputeDao(database: INLSDatabase) = database.disputeDao()

    @Provides
    @Singleton
    fun providePaymentDao(database: INLSDatabase) = database.paymentDao()

    @Provides
    @Singleton
    fun providePaymentRecordDao(database: INLSDatabase) = database.paymentRecordDao()
}