package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("phone")
    val phone: String,
    @SerializedName("pin")
    val pin: String,
    @SerializedName("role")
    val role: String? = "OFFICE_ASSISTANT",
    @SerializedName("role_name")
    val role_name: String? = "OFFICE_ASSISTANT"
)
