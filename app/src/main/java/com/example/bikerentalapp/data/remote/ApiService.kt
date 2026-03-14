package com.example.bikerentalapp.data.remote

import retrofit2.http.*

interface ApiService {

    @POST("/auth/login")
    suspend fun login(@Body req: LoginReq): LoginResp

    @POST("/auth/register")
    suspend fun register(@Body req: RegisterReq): Map<String, Any>

    @GET("/me")
    suspend fun me(@Header("Authorization") auth: String): MeResp

    @PUT("/me")
    suspend fun updateMe(
        @Header("Authorization") auth: String,
        @Body req: UpdateMeReq
    ): OkResp

    @GET("/map")
    suspend fun map(@Header("Authorization") auth: String): MapResp

    @POST("/rentals/start")
    suspend fun startRental(@Header("Authorization") auth: String, @Body req: StartRentalReq): RentalDto

    @GET("/rentals/active")
    suspend fun activeRental(
        @Header("Authorization") auth: String,
        @Query("username") username: String
    ): RentalDto

    @GET("/rentals/history")
    suspend fun rentalHistory(
        @Header("Authorization") auth: String
    ): List<RentalDto>

    @POST("/rentals/end")
    suspend fun endRental(@Header("Authorization") auth: String, @Body req: EndRentalReq): RentalDto

    @POST("/problems")
    suspend fun reportProblem(@Header("Authorization") auth: String, @Body req: ProblemReq): ProblemDto
}
