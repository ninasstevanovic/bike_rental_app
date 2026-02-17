package com.example.bikerentalapp.data.repository

import com.example.bikerentalapp.data.model.User

object LocalRepository {

//    private val users = mutableListOf<User>()

    private val users = mutableListOf(User("a","a", "nia", "", "", ""))
    var loggedUser: User? = null

    fun register(user: User): Boolean {
        if (users.any { it.username == user.username }) return false
        users.add(user)
        return true
    }

    fun login(username: String, password: String): Boolean {
        val user = users.find { it.username == username && it.password == password }
        loggedUser = user
        return user != null
    }

    fun logout() {
        loggedUser = null
    }
}
