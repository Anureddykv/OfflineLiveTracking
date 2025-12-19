package com.example.offlinelivetracking.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LocationPayload(
    val employeeId: String,
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float,
    val timestamp: Long,
    val speed: Float?
)

interface ApiService {
    @POST("locations")
    suspend fun sendLocation(@Body payload: LocationPayload): Response<Unit>

    @POST("sync-locations")
    suspend fun uploadLocations(@Body payloads: List<LocationPayload>): Response<Unit>
}
