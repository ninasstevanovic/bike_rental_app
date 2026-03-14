package com.example.bikerentalapp.data.model

data class Rental(
    val bikeId: String,
    val startTime: Long,
    var endTime: Long? = null,
    val pricePerHour: Double,
    var imageUri: String? = null,
    var returnedParkingId: String? = null,
    var totalPrice: Double? = null,
    var rentalId: String? = null
)

