package com.example.bikerentalapp.data.model

data class ProblemReport(
    val id: String,
    val bikeId: String,
    val description: String,
    val imageUri: String?,
    val createdAt: Long = System.currentTimeMillis()
)

