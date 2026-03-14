package com.example.bikerentalapp.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bikerentalapp.data.model.Parking
import com.example.bikerentalapp.data.model.Rental
import com.example.bikerentalapp.data.remote.ApiClient
import com.example.bikerentalapp.data.remote.EndRentalReq
import com.example.bikerentalapp.data.remote.Session
import com.example.bikerentalapp.data.remote.StartRentalReq
import com.example.bikerentalapp.data.remote.toRental
import com.example.bikerentalapp.utils.uriToBase64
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

    fun startRentalFromQr(bikeId: String, onResult: (Boolean, String?) -> Unit) {
        _startError.value = null

        viewModelScope.launch {
            try {
                val dto = ApiClient.api.startRental(
                    Session.authHeader(),
                    StartRentalReq(
                        bikeId = bikeId
                    )
                )

                _activeRental.value = dto.toRental().copy(rentalId = dto.id)

                _events.send(UiEvent.Message("Rental started successfully (Bike: $bikeId)"))
                onResult(true, null)
            } catch (e: Exception) {
                e.printStackTrace()
                val msg = e.message ?: "Cannot start rental."
                _startError.value = msg
                onResult(false, msg)
            }
        }
    }

    fun endRental(
        returnedParking: Parking,
        photoUri: String,
        context: Context,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val rental = _activeRental.value ?: run { onResult(false); return@launch }
                val rentalId = rental.rentalId ?: run { onResult(false); return@launch }

                val base64 = uriToBase64(context, Uri.parse(photoUri))
                val offset = 0.00003
                ApiClient.api.endRental(
                    Session.authHeader(),
                    EndRentalReq(
                        rentalId = rentalId,
                        parkingId = returnedParking.id,
                        parkingLat = returnedParking.latitude + offset,
                        parkingLon = returnedParking.longitude + offset,
                        returnPhotoBase64 = base64
                    )
                )

                _activeRental.value = null
                _events.send(UiEvent.Message("Rental finished successfully"))
                onResult(true)
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false)
            }
        }
    }


}
