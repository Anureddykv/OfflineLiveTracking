package com.example.offlinelivetracking.repository

import android.content.Context
import com.example.offlinelivetracking.data.local.AppDatabase
import com.example.offlinelivetracking.data.local.LocationEntity
import com.example.offlinelivetracking.data.remote.LocationPayload
import com.example.offlinelivetracking.data.remote.RetrofitClient

class LocationRepository(context: Context) {

    private val dao =
        AppDatabase.getInstance(context).locationDao()

    suspend fun saveLocation(location: LocationEntity) {
        dao.insert(location)
    }

    suspend fun getPendingCount(): Int {
        return dao.getPendingCount()
    }

    suspend fun getLastLocation(): LocationEntity? {
        return dao.getLastLocation()
    }
    suspend fun syncLocations(employeeId: String) {
        val unsynced = dao.getUnsyncedLocations()
        if (unsynced.isEmpty()) return

        try {
            val payloads = unsynced.map {
                LocationPayload(
                    employeeId = employeeId,
                    latitude = it.latitude,
                    longitude = it.longitude,
                    accuracy = it.accuracy,
                    timestamp = it.timestamp,
                    speed = it.speed
                )
            }
            val response = RetrofitClient.apiService.uploadLocations(payloads)

            if (response.isSuccessful) {
                val ids = unsynced.map { it.id }
                dao.markAsSynced(ids)
            }else{
                throw Exception("Sync failed with code: ${response.code()}")
            }
        } catch (e: Exception) {

        }
    }
}
