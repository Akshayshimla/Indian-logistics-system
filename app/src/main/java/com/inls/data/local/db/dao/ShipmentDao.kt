package com.inls.data.local.db.dao

import androidx.room.*
import com.inls.data.local.db.entity.ShipmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShipmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertShipment(shipment: ShipmentEntity)

    @Query("SELECT * FROM inls_shipments WHERE customerId = :customerId")
    fun getCustomerShipments(customerId: String): Flow<List<ShipmentEntity>>

    @Query("SELECT * FROM inls_shipments WHERE shipmentId = :shipmentId")
    suspend fun getShipmentById(shipmentId: String): ShipmentEntity?

    @Query("SELECT * FROM inls_shipments WHERE assignedUnionId = :unionId")
    fun getShipmentsByUnion(unionId: String): Flow<List<ShipmentEntity>>

    @Query("SELECT * FROM inls_shipments WHERE status = :status")
    fun getShipmentsByStatus(status: String): Flow<List<ShipmentEntity>>

    @Query("UPDATE inls_shipments SET status = :status WHERE shipmentId = :id")
    suspend fun updateShipmentStatus(id: String, status: String)
    
    @Query("UPDATE inls_shipments SET assignedUnionId = :unionId, status = 'assigned' WHERE shipmentId = :shipmentId")
    suspend fun assignToUnion(shipmentId: String, unionId: String)
    
    @Query("DELETE FROM inls_shipments WHERE shipmentId = :shipmentId")
    suspend fun deleteShipment(shipmentId: String)
}
