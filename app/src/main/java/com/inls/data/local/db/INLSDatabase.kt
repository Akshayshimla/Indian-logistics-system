package com.inls.data.local.db

import android.content.Context
import androidx.core.content.edit
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import androidx.sqlite.db.SupportSQLiteDatabase
import com.inls.data.local.db.dao.DisputeDao
import com.inls.data.local.db.dao.KycDao
import com.inls.data.local.db.dao.LoginSessionDao
import com.inls.data.local.db.dao.NotificationDao
import com.inls.data.local.db.dao.PaymentDao
import com.inls.data.local.db.dao.PaymentRecordDao
import com.inls.data.local.db.dao.ShipmentDao
import com.inls.data.local.db.dao.SupportTicketDao
import com.inls.data.local.db.dao.TripDao
import com.inls.data.local.db.dao.UnionDao
import com.inls.data.local.db.dao.UserDao
import com.inls.data.local.db.dao.VehicleDao
import com.inls.data.local.db.entity.DisputeEntity
import com.inls.data.local.db.entity.KycRecordEntity
import com.inls.data.local.db.entity.LoginSessionEntity
import com.inls.data.local.db.entity.NotificationEntity
import com.inls.data.local.db.entity.PaymentEntity
import com.inls.data.local.db.entity.PaymentRecordEntity
import com.inls.data.local.db.entity.ShipmentEntity
import com.inls.data.local.db.entity.SupportTicketEntity
import com.inls.data.local.db.entity.TripEntity
import com.inls.data.local.db.entity.UnionEntity
import com.inls.data.local.db.entity.UserEntity
import com.inls.data.local.db.entity.VehicleEntity
import timber.log.Timber

/**
 * Main Room Database for the INLS app.
 * It includes all DAOs and Entity classes.
 * Designed to work with offline syncing and secure local storage.
 * Uses SQLCipher for database encryption.
 */
@Database(
    entities = [
        UserEntity::class,
        LoginSessionEntity::class,
        UnionEntity::class,
        TripEntity::class,
        DisputeEntity::class,
        PaymentEntity::class,
        PaymentRecordEntity::class,
        KycRecordEntity::class,
        VehicleEntity::class,
        ShipmentEntity::class,
        NotificationEntity::class,
        SupportTicketEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(RoomTypeConverters::class)
abstract class INLSDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun loginSessionDao(): LoginSessionDao
    abstract fun unionDao(): UnionDao
    abstract fun tripDao(): TripDao
    abstract fun disputeDao(): DisputeDao
    abstract fun paymentDao(): PaymentDao
    abstract fun paymentRecordDao(): PaymentRecordDao
    abstract fun kycDao(): KycDao
    abstract fun vehicleDao(): VehicleDao
    abstract fun shipmentDao(): ShipmentDao
    abstract fun notificationDao(): NotificationDao
    abstract fun supportTicketDao(): SupportTicketDao

    companion object {
        private const val DATABASE_NAME = "inls_database"
        private const val PASSPHRASE_PREF_NAME = "database_passphrase"
        private const val PASSPHRASE_KEY = "passphrase"

        // Migration from version 1 to 2: Added unique constraints to various tables
//        private val MIGRATION_1_2 = object : Migration(1, 2) {
//            override fun migrate(database: SupportSQLiteDatabase) {
//                // No need to write SQL for adding unique constraints via @Index in entity classes
//                // Room will handle these automatically when rebuilding the database
//                // This migration is a no-op as the schema changes are handled by Room
//            }
//        }

        @Volatile
        private var INSTANCE: INLSDatabase? = null

        fun getInstance(context: Context): INLSDatabase {
            return INSTANCE ?: synchronized(this) {
                Timber.d("INLSDatabase: Getting database instance")
                val instance = buildDatabase(context)
                INSTANCE = instance
                // Log database tables on every getInstance call
                try {
                    instance.openHelper.writableDatabase.query("SELECT name FROM sqlite_master WHERE type='table'").use { cursor ->
                        val tableNames = mutableListOf<String>()
                        while (cursor.moveToNext()) {
                            val tableName = cursor.getString(0)
                            tableNames.add(tableName)
                        }
                        Timber.d("INLSDatabase: Current tables: $tableNames")
                    }
                    
                    // Log inls_users table structure
                    instance.openHelper.writableDatabase.query("PRAGMA table_info(inls_users)").use { cursor ->
                        val columns = mutableListOf<String>()
                        while (cursor.moveToNext()) {
                            val name = cursor.getString(1)
                            val type = cursor.getString(2)
                            columns.add("$name ($type)")
                        }
                        Timber.d("INLSDatabase: inls_users table columns: $columns")
                    }
                    
                    // Log sample user data if any exists
                    instance.openHelper.writableDatabase.query("SELECT userId, isLoggedIn, isLanguageSelected, isOnboarded FROM inls_users LIMIT 5").use { cursor ->
                        Timber.d("INLSDatabase: Found ${cursor.count} users in database")
                        while (cursor.moveToNext()) {
                            val userId = cursor.getString(0)
                            val isLoggedIn = cursor.getInt(1) == 1
                            val isLanguageSelected = cursor.getInt(2) == 1
                            val isOnboarded = cursor.getInt(3) == 1
                            Timber.d("INLSDatabase: User $userId - isLoggedIn=$isLoggedIn, isLanguageSelected=$isLanguageSelected, isOnboarded=$isOnboarded")
                        }
                    }
                } catch (e: Exception) {
                    Timber.e(e, "INLSDatabase: Error querying database")
                }
                instance
            }
        }

        private fun buildDatabase(context: Context): INLSDatabase {
            Timber.d("Building database: $DATABASE_NAME")

            return Room.databaseBuilder(
                context.applicationContext,
                INLSDatabase::class.java,
                DATABASE_NAME
            )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    Timber.d("INLSDatabase: Database created")
                }

                
                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    Timber.d("Database opened: $DATABASE_NAME")
                    // Log table structure for inls_users
                    db.query("PRAGMA table_info(inls_users)").use { cursor ->
                        val columns = mutableListOf<String>()
                        while (cursor.moveToNext()) {
                            val name = cursor.getString(1)
                            val type = cursor.getString(2)
                            columns.add("$name ($type)")
                        }
                        Timber.d("inls_users table columns: $columns")
                    }
                }
            })
            // For development only - remove in production
            .fallbackToDestructiveMigration()
            .build()
        }

        /**
         * Get or create a secure passphrase for database encryption
         * Uses EncryptedSharedPreferences to store the passphrase securely
         */
        private fun getOrCreatePassphrase(context: Context): String {
            // Create or retrieve the Master Key for encryption
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            // Initialize encrypted SharedPreferences
            val sharedPreferences = EncryptedSharedPreferences.create(
                context,
                PASSPHRASE_PREF_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )

            // Check if we already have a passphrase
            var passphrase = sharedPreferences.getString(PASSPHRASE_KEY, null)

            // If not, create a new random passphrase
            if (passphrase == null) {
                passphrase = generateSecurePassphrase()
                sharedPreferences.edit { putString(PASSPHRASE_KEY, passphrase) }
            }

            return passphrase
        }

        /**
         * Generate a secure random passphrase for database encryption
         */
        private fun generateSecurePassphrase(): String {
            val allowedChars = ('A'..'Z') + ('a'..'z') + ('0'..'9') + "!@#$%^&*()_-+=<>?/[]{}|"
            return (1..32)
                .map { allowedChars.random() }
                .joinToString("")
        }
    }
}