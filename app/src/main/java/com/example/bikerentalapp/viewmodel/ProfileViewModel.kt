package com.example.bikerentalapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bikerentalapp.data.remote.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val _profile = MutableStateFlow<MeResp?>(null)
    val profile: StateFlow<MeResp?> = _profile

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun load() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                _profile.value = ApiClient.api.me(Session.authHeader())
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = e.message ?: "Failed to load profile"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun save(
        firstName: String,
        lastName: String,
        phone: String,
        email: String,
        newPassword: String?,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                ApiClient.api.updateMe(
                    Session.authHeader(),
                    UpdateMeReq(
                        firstName = firstName,
                        lastName = lastName,
                        phone = phone,
                        email = email,
                        password = newPassword?.takeIf { it.isNotBlank() }
                    )
                )
                load()
                onResult(true, null)
            } catch (e: Exception) {
                e.printStackTrace()
                val msg = e.message ?: "Failed to save"
                _error.value = msg
                onResult(false, msg)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
