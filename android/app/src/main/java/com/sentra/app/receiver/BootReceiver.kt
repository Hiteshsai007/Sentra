package com.sentra.app.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.sentra.app.service.LocationTrackingService

/**
 * Re-arms Sentra after a device reboot.
 * Starts the silent location tracking service if the device was armed before reboot.
 */
class BootReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "SentraBootReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        Log.i(TAG, "Device booted — re-arming Sentra.")

        // Check if Sentra was armed (quick shared pref check, DataStore is async)
        val prefs = context.getSharedPreferences("sentra_quick", Context.MODE_PRIVATE)
        val wasArmed = prefs.getBoolean("armed", false)

        if (wasArmed) {
            Log.i(TAG, "Sentra was armed before reboot. Restarting location service.")
            val serviceIntent = Intent(context, LocationTrackingService::class.java)
            context.startForegroundService(serviceIntent)
        }
    }
}
