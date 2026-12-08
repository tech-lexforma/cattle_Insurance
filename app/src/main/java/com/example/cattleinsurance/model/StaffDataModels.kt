package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

/**
 * Registration request data model for staff roles:
 * - Veterinarian (contract / permanent)
 * - Extension Agent
 * - Camp Incharge
 * - Senior Officer (mpcs_id is omitted/null)
 */
data class StaffRegisterRequest(
    /** Required by the shared Supabase /register endpoint. */
    @SerializedName("role_id")
    val role_id: Long = 0L,

    @SerializedName("full_name")
    val full_name: String,

    @SerializedName("phone")
    val phone: String,

    @SerializedName("pin")
    val pin: String,

    @SerializedName("village_id")
    val village_id: Long,

    @SerializedName("mpcs_id")
    val mpcs_id: Long? = null,

    @SerializedName("address")
    val address: String,

    @SerializedName("consent_given")
    val consent_given: Boolean = true,

    @SerializedName("lang_code")
    val lang_code: String = "en",

    @SerializedName("veterinarian_type")
    val veterinarian_type: String? = null
)

/**
 * Login request data model for staff roles.
 */
data class StaffLoginRequest(
    @SerializedName("phone")
    val phone: String,

    @SerializedName("pin")
    val pin: String
)

/**
 * Role sub-object returned by backend APIs.
 */
data class StaffRole(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("code")
    val code: String? = null,

    @SerializedName("short_code")
    val shortCode: String? = null,

    @SerializedName("name")
    val name: String? = null
)

/**
 * Village sub-object returned by backend APIs.
 */
data class StaffVillage(
    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("code")
    val code: String? = null,

    @SerializedName("district")
    val district: String? = null
)

/**
 * MPCS sub-object returned by backend APIs (nullable for Senior Officer).
 */
data class StaffMpcs(
    @SerializedName("id")
    val id: Long? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("village_id")
    val villageId: Long? = null
)

/**
 * User payload returned in Staff registration & login responses.
 */
data class StaffUser(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("user_code", alternate = ["code"])
    val userCode: String? = null,

    @SerializedName("full_name")
    val fullName: String? = null,

    @SerializedName("phone")
    val phone: String? = null,

    @SerializedName("role_id")
    val roleId: Int? = null,

    @SerializedName("village_id")
    val villageId: Long? = null,

    @SerializedName("mpcs_id")
    val mpcsId: Long? = null,

    @SerializedName("address")
    val address: String? = null,

    @SerializedName("consent_given")
    val consentGiven: Boolean? = null,

    @SerializedName("lang_code")
    val langCode: String? = null,

    @SerializedName("veterinarian_type")
    val veterinarianType: String? = null,

    @SerializedName("profile_picture")
    val profilePicture: String? = null,

    @SerializedName("is_active")
    val isActive: Boolean? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,

    @SerializedName("role")
    val role: StaffRole? = null,

    @SerializedName("village")
    val village: StaffVillage? = null,

    @SerializedName("mpcs")
    val mpcs: StaffMpcs? = null
)

/**
 * Staff Registration Response (HTTP 201 Created)
 */
data class StaffRegisterResponse(
    @SerializedName("success")
    val success: Boolean? = false,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("error")
    val error: String? = null,

    @SerializedName("user")
    val user: StaffUser? = null
)

/**
 * Staff Login Response (HTTP 200 OK)
 */
data class StaffLoginResponse(
    @SerializedName("success")
    val success: Boolean? = false,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("error")
    val error: String? = null,

    @SerializedName("access_token")
    val accessToken: String? = null,

    @SerializedName("token_type")
    val tokenType: String? = null,

    @SerializedName("expires_at")
    val expiresAt: Long? = null,

    @SerializedName("expires_in")
    val expiresIn: Long? = null,

    @SerializedName("user")
    val user: StaffUser? = null
)
