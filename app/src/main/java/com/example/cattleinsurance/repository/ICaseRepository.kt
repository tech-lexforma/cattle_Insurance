package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.CaseModel
import com.example.cattleinsurance.model.CaseStatus
import com.example.cattleinsurance.model.CaseTaskModel
import com.example.cattleinsurance.model.CaseTimelineEvent
import com.example.cattleinsurance.model.CaseType
import com.example.cattleinsurance.model.PaymentStatus
import com.example.cattleinsurance.model.TaskType

interface ICaseRepository {
    fun getAllCases(): List<CaseModel>
    fun getCaseById(caseId: String): CaseModel?
    fun getCasesByRole(role: String): List<CaseModel>
    fun getCasesByFarmer(farmerId: String): List<CaseModel>
    fun getCasesByType(type: CaseType): List<CaseModel>
    fun getCasesByTaskType(taskType: TaskType): List<CaseModel>
    fun createCase(caseModel: CaseModel): CaseModel
    fun createChildTask(
        parentCaseId: String,
        taskType: TaskType,
        assignedRole: String,
        assignedUserId: String? = null,
        dueDate: String? = null
    ): Result<CaseTaskModel>

    fun updateChildTaskStatus(
        taskId: String,
        newStatus: CaseStatus,
        notes: String? = null
    ): Result<CaseTaskModel>

    fun requestVetSupport(
        caseId: String,
        actorName: String,
        reason: String,
        notes: String? = null
    ): Result<CaseModel>

    fun submitVetSupportResult(
        caseId: String,
        actorName: String,
        notes: String
    ): Result<CaseModel>

    fun approveEnrollmentByEa(
        caseId: String,
        actorName: String
    ): Result<CaseModel>

    fun assignPersonnel(
        caseId: String,
        assignedBy: String,
        assignedVetId: String? = null,
        assignedEaId: String? = null,
        taskType: TaskType? = null,
        priority: String? = null,
        dueDate: String? = null
    ): Result<CaseModel>

    fun submitEaCompletion(
        caseId: String,
        actorName: String,
        notes: String? = null,
        photos: List<String> = emptyList()
    ): Result<CaseModel>

    fun submitVetMuzzleVerification(
        caseId: String,
        actorName: String,
        isVerified: Boolean,
        notes: String? = null,
        photos: List<String> = emptyList()
    ): Result<CaseModel>

    fun submitVetEnrollmentInspection(
        caseId: String,
        actorName: String,
        notes: String? = null,
        documents: List<String> = emptyList()
    ): Result<CaseModel>

    fun submitVetReport(
        caseId: String,
        actorName: String,
        notes: String? = null,
        documents: List<String> = emptyList()
    ): Result<CaseModel>

    fun reviewByCampIncharge(
        caseId: String,
        action: String, // "APPROVE", "CORRECT", "REJECT"
        reason: String? = null,
        returnOwnerRole: String? = null // "EXTENSION_AGENT" or "VETERINARIAN"
    ): Result<CaseModel>

    fun finalDecisionBySeniorOfficer(
        caseId: String,
        action: String, // "APPROVE", "REJECT", "REEXAMINATION"
        reason: String? = null
    ): Result<CaseModel>

    fun updatePaymentStatus(
        caseId: String,
        newPaymentStatus: PaymentStatus
    ): Result<CaseModel>

    fun addTimelineEvent(caseId: String, event: CaseTimelineEvent): CaseModel?
}
