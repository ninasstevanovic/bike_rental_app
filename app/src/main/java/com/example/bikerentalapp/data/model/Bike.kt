package com.example.bikerentalapp.data.model

data class Bike(
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val pricePerHour: Double,
    val type: String,
    val isAvailable: Boolean = true
)
