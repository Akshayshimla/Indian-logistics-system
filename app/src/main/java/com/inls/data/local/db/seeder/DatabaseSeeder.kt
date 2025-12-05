package com.inls.data.local.db.seeder

import android.util.Log
import com.inls.data.local.db.INLSDatabase
import com.inls.data.local.db.entity.UnionEntity
import com.inls.data.local.db.entity.UserEntity
import com.inls.data.repository.UserRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles seeding of demo data for the INLS application.
 * This class is responsible for populating the database with realistic demo data
 * for testing and demonstration purposes.
 * 
 * This is the unified implementation that combines functionality from both
 * the original DatabaseSeeder and DatabaseSeederUtil classes.
 */
@Singleton
class DatabaseSeeder @Inject constructor(
    private val database: INLSDatabase,
    private val userRepository: Lazy<UserRepository>,
    private val superAdminDataSeeder: SuperAdminDataSeeder
) {
    private val tag = "DatabaseSeeder"
    
    /**
     * Seed all test data for the application
     * @param onComplete Optional callback when seeding is complete
     */
    fun seedAllData(onComplete: (() -> Unit)? = null) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Timber.d("Starting database seeding...")
                
                // Seed data using the SuperAdminDataSeeder
                superAdminDataSeeder.seedData()
                
                // Additional seeding can be added here
                // seedDemoUsers()

                Timber.d("Database seeding completed successfully")
                onComplete?.invoke()
            } catch (e: Exception) {
                Timber.e(e, "Error seeding database")
            }
        }
    }
    
    /**
     * Seed only SuperAdmin specific data
     * @param onComplete Optional callback when seeding is complete
     */
    fun seedSuperAdminData(onComplete: (() -> Unit)? = null) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Timber.d("Seeding SuperAdmin data...")
                superAdminDataSeeder.seedData()
                onComplete?.invoke()
            } catch (e: Exception) {
                Timber.e(e, "Error seeding SuperAdmin data")
            }
        }
    }
    
    /**
     * Check if the database has been seeded and seed it if needed
     */
    suspend fun seedDatabaseIfNeeded() {
        withContext(Dispatchers.IO) {
            try {
                // Check if the database has been seeded by checking if any users exist
                val userCount = database.userDao().getUserCount()
                if (userCount == 0) {
                    Timber.d("No users found in database, seeding initial data...")
                    seedAllData()
                } else {
                    Timber.d("Database already seeded with $userCount users")
                }
            } catch (e: Exception) {
                Timber.e(e, "Error checking if database needs seeding")
                // If there's an error checking, try to seed anyway
                seedAllData()
            }
        }
    }
    
    /**
     * Seed demo users for testing purposes
     */
//    private suspend fun seedDemoUsers() {
//        withContext(Dispatchers.IO) {
//            try {
//                val demoUsers = listOf(
//                    UserEntity(
//                        userId = "user1",
//                        name = "Demo Customer",
//                        email = "customer@example.com",
//                        phoneNumber = "+911234567890",
//                        role = "customer",
//                        status = "active",
//                        createdAt = System.currentTimeMillis(),
//                        updatedAt = System.currentTimeMillis()
//                    ),
//                    UserEntity(
//                        userId = "user2",
//                        name = "Demo Driver",
//                        email = "driver@example.com",
//                        phoneNumber = "+919876543210",
//                        role = "driver",
//                        status = "active",
//                        createdAt = System.currentTimeMillis(),
//                        updatedAt = System.currentTimeMillis()
//                    )
//                )
//
//                demoUsers.forEach { user ->
//                    database.userDao().upsertUser(user)
//                }
//
//                Timber.d("Successfully seeded ${demoUsers.size} demo users")
//            } catch (e: Exception) {
//                Timber.e(e, "Error seeding demo users")
//            }
//        }
//    }
//            val shipments = DriverSeedData.getShipments()
//            shipments.forEach { shipment ->
//                database.shipmentDao().upsertShipment(shipment)
//            }
//
//            // Seed trips
//            val trips = DriverSeedData.getDriverTrips()
//            trips.forEach { trip ->
//                database.tripDao().upsertTrip(trip)
//            }
//
//            // Seed payment records
//            val payments = DriverSeedData.getPaymentRecords()
//            payments.forEach { payment ->
//                database.paymentRecordDao().getPaymentRecord(payment)
//            }
//
//            // Seed notifications
//            val notifications = DriverSeedData.getDriverNotifications()
//            notifications.forEach { notification ->
//                database.notificationDao().insertNotification(notification)
//            }
//
//            // Seed support tickets
//            val supportTickets = DriverSeedData.getDriverSupportTickets()
//            supportTickets.forEach { ticket ->
//                database.supportTicketDao().createTicket(ticket)
//            }
//
//            Timber.d("Successfully seeded driver data")
//        } catch (e: Exception) {
//            Timber.e(e, "Failed to seed driver data")
//            throw e // Re-throw to be caught by the caller
//        }
//    }
    
    /**
     * Seeds the database with demo data if it doesn't already exist.
     * This includes demo users for each role and related entities.
     */
//    suspend fun seedDatabaseIfNeeded() = withContext(Dispatchers.IO) {
//        try {
//            // Check if we already have users in the database
//            val existingUsers = database.userDao().getUsersByRole("customer")
//            if (existingUsers.isEmpty()) {
//                Timber.d("Seeding database with demo data...")
//
//                // Create demo unions first
//                val unionIds = seedDemoUnions()
//
//                // Create demo users for each role
//                seedDemoUsers(unionIds)
//
//                // Seed driver-related data
////                seedDriverData()
//
//                Timber.d("Database seeding completed successfully")
//            } else {
//                Timber.d("Database already contains data, skipping seeding")
//            }
//        } catch (e: Exception) {
//            Timber.e(e, "Error seeding database")
//        }
//    }

    /**
     * Seeds demo union entities.
     * @return List of created union IDs
     */
    private suspend fun seedDemoUnions(): List<String> {
        val unionIds = mutableListOf<String>()

        val demoUnions = listOf(
            UnionEntity(
                unionId = UUID.randomUUID().toString(),
                name = "Delhi Transport Union",
                adminName = "Rajesh Verma",
                contactNumber = "+911234567890",
                email = "delhi.union@inls.com",
                registrationId = "DTU${(10000..99999).random()}",
                region = "Delhi",
                address = "123 Transport Nagar, Delhi 110001",
                city = "Delhi",
                state = "Delhi",
                description = "One of the largest transport unions in Delhi",
                status = "approved",
                memberCount = 120,
                activeTrips = 15,
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            UnionEntity(
                unionId = UUID.randomUUID().toString(),
                name = "Mumbai Logistics Association",
                adminName = "Vikram Patel",
                contactNumber = "+912234567890",
                email = "mumbai.union@inls.com",
                registrationId = "MLA${(10000..99999).random()}",
                region = "Maharashtra",
                address = "456 Marine Drive, Mumbai 400001",
                city = "Mumbai",
                state = "Maharashtra",
                description = "Leading logistics union in Mumbai",
                status = "approved",
                memberCount = 85,
                activeTrips = 22,
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            UnionEntity(
                unionId = UUID.randomUUID().toString(),
                name = "Punjab Truck Operators",
                adminName = "Gurpreet Singh",
                contactNumber = "+913234567890",
                email = "punjab.union@inls.com",
                registrationId = "PTO${(10000..99999).random()}",
                region = "Punjab",
                address = "789 Transport Nagar, Chandigarh 160001",
                city = "Chandigarh",
                state = "Punjab",
                description = "Punjab's premier truck operators union",
                status = "approved",
                memberCount = 65,
                activeTrips = 10,
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
        )

        return try {
            demoUnions.forEach { union ->
                database.unionDao().upsertUnion(union)
                unionIds.add(union.unionId)
            }
            Timber.d("Successfully seeded ${demoUnions.size} demo unions")
            unionIds
        } catch (e: Exception) {
            Timber.e(e, "Failed to seed demo unions")
            emptyList()
        }
    }

    /**
     * Seeds demo user entities for each role.
     * @param unionIds List of union IDs to associate with users
     */
    private suspend fun seedDemoUsers(unionIds: List<String>) {
        // Demo customers
        val demoCustomers = listOf(
            UserEntity(
                userId = UUID.randomUUID().toString(),
                name = "Rahul Sharma",
                phoneNumber = "+919876543210",
                email = "rahul@example.com",
                password = "password123",
                role = "customer",
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isLanguageSelected = true,
                isOnboarded = true
            ),
            UserEntity(
                userId = UUID.randomUUID().toString(),
                name = "Priya Singh",
                phoneNumber = "+919876543211",
                email = "priya@example.com",
                password = "password123",
                role = "customer",
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isLanguageSelected = true,
                isOnboarded = true
            ),
            UserEntity(
                userId = UUID.randomUUID().toString(),
                name = "Amit Patel",
                phoneNumber = "+919876543212",
                email = "amit@example.com",
                password = "password123",
                role = "customer",
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isLanguageSelected = true,
                isOnboarded = true
            )
        )

        // Demo drivers (associated with unions)
        val demoDrivers = listOf(
            UserEntity(
                userId = UUID.randomUUID().toString(),
                name = "Rajesh Kumar",
                phoneNumber = "+919876543213",
                email = "rajesh@example.com",
                password = "password123",
                role = "driver",
                unionId = unionIds.getOrNull(0),
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isLanguageSelected = true,
                isOnboarded = true
            ),
            UserEntity(
                userId = UUID.randomUUID().toString(),
                name = "Suresh Verma",
                phoneNumber = "+919876543214",
                email = "suresh@example.com",
                password = "password123",
                role = "driver",
                unionId = unionIds.getOrNull(1),
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isLanguageSelected = true,
                isOnboarded = true
            ),
            UserEntity(
                userId = UUID.randomUUID().toString(),
                name = "Mahesh Yadav",
                phoneNumber = "+919876543215",
                email = "mahesh@example.com",
                password = "password123",
                role = "driver",
                unionId = unionIds.getOrNull(2),
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isLanguageSelected = true,
                isOnboarded = true
            )
        )

        // Demo union admins (one for each union)
        val demoUnionAdmins = unionIds.mapIndexed { index, unionId ->
            UserEntity(
                userId = UUID.randomUUID().toString(),
                name = "Union Admin ${index + 1}",
                phoneNumber = "+9198765432${20 + index}",
                email = "union.admin${index + 1}@example.com",
                password = "password123",
                role = "union_admin",
                unionId = unionId,
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isLanguageSelected = true,
                isOnboarded = true
            )
        }

        // Demo super admins
        val demoSuperAdmins = listOf(
            UserEntity(
                userId = UUID.randomUUID().toString(),
                name = "Akshay Gupta",
                phoneNumber = "+919876543230",
                email = "akshay@inls.com",
                password = "admin123",
                role = "super_admin",
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isLanguageSelected = true,
                isOnboarded = true
            ),
            UserEntity(
                userId = UUID.randomUUID().toString(),
                name = "Neha Sharma",
                phoneNumber = "+919876543231",
                email = "neha@inls.com",
                password = "admin123",
                role = "super_admin",
                isActive = true,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis(),
                isLanguageSelected = true,
                isOnboarded = true
            )
        )

        // Insert all demo users
        val allUsers = demoCustomers + demoDrivers + demoUnionAdmins + demoSuperAdmins
        allUsers.forEach { user ->
            database.userDao().upsertUser(user)
        }
    }

    /**
     * Returns a list of all demo users with their credentials and roles.
     * Used for populating the demo login dropdown.
     */
    suspend fun getDemoUserCredentials(): List<DemoUserCredential> = withContext(Dispatchers.IO) {
        return@withContext database.userDao().getAllUsers().map { user ->
            DemoUserCredential(
                name = user.name,
                email = user.email ?: "",
                password = user.password,
                role = user.role
            )
        }
    }
    
    /**
     * Seeds the database with mock data for driver-related entities.
     */
//    private suspend fun seedDriverData() {
//        // Insert mock driver users
//        DriverSeedData.getDriverUsers().forEach { user ->
//            database.userDao().upsertUser(user)
//        }
//
//        // Insert mock KYC records
//        DriverSeedData.getDriverKycRecords().forEach { kyc ->
//            database.kycDao().upsertKyc(kyc)
//        }
//
//        // Insert mock vehicles
//        DriverSeedData.getDriverVehicles().forEach { vehicle ->
//            database.vehicleDao().upsertVehicle(vehicle)
//        }
//
//        // Insert mock shipments
//        DriverSeedData.getShipments().forEach { shipment ->
//            database.shipmentDao().bookShipment(shipment)
//        }
//
//        // Insert mock trips
//        DriverSeedData.getDriverTrips().forEach { trip ->
//            database.tripDao().upsertTrip(trip)
//        }
//
//        // Insert mock payment records
//        DriverSeedData.getPaymentRecords().forEach { payment ->
//            database.paymentRecordDao().recordPayment(payment)
//        }
//
//        // Insert mock notifications
//        DriverSeedData.getDriverNotifications().forEach { notification ->
//            database.notificationDao().saveNotification(notification)
//        }
//
//        // Insert mock support tickets
//        DriverSeedData.getDriverSupportTickets().forEach { ticket ->
//            database.supportTicketDao().createTicket(ticket)
//        }
//    }
}

/**
 * Data class representing demo user credentials for the login dropdown.
 */
data class DemoUserCredential(
    val name: String,
    val email: String,
    val password: String,
    val role: String
) {
    /**
     * Returns a display name for the dropdown that includes the user's name and role.
     */
    fun getDisplayName(): String {
        val formattedRole = when (role) {
            "customer" -> "Customer"
            "driver" -> "Driver"
            "union_admin" -> "Union Admin"
            "super_admin" -> "Super Admin"
            else -> role.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
        return "$name ($formattedRole)"
    }
}
