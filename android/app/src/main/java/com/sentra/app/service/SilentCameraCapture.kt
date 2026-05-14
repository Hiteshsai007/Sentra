package com.sentra.app.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeout
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Silent front-camera capture using CameraX.
 * Takes a photo without any on-screen preview — designed for anti-theft evidence.
 * Uses the FRONT camera to capture the face of whoever is holding the device.
 */
class SilentCameraCapture(private val context: Context) {

    companion object {
        private const val TAG = "SilentCameraCapture"
        private const val CAPTURE_TIMEOUT_MS = 15_000L
    }

    /**
     * Capture a photo from the front camera silently.
     * Returns the File of the saved JPEG, or null on failure.
     */
    suspend fun capturePhoto(): File? {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Camera permission not granted")
            return null
        }

        return try {
            withTimeout(CAPTURE_TIMEOUT_MS) {
                doCapture()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Silent capture failed", e)
            null
        }
    }

    private suspend fun doCapture(): File? = suspendCancellableCoroutine { continuation ->
        val mainExecutor = ContextCompat.getMainExecutor(context)

        mainExecutor.execute {
            try {
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

                cameraProviderFuture.addListener({
                    try {
                        val cameraProvider = cameraProviderFuture.get()

                        // Create a service-scoped lifecycle owner
                        val lifecycleOwner = ServiceLifecycleOwner()
                        lifecycleOwner.start()

                        // Configure image capture (front camera, no preview needed)
                        val imageCapture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()

                        val cameraSelector = CameraSelector.Builder()
                            .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                            .build()

                        // Bind to lifecycle
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            imageCapture
                        )

                        // Wait a moment for camera to warm up, then capture
                        mainExecutor.execute {
                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                takePhoto(imageCapture, cameraProvider, lifecycleOwner) { file ->
                                    if (continuation.isActive) {
                                        continuation.resume(file)
                                    }
                                }
                            }, 1500) // 1.5s warm-up delay
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Camera setup failed", e)
                        if (continuation.isActive) continuation.resume(null)
                    }
                }, mainExecutor)
            } catch (e: Exception) {
                Log.e(TAG, "Camera provider failed", e)
                if (continuation.isActive) continuation.resume(null)
            }
        }
    }

    private fun takePhoto(
        imageCapture: ImageCapture,
        cameraProvider: ProcessCameraProvider,
        lifecycleOwner: ServiceLifecycleOwner,
        onResult: (File?) -> Unit
    ) {
        // Create output file
        val photoDir = File(context.filesDir, "evidence")
        photoDir.mkdirs()
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val photoFile = File(photoDir, "sentra_${timestamp}.jpg")

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    Log.i(TAG, "📸 Photo captured: ${photoFile.absolutePath} (${photoFile.length() / 1024} KB)")
                    cleanup(cameraProvider, lifecycleOwner)
                    onResult(photoFile)
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e(TAG, "❌ Photo capture failed", exception)
                    cleanup(cameraProvider, lifecycleOwner)
                    onResult(null)
                }
            }
        )
    }

    private fun cleanup(cameraProvider: ProcessCameraProvider, lifecycleOwner: ServiceLifecycleOwner) {
        try {
            cameraProvider.unbindAll()
            lifecycleOwner.stop()
        } catch (e: Exception) {
            Log.w(TAG, "Cleanup error", e)
        }
    }

    /**
     * A minimal LifecycleOwner for use in a Service context.
     * CameraX requires a LifecycleOwner — this provides one without an Activity.
     */
    private class ServiceLifecycleOwner : LifecycleOwner {
        private val registry = LifecycleRegistry(this)

        override val lifecycle: Lifecycle
            get() = registry

        fun start() {
            registry.currentState = Lifecycle.State.STARTED
        }

        fun stop() {
            registry.currentState = Lifecycle.State.DESTROYED
        }
    }
}
