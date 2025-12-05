package com.inls.data.repository.impl

import com.inls.data.model.Vehicle
import com.inls.data.repository.VehicleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of VehicleRepository
 */
@Singleton
class VehicleRepositoryImpl @Inject constructor() : VehicleRepository {
    
    private val vehicles = mutableListOf<Vehicle>()
    
    init {
        // Initialize with sample data for development
        val currentTime = System.currentTimeMillis()
        val oneYearFromNow = currentTime + (365 * 24 * 60 * 60 * 1000)
        
        // Add sample vehicles
        vehicles.add(
            Vehicle(
                vehicleId = "vehicle_1",
                driverId = "driver_1",
                registrationNumber = "MH-01-AB-1234",
                make = "Tata",
                model = "Ace",
                year = 2022,
                type = "MINI_TRUCK",
                capacity = 750.0, // in kg
                status = "ACTIVE",
                insuranceExpiryDate = oneYearFromNow,
                pollutionCertificateExpiryDate = oneYearFromNow,
                fitnessExpiryDate = oneYearFromNow,
                lastMaintenanceDate = currentTime - (30 * 24 * 60 * 60 * 1000), // 30 days ago
                nextMaintenanceDate = currentTime + (60 * 24 * 60 * 60 * 1000), // 60 days from now
                createdAt = currentTime - (90 * 24 * 60 * 60 * 1000), // 90 days ago
                updatedAt = currentTime
            )
        )
        
        vehicles.add(
            Vehicle(
                vehicleId = "vehicle_2",
                driverId = "driver_2",
                registrationNumber = "MH-02-CD-5678",
                make = "Mahindra",
                model = "Bolero Pickup",
                year = 2021,
                type = "PICKUP_TRUCK",
                capacity = 1200.0, // in kg
                status = "ACTIVE",
                insuranceExpiryDate = oneYearFromNow,
                pollutionCertificateExpiryDate = oneYearFromNow,
                fitnessExpiryDate = oneYearFromNow,
                lastMaintenanceDate = currentTime - (15 * 24 * 60 * 60 * 1000), // 15 days ago
                nextMaintenanceDate = currentTime + (75 * 24 * 60 * 60 * 1000), // 75 days from now
                createdAt = currentTime - (120 * 24 * 60 * 60 * 1000), // 120 days ago
                updatedAt = currentTime
            )
        )
    }
    
    override suspend fun getAllVehicles(): List<Vehicle> {
        return vehicles.toList()
    }
    
    override suspend fun getVehicleById(vehicleId: String): Vehicle? {
        return vehicles.find { it.vehicleId == vehicleId }
    }
    
    override suspend fun getVehiclesForDriver(driverId: String): List<Vehicle> {
        return vehicles.filter { it.driverId == driverId }
    }
    
    override suspend fun getActiveVehicleForDriver(driverId: String): Vehicle? {
        return vehicles.find { it.driverId == driverId && it.status == "ACTIVE" }
    }
    
    override suspend fun saveVehicle(vehicle: Vehicle) {
        val index = vehicles.indexOfFirst { it.vehicleId == vehicle.vehicleId }
        
        if (index != -1) {
            // Update existing vehicle
            vehicles[index] = vehicle
        } else {
            // Add new vehicle
            vehicles.add(vehicle)
        }
    }
    
    override suspend fun deleteVehicle(vehicleId: String) {
        vehicles.removeIf { it.vehicleId == vehicleId }
    }
    
    override suspend fun getVehiclesByStatus(status: String): List<Vehicle> {
        return vehicles.filter { it.status == status }
    }
    
    override suspend fun updateVehicleStatus(vehicleId: String, status: String) {
        val index = vehicles.indexOfFirst { it.vehicleId == vehicleId }
        
        if (index != -1) {
            val vehicle = vehicles[index]
            vehicles[index] = vehicle.copy(
                status = status,
                updatedAt = System.currentTimeMillis()
            )
        }
    }
    
    override suspend fun getVehiclesWithExpiredDocuments(): List<Vehicle> {
        val currentTime = System.currentTimeMillis()
        return vehicles.filter { 
            it.insuranceExpiryDate < currentTime || 
            it.pollutionCertificateExpiryDate < currentTime || 
            it.fitnessExpiryDate < currentTime 
        }
    }
    
    override suspend fun getVehiclesDueForMaintenance(): List<Vehicle> {
        val currentTime = System.currentTimeMillis()
        return vehicles.filter { 
            it.nextMaintenanceDate != null && it.nextMaintenanceDate < currentTime
        }
    }
}
