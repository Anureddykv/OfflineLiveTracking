package com.example.offlinelivetracking.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.NetworkType
import androidx.work.WorkerParameters
import androidx.work.Constraints
import com.example.offlinelivetracking.repository.LocationRepository

class SyncWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val repository = LocationRepository(context)

    override suspend fun doWork(): Result {
        return try {
            repository.syncLocations("EMP001")
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }


    companion object {
        fun getConstraints(): Constraints {
            return Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        }
    }
}
