package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class SubmitRequestData(
    @SerializedName("id") val id: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("photos") val photos: List<AnimalPhotoDto>? = null
)

data class SubmitRequestResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: SubmitRequestData? = null,
    @SerializedName("error") val error: String? = null
)
