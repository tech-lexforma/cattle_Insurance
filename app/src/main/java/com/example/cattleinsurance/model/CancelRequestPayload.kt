package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class CancelRequestPayload(
    @SerializedName("status") val status: String = "Canceled"
)

data class CancelRequestResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: Any? = null,
    @SerializedName("error") val error: String? = null
)
