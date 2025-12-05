package com.inls.data.repository

import com.inls.data.model.Vehicle
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for vehicle-related operations
 */
interface VehicleRepository {
    
    /**
     * Get all vehicles
     * @return List of all vehicles
     */
    suspend fun getAllVehicles(): List<Vehicle>
    
    /**
     * Get vehicle by ID
     * @param vehicleId The ID of the vehicle
     * @return The vehicle or null if not found
     */
    suspend fun getVehicleById(vehicleId: String): Vehicle?
    
    /**
     * Get vehicles for a specific driver
     * @param driverId The ID of the driver
     * @return List of vehicles for the driver
     */
    suspend fun getVehiclesForDriver(driverId: String): List<Vehicle>
    
    /**
     * Get active vehicle for a specific driver
     * @param driverId The ID of the driver
     * @return The active vehicle or null if not found
     */
    suspend fun getActiveVehicleForDriver(driverId: String): Vehicle?
    
    /**
     * Save or update a vehicle
     * @param vehicle The vehicle to save or update
     */
    suspend fun saveVehicle(vehicle: Vehicle)
    
    /**
     * Delete a vehicle
     * @param vehicleId The ID of the vehicle to delete
     */
    suspend fun deleteVehicle(vehicleId: String)
    
    /**
     * Get vehicles by status
     * @param status The status to filter by
     * @return List of vehicles with the specified status
     */
    suspend fun getVehiclesByStatus(status: String): List<Vehicle>
    
    /**
     * Update vehicle status
     * @param vehicleId The ID of the vehicle
     * @param status The new status
     */
    suspend fun updateVehicleStatus(vehicleId: String, status: String)
    
    /**
     * Get vehicles with expired documents
     * @return List of vehicles with expired documents
     */
    suspend fun getVehiclesWithExpiredDocuments(): List<Vehicle>
    
    /**
     * Get vehicles due for maintenance
     * @return List of vehicles due for maintenance
     */
    suspend fun getVehiclesDueForMaintenance(): List<Vehicle>
}
