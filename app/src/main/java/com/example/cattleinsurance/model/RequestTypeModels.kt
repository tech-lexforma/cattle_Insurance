package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

/**
 * Data model for an individual Request Type returned by GET /request-types API
 */
data class RequestTypeItem(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("code", alternate = ["type_code", "type", "slug", "key"])
    val code: String? = null,

    @SerializedName("name", alternate = ["title", "label", "type_name"])
    val name: String? = null,

    @SerializedName("description")
    val description: String? = null
)

/**
 * Response model for GET /request-types API
 */
data class RequestTypesResponse(
    @SerializedName("success")
    val success: Boolean? = true,

    @SerializedName("data", alternate = ["types", "request_types"])
    val data: List<RequestTypeItem>? = null,

    @SerializedName("error")
    val error: String? = null,

    @SerializedName("message")
    val message: String? = null
)
