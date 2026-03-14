package com.example.bikerentalapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bikerentalapp.data.model.Bike
import com.example.bikerentalapp.data.model.Parking
import com.example.bikerentalapp.data.remote.ApiClient
import com.example.bikerentalapp.data.remote.Session
import com.example.bikerentalapp.data.remote.toBike
import com.example.bikerentalapp.data.remote.toParking
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MapViewModel : ViewModel() {

    private val _bikes = MutableStateFlow<List<Bike>>(emptyList())
    val bikes: StateFlow<List<Bike>> = _bikes

    private val _parkings = MutableStateFlow<List<Parking>>(emptyList())
    val parkings: StateFlow<List<Parking>> = _parkings

    suspend fun refresh() {
        try {
            val resp = ApiClient.api.map(Session.authHeader())
            _bikes.value = resp.bikes.map { it.toBike() }
            _parkings.value = resp.parkings.map { it.toParking() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

