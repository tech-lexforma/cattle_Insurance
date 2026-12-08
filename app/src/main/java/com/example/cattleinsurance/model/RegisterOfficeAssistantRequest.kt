package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class RegisterOfficeAssistantRequest(
    @SerializedName("full_name")
    val full_name: String,

    @SerializedName("phone")
    val phone: String,

    @SerializedName("pin")
    val pin: String,

    @SerializedName("role_id")
    val role_id: Long = 2L,

    @SerializedName("village_id")
    val village_id: Long,

    @SerializedName("mpcs_id")
    val mpcs_id: Long? = null,

    @SerializedName("address")
    val address: String,

    @SerializedName("consent_given")
    val consent_given: Boolean = true,

    @SerializedName("lang_code")
    val lang_code: String = "en"
)
