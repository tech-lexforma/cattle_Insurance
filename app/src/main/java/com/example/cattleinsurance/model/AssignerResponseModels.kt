package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

// Dashboard Response Models
data class AssignerDashboardResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: AssignerDashboardData? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)

data class AssignerDashboardData(
    @SerializedName("assigner") val assigner: AssignerUserDto? = null,
    @SerializedName("summary") val summary: AssignerSummaryDto? = null,
    @SerializedName("recent_requests") val recentRequests: List<AssignerRequestItemDto>? = null
)

data class AssignerUserDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("mpcs_id") val mpcsId: Long? = null
)

data class AssignerSummaryDto(
    @SerializedName("total_requests") val totalRequests: Int = 0,
    @SerializedName("pending_requests") val pendingRequests: Int = 0,
    @SerializedName("assigned_requests") val assignedRequests: Int = 0,
    @SerializedName("in_progress_requests") val inProgressRequests: Int = 0,
    @SerializedName("resolved_requests") val resolvedRequests: Int = 0
)

// Personnel Response Models
data class PersonnelDto(
    @SerializedName("user_id", alternate = ["userId", "id"]) val userId: String,
    @SerializedName("user_code", alternate = ["userCode", "code"]) val userCode: String? = null,
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("mpcs_id", alternate = ["mpcsId"]) val mpcsId: Long? = null,
    @SerializedName("profile_picture", alternate = ["profilePicture"]) val profilePicture: String? = null,
    @SerializedName("availability") val availability: String? = "unknown",
    @SerializedName("active_work_count", alternate = ["activeWorkCount"]) val activeWorkCount: Int = 0
)

data class PersonnelListResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val dataRaw: com.google.gson.JsonElement? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
) {
    val data: List<PersonnelDto>?
        get() {
            val elem = dataRaw ?: return null
            if (elem.isJsonArray) {
                return try {
                    val type = object : com.google.gson.reflect.TypeToken<List<PersonnelDto>>() {}.type
                    com.google.gson.Gson().fromJson(elem, type)
                } catch (_: Exception) {
                    null
                }
            }
            if (elem.isJsonObject) {
                return try {
                    val obj = elem.asJsonObject
                    val arrayElem = when {
                        obj.has("personnel") && !obj.get("personnel").isJsonNull -> obj.get("personnel")
                        obj.has("data") && !obj.get("data").isJsonNull -> obj.get("data")
                        obj.has("items") && !obj.get("items").isJsonNull -> obj.get("items")
                        else -> null
                    }
                    if (arrayElem != null && arrayElem.isJsonArray) {
                        val type = object : com.google.gson.reflect.TypeToken<List<PersonnelDto>>() {}.type
                        com.google.gson.Gson().fromJson(arrayElem, type)
                    } else null
                } catch (_: Exception) {
                    null
                }
            }
            return null
        }
}

// Assigner Farmer Request Response Models
data class AssignerRequestItemDto(
    @SerializedName("id", alternate = ["request_id", "requestId"]) val id: String,
    @SerializedName("farmer_name", alternate = ["farmerName", "farmer"]) val farmerRaw: com.google.gson.JsonElement? = null,
    @SerializedName("farmer_id", alternate = ["farmerId", "farmer_code", "farmerCode"]) val farmerIdRaw: com.google.gson.JsonElement? = null,
    @SerializedName("farmer_phone", alternate = ["farmerPhone", "phone", "mobile"]) val farmerPhoneRaw: com.google.gson.JsonElement? = null,
    @SerializedName("village") val villageRaw: com.google.gson.JsonElement? = null,
    @SerializedName("cooperative", alternate = ["mpcs_name", "mpcs", "coop"]) val cooperativeRaw: com.google.gson.JsonElement? = null,
    @SerializedName("request_type", alternate = ["requestType", "title", "type"]) val requestTypeRaw: com.google.gson.JsonElement? = null,
    @SerializedName("animal_id", alternate = ["animalId", "cattle_tag", "cattleTag", "animal", "tag_number"]) val animalRaw: com.google.gson.JsonElement? = null,
    @SerializedName("breed") val breedRaw: com.google.gson.JsonElement? = null,
    @SerializedName("age") val ageRaw: com.google.gson.JsonElement? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("assigned_personnel", alternate = ["assignedPersonnel"]) val assignedPersonnel: PersonnelDto? = null,
    @SerializedName("assigned_personnel_name", alternate = ["assignedPersonnelName"]) val assignedPersonnelName: String? = null,
    @SerializedName("address", alternate = ["farmer_address", "farmerAddress", "location"]) val addressRaw: com.google.gson.JsonElement? = null,
    @SerializedName("assigned_date", alternate = ["assignedDate"]) val assignedDate: String? = null,
    @SerializedName("scheduled_visit_date", alternate = ["scheduledVisitDate", "visit_due", "visitDue"]) val scheduledVisitDate: String? = null,
    @SerializedName("submitted_date", alternate = ["submittedDate", "created_at", "createdAt"]) val submittedDateRaw: String? = null,
    @SerializedName("photos") val photos: List<AnimalPhotoDto>? = null,
    @SerializedName("documents") val documents: List<AnimalPhotoDto>? = null
) {
    private fun extractDeepString(elem: com.google.gson.JsonElement?, keys: List<String>): String? {
        if (elem == null || elem.isJsonNull) return null
        if (elem.isJsonPrimitive) {
            val str = elem.asString
            if (str.isNotBlank()) return str
        }
        if (elem.isJsonObject) {
            val obj = elem.asJsonObject
            for (k in keys) {
                if (obj.has(k) && !obj.get(k).isJsonNull) {
                    val child = obj.get(k)
                    val result = extractDeepString(child, listOf("name", "title", "full_name", "tag_number", "phone", "mobile", "code", "farmer_code", "address", "farmer_address", "location", "id"))
                    if (!result.isNullOrBlank()) return result
                }
            }
        }
        return null
    }

    val requestType: String?
        get() = extractDeepString(requestTypeRaw, listOf("name", "title", "type", "id")) ?: "Other"

    val farmerName: String?
        get() = extractDeepString(farmerRaw, listOf("name", "full_name", "farmer_name"))

    val farmerId: String?
        get() = extractDeepString(farmerIdRaw, listOf("farmer_code", "code", "id"))
            ?: extractDeepString(farmerRaw, listOf("farmer_code", "code", "id"))

    val farmerPhone: String?
        get() = extractDeepString(farmerPhoneRaw, listOf("phone", "mobile", "farmer_phone"))
            ?: extractDeepString(farmerRaw, listOf("phone", "mobile", "farmer_phone"))

    val farmerAddress: String?
        get() = extractDeepString(addressRaw, listOf("address", "farmer_address", "location"))
            ?: extractDeepString(farmerRaw, listOf("address", "farmer_address", "location"))
            ?: village

    val village: String?
        get() = extractDeepString(villageRaw, listOf("name", "village_name"))
            ?: extractDeepString(farmerRaw, listOf("village", "village_name"))

    val cooperative: String?
        get() = extractDeepString(cooperativeRaw, listOf("name", "mpcs_name", "cooperative"))
            ?: extractDeepString(farmerRaw, listOf("mpcs", "cooperative", "mpcs_name", "coop"))

    val animalId: String?
        get() = extractDeepString(animalRaw, listOf("tag_number", "cattle_tag", "animal_id", "id"))

    val breed: String?
        get() = extractDeepString(breedRaw, listOf("name", "breed"))
            ?: extractDeepString(animalRaw, listOf("breed", "species"))

    val age: String?
        get() = extractDeepString(ageRaw, listOf("age"))
            ?: extractDeepString(animalRaw, listOf("age"))

    val submittedDate: String?
        get() {
            val raw = submittedDateRaw ?: return "-"
            return com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(raw)
        }
}

data class AssignerRequestsDataDto(
    @SerializedName("requests", alternate = ["items", "recent_requests", "work", "data"])
    val requests: List<AssignerRequestItemDto>? = null,
    @SerializedName("total")
    val total: Int? = 0
)

data class AssignerRequestsResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val dataRaw: com.google.gson.JsonElement? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
) {
    val data: List<AssignerRequestItemDto>?
        get() {
            val elem = dataRaw ?: return null
            if (elem.isJsonArray) {
                return try {
                    val type = object : com.google.gson.reflect.TypeToken<List<AssignerRequestItemDto>>() {}.type
                    com.google.gson.Gson().fromJson(elem, type)
                } catch (_: Exception) {
                    null
                }
            }
            if (elem.isJsonObject) {
                return try {
                    val objDto = com.google.gson.Gson().fromJson(elem, AssignerRequestsDataDto::class.java)
                    objDto.requests
                } catch (_: Exception) {
                    null
                }
            }
            return null
        }
}

data class AssignerRequestDetailResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val dataRaw: com.google.gson.JsonElement? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
) {
    val data: AssignerRequestItemDto?
        get() {
            val elem = dataRaw ?: return null
            if (elem.isJsonObject) {
                return try {
                    val obj = elem.asJsonObject
                    if (obj.has("request") && !obj.get("request").isJsonNull && obj.get("request").isJsonObject) {
                        com.google.gson.Gson().fromJson(obj.get("request"), AssignerRequestItemDto::class.java)
                    } else {
                        com.google.gson.Gson().fromJson(elem, AssignerRequestItemDto::class.java)
                    }
                } catch (_: Exception) {
                    null
                }
            }
            return null
        }
}

// Work Category Response Models
data class WorkCategoryData(
    @SerializedName("category") val category: String? = null,
    @SerializedName("total") val total: Int = 0,
    @SerializedName("work") val work: List<AssignerWorkModel>? = null
)

data class WorkCategoryResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: WorkCategoryData? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)

// Assignment Details & Audit History Response Models
data class AssignmentDetailsDto(
    @SerializedName("primary_personnel", alternate = ["primaryPersonnel"]) val primaryPersonnel: PersonnelDto? = null,
    @SerializedName("supporting_personnel", alternate = ["supportingPersonnel"]) val supportingPersonnel: PersonnelDto? = null,
    @SerializedName("assignment_role", alternate = ["assignmentRole"]) val assignmentRole: String? = null,
    @SerializedName("assignment_status", alternate = ["assignmentStatus"]) val assignmentStatus: String? = null,
    @SerializedName("assigned_date", alternate = ["assignedDate"]) val assignedDate: String? = null,
    @SerializedName("completed_date", alternate = ["completedDate"]) val completedDate: String? = null
)

data class AssignmentDetailsResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: AssignmentDetailsDto? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)

data class AuditHistoryDto(
    @SerializedName("action") val action: String? = null,
    @SerializedName("personnel_id", alternate = ["personnelId"]) val personnelId: String? = null,
    @SerializedName("performed_by", alternate = ["performedBy"]) val performedBy: String? = null,
    @SerializedName("details") val details: String? = null,
    @SerializedName("created_date", alternate = ["createdDate", "created_at", "createdAt"]) val createdDate: String? = null
)

data class AuditHistoryResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: List<AuditHistoryDto>? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)

// Action Payloads & Resolution Responses
data class PersonnelPayload(
    @SerializedName("personnel_id") val personnelId: String,
    @SerializedName("scheduled_at") val scheduledAt: String? = null
)

data class ResolveData(
    @SerializedName("status") val status: String? = null,
    @SerializedName("request_id") val requestId: String? = null
)

data class ResolveRequestResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: ResolveData? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)

data class AssignerGenericResponse<T>(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: T? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)
