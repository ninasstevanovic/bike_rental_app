package com.example.bikerentalapp.data.remote

data class LoginReq(val username: String, val password: String)
data class LoginResp(val ok: Boolean, val role: String?, val token: String?, val message: String?)

data class RegisterReq(
    val username: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String
)
data class MeResp(
    val username: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String
)

data class UpdateMeReq(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val password: String? = null
)

data class OkResp(val ok: Boolean, val message: String? = null)

data class MapResp(val bikes: List<BikeDto>, val parkings: List<ParkingDto>)

data class BikeDto(
    val id: String,
    val latitude: Double,
    val longitude: Double,
    val pricePerHour: Double,
    val type: String,
    val status: String // "AVAILABLE", "IN_USE", ...
)

data class ParkingDto(val id: String, val latitude: Double, val longitude: Double)

data class StartRentalReq(val bikeId: String)

data class RentalDto(
    val id: String,
    val bikeId: String,
    val username: String,
    val startTime: Long,
    val pricePerHour: Double,
    val endTime: Long?,
    val returnPhotoPath: String?,
    val totalPrice: Double?,
    val parkingId: String? = null
)

data class EndRentalReq(
    val rentalId: String,
    val parkingId: String? = null,
    val parkingLat: Double? = null,
    val parkingLon: Double? = null,
    val returnPhotoBase64: String
)

data class ProblemReq(
    val bikeId: String,
    val description: String,
    val photoBase64: String? = null
)

data class ProblemDto(
    val id: String,
    val bikeId: String,
    val username: String,
    val description: String,
    val createdAt: Long,
    val photoPath: String?,
    val status: String
)
