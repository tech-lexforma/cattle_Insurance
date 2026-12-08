package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale

data class RequestTypeDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("code", alternate = ["type_code", "type", "slug", "key"]) val code: String? = null,
    @SerializedName("name") val name: String? = null
)

data class RequestAnimalDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("tag_number") val tagNumber: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("species") val species: String? = null
)

data class FarmerRequestDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("request_id") val requestId: String? = null,
    @SerializedName("request_type") val requestTypeObj: RequestTypeDto? = null,
    @SerializedName("animal") val animalObj: RequestAnimalDto? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("animal_detail") val animalDetail: String? = null,
    @SerializedName("animal_tag") val animalTag: String? = null,
    @SerializedName("cattle_tag") val cattleTag: String? = null,
    @SerializedName("tag_number") val tagNumber: String? = null,
    @SerializedName("submitted_at") val submittedAt: String? = null,
    @SerializedName("updated_date") val updatedDate: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("status_label") val statusLabel: String? = null
) {
    fun toRequestModel(): RequestModel {
        val finalReqId = requestId ?: id ?: "REQ-000000"
        val finalTitle = requestTypeObj?.name ?: title ?: type ?: "Service Request"

        val animalTagStr = animalObj?.tagNumber ?: animalDetail ?: animalTag ?: cattleTag ?: tagNumber ?: ""
        val finalAnimalDetail = when {
            animalObj != null && !animalObj.tagNumber.isNullOrBlank() -> "${animalObj.species ?: "Cow (Dairy)"}: ${animalObj.tagNumber}"
            animalTagStr.isNotBlank() -> if (animalTagStr.contains(":")) animalTagStr else "Cow (Dairy): $animalTagStr"
            !description.isNullOrBlank() -> description
            else -> "No Cattle Registered"
        }

        val rawDate = submittedAt ?: updatedDate ?: updatedAt ?: createdAt ?: ""
        val formattedDate = com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(rawDate)
        val finalUpdatedDate = if (formattedDate.contains("-")) formattedDate else "Submitted: $formattedDate"

        val statusUpper = (status ?: "").uppercase().replace(" ", "_")
        val parsedStatus = when {
            statusUpper.contains("PROGRESS") || statusUpper.contains("ASSIGNED") -> RequestStatus.IN_PROGRESS
            statusUpper.contains("RESOLVED") || statusUpper.contains("COMPLETED") || statusUpper.contains("CLOSED") -> RequestStatus.RESOLVED
            statusUpper.contains("CANCEL") || statusUpper.contains("REJECT") -> RequestStatus.CANCELED
            statusUpper.contains("WAITING") -> RequestStatus.WAITING_FOR_FARMER
            else -> RequestStatus.OPEN
        }

        val finalStatusLabel = statusLabel ?: when (parsedStatus) {
            RequestStatus.OPEN, RequestStatus.WAITING_FOR_FARMER -> "Open"
            RequestStatus.IN_PROGRESS -> "In Progress"
            RequestStatus.RESOLVED -> "Resolved"
            RequestStatus.CANCELED -> "Canceled"
            else -> "Open"
        }

        return RequestModel(
            requestId = finalReqId,
            title = finalTitle,
            animalDetail = finalAnimalDetail,
            updatedDate = finalUpdatedDate,
            status = parsedStatus,
            statusLabel = finalStatusLabel
        )
    }

    private fun formatIsoDate(isoString: String): String {
        if (isoString.isBlank()) return "Today"
        return try {
            val dateStr = if (isoString.contains("T")) isoString.split("T")[0] else isoString
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val date = inputFormat.parse(dateStr)
            if (date != null) outputFormat.format(date) else isoString
        } catch (_: Exception) {
            isoString
        }
    }
}

data class FarmerRequestsResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: List<FarmerRequestDto>? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)
