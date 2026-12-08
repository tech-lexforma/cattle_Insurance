package com.example.cattleinsurance.model

data class CaseTimelineEvent(
    val eventId: String,
    val caseId: String,
    val status: CaseStatus,
    val actorRole: String,
    val actorName: String,
    val note: String,
    val createdAt: String
)
