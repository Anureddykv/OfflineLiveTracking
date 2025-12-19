package com.example.offlinelivetracking.ui

import android.Manifest
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.offlinelivetracking.R
import com.example.offlinelivetracking.repository.LocationRepository
import com.example.offlinelivetracking.service.LocationService
import com.example.offlinelivetracking.worker.SyncWorker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var repository: LocationRepository
    private val LOCATION_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = LocationRepository(this)

        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnStop = findViewById<Button>(R.id.btnStop)

        btnStop.isEnabled = false

        btnStart.setOnClickListener {
            checkPermissionsAndStartService()
        }

        btnStop.setOnClickListener {
            stopService(Intent(this, LocationService::class.java))
            btnStop.isEnabled = false
            btnStart.isEnabled = true
            Toast.makeText(this, "Tracking Stopped", Toast.LENGTH_SHORT).show()
        }

        monitorPendingLogs()
        monitorNetworkStatus()
        schedulePeriodicSync()
        monitorLastLocation()
    }

    private fun checkPermissionsAndStartService() {
        val permissions = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            permissions.add(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val notGranted = permissions.filter {
            ActivityCompat.checkSelfPermission(this, it) != android.content.pm.PackageManager.PERMISSION_GRANTED
        }

        if (notGranted.isEmpty()) {
            startTracking()
        } else {
            ActivityCompat.requestPermissions(
                this,
                notGranted.toTypedArray(),
                LOCATION_REQUEST_CODE
            )
        }
    }

    private fun startTracking() {
        val intent = Intent(this, LocationService::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }

        findViewById<Button>(R.id.btnStart).isEnabled = false
        findViewById<Button>(R.id.btnStop).isEnabled = true
        Toast.makeText(this, "Tracking Started", Toast.LENGTH_SHORT).show()
    }


    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                startTracking()
            } else {
                Toast.makeText(this, "Permissions are required for tracking", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun monitorPendingLogs() {
        lifecycleScope.launch {
            while (true) {
                val count = repository.getPendingCount()
                findViewById<TextView>(R.id.tvPending).text = "Pending Logs: $count"
                delay(3000)
            }
        }
    }

    private fun monitorNetworkStatus() {
        val cm = getSystemService(ConnectivityManager::class.java)
        cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                runOnUiThread {
                    findViewById<TextView>(R.id.tvStatus).text = "Status: Online"
                }
                triggerImmediateSync()
            }

            override fun onLost(network: Network) {
                runOnUiThread {
                    findViewById<TextView>(R.id.tvStatus).text = "Status: Offline"
                }
            }
        })
    }

    private fun triggerImmediateSync() {
        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(SyncWorker.getConstraints())
            .build()
        WorkManager.getInstance(this).enqueue(syncRequest)
    }

    private fun monitorLastLocation() {
        lifecycleScope.launch {
            while (true) {
                val loc = repository.getLastLocation()
                loc?.let {
                    findViewById<TextView>(R.id.tvLat).text = "Lat: ${it.latitude}"
                    findViewById<TextView>(R.id.tvLng).text = "Lng: ${it.longitude}"
                }
                delay(3000)
            }
        }
    }

    private fun schedulePeriodicSync() {
        val workRequest = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
            .setConstraints(SyncWorker.getConstraints())
            .build()
        WorkManager.getInstance(this).enqueue(workRequest)
    }
}
