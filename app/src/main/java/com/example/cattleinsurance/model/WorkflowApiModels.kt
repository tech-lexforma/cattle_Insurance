package com.example.cattleinsurance.model

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName

/** Live Supabase workflow contract. Kept generic at the boundary so the server
 * remains the authority for status transitions. */
data class WorkflowCreateRequest(
    @SerializedName("case_type") val caseType: String,
    @SerializedName("farmer_id") val farmerId: String,
    @SerializedName("animal_id") val animalId: String,
    @SerializedName("policy_number") val policyNumber: String? = null,
    @SerializedName("request_purpose") val requestPurpose: String? = null,
    @SerializedName("new_animal") val newAnimal: NewAnimalDraft? = null,
    val priority: String = "normal",
    val notes: String? = null
)

/** Initial Farmer-entered data for cattle that has not yet received an ear tag.
 * The server creates a provisional animal record; field enrollment replaces its
 * tag and completes the authoritative insurance record. */
data class NewAnimalDraft(
    val name: String? = null,
    val species: String = "Cattle",
    val breed: String = "To be assessed",
    val age: String = "To be assessed",
    val gender: String? = null,
    @SerializedName("color_markings") val colorMarkings: String = "To be assessed during enrollment"
)

data class WorkflowActionRequest(
    val action: String,
    @SerializedName("assignee_id") val assigneeId: String? = null,
    @SerializedName("vet_id") val vetId: String? = null,
    @SerializedName("scheduled_at") val scheduledAt: String? = null,
    @SerializedName("task_id") val taskId: String? = null,
    @SerializedName("task_type") val taskType: String? = null,
    @SerializedName("step_key") val stepKey: String? = null,
    @SerializedName("is_complete") val isComplete: Boolean? = null,
    val note: String? = null,
    val reason: String? = null,
    val amount: Double? = null,
    val reference: String? = null,
    val result: JsonObject? = null
)

data class WorkflowResponse(
    val success: Boolean = false,
    val error: String? = null,
    /** `data` is an object for mutations and an array for queue reads. */
    val data: JsonElement? = null
)

data class SeniorPersonActionRequest(
    val action: String = "SET_ACTIVE",
    @SerializedName("user_id") val userId: String,
    @SerializedName("is_active") val isActive: Boolean? = null,
    @SerializedName("full_name") val fullName: String? = null,
    val phone: String? = null
)

data class SeniorPersonDto(
    val id: String,
    val name: String,
    val phone: String?,
    val code: String?,
    val roleName: String,
    val isActive: Boolean,
    val activeAssignments: Int,
    val inProgress: Int,
    val completedWork: Int
)

data class WorkflowCaseDto(
    val id: String,
    val caseNumber: String,
    val caseType: String,
    val farmerId: String,
    val animalId: String,
    val status: String,
    val ownerRole: String,
    @SerializedName("due_at") val dueAt: String? = null,
    val notes: String?,
    val createdAt: String,
    val tasks: List<WorkflowTaskDto>,
    val farmerName: String? = null,
    val farmerPhone: String? = null,
    val farmerCode: String? = null,
    val farmerMpcsId: Long? = null,
    val animalTagNumber: String? = null,
    val farmerVillageName: String? = null,
    val farmerMpcsName: String? = null,
    val animalSpecies: String? = null,
    val animalBreed: String? = null,
    val animalAge: String? = null,
    val assignedVetName: String? = null,
    val assignedVetCode: String? = null,
    val editReason: String? = null,
    val editSections: List<String> = emptyList(),
    /** Current Camp review lifecycle, derived server-side from Camp decisions. */
    val campReviewStatus: String? = null,
    val campInchargeName: String? = null,
    val requestPurpose: String? = null,
    val policy: WorkflowPolicyDto? = null,
    val documents: List<WorkflowDocumentDto> = emptyList()
)

data class WorkflowPolicyDto(
    val policyNumber: String? = null,
    val sumInsured: Double? = null,
    val premiumPaid: Double? = null,
    val coverageType: String? = null,
    val validUntil: String? = null,
    val status: String? = null
)

data class WorkflowDocumentDto(
    val id: String,
    val url: String?,
    val contentType: String?,
    val storagePath: String? = null
)

data class WorkflowTaskDto(
    val id: String,
    val taskType: String,
    val status: String,
    val assignedRole: String,
    val assignedUserId: String?,
    /** Server-authored task result for read-only review surfaces. */
    val result: JsonObject? = null
)
