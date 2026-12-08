package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.CampInchargeTaskModel
import com.example.cattleinsurance.model.CampReviewStatus
import com.example.cattleinsurance.model.EnrollmentReview
import com.example.cattleinsurance.model.PostmortemReview
import com.example.cattleinsurance.model.ReexaminationRequest
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.ui.campincharge.isCampReviewable

/** Live source for Camp review lists. Legacy rich-detail screens remain behind
 * the interface until each is migrated, but no request list is fabricated. */
class LiveCampInchargeRepository(
    private val workflow: WorkflowRepository = WorkflowRepository(),
    private val legacy: CampInchargeRepository = FakeCampInchargeRepository()
) : CampInchargeRepository {

    private suspend fun cases(): List<com.example.cattleinsurance.model.WorkflowCaseDto>? = when (val result = workflow.mappedQueue("camp_history")) {
        is Resource.Success -> result.data.filter {
            !it.caseNumber.startsWith("UAT-", ignoreCase = true) &&
                (it.isCampReviewable() || it.campReviewStatus in setOf("APPROVED", "DECLINED"))
        }
        else -> null
    }

    private fun toRequest(c: com.example.cattleinsurance.model.WorkflowCaseDto): ReexaminationRequest {
        val status = when (c.campReviewStatus) {
            "APPROVED" -> CampReviewStatus.APPROVED
            "DECLINED" -> CampReviewStatus.DECLINED
            else -> when (c.status) {
            "CAMP_REVIEW_APPROVED", "REQUEST_RESOLVED", "ENROLLMENT_APPROVED" -> CampReviewStatus.APPROVED
            "CAMP_REVIEW_REJECTED", "REQUEST_REJECTED", "ENROLLMENT_REJECTED" -> CampReviewStatus.DECLINED
            else -> CampReviewStatus.PENDING
            }
        }
        val title = when (c.status) {
            "VET_EDIT_REQUESTED" -> "Veterinarian edit request"
            "VET_REPORT_SUBMITTED" -> "Postmortem report review"
            else -> "${c.caseType.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }} review"
        }
        return ReexaminationRequest(
            id = c.id,
            title = title,
            workCode = c.caseNumber,
            status = status,
            statusText = when (status) {
                CampReviewStatus.PENDING -> "Pending"
                CampReviewStatus.APPROVED -> "Approved"
                CampReviewStatus.DECLINED -> "Declined"
                else -> "Pending"
            },
            farmerName = c.farmerName ?: "Farmer details unavailable",
            cattleTag = c.animalTagNumber ?: "Tag not recorded",
            requestedBy = c.assignedVetName ?: "Assigned veterinarian",
            reasonNote = c.editReason ?: if (c.status == "VET_EDIT_REQUESTED") "Veterinarian requested a controlled postmortem correction." else (c.notes ?: "Review submitted workflow information."),
            editSections = c.editSections,
            timestamp = c.createdAt
        )
    }

    override suspend fun getRequests(status: String?, page: Int): UiState<List<ReexaminationRequest>> {
        val rows = cases() ?: return UiState.Error("Unable to load Camp review requests")
        val mapped = rows.map(::toRequest).filter { request ->
            status.isNullOrBlank() || status.equals("All", true) || request.status.name.equals(status, true)
        }
        return if (mapped.isEmpty()) UiState.Empty else UiState.Success(mapped)
    }

    override suspend fun getRequestDetail(id: String): UiState<ReexaminationRequest> {
        return when (val result = getRequests("All")) {
            is UiState.Success -> {
                val request = result.data.firstOrNull { it.id == id || it.workCode == id }
                if (request != null) UiState.Success(request) else UiState.Empty
            }
            else -> UiState.Error("Unable to load Camp review request")
        }
    }

    override suspend fun approveRequest(id: String, remarks: String?): UiState<ReexaminationRequest> {
        val detail = when (val found = getRequestDetail(id)) { is UiState.Success -> found.data; else -> return UiState.Error("Review request not found") }
        val action = if (detail.statusText.equals("Vet Edit Requested", true)) "CAMP_EDIT_APPROVE" else "CAMP_APPROVE"
        val payload = if (action == "CAMP_EDIT_APPROVE") WorkflowActionRequest(action, reason = remarks, result = com.google.gson.JsonObject().apply {
            add("sections", com.google.gson.JsonArray().apply {
                detail.editSections.ifEmpty { listOf("Examination details") }.forEach(::add)
            })
        }) else WorkflowActionRequest(action, note = remarks, reason = remarks)
        return when (workflow.action(detail.workCode, payload)) {
            is Resource.Success -> UiState.Success(detail.copy(status = CampReviewStatus.APPROVED, statusText = "Approved", remarks = remarks))
            is Resource.Error -> UiState.Error("Unable to approve Camp review request")
            Resource.Loading -> UiState.Error("Unable to approve Camp review request")
        }
    }

    override suspend fun declineRequest(id: String, remarks: String): UiState<ReexaminationRequest> {
        val detail = when (val found = getRequestDetail(id)) { is UiState.Success -> found.data; else -> return UiState.Error("Review request not found") }
        val action = if (detail.statusText.equals("Vet Edit Requested", true)) "CAMP_EDIT_REJECT" else "CAMP_REJECT"
        return when (workflow.action(detail.workCode, WorkflowActionRequest(action, reason = remarks, note = remarks))) {
            is Resource.Success -> UiState.Success(detail.copy(status = CampReviewStatus.DECLINED, statusText = "Declined", remarks = remarks))
            is Resource.Error -> UiState.Error("Unable to decline Camp review request")
            Resource.Loading -> UiState.Error("Unable to decline Camp review request")
        }
    }
    override suspend fun getTasks(page: Int, filterType: String?) = legacy.getTasks(page, filterType)
    override suspend fun getEnrollmentReview(id: String): UiState<EnrollmentReview> = legacy.getEnrollmentReview(id)
    override suspend fun approveEnrollment(id: String, remarks: String?) = legacy.approveEnrollment(id, remarks)
    override suspend fun getPostmortemReview(id: String): UiState<PostmortemReview> = legacy.getPostmortemReview(id)
    override suspend fun submitPostmortemReview(id: String, remarks: String?) = legacy.submitPostmortemReview(id, remarks)
    override fun setSimulateError(shouldError: Boolean) = legacy.setSimulateError(shouldError)
    override fun setSimulateEmpty(shouldBeEmpty: Boolean) = legacy.setSimulateEmpty(shouldBeEmpty)
}
