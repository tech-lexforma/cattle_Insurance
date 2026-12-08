package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class MpcsResponse(
    @SerializedName("success") val success: Boolean? = false,
    @SerializedName("mpcs") val mpcs: List<MpcsModel>? = null,
    @SerializedName("count") val count: Int? = 0
)
