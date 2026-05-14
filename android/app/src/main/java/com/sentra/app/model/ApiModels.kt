package com.sentra.app.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// ── Device Registration ──

@Serializable
data class DeviceRegisterRequest(
    val oem: String,
    @SerialName("android_version") val androidVersion: Int
)

@Serializable
data class DeviceRegisterResponse(
    @SerialName("device_id") val deviceId: String,
    val armed: Boolean
)

// ── Alert Events ──

@Serializable
data class EventCreateRequest(
    @SerialName("trigger_type") val triggerType: String,
    @SerialName("triggered_at") val triggeredAt: String,
    val lat: Double,
    val lng: Double,
    @SerialName("accuracy_m") val accuracyM: Double? = null,
    @SerialName("location_source") val locationSource: String? = "gps"
)

@Serializable
data class EventCreateResponse(
    @SerialName("event_id") val eventId: String,
    @SerialName("dashboard_urls") val dashboardUrls: List<String>
)

// ── Photo Upload ──

@Serializable
data class PhotoUploadResponse(
    @SerialName("blob_key") val blobKey: String
)

// ── Location Pings ──

@Serializable
data class LocationPingRequest(
    val lat: Double,
    val lng: Double,
    @SerialName("accuracy_m") val accuracyM: Double? = null,
    val source: String? = "gps",
    @SerialName("battery_pct") val batteryPct: Int? = null,
    val connectivity: String? = null
)

@Serializable
data class LocationPingResponse(
    @SerialName("ping_id") val pingId: String,
    @SerialName("recorded_at") val recordedAt: String
)

// ── Trusted Contacts ──

@Serializable
data class AddContactRequest(
    @SerialName("device_id") val deviceId: String,
    @SerialName("phone_e164") val phoneE164: String
)

@Serializable
data class AddContactResponse(
    @SerialName("contact_id") val contactId: String,
    val otp: String
)

@Serializable
data class VerifyContactRequest(
    @SerialName("contact_id") val contactId: String,
    val otp: String
)

@Serializable
data class VerifyContactResponse(
    val status: String,
    @SerialName("contact_id") val contactId: String
)

@Serializable
data class ContactListResponse(
    val contacts: List<ContactResponse>
)

@Serializable
data class ContactResponse(
    @SerialName("contact_id") val contactId: String,
    @SerialName("phone_e164") val phoneE164: String,
    val verified: Boolean,
    @SerialName("verified_at") val verifiedAt: String? = null
)
