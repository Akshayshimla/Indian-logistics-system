package com.inls.data.repository

import com.inls.data.model.Shipment
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for shipment-related operations
 */
interface ShipmentRepository {
    
    /**
     * Get all shipments
     * @return List of all shipments
     */
    suspend fun getAllShipments(): List<Shipment>
    
    /**
     * Get shipment by ID
     * @param shipmentId The ID of the shipment
     * @return The shipment or null if not found
     */
    suspend fun getShipmentById(shipmentId: String): Shipment?
    
    /**
     * Get shipments for a specific customer
     * @param customerId The ID of the customer
     * @return List of shipments for the customer
     */
    suspend fun getShipmentsForCustomer(customerId: String): List<Shipment>
    
    /**
     * Get shipments for a specific union
     * @param unionId The ID of the union
     * @return List of shipments for the union
     */
    suspend fun getShipmentsForUnion(unionId: String): List<Shipment>
    
    /**
     * Get shipment by trip ID
     * @param tripId The ID of the trip
     * @return The shipment or null if not found
     */
    suspend fun getShipmentByTripId(tripId: String): Shipment?
    
    /**
     * Save or update a shipment
     * @param shipment The shipment to save or update
     */
    suspend fun saveShipment(shipment: Shipment)
    
    /**
     * Delete a shipment
     * @param shipmentId The ID of the shipment to delete
     */
    suspend fun deleteShipment(shipmentId: String)
    
    /**
     * Get shipments by status
     * @param status The status to filter by
     * @return List of shipments with the specified status
     */
    suspend fun getShipmentsByStatus(status: String): List<Shipment>
    
    /**
     * Update shipment status
     * @param shipmentId The ID of the shipment
     * @param status The new status
     */
    suspend fun updateShipmentStatus(shipmentId: String, status: String)
    
    /**
     * Assign a shipment to a trip
     * @param shipmentId The ID of the shipment
     * @param tripId The ID of the trip
     */
    suspend fun assignShipmentToTrip(shipmentId: String, tripId: String)
}
