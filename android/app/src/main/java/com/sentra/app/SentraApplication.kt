package com.sentra.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SentraApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        // Alert channel — high priority for active theft events
        val alertChannel = NotificationChannel(
            CHANNEL_ALERT,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Active theft alert notifications"
            setShowBadge(true)
        }

        // Silent channel — for background services
        val silentChannel = NotificationChannel(
            CHANNEL_SILENT,
            getString(R.string.notification_channel_silent),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Background protection service"
            setShowBadge(false)
        }

        manager.createNotificationChannels(listOf(alertChannel, silentChannel))
    }

    companion object {
        const val CHANNEL_ALERT = "sentra_alert"
        const val CHANNEL_SILENT = "sentra_silent"
    }
}
