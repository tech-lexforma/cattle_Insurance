package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class LoginSessionData(
    @SerializedName("access_token", alternate = ["accessToken", "token", "jwt", "authToken"])
    val accessToken: String? = null
)

data class LoginData(
    @SerializedName("access_token", alternate = ["accessToken", "bearer"])
    val accessToken: String? = null,
    @SerializedName("token", alternate = ["jwt", "authToken", "session_token"])
    val token: String? = null,
    @SerializedName("session")
    val session: LoginSessionData? = null,
    @SerializedName("user")
    val user: UserData? = null
)

data class LoginResponse(
    @SerializedName("success")
    val success: Boolean? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("error")
    val error: String? = null,
    // The current Supabase edge login function returns this as a top-level
    // `access_token`. Keep it explicit: requests made immediately after login
    // must never depend on an alternate Gson name being resolved.
    @SerializedName("access_token", alternate = ["accessToken", "jwt", "session_token", "authToken", "bearer"])
    val accessToken: String? = null,
    @SerializedName("token")
    val topToken: String? = null,
    @SerializedName("session")
    val session: LoginSessionData? = null,
    @SerializedName("data")
    val data: LoginData? = null,
    @SerializedName("user")
    val user: UserData? = null,
    @SerializedName("expires_at") val expiresAt: Long? = null,
    @SerializedName("token_type") val tokenType: String? = null
) {
    fun getValidAccessToken(): String? {
        val candidates = listOfNotNull(
            accessToken,
            topToken,
            session?.accessToken,
            data?.accessToken,
            data?.token,
            data?.session?.accessToken,
            user?.accessToken
        )
        for (candidate in candidates) {
            val trimmed = candidate.trim()
            if (trimmed.isNotBlank() && !trimmed.contains(" ") && trimmed.length > 20) {
                return trimmed
            }
        }
        for (candidate in candidates) {
            if (candidate.isNotBlank()) return candidate.trim()
        }
        return null
    }
}

data class UserData(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("code")
    val code: String? = null,
    @SerializedName("user_code")
    val userCode: String? = null,
    @SerializedName("farmer_code")
    val farmerCode: String? = null,
    @SerializedName("phone")
    val phone: String? = null,
    @SerializedName("full_name")
    val fullName: String? = null,
    @SerializedName("profile_picture")
    val profilePicture: String? = null,
    @SerializedName("lang_code")
    val langCode: String? = null,
    @SerializedName("role_id")
    val roleId: Int? = null,
    @SerializedName("token", alternate = ["access_token", "accessToken", "jwt", "authToken"])
    val accessToken: String? = null
)
