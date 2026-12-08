package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

/** Canonical authenticated identity and application scope returned after login. */
data class SessionBootstrapResponse(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("data") val data: SessionBootstrapData? = null,
    @SerializedName("error") val error: String? = null
)

data class SessionBootstrapData(
    @SerializedName("user") val user: StaffUser? = null,
    @SerializedName("permissions") val permissions: List<String> = emptyList(),
    @SerializedName("notification_count") val notificationCount: Int = 0,
    @SerializedName("server_time") val serverTime: String? = null,
    @SerializedName("configuration_version") val configurationVersion: String? = null
)
