package com.example.cattleinsurance.model

enum class CaseType {
    ENROLLMENT,
    SERVICE_REQUEST,
    CLAIM,
    REEXAMINATION
}

enum class TaskType(val label: String) {
    FIELD_ENROLLMENT("Field Enrollment"),
    ENROLLMENT_SUPPORT("Vet Support Request"),
    MUZZLE_ENROLLMENT("Muzzle Verification"),
    ENROLLMENT_INSPECTION("Enrollment Inspection"),
    POSTMORTEM("Postmortem"),
    REEXAMINATION("Re-examination"),
    SERVICE_VISIT("Service Visit")
}

enum class CaseStatus(val label: String) {
    // Enrollment Statuses
    ENROLLMENT_ASSIGNED("Enrollment Assigned"),
    ENROLLMENT_IN_PROGRESS("Enrollment In Progress"),
    SUPPORT_IN_PROGRESS("Vet Support In Progress"),
    ENROLLMENT_SUBMITTED("Enrollment Submitted"),
    ENROLLMENT_CORRECTION_REQUIRED("Enrollment Correction Required"),
    ENROLLMENT_APPROVED("Enrollment Approved"),
    ENROLLMENT_REJECTED("Enrollment Rejected"),

    // Vet Support Statuses
    SUPPORT_REQUESTED("Support Requested"),
    SUPPORT_COMPLETED("Support Completed"),

    // Vet Muzzle Verification Statuses
    MUZZLE_VET_ASSIGNED("Muzzle Verification Assigned"),
    MUZZLE_IN_PROGRESS("Muzzle Verification In Progress"),
    MUZZLE_CORRECTION_REQUIRED("Muzzle Correction Required"),
    MUZZLE_VERIFIED("Muzzle Verified"),
    MUZZLE_REJECTED("Muzzle Verification Rejected"),

    // Vet Enrollment Inspection Statuses
    ENROLLMENT_VET_ASSIGNED("Enrollment Inspection Assigned"),
    ENROLLMENT_VET_IN_PROGRESS("Enrollment Inspection In Progress"),
    ENROLLMENT_VET_REPORT_SUBMITTED("Inspection Report Submitted"),
    ENROLLMENT_VET_CORRECTION_REQUIRED("Inspection Correction Required"),

    // Vet Postmortem Statuses
    POSTMORTEM_ASSIGNED("Postmortem Assigned"),
    POSTMORTEM_IN_PROGRESS("Postmortem In Progress"),
    POSTMORTEM_CORRECTION_REQUIRED("Postmortem Correction Required"),

    // Service Request Statuses
    REQUEST_SUBMITTED("Request Submitted"),
    REQUEST_ASSIGNED("Request Assigned"),
    EA_ASSIGNED("Extension Agent Assigned"),
    REQUEST_AWAITING_REVIEW("Request Awaiting Review"),
    REQUEST_RESOLVED("Request Resolved"),
    REQUEST_CORRECTION_REQUIRED("Request Correction Required"),
    REQUEST_REJECTED("Request Rejected"),

    // Claim Statuses
    CLAIM_SUBMITTED("Claim Submitted"),
    VET_ASSIGNED("Veterinarian Assigned"),
    VET_REPORT_SUBMITTED("Vet Report Submitted"),
    CAMP_REVIEW_APPROVED("Camp Review Approved"),
    CLAIM_CORRECTION_REQUIRED("Claim Correction Required"),
    CLAIM_EVIDENCE_RESUBMITTED("Claim Evidence Resubmitted"),
    CAMP_REVIEW_REJECTED("Camp Review Rejected"),
    CLAIM_APPROVED("Claim Approved"),
    CLAIM_REJECTED("Claim Rejected"),
    REEXAMINATION_REQUESTED("Re-examination Requested"),
    CLAIM_PAID("Claim Paid")
}

enum class PaymentStatus(val label: String) {
    NONE("None"),
    PENDING("Payment Pending"),
    INITIATED("Payout Initiated"),
    PAID("Paid"),
    FAILED("Payment Failed")
}

enum class QuoteStatus(val label: String) {
    NOT_REQUIRED("Not Required"),
    PENDING_CONFIGURATION("Pending Configuration"),
    QUOTED("Quoted"),
    APPROVED("Approved")
}
