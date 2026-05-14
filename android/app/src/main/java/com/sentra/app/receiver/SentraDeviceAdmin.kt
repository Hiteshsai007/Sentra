package com.sentra.app.receiver

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.sentra.app.service.TriggerService

/**
 * Device Admin Receiver — the core trigger for Sentra.
 * Android calls onPasswordFailed() each time a wrong lock-screen PIN/password is entered.
 * After the configured threshold (default: 3), we fire the TriggerService.
 */
class SentraDeviceAdmin : DeviceAdminReceiver() {

    companion object {
        private const val TAG = "SentraDeviceAdmin"
        private const val FAIL_THRESHOLD = 1
    }

    override fun onPasswordFailed(context: Context, intent: Intent, userHandle: android.os.UserHandle) {
        super.onPasswordFailed(context, intent, userHandle)

        val dpm = getManager(context)
        val componentName = getWho(context)
        val failCount = dpm.currentFailedPasswordAttempts

        Log.w(TAG, "Password failed — attempt #$failCount")

        if (failCount >= FAIL_THRESHOLD) {
            Log.e(TAG, "Threshold reached ($FAIL_THRESHOLD). Launching TriggerService.")
            val triggerIntent = Intent(context, TriggerService::class.java).apply {
                putExtra(TriggerService.EXTRA_TRIGGER_TYPE, "wrong_password")
                putExtra(TriggerService.EXTRA_FAIL_COUNT, failCount)
            }
            context.startForegroundService(triggerIntent)
        }
    }

    override fun onPasswordSucceeded(context: Context, intent: Intent, userHandle: android.os.UserHandle) {
        super.onPasswordSucceeded(context, intent, userHandle)
        Log.i(TAG, "Password succeeded — owner unlocked device.")
        // Could optionally cancel any in-progress capture here
    }

    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
        Log.i(TAG, "Device admin enabled — Sentra protection active.")
    }

    override fun onDisabled(context: Context, intent: Intent) {
        super.onDisabled(context, intent)
        Log.w(TAG, "Device admin disabled — Sentra protection OFF.")
    }
}
