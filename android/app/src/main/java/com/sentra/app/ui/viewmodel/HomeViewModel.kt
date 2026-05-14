package com.sentra.app.ui.viewmodel

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentra.app.data.local.dao.EventDao
import com.sentra.app.data.repository.DeviceRepository
import com.sentra.app.service.TriggerService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isArmed: Boolean = false,
    val deviceId: String? = null,
    val contactCount: Int = 0,
    val eventCount: Int = 0
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val deviceRepository: DeviceRepository,
    private val eventDao: EventDao,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Observe device state
        viewModelScope.launch {
            combine(
                deviceRepository.deviceId,
                deviceRepository.isArmed,
                eventDao.observeEventCount()
            ) { deviceId, armed, eventCount ->
                _uiState.value.copy(
                    deviceId = deviceId,
                    isArmed = armed,
                    eventCount = eventCount
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun toggleArmed() {
        viewModelScope.launch {
            val newState = !_uiState.value.isArmed
            deviceRepository.setArmed(newState)
        }
    }

    /**
     * Fire the TriggerService manually for testing.
     * This simulates what happens when 3 wrong passwords are entered.
     */
    fun fireTestAlert() {
        val intent = Intent(context, TriggerService::class.java).apply {
            putExtra(TriggerService.EXTRA_TRIGGER_TYPE, "test_alert")
            putExtra(TriggerService.EXTRA_FAIL_COUNT, 3)
        }
        context.startForegroundService(intent)
    }
}
