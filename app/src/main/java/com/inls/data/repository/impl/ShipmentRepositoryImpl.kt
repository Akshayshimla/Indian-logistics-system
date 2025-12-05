package com.inls.data.repository.impl

import com.inls.data.model.Shipment
import com.inls.data.repository.ShipmentRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ShipmentRepository
 */
@Singleton
class ShipmentRepositoryImpl @Inject constructor() : ShipmentRepository {
    
    private val shipments = mutableListOf<Shipment>()
    
    init {
        // Initialize with sample data for development
        val currentTime = System.currentTimeMillis()

        // Add sample shipments
        shipments.add(
            Shipment(
                shipmentId = "shipment_1",
                customerId = "customer_1",
                unionId = "union_punjab_123",
                pickupLocation = "123 Main St, Amritsar, Punjab",
                dropLocation = "456 Market St, Ludhiana, Punjab",
                shipmentType = "STANDARD",
                weight = 250.0, // in kg
                volume = 2.5, // in cubic meters
                specialInstructions = "Handle with care, fragile items inside",
                status = "IN_TRANSIT",
                createdAt = currentTime - (2 * 24 * 60 * 60 * 1000), // 2 days ago
                updatedAt = currentTime - (1 * 24 * 60 * 60 * 1000), // 1 day ago
                scheduledPickupTime = currentTime - (1 * 24 * 60 * 60 * 1000), // 1 day ago
                estimatedDeliveryTime = currentTime + (1 * 24 * 60 * 60 * 1000), // 1 day from now
                tripId = "trip_1"
            )
        )
        
        shipments.add(
            Shipment(
                shipmentId = "shipment_2",
                customerId = "customer_2",
                unionId = "union_punjab_123",
                pickupLocation = "789 Industrial Area, Jalandhar, Punjab",
                dropLocation = "101 Tech Park, Chandigarh, Punjab",
                shipmentType = "HEAVY",
                weight = 750.0, // in kg
                volume = 5.0, // in cubic meters
                specialInstructions = "Requires forklift for unloading",
                status = "PENDING",
                createdAt = currentTime - (3 * 24 * 60 * 60 * 1000), // 3 days ago
                updatedAt = currentTime - (3 * 24 * 60 * 60 * 1000), // 3 days ago
                scheduledPickupTime = currentTime + (1 * 24 * 60 * 60 * 1000), // 1 day from now
                estimatedDeliveryTime = currentTime + (3 * 24 * 60 * 60 * 1000), // 3 days from now
                tripId = null
            )
        )
    }
    
    override suspend fun getAllShipments(): List<Shipment> {
        return shipments.toList()
    }
    
    override suspend fun getShipmentById(shipmentId: String): Shipment? {
        return shipments.find { it.shipmentId == shipmentId }
    }
    
    override suspend fun getShipmentsForCustomer(customerId: String): List<Shipment> {
        return shipments.filter { it.customerId == customerId }
    }
    
    override suspend fun getShipmentsForUnion(unionId: String): List<Shipment> {
        return shipments.filter { it.unionId == unionId }
    }
    
    override suspend fun getShipmentByTripId(tripId: String): Shipment? {
        return shipments.find { it.tripId == tripId }
    }
    
    override suspend fun saveShipment(shipment: Shipment) {
        val index = shipments.indexOfFirst { it.shipmentId == shipment.shipmentId }
        
        if (index != -1) {
            // Update existing shipment
            shipments[index] = shipment
        } else {
            // Add new shipment
            shipments.add(shipment)
        }
    }
    
    override suspend fun deleteShipment(shipmentId: String) {
        shipments.removeIf { it.shipmentId == shipmentId }
    }
    
    override suspend fun getShipmentsByStatus(status: String): List<Shipment> {
        return shipments.filter { it.status == status }
    }
    
    override suspend fun updateShipmentStatus(shipmentId: String, status: String) {
        val index = shipments.indexOfFirst { it.shipmentId == shipmentId }
        
        if (index != -1) {
            val shipment = shipments[index]
            shipments[index] = shipment.copy(
                status = status,
                updatedAt = System.currentTimeMillis()
            )
        }
    }
    
    override suspend fun assignShipmentToTrip(shipmentId: String, tripId: String) {
        val index = shipments.indexOfFirst { it.shipmentId == shipmentId }
        
        if (index != -1) {
            val shipment = shipments[index]
            shipments[index] = shipment.copy(
                tripId = tripId,
                status = "ASSIGNED",
                updatedAt = System.currentTimeMillis()
            )
        }
    }
}