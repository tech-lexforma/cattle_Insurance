package com.example.cattleinsurance.model

data class ReexaminationRequest(
    val id: String,
    val title: String,
    val workCode: String,
    val status: CampReviewStatus,
    val statusText: String,
    val farmerName: String,
    val cattleTag: String,
    val requestedBy: String,
    val reasonNote: String,
    val editSections: List<String> = emptyList(),
    val remarks: String? = null,
    val timestamp: String = "Today"
)
