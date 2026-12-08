package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class AssignerWorkResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: List<AssignerWorkModel>? = null
)

data class AssignerWorkDetailResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: AssignerWorkModel? = null
)
