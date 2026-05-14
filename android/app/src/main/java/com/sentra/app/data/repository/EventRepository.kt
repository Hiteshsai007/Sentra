package com.sentra.app.data.repository

import com.sentra.app.api.SentraApiService
import com.sentra.app.data.local.dao.EventDao
import com.sentra.app.data.local.entity.CapturedEventEntity
import com.sentra.app.data.local.entity.CapturedPhotoEntity
import com.sentra.app.model.EventCreateRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EventRepository @Inject constructor(
    private val api: SentraApiService,
    private val eventDao: EventDao
) {
    /**
     * Create a local event record and attempt to upload to backend.
     * If upload fails, the event is queued for retry by WorkManager.
     */
    suspend fun createAndUploadEvent(
        deviceId: String,
        triggerType: String,
        lat: Double,
        lng: Double,
        accuracyM: Double? = null
    ): Result<String> {
        val localId = UUID.randomUUID().toString().replace("-", "")
        val now = System.currentTimeMillis()

        // Save locally first (offline-first)
        val entity = CapturedEventEntity(
            id = localId,
            triggerType = triggerType,
            triggeredAt = now,
            lat = lat,
            lng = lng,
            accuracyM = accuracyM
        )
        eventDao.insertEvent(entity)

        // Attempt remote upload
        return try {
            val isoTime = DateTimeFormatter.ISO_INSTANT
                .format(Instant.ofEpochMilli(now).atOffset(ZoneOffset.UTC))

            val request = EventCreateRequest(
                triggerType = triggerType,
                triggeredAt = isoTime,
                lat = lat,
                lng = lng,
                accuracyM = accuracyM,
                locationSource = "gps"
            )

            val response = api.submitEvent(deviceId, request)
            if (response.isSuccessful && response.body() != null) {
                val remoteId = response.body()!!.eventId
                eventDao.markEventUploaded(localId, remoteId)
                Result.success(remoteId)
            } else {
                Result.failure(Exception("Upload failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            // Event is already saved locally — WorkManager will retry
            Result.failure(e)
        }
    }

    /**
     * Upload a captured photo for a given event.
     */
    suspend fun uploadPhoto(eventId: String, photoFile: File): Result<String> {
        val photoId = UUID.randomUUID().toString().replace("-", "")

        // Save local record
        eventDao.insertPhoto(
            CapturedPhotoEntity(
                id = photoId,
                eventId = eventId,
                filePath = photoFile.absolutePath
            )
        )

        return try {
            val requestBody = photoFile.asRequestBody("image/jpeg".toMediaType())
            val part = MultipartBody.Part.createFormData("photo", photoFile.name, requestBody)

            val response = api.uploadPhoto(eventId, part)
            if (response.isSuccessful && response.body() != null) {
                val blobKey = response.body()!!.blobKey
                eventDao.markPhotoUploaded(photoId, blobKey)
                Result.success(blobKey)
            } else {
                Result.failure(Exception("Photo upload failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Retry uploading all pending events (called by WorkManager).
     */
    suspend fun retryPendingUploads(deviceId: String) {
        val pendingEvents = eventDao.getPendingEvents()
        for (event in pendingEvents) {
            createAndUploadEvent(
                deviceId = deviceId,
                triggerType = event.triggerType,
                lat = event.lat,
                lng = event.lng,
                accuracyM = event.accuracyM
            )
        }
    }
}
