package com.sentra.app.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.sentra.app.data.repository.DeviceRepository
import com.sentra.app.data.repository.EventRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.firstOrNull
import java.util.concurrent.TimeUnit

/**
 * WorkManager worker that retries uploading any events/photos
 * that failed to reach the backend (offline-first resilience).
 */
@HiltWorker
class UploadRetryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val eventRepository: EventRepository,
    private val deviceRepository: DeviceRepository
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "UploadRetryWorker"
        private const val UNIQUE_WORK_NAME = "sentra_upload_retry"

        /**
         * Schedule periodic retry every 15 minutes with network constraint.
         */
        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<UploadRetryWorker>(
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    WorkRequest.MIN_BACKOFF_MILLIS,
                    TimeUnit.MILLISECONDS
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )

            Log.i(TAG, "Upload retry worker scheduled")
        }
    }

    override suspend fun doWork(): Result {
        Log.i(TAG, "Running upload retry...")

        val deviceId = deviceRepository.deviceId.firstOrNull()
        if (deviceId == null) {
            Log.w(TAG, "No device ID — skipping retry")
            return Result.retry()
        }

        return try {
            eventRepository.retryPendingUploads(deviceId)
            Log.i(TAG, "Upload retry complete")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Upload retry failed", e)
            Result.retry()
        }
    }
}
