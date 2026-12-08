package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.CampInchargeTaskModel
import com.example.cattleinsurance.model.CampReviewStatus
import com.example.cattleinsurance.model.CampTaskType
import com.example.cattleinsurance.model.DocumentItem
import com.example.cattleinsurance.model.DocumentType
import com.example.cattleinsurance.model.EnrollmentReview
import com.example.cattleinsurance.model.PostmortemReview
import com.example.cattleinsurance.model.ReexaminationRequest
import com.example.cattleinsurance.model.UiState
import kotlinx.coroutines.delay

class FakeCampInchargeRepository : CampInchargeRepository {

    private var simulateError = false
    private var simulateEmpty = false

    override fun setSimulateError(shouldError: Boolean) {
        simulateError = shouldError
    }

    override fun setSimulateEmpty(shouldBeEmpty: Boolean) {
        simulateEmpty = shouldBeEmpty
    }

    private val mockRequests = mutableListOf(
        ReexaminationRequest(
            id = "REQ-101",
            title = "Veterinary Visit",
            workCode = "WRK-004519",
            status = CampReviewStatus.PENDING,
            statusText = "Pending approval",
            farmerName = "Mahesh B.",
            cattleTag = "KA-38129",
            requestedBy = "Dr. Kumar V.",
            reasonNote = "Additional animal identity evidence needed.",
            timestamp = "18 Sep 2026"
        ),
        ReexaminationRequest(
            id = "REQ-102",
            title = "Postmortem examination",
            workCode = "PM-006184",
            status = CampReviewStatus.PENDING,
            statusText = "Pending approval",
            farmerName = "Savitha Naik",
            cattleTag = "KA-63842",
            requestedBy = "Dr. Kumar V.",
            reasonNote = "Additional supporting records and certification needed.",
            timestamp = "18 Sep 2026"
        ),
        ReexaminationRequest(
            id = "REQ-103",
            title = "Tagging Re-verify",
            workCode = "WRK-009102",
            status = CampReviewStatus.APPROVED,
            statusText = "Approved",
            farmerName = "Ramesh H.",
            cattleTag = "KA-09-MD-4821",
            requestedBy = "Dr. Suresh P.",
            reasonNote = "Re-scanning muzzle print for tag verification.",
            timestamp = "17 Sep 2026"
        ),
        ReexaminationRequest(
            id = "REQ-104",
            title = "Health Checkup",
            workCode = "WRK-002341",
            status = CampReviewStatus.DECLINED,
            statusText = "Declined",
            farmerName = "Girish Swamy",
            cattleTag = "KA-12-8841",
            requestedBy = "Dr. Kumar V.",
            reasonNote = "Duplicate visit request raised.",
            timestamp = "16 Sep 2026"
        )
    )

    private val mockTasks = mutableListOf(
        CampInchargeTaskModel(
            id = "TASK-002",
            type = CampTaskType.POSTMORTEM,
            title = "Postmortem examination • PM-006184",
            statusText = "Awaiting Camp review",
            farmerName = "Savitha Naik",
            village = "Keregodu, Mandya",
            extraId = "PM-006184"
        )
    )

    // TODO(API): GET /camp-incharge/requests?status={status}&page={page} – None – Array<ReexaminationRequest>
    override suspend fun getRequests(status: String?, page: Int): UiState<List<ReexaminationRequest>> {
        delay(800)
        if (simulateError) return UiState.Error("Failed to fetch requests. Network error.")
        if (simulateEmpty) return UiState.Empty

        val list = if (!status.isNullOrBlank() && !status.equals("All", ignoreCase = true)) {
            mockRequests.filter { it.status.name.equals(status, ignoreCase = true) || it.statusText.contains(status, ignoreCase = true) }
        } else {
            mockRequests
        }

        return if (list.isEmpty()) UiState.Empty else UiState.Success(list)
    }

    // TODO(API): GET /camp-incharge/requests/{requestId} – requestId – ReexaminationRequest
    override suspend fun getRequestDetail(id: String): UiState<ReexaminationRequest> {
        delay(600)
        if (simulateError) return UiState.Error("Failed to fetch request detail.")
        val item = mockRequests.firstOrNull { it.id.equals(id, ignoreCase = true) || it.workCode.equals(id, ignoreCase = true) }
        return if (item != null) UiState.Success(item) else UiState.Error("Request not found ($id)")
    }

    // TODO(API): POST /camp-incharge/requests/{requestId}/decision – requestId, { action: "APPROVE", remarks } – ReexaminationRequest
    override suspend fun approveRequest(id: String, remarks: String?): UiState<ReexaminationRequest> {
        delay(800)
        if (simulateError) return UiState.Error("Server error while approving request.")
        val index = mockRequests.indexOfFirst { it.id.equals(id, ignoreCase = true) || it.workCode.equals(id, ignoreCase = true) }
        if (index != -1) {
            val old = mockRequests[index]
            val updated = old.copy(status = CampReviewStatus.APPROVED, statusText = "Approved", remarks = remarks)
            mockRequests[index] = updated
            return UiState.Success(updated)
        }
        val defaultApproved = ReexaminationRequest(
            id = id,
            title = "Veterinary Visit",
            workCode = id,
            status = CampReviewStatus.APPROVED,
            statusText = "Approved",
            farmerName = "Mahesh B.",
            cattleTag = "KA-38129",
            requestedBy = "Dr. Kumar V.",
            reasonNote = "Approved for re-examination.",
            remarks = remarks
        )
        return UiState.Success(defaultApproved)
    }

    // TODO(API): POST /camp-incharge/requests/{requestId}/decision – requestId, { action: "DECLINE", remarks } – ReexaminationRequest
    override suspend fun declineRequest(id: String, remarks: String): UiState<ReexaminationRequest> {
        delay(800)
        if (simulateError) return UiState.Error("Server error while declining request.")
        val index = mockRequests.indexOfFirst { it.id.equals(id, ignoreCase = true) || it.workCode.equals(id, ignoreCase = true) }
        if (index != -1) {
            val old = mockRequests[index]
            val updated = old.copy(status = CampReviewStatus.DECLINED, statusText = "Declined", remarks = remarks)
            mockRequests[index] = updated
            return UiState.Success(updated)
        }
        return UiState.Error("Request not found to decline.")
    }

    // TODO(API): GET /camp-incharge/tasks?filter={filterType}&page={page} – None – Array<CampInchargeTaskModel>
    override suspend fun getTasks(page: Int, filterType: String?): UiState<List<CampInchargeTaskModel>> {
        delay(800)
        if (simulateError) return UiState.Error("Failed to load tasks. Check connection.")
        if (simulateEmpty) return UiState.Empty

        val list = if (!filterType.isNullOrBlank() && !filterType.equals("All", ignoreCase = true)) {
            mockTasks.filter { it.type.name.equals(filterType, ignoreCase = true) }
        } else {
            mockTasks
        }

        return if (list.isEmpty()) UiState.Empty else UiState.Success(list)
    }

    // TODO(API): GET /camp-incharge/enrollments/{appId} – appId – EnrollmentReview
    override suspend fun getEnrollmentReview(id: String): UiState<EnrollmentReview> {
        delay(600)
        if (simulateError) return UiState.Error("Failed to fetch enrollment details.")
        return UiState.Success(
            EnrollmentReview(
                id = id,
                farmerName = "Ramesh H.",
                farmerId = "FRM-000123",
                village = "Hulikere, Mandya",
                animalBreed = "Gir cow",
                animalGender = "Female",
                age = "4 years 2 months",
                weight = "385 kg",
                stage = "Lactating",
                milkYield = "8.5 litres / day",
                earTag = "KA-09-MD-4821",
                muzzleId = "MZ-4821",
                muzzleImages = listOf(DocumentItem("1", "Muzzle Print", DocumentType.IMAGE)),
                bodyConditionScore = "3.5 / 5 • Good",
                bodyConditionImages = listOf(DocumentItem("2", "Body Score Scan", DocumentType.IMAGE)),
                insuredAmountEstimate = "Valuation Pending",
                documents = listOf(
                    DocumentItem("3", "Farmer KYC", DocumentType.PDF),
                    DocumentItem("4", "Aadhaar Card", DocumentType.PDF),
                    DocumentItem("5", "Bank Passbook", DocumentType.PDF)
                ),
                status = CampReviewStatus.UNDER_REVIEW
            )
        )
    }

    // TODO(API): POST /camp-incharge/enrollments/{appId}/decision – appId, { action: "APPROVE", remarks } – EnrollmentReview
    override suspend fun approveEnrollment(id: String, remarks: String?): UiState<EnrollmentReview> {
        delay(800)
        if (simulateError) return UiState.Error("Failed to approve enrollment.")
        val review = EnrollmentReview(
            id = id,
            farmerName = "Ramesh H.",
            farmerId = "FRM-000123",
            village = "Hulikere, Mandya",
            animalBreed = "Gir cow",
            animalGender = "Female",
            age = "4 years 2 months",
            weight = "385 kg",
            stage = "Lactating",
            milkYield = "8.5 litres / day",
            earTag = "KA-09-MD-4821",
            muzzleId = "MZ-4821",
            bodyConditionScore = "3.5 / 5",
            insuredAmountEstimate = "Valuation Pending",
            status = CampReviewStatus.APPROVED,
            remarks = remarks
        )
        return UiState.Success(review)
    }

    // TODO(API): GET /camp-incharge/postmortems/{workId} – workId – PostmortemReview
    override suspend fun getPostmortemReview(id: String): UiState<PostmortemReview> {
        delay(600)
        if (simulateError) return UiState.Error("Failed to fetch postmortem details.")
        return UiState.Success(
            PostmortemReview(
                id = "PM-REV-001",
                workId = id,
                farmerName = "Savitha Naik",
                cattleTag = "KA-63842",
                animalBreed = "HF Cross",
                animalGender = "Female",
                age = "5 years",
                claimNo = "CLM-2026-0918",
                policyNo = "POL-2026-03184",
                reportedDeathDate = "17 Sep 2026 • ~10:30 PM",
                pmDate = "18 Sep 2026 • 2:00 PM",
                location = "Owner's farm • Keregodu, Mandya",
                causeOfDeath = "Acute Respiratory Failure secondary to Severe Bronchopneumonia",
                autopsyNotes = "Bilateral pulmonary congestion observed. Microscopic examination confirms bacterial hemorrhagic lesions. Ear tag KA-63842 intact and verified.",
                vetName = "Dr. Kumar V.",
                evidence = listOf(
                    DocumentItem("ev1", "Postmortem Photo Evidence", DocumentType.IMAGE),
                    DocumentItem("ev2", "Veterinary Certificate", DocumentType.PDF)
                ),
                status = CampReviewStatus.PENDING
            )
        )
    }

    // TODO(API): POST /camp-incharge/postmortems/{workId}/submit – workId, { action: "SUBMIT", remarks } – PostmortemReview
    override suspend fun submitPostmortemReview(id: String, remarks: String?): UiState<PostmortemReview> {
        delay(800)
        if (simulateError) return UiState.Error("Failed to submit postmortem review.")
        val review = PostmortemReview(
            id = "PM-REV-001",
            workId = id,
            farmerName = "Savitha Naik",
            cattleTag = "KA-63842",
            animalBreed = "HF Cross",
            animalGender = "Female",
            age = "5 years",
            claimNo = "CLM-2026-0918",
            policyNo = "POL-2026-03184",
            reportedDeathDate = "17 Sep 2026 • ~10:30 PM",
            pmDate = "18 Sep 2026 • 2:00 PM",
            location = "Owner's farm • Keregodu, Mandya",
            causeOfDeath = "Acute Respiratory Failure secondary to Severe Bronchopneumonia",
            autopsyNotes = "Verified by Camp Incharge.",
            vetName = "Dr. Kumar V.",
            status = CampReviewStatus.COMPLETED,
            remarks = remarks
        )
        return UiState.Success(review)
    }
}
