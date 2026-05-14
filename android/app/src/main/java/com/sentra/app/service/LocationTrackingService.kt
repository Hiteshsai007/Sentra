package com.sentra.app.service

import android.Manifest
import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.sentra.app.R
import com.sentra.app.SentraApplication
import com.sentra.app.data.repository.DeviceRepository
import com.sentra.app.data.repository.LocationRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * Continuous location tracking service.
 * Posts GPS pings to the backend every 5 minutes after a theft trigger.
 */
@AndroidEntryPoint
class LocationTrackingService : Service() {

    companion object {
        private const val TAG = "LocationTracking"
        private const val NOTIFICATION_ID = 1002
        private const val INTERVAL_MS = 5 * 60 * 1000L  // 5 minutes
        private const val FASTEST_INTERVAL_MS = 2 * 60 * 1000L // 2 minutes
    }

    @Inject lateinit var deviceRepository: DeviceRepository
    @Inject lateinit var locationRepository: LocationRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    scope.launch {
                        sendLocationPing(location.latitude, location.longitude, location.accuracy.toDouble())
                    }
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification())
        startLocationUpdates()
        return START_STICKY // Restart if killed
    }

    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e(TAG, "Location permission not granted — stopping.")
            stopSelf()
            return
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, INTERVAL_MS)
            .setMinUpdateIntervalMillis(FASTEST_INTERVAL_MS)
            .setWaitForAccurateLocation(true)
            .build()

        fusedLocationClient.requestLocationUpdates(
            request,
            locationCallback,
            Looper.getMainLooper()
        )

        Log.i(TAG, "📡 Location tracking started (interval: ${INTERVAL_MS / 1000}s)")
    }

    private suspend fun sendLocationPing(lat: Double, lng: Double, accuracyM: Double) {
        val deviceId = deviceRepository.deviceId.firstOrNull() ?: return

        locationRepository.sendPing(
            deviceId = deviceId,
            lat = lat,
            lng = lng,
            accuracyM = accuracyM
        ).onSuccess {
            Log.d(TAG, "📍 Ping sent: $lat, $lng")
        }.onFailure { e ->
            Log.w(TAG, "⚠ Ping failed: ${e.message}")
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, SentraApplication.CHANNEL_SILENT)
            .setContentTitle("Sentra Protection")
            .setContentText("Tracking device location...")
            .setSmallIcon(R.drawable.ic_shield)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
        scope.cancel()
        super.onDestroy()
    }
}
