package com.example.bikerentalapp.data.remote

object Session {
    var token: String? = null
    fun authHeader(): String = "Bearer ${token.orEmpty()}"
    fun usernameOrNull(): String? {
        val t = token ?: return null
        return if (t.startsWith("USER:")) t.removePrefix("USER:") else null
    }

    fun isLoggedIn(): Boolean = !token.isNullOrBlank()
    fun clear() {
        token = null
    }
}
