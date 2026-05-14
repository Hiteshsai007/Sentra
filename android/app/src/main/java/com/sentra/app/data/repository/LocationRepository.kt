package com.sentra.app.data.repository

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.sentra.app.api.SentraApiService
import com.sentra.app.model.LocationPingRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationRepository @Inject constructor(
    private val api: SentraApiService,
    @ApplicationContext private val context: Context
) {
    /**
     * Send a location ping to the backend with device telemetry.
     */
    suspend fun sendPing(
        deviceId: String,
        lat: Double,
        lng: Double,
        accuracyM: Double? = null,
        source: String = "gps"
    ): Result<Unit> {
        return try {
            val request = LocationPingRequest(
                lat = lat,
                lng = lng,
                accuracyM = accuracyM,
                source = source,
                batteryPct = getBatteryLevel(),
                connectivity = getConnectivityType()
            )

            val response = api.sendLocationPing(deviceId, request)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Ping failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun getBatteryLevel(): Int? {
        return try {
            val batteryStatus = context.registerReceiver(
                null,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            )
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (level >= 0 && scale > 0) (level * 100 / scale) else null
        } catch (_: Exception) { null }
    }

    private fun getConnectivityType(): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return "none"
            val caps = cm.getNetworkCapabilities(network) ?: return "none"
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
                else -> "other"
            }
        } catch (_: Exception) { "unknown" }
    }
}
