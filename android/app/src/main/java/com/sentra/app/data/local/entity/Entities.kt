package com.sentra.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local record of a captured theft event.
 * Persisted even if the network upload fails — WorkManager retries from this.
 */
@Entity(tableName = "captured_events")
data class CapturedEventEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "trigger_type")
    val triggerType: String,

    @ColumnInfo(name = "triggered_at")
    val triggeredAt: Long, // epoch millis

    val lat: Double,
    val lng: Double,

    @ColumnInfo(name = "accuracy_m")
    val accuracyM: Double? = null,

    @ColumnInfo(name = "remote_event_id")
    val remoteEventId: String? = null, // null until backend confirms

    @ColumnInfo(name = "uploaded")
    val uploaded: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Local record of a captured photo (front camera selfie).
 * Linked to a CapturedEventEntity.
 */
@Entity(tableName = "captured_photos")
data class CapturedPhotoEntity(
    @PrimaryKey
    val id: String,

    @ColumnInfo(name = "event_id")
    val eventId: String,

    @ColumnInfo(name = "file_path")
    val filePath: String, // local encrypted file path

    @ColumnInfo(name = "blob_key")
    val blobKey: String? = null, // null until uploaded

    @ColumnInfo(name = "uploaded")
    val uploaded: Boolean = false,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
