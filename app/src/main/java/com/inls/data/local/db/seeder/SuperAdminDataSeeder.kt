package com.inls.data.local.db.seeder

import com.inls.data.local.db.INLSDatabase
import com.inls.data.local.db.entity.DisputeEntity
import com.inls.data.local.db.entity.PaymentEntity
import com.inls.data.local.db.entity.TripEntity
import com.inls.data.local.db.entity.UnionEntity
import com.inls.data.local.db.entity.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SuperAdminDataSeeder @Inject constructor(
    private val database: INLSDatabase
) {
    private val random = Random()

    suspend fun seedData() = withContext(Dispatchers.IO) {
        // Clear existing data
//        database.clearAllTables()

        // Seed users with different roles
        val users = seedUsers()

        // Seed unions with different statuses
        val unions = seedUnions()

        // Seed trips (active and completed)
        val trips = seedTrips(users, unions)

        // Seed payments and disputes
        seedPayments(trips, unions)
        seedDisputes(trips, users, unions)
    }

    private suspend fun seedUsers(): List<UserEntity> {
        val users = mutableListOf<UserEntity>()

        // Super Admin
        users += createUser("super_admin", "Super Admin", "superadmin@inls.com", "+919876543210")

        // Union Admins (5)
        repeat(5) { i ->
            users += createUser(
                "union_admin",
                "Union Admin $i",
                "union$i@inls.com",
                "+91${8000000000 + i}"
            )
        }

        // Drivers (10)
        repeat(10) { i ->
            users += createUser("driver", "Driver $i", "driver$i@inls.com", "+91${9000000000 + i}")
        }

        // Customers (20)
        repeat(20) { i ->
            users += createUser(
                "customer",
                "Customer $i",
                "customer$i@inls.com",
                "+91${7000000000 + i}"
            )
        }

        return users
    }

    private suspend fun createUser(
        role: String,
        name: String,
        email: String,
        phone: String
    ): UserEntity {
        val user = UserEntity(
            userId = UUID.randomUUID().toString(),
            name = name,
            phoneNumber = phone,
            email = email,
            password = "password123",
            role = role,
            isActive = true,  // Only active flag remains true by default
            // All other status flags will use their default values from UserEntity:
            isLanguageSelected = false,
            isOnboarded = false,
            isBiometricEnabled = false,
            isLoggedIn = false,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        database.userDao().upsertUser(user)
        return user
    }

    private suspend fun seedUnions(): List<UnionEntity> {
        val unions = mutableListOf<UnionEntity>()
        val statuses = listOf("pending", "approved", "suspended")

        // Create 10 unions with different statuses
        repeat(10) { i ->
            val status = statuses[random.nextInt(statuses.size)]
            val union = UnionEntity(
                unionId = "union_$i",
                name = "${getRandomCity()} Truck Union",
                adminName = "${getRandomName()}",
                contactNumber = "+91${8000000000 + i}",
                email = "union$i@inls.com",
                registrationId = "REG${1000 + i}",
                region = getRandomCity(),
                address = "${random.nextInt(100)} ${getRandomCity()} Road, ${getRandomCity()}",
                city = getRandomCity(),
                state = getRandomState(),
                description = "${getRandomCity()} based truck union serving the region",
                status = status,
                memberCount = random.nextInt(50) + 10,
                activeTrips = if (status == "approved") random.nextInt(20) else 0,
                isActive = status != "suspended",
                createdAt = System.currentTimeMillis() - (i * 24 * 60 * 60 * 1000L), // Staggered creation
                updatedAt = System.currentTimeMillis()
            )
            database.unionDao().upsertUnion(union)
            unions.add(union)
        }

        return unions
    }

    private suspend fun seedTrips(
        users: List<UserEntity>,
        unions: List<UnionEntity>
    ): List<TripEntity> {
        val trips = mutableListOf<TripEntity>()
        val statuses = listOf("pending", "in_progress", "completed", "cancelled")
        val drivers = users.filter { it.role == "driver" }
        val customers = users.filter { it.role == "customer" }

        // Create 50 trips with different statuses
        repeat(50) { i ->
            val status = statuses[random.nextInt(statuses.size)]
            val union = unions[random.nextInt(unions.size)]
            val driver = drivers[random.nextInt(drivers.size)]
            val customer = customers[random.nextInt(customers.size)]

            val trip = TripEntity(
                tripId = "trip_$i",
                unionId = union.unionId,
                driverId = driver.userId,
                customerId = customer.userId,
                shipmentId = "ship_$i",
                status = status,
                startLocation = getRandomCity(),
                endLocation = getRandomCity(),
                startTime = if (status != "pending") System.currentTimeMillis() - (random.nextInt(24) * 60 * 60 * 1000L) else null,
                endTime = if (status == "completed") System.currentTimeMillis() - (random.nextInt(24) * 60 * 60 * 1000L) else null,
                distance = random.nextDouble() * 1000 + 100, // 100-1100 km
                fare = random.nextDouble() * 10000 + 1000, // 1000-11000 INR
                rating = if (status == "completed") random.nextFloat() * 5 else null,
                isActive = status == "in_progress",
                createdAt = System.currentTimeMillis() - (i * 2 * 60 * 60 * 1000L), // Staggered creation
                updatedAt = System.currentTimeMillis()
            )
            database.tripDao().upsertTrip(trip)
            trips.add(trip)
        }

        return trips
    }

    private suspend fun seedPayments(trips: List<TripEntity>, unions: List<UnionEntity>) {
        val completedTrips = trips.filter { it.status == "completed" }

        completedTrips.forEach { trip ->
            val payment = PaymentEntity(
                paymentId = "pay_${trip.tripId}",
                tripId = trip.tripId,
                customerId = trip.customerId,
                driverId = trip.driverId,
                unionId = trip.unionId,
                amount = trip.fare,
                platformFee = trip.fare * 0.1, // 10% platform fee
                unionFee = trip.fare * 0.05, // 5% union fee
                driverEarnings = trip.fare * 0.85, // 85% to driver
                paymentMethod = listOf("cash", "online", "wallet")[random.nextInt(3)],
                status = "completed",
                transactionId = "txn_${UUID.randomUUID().toString().substring(0, 8)}",
                createdAt = trip.startTime ?: System.currentTimeMillis(),
                updatedAt = trip.endTime ?: System.currentTimeMillis(),
                completedAt = trip.endTime ?: System.currentTimeMillis()
            )
            database.paymentDao().upsertPayment(payment)
        }
    }

    private suspend fun seedDisputes(
        trips: List<TripEntity>,
        users: List<UserEntity>,
        unions: List<UnionEntity>
    ) {
        val statuses = listOf("open", "in_progress", "resolved")
        val priorities = listOf("low", "medium", "high", "critical")

        // Create 20 disputes
        repeat(20) { i ->
            val trip = trips[random.nextInt(trips.size)]
            val raisedBy = users[random.nextInt(users.size)]
            val assignedTo = users.firstOrNull { it.role == "union_admin" }?.userId ?: ""

            val dispute = DisputeEntity(
                disputeId = "disp_$i",
                tripId = trip.tripId,
                unionId = trip.unionId,
                raisedBy = raisedBy.userId,
                raisedByRole = raisedBy.role,
                assignedTo = if (random.nextBoolean()) assignedTo else null,
                title = "Issue with trip ${trip.tripId}",
                description = "Details about the issue with trip from ${trip.startLocation} to ${trip.endLocation}",
                status = statuses[random.nextInt(statuses.size)],
                priority = priorities[random.nextInt(priorities.size)],
                resolution = null,
                createdAt = System.currentTimeMillis() - (random.nextInt(30) * 24 * 60 * 60 * 1000L),
                updatedAt = System.currentTimeMillis() - (random.nextInt(7) * 24 * 60 * 60 * 1000L),
                resolvedAt = null
            )

            database.disputeDao().upsertDispute(dispute)
        }
    }

    // Helper methods
    private fun getRandomCity(): String =
        listOf("Mumbai", "Delhi", "Bangalore", "Hyderabad", "Chennai", "Kolkata").random()

    private fun getRandomState(): String =
        listOf("Maharashtra", "Delhi", "Karnataka", "Telangana", "Tamil Nadu", "West Bengal").random()

    private fun getRandomName(): String = "${firstNames.random()} ${lastNames.random()}"

    companion object {
        private val firstNames =
            listOf("Aarav", "Vihaan", "Ananya", "Diya", "Kabir", "Riya", "Arjun", "Meera")
        private val lastNames =
            listOf("Patel", "Shah", "Singh", "Kumar", "Sharma", "Verma", "Gupta", "Malhotra")
    }
}
