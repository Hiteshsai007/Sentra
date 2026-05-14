package com.sentra.app.data.repository

import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sentra.app.api.SentraApiService
import com.sentra.app.model.DeviceRegisterRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeviceRepository @Inject constructor(
    private val api: SentraApiService,
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val KEY_DEVICE_ID = stringPreferencesKey("device_id")
        private val KEY_ARMED = booleanPreferencesKey("armed")
        private val KEY_REGISTERED = booleanPreferencesKey("registered")
    }

    val deviceId: Flow<String?> = dataStore.data.map { it[KEY_DEVICE_ID] }
    val isArmed: Flow<Boolean> = dataStore.data.map { it[KEY_ARMED] ?: false }
    val isRegistered: Flow<Boolean> = dataStore.data.map { it[KEY_REGISTERED] ?: false }

    /**
     * Register this device with the Sentra backend.
     * Stores the returned device_id locally in DataStore.
     */
    suspend fun registerDevice(): Result<String> {
        return try {
            val request = DeviceRegisterRequest(
                oem = Build.MANUFACTURER,
                androidVersion = Build.VERSION.SDK_INT
            )
            val response = api.registerDevice(request)

            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                dataStore.edit { prefs ->
                    prefs[KEY_DEVICE_ID] = body.deviceId
                    prefs[KEY_ARMED] = body.armed
                    prefs[KEY_REGISTERED] = true
                }
                Result.success(body.deviceId)
            } else {
                Result.failure(Exception("Registration failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setArmed(armed: Boolean) {
        dataStore.edit { it[KEY_ARMED] = armed }
    }

    suspend fun getDeviceIdSync(): String? {
        var id: String? = null
        dataStore.data.collect { id = it[KEY_DEVICE_ID]; return@collect }
        return id
    }
}
