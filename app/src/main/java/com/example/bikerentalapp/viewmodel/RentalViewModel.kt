package com.example.bikerentalapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bikerentalapp.data.model.Parking
import com.example.bikerentalapp.data.model.Rental
import com.example.bikerentalapp.data.repository.BikeRepository
import com.example.bikerentalapp.data.repository.RentalRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed class UiEvent {
    data class Message(val text: String) : UiEvent()
}

class RentalViewModel : ViewModel() {

    private val _activeRental = MutableStateFlow<Rental?>(null)
    val activeRental: StateFlow<Rental?> = _activeRental

    private val _startError = MutableStateFlow<String?>(null)
    val startError: StateFlow<String?> = _startError

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun startRentalFromQr(bikeId: String): Boolean {
        _startError.value = null

        val bike = BikeRepository.getBikeById(bikeId)
        if (bike == null) {
            _startError.value = "Bicikl sa ID=$bikeId ne postoji."
            return false
        }

        if (!bike.isAvailable) { // ili bike.status != AVAILABLE
            _startError.value = "Bicikl nije dostupan za iznajmljivanje."
            return false
        }

        val rental = Rental(
            bikeId = bikeId,
            startTime = System.currentTimeMillis(),
            pricePerHour = bike.pricePerHour
        )

        RentalRepository.startRental(rental)
        BikeRepository.markInUse(bikeId)

        _activeRental.value = rental
        viewModelScope.launch {
            _events.send(UiEvent.Message("Rental started successfully (Bike: $bikeId)"))
        }
        return true;
    }

    fun endRental(returnedParking: Parking, photoUri: String?) : Boolean {
        val rental = _activeRental.value ?: run {
            _startError.value = "Nema aktivnog iznajmljivanja."
            return false
        }

        if (photoUri.isNullOrBlank()) {
            _startError.value = "Moraš da slikaš bicikl pri vraćanju."
            return false
        }

        val end = System.currentTimeMillis()
        val durationMs = end - rental.startTime
        val hours = durationMs / 3600000.0
        val total = hours * rental.pricePerHour

        rental.endTime = end
        rental.imageUri = photoUri
        rental.returnedParkingId = returnedParking.id
        rental.totalPrice = total

        RentalRepository.endRental(rental)

        BikeRepository.returnBikeToParking(
            bikeId = rental.bikeId,
            parkingLat = returnedParking.latitude,
            parkingLon = returnedParking.longitude
        )

        _activeRental.value = null
        viewModelScope.launch {
            _events.send(UiEvent.Message("Rental finished successfully"))
        }
        return true
    }


}
