package com.sentra.app.api

import com.sentra.app.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface SentraApiService {

    // ── Device Registration ──
    @POST("devices/register")
    suspend fun registerDevice(
        @Body request: DeviceRegisterRequest
    ): Response<DeviceRegisterResponse>

    // ── Alert Events ──
    @POST("devices/{deviceId}/events")
    suspend fun submitEvent(
        @Path("deviceId") deviceId: String,
        @Body request: EventCreateRequest
    ): Response<EventCreateResponse>

    // ── Photo Upload ──
    @Multipart
    @POST("events/{eventId}/photos")
    suspend fun uploadPhoto(
        @Path("eventId") eventId: String,
        @Part photo: MultipartBody.Part
    ): Response<PhotoUploadResponse>

    // ── Location Pings ──
    @POST("devices/{deviceId}/location")
    suspend fun sendLocationPing(
        @Path("deviceId") deviceId: String,
        @Body request: LocationPingRequest
    ): Response<LocationPingResponse>

    // ── Trusted Contacts ──
    @POST("contacts")
    suspend fun addContact(
        @Body request: AddContactRequest
    ): Response<AddContactResponse>

    @POST("contacts/verify")
    suspend fun verifyContact(
        @Body request: VerifyContactRequest
    ): Response<VerifyContactResponse>

    @GET("devices/{deviceId}/contacts")
    suspend fun listContacts(
        @Path("deviceId") deviceId: String
    ): Response<ContactListResponse>

    @DELETE("contacts/{contactId}")
    suspend fun removeContact(
        @Path("contactId") contactId: String
    ): Response<Unit>
}
