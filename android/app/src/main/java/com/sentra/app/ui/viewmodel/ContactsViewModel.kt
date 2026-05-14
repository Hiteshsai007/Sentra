package com.sentra.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentra.app.api.SentraApiService
import com.sentra.app.data.repository.DeviceRepository
import com.sentra.app.model.AddContactRequest
import com.sentra.app.model.ContactResponse
import com.sentra.app.model.VerifyContactRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ContactsUiState(
    val contacts: List<ContactResponse> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ContactsViewModel @Inject constructor(
    private val api: SentraApiService,
    private val deviceRepository: DeviceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactsUiState())
    val uiState: StateFlow<ContactsUiState> = _uiState.asStateFlow()

    init {
        loadContacts()
    }

    private fun loadContacts() {
        viewModelScope.launch {
            val deviceId = deviceRepository.deviceId.firstOrNull() ?: return@launch
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val response = api.listContacts(deviceId)
                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        contacts = response.body()?.contacts ?: emptyList(),
                        isLoading = false,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to load contacts"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun addContact(phone: String, onSuccess: (String, String) -> Unit) {
        viewModelScope.launch {
            val deviceId = deviceRepository.deviceId.firstOrNull() ?: return@launch
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val response = api.addContact(
                    AddContactRequest(deviceId = deviceId, phoneE164 = phone)
                )
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    onSuccess(body.contactId, body.otp)
                    loadContacts()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to add contact"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun verifyContact(contactId: String, otp: String) {
        viewModelScope.launch {
            try {
                val response = api.verifyContact(
                    VerifyContactRequest(contactId = contactId, otp = otp)
                )
                if (response.isSuccessful) {
                    loadContacts()
                } else {
                    _uiState.value = _uiState.value.copy(error = "Invalid OTP")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }

    fun removeContact(contactId: String) {
        viewModelScope.launch {
            try {
                api.removeContact(contactId)
                loadContacts()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            }
        }
    }
}
