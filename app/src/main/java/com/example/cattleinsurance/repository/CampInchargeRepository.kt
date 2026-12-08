package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.CampInchargeTaskModel
import com.example.cattleinsurance.model.EnrollmentReview
import com.example.cattleinsurance.model.PostmortemReview
import com.example.cattleinsurance.model.ReexaminationRequest
import com.example.cattleinsurance.model.UiState

interface CampInchargeRepository {

    // TODO(API): GET /camp-incharge/requests?status={status}&page={page} – None – Array<ReexaminationRequest>
    suspend fun getRequests(status: String? = null, page: Int = 1): UiState<List<ReexaminationRequest>>

    // TODO(API): GET /camp-incharge/requests/{requestId} – requestId – ReexaminationRequest
    suspend fun getRequestDetail(id: String): UiState<ReexaminationRequest>

    // TODO(API): POST /camp-incharge/requests/{requestId}/decision – requestId, { action: "APPROVE", remarks } – ReexaminationRequest
    suspend fun approveRequest(id: String, remarks: String? = null): UiState<ReexaminationRequest>

    // TODO(API): POST /camp-incharge/requests/{requestId}/decision – requestId, { action: "DECLINE", remarks } – ReexaminationRequest
    suspend fun declineRequest(id: String, remarks: String): UiState<ReexaminationRequest>

    // TODO(API): GET /camp-incharge/tasks?filter={filterType}&page={page} – None – Array<CampInchargeTaskModel>
    suspend fun getTasks(page: Int = 1, filterType: String? = null): UiState<List<CampInchargeTaskModel>>

    // TODO(API): GET /camp-incharge/enrollments/{appId} – appId – EnrollmentReview
    suspend fun getEnrollmentReview(id: String): UiState<EnrollmentReview>

    // TODO(API): POST /camp-incharge/enrollments/{appId}/decision – appId, { action: "APPROVE", remarks } – EnrollmentReview
    suspend fun approveEnrollment(id: String, remarks: String? = null): UiState<EnrollmentReview>

    // TODO(API): GET /camp-incharge/postmortems/{workId} – workId – PostmortemReview
    suspend fun getPostmortemReview(id: String): UiState<PostmortemReview>

    // TODO(API): POST /camp-incharge/postmortems/{workId}/submit – workId, { action: "SUBMIT", remarks } – PostmortemReview
    suspend fun submitPostmortemReview(id: String, remarks: String? = null): UiState<PostmortemReview>

    fun setSimulateError(shouldError: Boolean)
    fun setSimulateEmpty(shouldBeEmpty: Boolean)
}
