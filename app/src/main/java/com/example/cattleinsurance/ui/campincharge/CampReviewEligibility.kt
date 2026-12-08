package com.example.cattleinsurance.ui.campincharge

import com.example.cattleinsurance.model.WorkflowCaseDto

/** The one Camp-review definition shared by counts and lists. */
internal fun WorkflowCaseDto.isCampReviewable(): Boolean =
    // UAT-* rows are seeded fixtures, not live work created by a registered
    // farmer/Vet in this MPCS. They must never contaminate a real Camp queue.
    !caseNumber.startsWith("UAT-", ignoreCase = true) && (
        (caseType == "CLAIM" && status in setOf("VET_REPORT_SUBMITTED", "VET_EDIT_REQUESTED")) ||
            (caseType == "ENROLLMENT" && status == "ENROLLMENT_VET_REPORT_SUBMITTED")
        )
