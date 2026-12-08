package com.example.cattleinsurance.model

data class CaseTaskModel(
    val taskId: String,
    val parentCaseId: String,
    val taskType: TaskType,
    val status: CaseStatus,
    val assignedRole: String,
    val assignedUserId: String? = null,
    val dueDate: String? = null,
    val correctionReason: String? = null,
    val timelineEvents: List<CaseTimelineEvent> = emptyList(),
    val createdAt: String,
    val updatedAt: String
)
