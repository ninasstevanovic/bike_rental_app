package com.example.bikerentalapp.data.remote

import com.example.bikerentalapp.data.model.Bike
import com.example.bikerentalapp.data.model.Parking
import com.example.bikerentalapp.data.model.Rental
import com.example.bikerentalapp.data.model.ProblemReport

fun BikeDto.toBike(): Bike =
    Bike(
        id = id,
        latitude = latitude,
        longitude = longitude,
        pricePerHour = pricePerHour,
        type = type,
        isAvailable = status == "AVAILABLE"
    )

fun ParkingDto.toParking(): Parking = Parking(id, latitude, longitude)

fun RentalDto.toRental(photoBaseUrl: String = ApiClient.BASE_URL): Rental =
    Rental(
        bikeId = bikeId,
        startTime = startTime,
        endTime = endTime,
        pricePerHour = pricePerHour,
        imageUri = returnPhotoPath?.let { path ->
            photoBaseUrl.trimEnd('/') + "/" + path.trimStart('/')
        },
        returnedParkingId = parkingId,
        totalPrice = totalPrice,
        rentalId = id
    )

