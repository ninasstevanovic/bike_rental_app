package com.example.bikerentalapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bikerentalapp.data.model.Rental
import com.example.bikerentalapp.data.remote.ApiClient
import com.example.bikerentalapp.data.remote.Session
import com.example.bikerentalapp.data.remote.toRental
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HistoryViewModel : ViewModel() {
    private val _rentals = MutableStateFlow<List<Rental>>(emptyList())
    val rentals: StateFlow<List<Rental>> = _rentals

    fun refresh() {
        viewModelScope.launch {
            try {
                val dtos = ApiClient.api.rentalHistory(Session.authHeader())
                _rentals.value = dtos.map { it.toRental().copy(rentalId = it.id) }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}
