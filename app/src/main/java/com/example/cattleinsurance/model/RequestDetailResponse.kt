package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale

data class RequestActivityStepDto(
    @SerializedName("type") val type: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
) {
    fun getFormattedDate(): String {
        if (createdAt.isNullOrBlank()) return ""
        return com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(createdAt)
    }
}

data class AssignedUserDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("phone") val phone: String? = null
)

data class RequestDetailData(
    @SerializedName("id") val id: String? = null,
    @SerializedName("request_type") val requestType: RequestTypeDto? = null,
    @SerializedName("animal") val animal: RequestAnimalDto? = null,
    @SerializedName("assigned_to") val assignedTo: AssignedUserDto? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("submitted_at") val submittedAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("can_cancel") val canCancel: Boolean? = null,
    @SerializedName("activity") val activity: List<RequestActivityStepDto>? = null,
    @SerializedName("photos") val photos: List<AnimalPhotoDto>? = null,
    @SerializedName("documents") val documents: List<AnimalPhotoDto>? = null
)

data class RequestDetailResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: RequestDetailData? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)
