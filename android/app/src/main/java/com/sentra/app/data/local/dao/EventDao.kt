package com.sentra.app.data.local.dao

import androidx.room.*
import com.sentra.app.data.local.entity.CapturedEventEntity
import com.sentra.app.data.local.entity.CapturedPhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {

    // ── Events ──

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: CapturedEventEntity)

    @Query("SELECT * FROM captured_events WHERE uploaded = 0 ORDER BY created_at ASC")
    suspend fun getPendingEvents(): List<CapturedEventEntity>

    @Query("SELECT * FROM captured_events ORDER BY created_at DESC")
    fun observeAllEvents(): Flow<List<CapturedEventEntity>>

    @Query("UPDATE captured_events SET uploaded = 1, remote_event_id = :remoteId WHERE id = :localId")
    suspend fun markEventUploaded(localId: String, remoteId: String)

    // ── Photos ──

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhoto(photo: CapturedPhotoEntity)

    @Query("SELECT * FROM captured_photos WHERE event_id = :eventId")
    suspend fun getPhotosForEvent(eventId: String): List<CapturedPhotoEntity>

    @Query("SELECT * FROM captured_photos WHERE uploaded = 0 ORDER BY created_at ASC")
    suspend fun getPendingPhotos(): List<CapturedPhotoEntity>

    @Query("UPDATE captured_photos SET uploaded = 1, blob_key = :blobKey WHERE id = :photoId")
    suspend fun markPhotoUploaded(photoId: String, blobKey: String)

    // ── Stats ──

    @Query("SELECT COUNT(*) FROM captured_events")
    fun observeEventCount(): Flow<Int>
}
