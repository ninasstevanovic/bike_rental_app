package com.example.bikerentalapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.bikerentalapp.data.model.User
import com.example.bikerentalapp.data.repository.LocalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    fun login(username: String, password: String) {
        _isLoggedIn.value = LocalRepository.login(username, password)
    }

    fun register(
        username: String,
        password: String,
        firstName: String,
        lastName: String,
        phone: String,
        email: String
    ): Boolean {
        return LocalRepository.register(
            User(username, password, firstName, lastName, phone, email)
        )
    }

    fun logout() {
        LocalRepository.logout()
        _isLoggedIn.value = false
    }
}

