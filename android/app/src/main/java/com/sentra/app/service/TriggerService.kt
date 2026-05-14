package com.sentra.app.service

import android.Manifest
import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.IBinder
import android.telephony.SmsManager
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.sentra.app.R
import com.sentra.app.SentraApplication
import com.sentra.app.api.SentraApiService
import com.sentra.app.data.repository.DeviceRepository
import com.sentra.app.data.repository.EventRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

/**
 * TriggerService — the orchestration engine.
 * When fired (by DeviceAdminReceiver), it:
 *   1. Gets current GPS location
 *   2. Creates an alert event on the backend
 *   3. Sends SMS to trusted contacts with Google Maps link
 *   4. Starts continuous LocationTrackingService
 */
@AndroidEntryPoint
class TriggerService : Service() {

    companion object {
        const val EXTRA_TRIGGER_TYPE = "trigger_type"
        const val EXTRA_FAIL_COUNT = "fail_count"
        private const val TAG = "TriggerService"
        private const val NOTIFICATION_ID = 1001
    }

    @Inject lateinit var deviceRepository: DeviceRepository
    @Inject lateinit var eventRepository: EventRepository
    @Inject lateinit var api: SentraApiService

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification())

        val triggerType = intent?.getStringExtra(EXTRA_TRIGGER_TYPE) ?: "unknown"

        scope.launch {
            try {
                executeTriggerSequence(triggerType)
            } catch (e: Exception) {
                Log.e(TAG, "Trigger sequence failed", e)
            } finally {
                // Start continuous tracking
                startLocationTracking()
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private suspend fun executeTriggerSequence(triggerType: String) {
        Log.i(TAG, "▶ Executing trigger sequence: $triggerType")

        // Step 1: Get location
        val location = getCurrentLocation()
        val lat = location?.latitude ?: 0.0
        val lng = location?.longitude ?: 0.0
        val accuracy = location?.accuracy?.toDouble()

        Log.i(TAG, "  📍 Location: $lat, $lng (±${accuracy}m)")

        // Step 2: Get device ID
        val deviceId = deviceRepository.deviceId.firstOrNull()
        if (deviceId == null) {
            Log.e(TAG, "  ❌ No device ID — not registered!")
            return
        }

        // Step 3: Submit event to backend
        var photoBlobKey: String? = null
        val result = eventRepository.createAndUploadEvent(
            deviceId = deviceId,
            triggerType = triggerType,
            lat = lat,
            lng = lng,
            accuracyM = accuracy
        )

        result.onSuccess { eventId ->
            Log.i(TAG, "  ✅ Event created: $eventId")

            // Step 4: Capture front-camera photo silently
            Log.i(TAG, "  📸 Attempting silent camera capture...")
            val cameraCapture = SilentCameraCapture(this@TriggerService)
            val photoFile = cameraCapture.capturePhoto()

            if (photoFile != null && photoFile.exists()) {
                Log.i(TAG, "  📸 Photo saved: ${photoFile.name} (${photoFile.length() / 1024} KB)")

                // Upload to backend
                val uploadResult = eventRepository.uploadPhoto(eventId, photoFile)
                uploadResult.onSuccess { blobKey ->
                    Log.i(TAG, "  ☁️ Photo uploaded: $blobKey")
                    photoBlobKey = blobKey
                }.onFailure { e ->
                    Log.w(TAG, "  ⚠ Photo upload failed (saved locally): ${e.message}")
                }
            } else {
                Log.w(TAG, "  ⚠ Camera capture failed — no photo taken")
            }
        }.onFailure { e ->
            Log.w(TAG, "  ⚠ Event upload failed (queued for retry): ${e.message}")
        }

        // Step 5: Send SMS to trusted contacts (with photo link if available)
        sendSmsToTrustedContacts(deviceId, lat, lng, photoBlobKey)

        Log.i(TAG, "▶ Trigger sequence complete")
    }

    /**
     * Fetch verified trusted contacts from backend and send each an SMS alert.
     * If a photo was captured, includes a link to view the evidence.
     */
    private suspend fun sendSmsToTrustedContacts(deviceId: String, lat: Double, lng: Double, photoBlobKey: String? = null) {
        // Check SMS permission
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "  ⚠ SMS permission not granted — skipping alerts")
            return
        }

        try {
            // Fetch contacts from backend
            val response = api.listContacts(deviceId)
            if (!response.isSuccessful || response.body() == null) {
                Log.w(TAG, "  ⚠ Failed to fetch contacts: ${response.code()}")
                return
            }

            val contacts = response.body()!!.contacts
            val verifiedContacts = contacts.filter { it.verified }

            if (verifiedContacts.isEmpty()) {
                Log.w(TAG, "  ⚠ No verified contacts to alert")
                return
            }

            // Build alert message with Google Maps link + photo evidence link
            val mapsUrl = "https://maps.google.com/?q=$lat,$lng"
            val baseUrl = com.sentra.app.BuildConfig.API_BASE_URL.removeSuffix("/v1")
            val photoLine = if (photoBlobKey != null) {
                "\n📸 Photo evidence: $baseUrl/v1/photos/$photoBlobKey"
            } else ""

            val message = "🚨 SENTRA ALERT: Suspicious activity detected on your device! " +
                    "Multiple failed unlock attempts." +
                    "\n📍 Location: $mapsUrl" +
                    photoLine

            val smsManager = getSystemService(SmsManager::class.java)

            for (contact in verifiedContacts) {
                try {
                    // Split long messages into parts
                    val parts = smsManager.divideMessage(message)
                    smsManager.sendMultipartTextMessage(
                        contact.phoneE164,  // destination
                        null,               // service center
                        parts,              // message parts
                        null,               // sent intents
                        null                // delivery intents
                    )
                    Log.i(TAG, "  📱 SMS sent to ${contact.phoneE164}")
                } catch (e: Exception) {
                    Log.e(TAG, "  ❌ Failed to send SMS to ${contact.phoneE164}", e)
                }
            }

            Log.i(TAG, "  ✅ Alerted ${verifiedContacts.size} contacts via SMS")
        } catch (e: Exception) {
            Log.e(TAG, "  ❌ SMS alert failed", e)
        }
    }

    private suspend fun getCurrentLocation(): Location? {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Location permission not granted")
            return null
        }

        return try {
            val cts = CancellationTokenSource()
            val task = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cts.token
            )

            // Suspend until we get a result (with timeout)
            withTimeout(10_000) {
                suspendCancellableCoroutine { continuation ->
                    task.addOnSuccessListener { location ->
                        continuation.resumeWith(Result.success(location))
                    }.addOnFailureListener { e ->
                        continuation.resumeWith(Result.success(null))
                    }
                    continuation.invokeOnCancellation { cts.cancel() }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get location", e)
            null
        }
    }

    private fun startLocationTracking() {
        val intent = Intent(this, LocationTrackingService::class.java)
        startForegroundService(intent)
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, SentraApplication.CHANNEL_SILENT)
            .setContentTitle("Sentra")
            .setContentText("Processing security event...")
            .setSmallIcon(R.drawable.ic_shield)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
