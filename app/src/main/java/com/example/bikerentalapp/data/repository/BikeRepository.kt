package com.example.bikerentalapp.data.repository

import com.example.bikerentalapp.data.model.Bike

object BikeRepository {

    // in-memory lista (ti je već imaš negde — samo je prebaci ovde)
//    private val bikes = mutableListOf<Bike>()
    val bikes = mutableListOf(
        Bike("BIKE-001", 44.7866, 20.4489, 120.0, "City bike"),
        Bike("B2", 44.7875, 20.4501, 150.0, "Electric bike")
    )

    fun returnBikeToParking(bikeId: String, parkingLat: Double, parkingLon: Double) {
        val idx = bikes.indexOfFirst { it.id == bikeId }
        if (idx != -1) {
            val offset = 0.00003

            bikes[idx] = bikes[idx].copy(
                latitude = parkingLat + offset,
                longitude = parkingLon + offset,
                isAvailable = true
            )
        }
    }

    fun getBikeById(id: String): Bike? = bikes.firstOrNull { it.id == id }

    fun markInUse(id: String) {
        val idx = bikes.indexOfFirst { it.id == id }
        if (idx != -1) bikes[idx] = bikes[idx].copy(isAvailable = false)
    }
}
