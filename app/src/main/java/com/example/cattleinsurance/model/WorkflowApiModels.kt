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
    @SerializedName("case_number")
    val caseNumber: String,
    @SerializedName("case_type")
    val caseType: String,
    @SerializedName("farmer_id")
    val farmerId: String,
    @SerializedName("animal_id")
    val animalId: String,
    val status: String,
    @SerializedName("owner_role")
    val ownerRole: String,
    @SerializedName("due_at") val dueAt: String? = null,
    val notes: String?,
    @SerializedName("created_at")
    val createdAt: String,
    val tasks: List<WorkflowTaskDto>,
    @SerializedName("farmer_name")
    val farmerName: String? = null,
    @SerializedName("farmer_phone")
    val farmerPhone: String? = null,
    @SerializedName("farmer_code")
    val farmerCode: String? = null,
    @SerializedName("farmer_mpcs_id")
    val farmerMpcsId: Long? = null,
    @SerializedName("animal_tag_number")
    val animalTagNumber: String? = null,
    @SerializedName("farmer_village_name")
    val farmerVillageName: String? = null,
    @SerializedName("farmer_mpcs_name")
    val farmerMpcsName: String? = null,
    @SerializedName("animal_species")
    val animalSpecies: String? = null,
    @SerializedName("animal_breed")
    val animalBreed: String? = null,
    @SerializedName("animal_age")
    val animalAge: String? = null,
    @SerializedName("assigned_vet_name")
    val assignedVetName: String? = null,
    @SerializedName("assigned_vet_code")
    val assignedVetCode: String? = null,
    @SerializedName("edit_reason")
    val editReason: String? = null,
    @SerializedName("edit_sections")
    val editSections: List<String> = emptyList(),
    /** Current Camp review lifecycle, derived server-side from Camp decisions. */
    @SerializedName("camp_review_status")
    val campReviewStatus: String? = null,
    @SerializedName("camp_incharge_name")
    val campInchargeName: String? = null,
    @SerializedName("request_purpose")
    val requestPurpose: String? = null,
    val policy: WorkflowPolicyDto? = null,
    val documents: List<WorkflowDocumentDto> = emptyList(),
    /** Final decision fields supplied by the live workflow queue for claims. */
    @SerializedName("approved_amount") val approvedAmount: Double? = null,
    @SerializedName("claim_amount") val claimAmount: Double? = null,
    @SerializedName("payment_status") val paymentStatus: String? = null,
    @SerializedName("approved_at") val approvedAt: String? = null,
    @SerializedName("final_decision_at") val finalDecisionAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null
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
