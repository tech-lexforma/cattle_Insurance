package com.example.cattleinsurance.model

enum class ClaimStatus {
    PM_PENDING, REVIEW, APPROVED, PAID, REJECTED
}

data class TimelineStepModel(
    val title: String,
    val date: String,
    val isCompleted: Boolean = true,
    val stepStatusType: String = "completed"
)

data class ClaimModel(
    val claimId: String,
    val farmerName: String,
    val amount: String,
    val status: ClaimStatus,
    val statusLabel: String,
    val pendingDays: String? = null,
    val dateSubmitted: String = "12 Aug 2024",
    val animalId: String = "KA-67890",
    val description: String = "Animal dead",
    val timelineSteps: List<TimelineStepModel> = emptyList()
)
