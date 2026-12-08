package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class VillageResponse(
    @SerializedName("success") val success: Boolean? = false,
    @SerializedName("villages") val villages: List<VillageModel>? = null,
    @SerializedName("count") val count: Int? = 0
)
