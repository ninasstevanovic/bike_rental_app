package com.example.bikerentalapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.bikerentalapp.data.repository.BikeRepository
import com.example.bikerentalapp.data.repository.MapRepository

class MapViewModel : ViewModel() {
    val bikes = BikeRepository.bikes
    val parkings = MapRepository.parkings
}
