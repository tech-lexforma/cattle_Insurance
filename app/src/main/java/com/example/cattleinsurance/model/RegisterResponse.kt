package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class RegisterRole(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("code") val code: String? = null,
    @SerializedName("name") val name: String? = null
)

data class RegisterVillage(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("code") val code: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("district") val district: String? = null
)

data class RegisterMpcs(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("name") val name: String? = null
)

data class RegisterUser(
    @SerializedName("id") val id: String? = null,
    @SerializedName("user_code") val userCode: String? = null,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("role") val role: RegisterRole? = null,
    @SerializedName("village") val village: RegisterVillage? = null,
    @SerializedName("mpcs") val mpcs: RegisterMpcs? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("consent_given") val consentGiven: Boolean? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("access_token", alternate = ["accessToken", "token"]) val accessToken: String? = null
)

data class RegisterResponse(
    @SerializedName("success") val success: Boolean? = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("details") val details: String? = null,
    @SerializedName("token", alternate = ["access_token", "accessToken"]) val topToken: String? = null,
    @SerializedName("session") val session: LoginSessionData? = null,
    @SerializedName("data") val data: LoginData? = null,
    @SerializedName("user") val user: RegisterUser? = null
) {
    fun getValidAccessToken(): String? {
        val t1 = topToken
        if (!t1.isNullOrBlank()) return t1
        val t2 = session?.accessToken
        if (!t2.isNullOrBlank()) return t2
        val t3 = data?.accessToken
        if (!t3.isNullOrBlank()) return t3
        val t4 = data?.session?.accessToken
        if (!t4.isNullOrBlank()) return t4
        val t5 = user?.accessToken
        if (!t5.isNullOrBlank()) return t5
        return null
    }
}
