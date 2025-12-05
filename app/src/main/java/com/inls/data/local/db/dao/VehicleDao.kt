package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.VehicleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVehicle(vehicle: VehicleEntity)

    @Query("SELECT * FROM inls_vehicles WHERE vehicleId = :vehicleId")
    suspend fun getVehicleById(vehicleId: String): VehicleEntity?

    @Query("SELECT * FROM inls_vehicles WHERE unionId = :unionId")
    fun getVehiclesByUnion(unionId: String): Flow<List<VehicleEntity>>
    
    @Query("SELECT * FROM inls_vehicles WHERE registrationNumber = :registrationNumber")
    suspend fun getVehicleByRegistration(registrationNumber: String): VehicleEntity?
    
    @Query("SELECT * FROM inls_vehicles WHERE type = :vehicleType AND isActive = 1")
    suspend fun getVehiclesByType(vehicleType: String): List<VehicleEntity>
    
    @Query("UPDATE inls_vehicles SET isActive = :isActive WHERE vehicleId = :vehicleId")
    suspend fun updateVehicleStatus(vehicleId: String, isActive: Boolean)
    
    @Query("UPDATE inls_vehicles SET unionId = :unionId WHERE vehicleId = :vehicleId")
    suspend fun updateVehicleUnion(vehicleId: String, unionId: String)
    
    @Delete
    suspend fun deleteVehicle(vehicle: VehicleEntity)
    
    @Query("DELETE FROM inls_vehicles WHERE vehicleId = :vehicleId")
    suspend fun deleteVehicleById(vehicleId: String)
}