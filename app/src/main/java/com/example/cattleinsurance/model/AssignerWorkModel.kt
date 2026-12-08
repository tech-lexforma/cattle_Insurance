package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class AssignerWorkModel(
    @SerializedName("work_id", alternate = ["workId", "id", "request_id", "requestId"])
    val workIdRaw: com.google.gson.JsonElement? = null,

    @SerializedName("title", alternate = ["request_type", "type", "requestType", "name"])
    val titleRaw: com.google.gson.JsonElement? = null,

    @SerializedName("status", alternate = ["assignment_status", "work_status"])
    val statusRaw: String? = null,

    @SerializedName("assigned_vet", alternate = ["assignedVet", "assigned_personnel", "assignedPersonnel", "primary_personnel", "vet"])
    val assignedVetRaw: com.google.gson.JsonElement? = null,

    @SerializedName("field_agent", alternate = ["fieldAgent", "supporting_personnel", "agent"])
    val fieldAgentRaw: com.google.gson.JsonElement? = null,

    @SerializedName("farmer_name", alternate = ["farmerName", "farmer", "farmer_id"])
    val farmerNameRaw: com.google.gson.JsonElement? = null,

    @SerializedName("farmer_phone", alternate = ["farmerPhone", "phone"])
    val farmerPhoneRaw: com.google.gson.JsonElement? = null,

    @SerializedName("address", alternate = ["farmer_address", "farmerAddress", "location"])
    val addressRaw: com.google.gson.JsonElement? = null,

    @SerializedName("village")
    val villageRaw: com.google.gson.JsonElement? = null,

    @SerializedName("landmark")
    val landmarkRaw: String? = null,

    @SerializedName("pending_reason", alternate = ["pendingReason", "reason", "details"])
    val pendingReasonRaw: String? = null,

    @SerializedName("cattle_tag", alternate = ["cattleTag", "animal_id", "animalId", "animal", "tag_number"])
    val cattleTagRaw: com.google.gson.JsonElement? = null,

    @SerializedName("outcome")
    val outcomeRaw: String? = null,

    @SerializedName("completed_date", alternate = ["completedDate", "completed_at"])
    val completedDateRaw: String? = null,

    @SerializedName("assigned_date", alternate = ["assignedDate", "created_at", "createdAt", "submitted_date"])
    val assignedDateRaw: String? = null,

    @SerializedName("due_date", alternate = ["dueDate", "scheduled_visit_date", "scheduledVisitDate", "visit_due", "visitDue", "scheduled_at", "scheduledAt"])
    val dueDateRaw: String? = null,

    @SerializedName("description")
    val descriptionRaw: String? = null
) {
    private fun parseStringOrObj(elem: com.google.gson.JsonElement?): String? {
        if (elem == null || elem.isJsonNull) return null
        if (elem.isJsonPrimitive) return elem.asString
        if (elem.isJsonObject) {
            val obj = elem.asJsonObject
            for (key in listOf("name", "title", "full_name", "tag_number", "phone", "mobile", "code", "address", "farmer_address", "location", "id")) {
                if (obj.has(key) && !obj.get(key).isJsonNull) {
                    val value = obj.get(key).asString
                    if (!value.isNullOrBlank()) return value
                }
            }
        }
        return null
    }

    val workId: String get() = parseStringOrObj(workIdRaw) ?: "WRK-001"
    val title: String get() = parseStringOrObj(titleRaw) ?: "Farmer Request"
    val status: String get() {
        val s = statusRaw?.trim() ?: ""
        return when {
            s.contains("progress", ignoreCase = true) || s.equals("in_progress", ignoreCase = true) -> "In Progress"
            s.contains("complete", ignoreCase = true) || s.contains("resolve", ignoreCase = true) || s.equals("closed", ignoreCase = true) -> "Completed"
            s.contains("pending", ignoreCase = true) -> "Pending"
            s.contains("assign", ignoreCase = true) -> "Assigned"
            s.equals("open", ignoreCase = true) -> {
                if (assignedVetRaw != null && !assignedVetRaw.isJsonNull) "Assigned" else "Pending"
            }
            else -> if (s.isBlank()) "Pending" else s
        }
    }

    val assignedVet: String? get() = parseStringOrObj(assignedVetRaw)
    val fieldAgent: String? get() = parseStringOrObj(fieldAgentRaw)
    val farmerName: String? get() = parseStringOrObj(farmerNameRaw)
    val farmerPhone: String? get() = parseStringOrObj(farmerPhoneRaw)
    val address: String? get() = parseStringOrObj(addressRaw)
    val village: String? get() = parseStringOrObj(villageRaw)
    val landmark: String? get() = landmarkRaw
    val location: String get() {
        val addr = address
        val v = village
        val lm = landmark
        return when {
            !addr.isNullOrBlank() -> addr
            !lm.isNullOrBlank() && !v.isNullOrBlank() -> "$lm, $v"
            !v.isNullOrBlank() -> v
            !lm.isNullOrBlank() -> lm
            else -> "Farmer Address Pending"
        }
    }
    val pendingReason: String? get() = pendingReasonRaw
    val cattleTag: String? get() = parseStringOrObj(cattleTagRaw)
    val outcome: String? get() = outcomeRaw
    val completedDate: String? get() = completedDateRaw?.let { com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(it) }
    val assignedDate: String? get() = assignedDateRaw?.let { com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(it) }
    val dueDate: String? get() = dueDateRaw?.let { com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(it) }
    val description: String? get() = descriptionRaw
}
