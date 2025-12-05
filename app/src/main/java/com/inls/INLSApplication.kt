package com.inls

import android.app.Application
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber
import com.inls.data.local.db.INLSDatabase
import com.inls.data.repository.UserRepository
//import com.inls.data.seed.DatabaseSeeder
import javax.inject.Inject
import kotlin.getValue

/**
 * Application class for INLS app
 * Annotated with HiltAndroidApp to enable dependency injection
 */
@HiltAndroidApp
class INLSApplication : Application() {
    
    @Inject
    lateinit var userRepository: UserRepository

    val database: INLSDatabase by lazy { INLSDatabase.getInstance(this) }

    private val applicationScope = CoroutineScope(Dispatchers.IO)
    
    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging first
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        try {
            Timber.d("=== Application Starting ===")
            
            // Initialize Firebase first as it might be needed by other components
            try {
                FirebaseApp.initializeApp(this)
                Timber.d("Firebase initialized successfully")
            } catch (e: Exception) {
                Timber.e(e, "Failed to initialize Firebase")
            }
            
            // Initialize database in a coroutine to avoid ANR
            applicationScope.launch(Dispatchers.IO) {
                try {
                    Timber.d("Initializing database...")
                    
                    // This will trigger the database creation if it doesn't exist
                    val db = database
                    Timber.d("Database instance created, checking tables...")
                    
                    // Force table creation by accessing a DAO
                    try {
                        // First, log all tables to verify they exist
                        db.openHelper.readableDatabase.query("SELECT name FROM sqlite_master WHERE type='table'").use { cursor ->
                            Timber.d("=== Database Tables (${cursor.count}) ===")
                            while (cursor.moveToNext()) {
                                val tableName = cursor.getString(0)
                                Timber.d("Table: $tableName")
                                
                                // Log first few rows of each table for debugging
                                try {
                                    db.openHelper.readableDatabase.query("SELECT * FROM $tableName LIMIT 2").use { dataCursor ->
                                        val columnNames = dataCursor.columnNames.joinToString(", ")
                                        Timber.d("  Columns: $columnNames")
                                        while (dataCursor.moveToNext()) {
                                            val rowData = (0 until dataCursor.columnCount).joinToString(", ") { i ->
                                                "${dataCursor.getColumnName(i)}=${dataCursor.getString(i)}"
                                            }
                                            Timber.d("  Row: $rowData")
                                        }
                                    }
                                } catch (e: Exception) {
                                    Timber.e(e, "Error reading data from table $tableName")
                                }
                            }
                        }
                        
                        val userCount = db.userDao().getUserCount()
                        Timber.d("Initial user count: $userCount")
                        
                        // Initialize mock data if in debug mode and database is empty
                        if (BuildConfig.DEBUG) {
                            if (userCount == 0) {
                                Timber.d("No users found, initializing mock data...")
                                try {
                                    userRepository.initializeMockData()
                                    val newUserCount = db.userDao().getUserCount()
                                    Timber.d("Mock data initialization completed. New user count: $newUserCount")
                                } catch (e: Exception) {
                                    Timber.e(e, "Error initializing mock data")
                                }
                            } else {
                                Timber.d("Database already contains $userCount users, skipping mock data initialization")
                            }
                            
                            // Verify superadmin exists regardless of whether we just created it
                            val superAdmin = db.userDao().getUserByEmail("superadmin@inls.com")
                            if (superAdmin != null) {
                                Timber.d("SuperAdmin user found with ID: ${superAdmin.userId}")
                                Timber.d("SuperAdmin details - Email: ${superAdmin.email}, Role: ${superAdmin.role}, Password: ${superAdmin.password}")
                                
                                // Try to log in with the superadmin credentials
                                try {
                                    val loginResult = userRepository.loginWithEmail("superadmin@inls.com", "password123")
                                    if (loginResult != null) {
                                        Timber.d("Successfully logged in as superadmin")
                                    } else {
                                        Timber.e("Failed to log in as superadmin - incorrect password")
                                    }
                                } catch (e: Exception) {
                                    Timber.e(e, "Error during test login as superadmin")
                                }
                            } else {
                                Timber.e("SuperAdmin user not found in database")
                            }
                        }
                    } catch (e: Exception) {
                        Timber.e(e, "Error accessing database tables")
                    }
                } catch (e: Exception) {
                    Timber.e(e, "Failed to initialize database")
                }
            }
        } catch (e: Exception) {
            Timber.e(e, "Critical error during application startup")
        }
    }
}
