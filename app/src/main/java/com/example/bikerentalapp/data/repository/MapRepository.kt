package com.example.bikerentalapp.data.repository

import com.example.bikerentalapp.data.model.Bike
import com.example.bikerentalapp.data.model.Parking

object MapRepository {

    val parkings = listOf(
        Parking("P1", 44.7859, 20.4478),
        Parking("P2", 44.7882, 20.4513)
    )
}
