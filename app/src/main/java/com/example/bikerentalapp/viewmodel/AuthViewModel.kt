package com.example.bikerentalapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bikerentalapp.data.remote.ApiClient
import com.example.bikerentalapp.data.remote.LoginReq
import com.example.bikerentalapp.data.remote.RegisterReq
import com.example.bikerentalapp.data.remote.Session
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun clearError() {
        _errorMessage.value = null
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val resp = ApiClient.api.login(LoginReq(username, password))
                if (resp.ok == true && !resp.token.isNullOrBlank()) {
                    Session.token = resp.token
                    _isLoggedIn.value = true
                } else {
                    _isLoggedIn.value = false
                    _errorMessage.value = resp.message ?: "Invalid credentials"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _isLoggedIn.value = false
                _errorMessage.value = e.message ?: "Network error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun register(
        username: String,
        password: String,
        firstName: String,
        lastName: String,
        phone: String,
        email: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                ApiClient.api.register(RegisterReq(username, password, firstName, lastName, phone, email))
                onResult(true, null)
            } catch (e: Exception) {
                e.printStackTrace()
                val msg = e.message ?: "Register failed"
                _errorMessage.value = msg
                onResult(false, msg)
            } finally {
                _isLoading.value = false
            }
        }
    }


    fun logout() {
        Session.clear()
        _isLoggedIn.value = false
    }

}

