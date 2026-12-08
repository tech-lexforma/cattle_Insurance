package com.example.cattleinsurance.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.cattleinsurance.model.CaseModel
import com.example.cattleinsurance.model.CaseStatus
import com.example.cattleinsurance.model.CaseTaskModel
import com.example.cattleinsurance.model.CaseTimelineEvent
import com.example.cattleinsurance.model.CaseType
import com.example.cattleinsurance.model.PaymentStatus
import com.example.cattleinsurance.model.TaskType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UnifiedCaseRepository(
    private val context: Context? = null
) : ICaseRepository {

    private val casesMap = LinkedHashMap<String, CaseModel>()
    private val tasksMap = LinkedHashMap<String, CaseTaskModel>()
    private val gson = Gson()
    private val prefName = "unified_case_repository_prefs"
    private val keyCasesData = "key_cases_json_data"
    private val keyTasksData = "key_tasks_json_data"

    init {
        loadFromPersistence()
    }

    private fun getCurrentTimestamp(): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        return sdf.format(Date())
    }

    @Synchronized
    private fun loadFromPersistence() {
        if (context != null) {
            try {
                val prefs: SharedPreferences = context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                val jsonCases = prefs.getString(keyCasesData, null)
                val jsonTasks = prefs.getString(keyTasksData, null)

                if (!jsonCases.isNullOrBlank()) {
                    val type = object : TypeToken<Map<String, CaseModel>>() {}.type
                    val loaded: Map<String, CaseModel>? = gson.fromJson(jsonCases, type)
                    if (!loaded.isNullOrEmpty()) {
                        casesMap.clear()
                        casesMap.putAll(loaded)
                    }
                }

                if (!jsonTasks.isNullOrBlank()) {
                    val taskType = object : TypeToken<Map<String, CaseTaskModel>>() {}.type
                    val loadedTasks: Map<String, CaseTaskModel>? = gson.fromJson(jsonTasks, taskType)
                    if (!loadedTasks.isNullOrEmpty()) {
                        tasksMap.clear()
                        tasksMap.putAll(loadedTasks)
                    }
                }

                if (casesMap.isNotEmpty()) return
            } catch (_: Exception) {}
        }
        seedInitialCases()
        saveToPersistence()
    }

    @Synchronized
    private fun saveToPersistence() {
        if (context != null) {
            try {
                val jsonCases = gson.toJson(casesMap)
                val jsonTasks = gson.toJson(tasksMap)
                val prefs: SharedPreferences = context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                prefs.edit()
                    .putString(keyCasesData, jsonCases)
                    .putString(keyTasksData, jsonTasks)
                    .apply()
            } catch (_: Exception) {}
        }
    }

    private fun seedInitialCases() {
        val now = getCurrentTimestamp()

        val sample1Task = CaseTaskModel(
            taskId = "TASK-24521-1",
            parentCaseId = "APP-24521",
            taskType = TaskType.FIELD_ENROLLMENT,
            status = CaseStatus.ENROLLMENT_IN_PROGRESS,
            assignedRole = "EXTENSION_AGENT",
            assignedUserId = "EA-101",
            createdAt = "18 Nov 2026",
            updatedAt = now
        )

        val sample1 = CaseModel(
            caseId = "APP-24521",
            caseType = CaseType.ENROLLMENT,
            taskType = TaskType.FIELD_ENROLLMENT,
            farmerId = "FRM-000148",
            farmerName = "Ramesh H.",
            animalId = "KA-45217",
            cattleTag = "KA-45217",
            policyId = "POL-99201",
            currentStatus = CaseStatus.ENROLLMENT_IN_PROGRESS,
            currentOwnerRole = "EXTENSION_AGENT",
            assignedExtensionAgentId = "EA-101",
            priority = "HIGH",
            createdAt = "18 Nov 2026",
            updatedAt = now,
            childTasks = listOf(sample1Task),
            timelineEvents = listOf(
                CaseTimelineEvent(
                    eventId = "EVT-001",
                    caseId = "APP-24521",
                    status = CaseStatus.ENROLLMENT_IN_PROGRESS,
                    actorRole = "EXTENSION_AGENT",
                    actorName = "Anil Kumar (EA)",
                    note = "Field enrollment in progress by Extension Agent.",
                    createdAt = "18 Nov 2026"
                )
            )
        )

        val sample2Task = CaseTaskModel(
            taskId = "TASK-006184-1",
            parentCaseId = "PM-006184",
            taskType = TaskType.POSTMORTEM,
            status = CaseStatus.VET_REPORT_SUBMITTED,
            assignedRole = "VETERINARIAN",
            assignedUserId = "VET-202",
            createdAt = "17 Nov 2026",
            updatedAt = now
        )

        val sample2 = CaseModel(
            caseId = "PM-006184",
            caseType = CaseType.CLAIM,
            taskType = TaskType.POSTMORTEM,
            farmerId = "FRM-000152",
            farmerName = "Savitha Naik",
            animalId = "KA-63842",
            cattleTag = "KA-63842",
            policyId = "POL-88123",
            currentStatus = CaseStatus.VET_REPORT_SUBMITTED,
            currentOwnerRole = "CAMP_INCHARGE",
            assignedVetId = "VET-202",
            priority = "URGENT",
            createdAt = "17 Nov 2026",
            updatedAt = now,
            notes = "Postmortem examination performed. Report uploaded.",
            childTasks = listOf(sample2Task),
            timelineEvents = listOf(
                CaseTimelineEvent(
                    eventId = "EVT-101",
                    caseId = "PM-006184",
                    status = CaseStatus.CLAIM_SUBMITTED,
                    actorRole = "FARMER",
                    actorName = "Savitha Naik",
                    note = "Claim submitted due to animal death.",
                    createdAt = "17 Nov 2026"
                ),
                CaseTimelineEvent(
                    eventId = "EVT-102",
                    caseId = "PM-006184",
                    status = CaseStatus.VET_ASSIGNED,
                    actorRole = "ASSIGNER",
                    actorName = "Office Assistant",
                    note = "Assigned to Dr. Kumar V. for postmortem inspection.",
                    createdAt = "17 Nov 2026"
                ),
                CaseTimelineEvent(
                    eventId = "EVT-103",
                    caseId = "PM-006184",
                    status = CaseStatus.VET_REPORT_SUBMITTED,
                    actorRole = "VETERINARIAN",
                    actorName = "Dr. Kumar V.",
                    note = "Postmortem certificate and findings submitted.",
                    createdAt = "18 Nov 2026"
                )
            )
        )

        val sample3 = CaseModel(
            caseId = "REQ-004519",
            caseType = CaseType.SERVICE_REQUEST,
            taskType = TaskType.SERVICE_VISIT,
            farmerId = "FRM-000136",
            farmerName = "Mahesh B.",
            animalId = "KA-38129",
            cattleTag = "KA-38129",
            policyId = "POL-77102",
            currentStatus = CaseStatus.REQUEST_SUBMITTED,
            currentOwnerRole = "ASSIGNER",
            priority = "MEDIUM",
            createdAt = "19 Nov 2026",
            updatedAt = now,
            notes = "Ear tag replacement requested by farmer.",
            timelineEvents = listOf(
                CaseTimelineEvent(
                    eventId = "EVT-201",
                    caseId = "REQ-004519",
                    status = CaseStatus.REQUEST_SUBMITTED,
                    actorRole = "FARMER",
                    actorName = "Mahesh B.",
                    note = "Retagging request submitted.",
                    createdAt = "19 Nov 2026"
                )
            )
        )

        val sample4 = CaseModel(
            caseId = "CLM-2024-0814",
            caseType = CaseType.CLAIM,
            taskType = TaskType.POSTMORTEM,
            farmerId = "FRM-000148",
            farmerName = "Lakshmi Devi",
            animalId = "KA-67890",
            cattleTag = "KA-67890",
            policyId = "POL-44129",
            currentStatus = CaseStatus.CAMP_REVIEW_APPROVED,
            currentOwnerRole = "SENIOR_OFFICER",
            assignedVetId = "VET-202",
            priority = "HIGH",
            createdAt = "15 Nov 2026",
            updatedAt = now,
            notes = "Recommended for claim approval by Camp In-charge.",
            timelineEvents = listOf(
                CaseTimelineEvent(
                    eventId = "EVT-301",
                    caseId = "CLM-2024-0761",
                    status = CaseStatus.CLAIM_SUBMITTED,
                    actorRole = "FARMER",
                    actorName = "Lakshmi Devi",
                    note = "Claim submitted.",
                    createdAt = "15 Nov 2026"
                ),
                CaseTimelineEvent(
                    eventId = "EVT-302",
                    caseId = "CLM-2024-0761",
                    status = CaseStatus.CAMP_REVIEW_APPROVED,
                    actorRole = "CAMP_INCHARGE",
                    actorName = "Camp In-charge",
                    note = "Approved by Camp In-charge. Forwarded to Senior Officer for final decision.",
                    createdAt = "16 Nov 2026"
                )
            )
        )

        val sample5 = CaseModel(
            caseId = "PM-006185",
            caseType = CaseType.CLAIM,
            taskType = TaskType.POSTMORTEM,
            farmerId = "FRM-000155",
            farmerName = "Savitha Naik",
            animalId = "KA-63845",
            cattleTag = "KA-63845",
            policyId = "POL-88125",
            currentStatus = CaseStatus.POSTMORTEM_ASSIGNED,
            currentOwnerRole = "VETERINARIAN",
            assignedVetId = "VET-202",
            priority = "URGENT",
            createdAt = "18 Nov 2026",
            updatedAt = now,
            notes = "Assigned for Postmortem Examination."
        )

        casesMap[sample1.caseId] = sample1
        casesMap[sample2.caseId] = sample2
        casesMap[sample3.caseId] = sample3
        casesMap[sample4.caseId] = sample4
        casesMap[sample5.caseId] = sample5

        tasksMap[sample1Task.taskId] = sample1Task
        tasksMap[sample2Task.taskId] = sample2Task
    }

    @Synchronized
    override fun getAllCases(): List<CaseModel> {
        return casesMap.values.toList()
    }

    @Synchronized
    override fun getCaseById(caseId: String): CaseModel? {
        return casesMap[caseId]
    }

    @Synchronized
    override fun getCasesByRole(role: String): List<CaseModel> {
        val uppercaseRole = role.uppercase()
        return casesMap.values.filter { it.currentOwnerRole.uppercase() == uppercaseRole }
    }

    @Synchronized
    override fun getCasesByFarmer(farmerId: String): List<CaseModel> {
        return casesMap.values.filter { it.farmerId.equals(farmerId, ignoreCase = true) }
    }

    @Synchronized
    override fun getCasesByType(type: CaseType): List<CaseModel> {
        return casesMap.values.filter { it.caseType == type }
    }

    @Synchronized
    override fun getCasesByTaskType(taskType: TaskType): List<CaseModel> {
        return casesMap.values.filter { it.taskType == taskType }
    }

    @Synchronized
    override fun createCase(caseModel: CaseModel): CaseModel {
        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseModel.caseId,
            status = caseModel.currentStatus,
            actorRole = caseModel.currentOwnerRole,
            actorName = caseModel.farmerName,
            note = "${caseModel.caseType.name} created.",
            createdAt = getCurrentTimestamp()
        )
        val updatedTimeline = caseModel.timelineEvents + event
        val finalCase = caseModel.copy(timelineEvents = updatedTimeline)
        casesMap[finalCase.caseId] = finalCase
        saveToPersistence()
        return finalCase
    }

    @Synchronized
    override fun createChildTask(
        parentCaseId: String,
        taskType: TaskType,
        assignedRole: String,
        assignedUserId: String?,
        dueDate: String?
    ): Result<CaseTaskModel> {
        val parent = casesMap[parentCaseId] ?: return Result.failure(IllegalArgumentException("Parent case not found: $parentCaseId"))

        val taskId = "TASK-${parentCaseId}-${System.currentTimeMillis().toString().takeLast(4)}"
        val initialStatus = when (taskType) {
            TaskType.FIELD_ENROLLMENT -> CaseStatus.ENROLLMENT_ASSIGNED
            TaskType.ENROLLMENT_SUPPORT -> CaseStatus.SUPPORT_REQUESTED
            TaskType.MUZZLE_ENROLLMENT -> CaseStatus.MUZZLE_VET_ASSIGNED
            TaskType.ENROLLMENT_INSPECTION -> CaseStatus.ENROLLMENT_VET_ASSIGNED
            TaskType.POSTMORTEM -> CaseStatus.POSTMORTEM_ASSIGNED
            TaskType.REEXAMINATION -> CaseStatus.REEXAMINATION_REQUESTED
            TaskType.SERVICE_VISIT -> CaseStatus.VET_ASSIGNED
        }

        val newTask = CaseTaskModel(
            taskId = taskId,
            parentCaseId = parentCaseId,
            taskType = taskType,
            status = initialStatus,
            assignedRole = assignedRole,
            assignedUserId = assignedUserId,
            dueDate = dueDate ?: parent.dueDate,
            createdAt = getCurrentTimestamp(),
            updatedAt = getCurrentTimestamp()
        )

        tasksMap[taskId] = newTask

        val updatedParent = parent.copy(
            childTasks = parent.childTasks + newTask,
            updatedAt = getCurrentTimestamp()
        )
        casesMap[parentCaseId] = updatedParent
        saveToPersistence()
        return Result.success(newTask)
    }

    @Synchronized
    override fun updateChildTaskStatus(
        taskId: String,
        newStatus: CaseStatus,
        notes: String?
    ): Result<CaseTaskModel> {
        val existingTask = tasksMap[taskId] ?: return Result.failure(IllegalArgumentException("Child task not found: $taskId"))
        val updatedTask = existingTask.copy(
            status = newStatus,
            correctionReason = if (newStatus.name.contains("CORRECTION")) notes else existingTask.correctionReason,
            updatedAt = getCurrentTimestamp()
        )
        tasksMap[taskId] = updatedTask

        val parent = casesMap[existingTask.parentCaseId]
        if (parent != null) {
            val updatedTasksList = parent.childTasks.map { if (it.taskId == taskId) updatedTask else it }
            val updatedParent = parent.copy(
                childTasks = updatedTasksList,
                updatedAt = getCurrentTimestamp()
            )
            casesMap[parent.caseId] = updatedParent
        }
        saveToPersistence()
        return Result.success(updatedTask)
    }

    @Synchronized
    override fun requestVetSupport(
        caseId: String,
        actorName: String,
        reason: String,
        notes: String?
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        createChildTask(
            parentCaseId = caseId,
            taskType = TaskType.ENROLLMENT_SUPPORT,
            assignedRole = "VETERINARIAN"
        )

        val latestCase = casesMap[caseId]!!
        val newStatus = CaseStatus.SUPPORT_IN_PROGRESS
        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "EXTENSION_AGENT",
            actorName = actorName,
            note = "EA requested Vet support: $reason. ${notes ?: ""}".trim(),
            createdAt = getCurrentTimestamp()
        )

        val updated = latestCase.copy(
            currentStatus = newStatus,
            currentOwnerRole = "EXTENSION_AGENT",
            notes = if (!notes.isNullOrBlank()) "Support needed: $reason - $notes" else existing.notes,
            updatedAt = getCurrentTimestamp(),
            timelineEvents = latestCase.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun submitVetSupportResult(
        caseId: String,
        actorName: String,
        notes: String
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        val childTask = existing.childTasks.find { it.taskType == TaskType.ENROLLMENT_SUPPORT }
        if (childTask != null) {
            updateChildTaskStatus(childTask.taskId, CaseStatus.SUPPORT_COMPLETED, notes)
        }

        val newStatus = CaseStatus.ENROLLMENT_IN_PROGRESS
        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "VETERINARIAN",
            actorName = actorName,
            note = "Vet submitted support finding: $notes. Ownership returned to Extension Agent.",
            createdAt = getCurrentTimestamp()
        )

        val updated = existing.copy(
            currentStatus = newStatus,
            currentOwnerRole = "EXTENSION_AGENT",
            notes = "Vet support finding: $notes",
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun approveEnrollmentByEa(
        caseId: String,
        actorName: String
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        if (context != null) {
            try {
                val prefs = context.getSharedPreferences("cattle_insurance_session", Context.MODE_PRIVATE)
                val json = prefs.getString("enrollment_draft_$caseId", null)
                if (!json.isNullOrBlank()) {
                    val draft = gson.fromJson(json, com.example.cattleinsurance.ui.extendedagent.FarmerEnrollmentDraft::class.java)
                    if (draft != null && !draft.isAllMandatoryStepsCompleted()) {
                        val incomplete = draft.getIncompleteMandatorySteps().joinToString(", ")
                        return Result.failure(IllegalArgumentException("Cannot approve: incomplete steps: $incomplete"))
                    }
                }
            } catch (_: Exception) {}
        }

        val newStatus = CaseStatus.ENROLLMENT_APPROVED
        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "EXTENSION_AGENT",
            actorName = actorName,
            note = "Extension Agent approved new insured animal enrollment. Policy is now active.",
            createdAt = getCurrentTimestamp()
        )

        val updated = existing.copy(
            currentStatus = newStatus,
            currentOwnerRole = "SYSTEM",
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun assignPersonnel(
        caseId: String,
        assignedBy: String,
        assignedVetId: String?,
        assignedEaId: String?,
        taskType: TaskType?,
        priority: String?,
        dueDate: String?
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        val targetTaskType = taskType ?: existing.taskType
        val newStatus: CaseStatus
        val newOwnerRole: String

        if (!assignedVetId.isNullOrBlank()) {
            newOwnerRole = "VETERINARIAN"
            newStatus = when (targetTaskType) {
                TaskType.ENROLLMENT_SUPPORT -> CaseStatus.SUPPORT_REQUESTED
                TaskType.MUZZLE_ENROLLMENT -> CaseStatus.MUZZLE_VET_ASSIGNED
                TaskType.ENROLLMENT_INSPECTION -> CaseStatus.ENROLLMENT_VET_ASSIGNED
                TaskType.POSTMORTEM -> CaseStatus.POSTMORTEM_ASSIGNED
                TaskType.REEXAMINATION -> CaseStatus.REEXAMINATION_REQUESTED
                else -> CaseStatus.VET_ASSIGNED
            }
        } else if (!assignedEaId.isNullOrBlank()) {
            newOwnerRole = "EXTENSION_AGENT"
            newStatus = when (targetTaskType) {
                TaskType.FIELD_ENROLLMENT -> CaseStatus.ENROLLMENT_ASSIGNED
                else -> CaseStatus.EA_ASSIGNED
            }
        } else {
            return Result.failure(IllegalArgumentException("Must specify a Veterinarian or Extension Agent to assign"))
        }

        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "ASSIGNER",
            actorName = assignedBy,
            note = "Assigned personnel to ${targetTaskType.label}. Status set to ${newStatus.label}.",
            createdAt = getCurrentTimestamp()
        )

        createChildTask(
            parentCaseId = caseId,
            taskType = targetTaskType,
            assignedRole = newOwnerRole,
            assignedUserId = assignedVetId ?: assignedEaId,
            dueDate = dueDate
        )

        val updated = casesMap[caseId]!!.copy(
            taskType = targetTaskType,
            currentStatus = newStatus,
            currentOwnerRole = newOwnerRole,
            assignedById = assignedBy,
            assignedVetId = assignedVetId ?: existing.assignedVetId,
            assignedExtensionAgentId = assignedEaId ?: existing.assignedExtensionAgentId,
            priority = priority ?: existing.priority,
            dueDate = dueDate ?: existing.dueDate,
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun submitEaCompletion(
        caseId: String,
        actorName: String,
        notes: String?,
        photos: List<String>
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        val newStatus: CaseStatus
        val newOwnerRole: String

        when (existing.caseType) {
            CaseType.ENROLLMENT -> {
                newStatus = CaseStatus.ENROLLMENT_APPROVED
                newOwnerRole = "SYSTEM"
            }
            CaseType.SERVICE_REQUEST -> {
                newStatus = CaseStatus.REQUEST_AWAITING_REVIEW
                newOwnerRole = "CAMP_INCHARGE"
            }
            CaseType.CLAIM, CaseType.REEXAMINATION -> {
                newStatus = CaseStatus.CLAIM_EVIDENCE_RESUBMITTED
                newOwnerRole = "CAMP_INCHARGE"
            }
        }

        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "EXTENSION_AGENT",
            actorName = actorName,
            note = notes ?: "Extension Agent completed field task / evidence resubmission.",
            createdAt = getCurrentTimestamp()
        )

        val updated = existing.copy(
            currentStatus = newStatus,
            currentOwnerRole = newOwnerRole,
            notes = if (!notes.isNullOrBlank()) notes else existing.notes,
            photos = (existing.photos + photos).distinct(),
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun submitVetMuzzleVerification(
        caseId: String,
        actorName: String,
        isVerified: Boolean,
        notes: String?,
        photos: List<String>
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        val supportTask = existing.childTasks.find { it.taskType == TaskType.ENROLLMENT_SUPPORT }
        val muzzleTask = existing.childTasks.find { it.taskType == TaskType.MUZZLE_ENROLLMENT }

        val isSupportFlow = supportTask != null || existing.currentStatus == CaseStatus.SUPPORT_IN_PROGRESS || existing.currentStatus == CaseStatus.ENROLLMENT_IN_PROGRESS

        if (supportTask != null) {
            updateChildTaskStatus(supportTask.taskId, CaseStatus.SUPPORT_COMPLETED, notes)
        }
        if (muzzleTask != null) {
            updateChildTaskStatus(muzzleTask.taskId, if (isVerified) CaseStatus.MUZZLE_VERIFIED else CaseStatus.MUZZLE_CORRECTION_REQUIRED, notes)
        }

        val newOwnerRole = if (isSupportFlow) "EXTENSION_AGENT" else "CAMP_INCHARGE"
        val finalStatus = if (isSupportFlow) {
            CaseStatus.ENROLLMENT_IN_PROGRESS
        } else if (isVerified) {
            CaseStatus.MUZZLE_VERIFIED
        } else {
            CaseStatus.MUZZLE_CORRECTION_REQUIRED
        }

        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = finalStatus,
            actorRole = "VETERINARIAN",
            actorName = actorName,
            note = notes ?: if (isVerified) "Muzzle support finding verified by Veterinarian. Returned to Extension Agent." else "Muzzle print correction required.",
            createdAt = getCurrentTimestamp()
        )

        val updated = casesMap[caseId]!!.copy(
            currentStatus = finalStatus,
            currentOwnerRole = newOwnerRole,
            notes = if (!notes.isNullOrBlank()) notes else existing.notes,
            photos = (existing.photos + photos).distinct(),
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun submitVetEnrollmentInspection(
        caseId: String,
        actorName: String,
        notes: String?,
        documents: List<String>
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        val childTask = existing.childTasks.find { it.taskType == TaskType.ENROLLMENT_INSPECTION }
        if (childTask != null) {
            updateChildTaskStatus(childTask.taskId, CaseStatus.ENROLLMENT_VET_REPORT_SUBMITTED, notes)
        }

        val newStatus = CaseStatus.ENROLLMENT_VET_REPORT_SUBMITTED
        val newOwnerRole = "CAMP_INCHARGE"

        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "VETERINARIAN",
            actorName = actorName,
            note = notes ?: "Enrollment health inspection report submitted by Veterinarian.",
            createdAt = getCurrentTimestamp()
        )

        val updated = existing.copy(
            currentStatus = newStatus,
            currentOwnerRole = newOwnerRole,
            notes = if (!notes.isNullOrBlank()) notes else existing.notes,
            documents = (existing.documents + documents).distinct(),
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun submitVetReport(
        caseId: String,
        actorName: String,
        notes: String?,
        documents: List<String>
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        val newStatus: CaseStatus
        val newOwnerRole = "CAMP_INCHARGE"

        when (existing.caseType) {
            CaseType.SERVICE_REQUEST -> {
                newStatus = CaseStatus.REQUEST_AWAITING_REVIEW
            }
            CaseType.CLAIM, CaseType.REEXAMINATION, CaseType.ENROLLMENT -> {
                newStatus = CaseStatus.VET_REPORT_SUBMITTED
            }
        }

        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "VETERINARIAN",
            actorName = actorName,
            note = notes ?: "Veterinary inspection / report submitted.",
            createdAt = getCurrentTimestamp()
        )

        val updated = existing.copy(
            currentStatus = newStatus,
            currentOwnerRole = newOwnerRole,
            notes = if (!notes.isNullOrBlank()) notes else existing.notes,
            documents = (existing.documents + documents).distinct(),
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun reviewByCampIncharge(
        caseId: String,
        action: String,
        reason: String?,
        returnOwnerRole: String?
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        if (existing.caseType == CaseType.ENROLLMENT) {
            return Result.failure(IllegalArgumentException("Normal enrollment lifecycle is managed directly by Extension Agent."))
        }

        val newStatus: CaseStatus
        val newOwnerRole: String
        var rejReason: String? = existing.rejectionReason
        var corrReason: String? = existing.correctionReason

        when (action.uppercase()) {
            "APPROVE" -> {
                when (existing.caseType) {
                    CaseType.SERVICE_REQUEST -> {
                        newStatus = CaseStatus.REQUEST_RESOLVED
                        newOwnerRole = "FARMER"
                    }
                    CaseType.CLAIM, CaseType.REEXAMINATION -> {
                        newStatus = CaseStatus.CAMP_REVIEW_APPROVED
                        newOwnerRole = "SENIOR_OFFICER"
                    }
                    else -> return Result.failure(IllegalArgumentException("Normal enrollment lifecycle is managed directly by Extension Agent."))
                }
            }
            "CORRECT" -> {
                if (reason.isNullOrBlank()) {
                    return Result.failure(IllegalArgumentException("Correction reason is required"))
                }
                corrReason = reason
                when (existing.caseType) {
                    CaseType.SERVICE_REQUEST -> {
                        newStatus = CaseStatus.REQUEST_CORRECTION_REQUIRED
                        newOwnerRole = returnOwnerRole ?: "EXTENSION_AGENT"
                    }
                    CaseType.CLAIM, CaseType.REEXAMINATION -> {
                        newStatus = CaseStatus.CLAIM_CORRECTION_REQUIRED
                        newOwnerRole = returnOwnerRole ?: "VETERINARIAN"
                    }
                    else -> return Result.failure(IllegalArgumentException("Normal enrollment lifecycle is managed directly by Extension Agent."))
                }
            }
            "REJECT" -> {
                if (reason.isNullOrBlank()) {
                    return Result.failure(IllegalArgumentException("Rejection reason is required"))
                }
                rejReason = reason
                when (existing.caseType) {
                    CaseType.SERVICE_REQUEST -> {
                        newStatus = CaseStatus.REQUEST_REJECTED
                        newOwnerRole = "SYSTEM"
                    }
                    CaseType.CLAIM, CaseType.REEXAMINATION -> {
                        newStatus = CaseStatus.CAMP_REVIEW_REJECTED
                        newOwnerRole = "SYSTEM"
                    }
                    else -> return Result.failure(IllegalArgumentException("Normal enrollment lifecycle is managed directly by Extension Agent."))
                }
            }
            else -> return Result.failure(IllegalArgumentException("Invalid action: $action"))
        }

        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "CAMP_INCHARGE",
            actorName = "Camp In-charge",
            note = "Review action: $action. ${reason ?: ""}".trim(),
            createdAt = getCurrentTimestamp()
        )

        val updated = existing.copy(
            currentStatus = newStatus,
            currentOwnerRole = newOwnerRole,
            rejectionReason = rejReason,
            correctionReason = corrReason,
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun finalDecisionBySeniorOfficer(
        caseId: String,
        action: String,
        reason: String?
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        val newStatus: CaseStatus
        val newOwnerRole: String
        var newPayStatus: PaymentStatus = existing.paymentStatus
        var rejReason: String? = existing.rejectionReason

        when (action.uppercase()) {
            "APPROVE" -> {
                newStatus = CaseStatus.CLAIM_APPROVED
                newOwnerRole = "PAYOUT"
                newPayStatus = PaymentStatus.PENDING
            }
            "REJECT" -> {
                if (reason.isNullOrBlank()) {
                    return Result.failure(IllegalArgumentException("Rejection reason is required"))
                }
                newStatus = CaseStatus.CLAIM_REJECTED
                newOwnerRole = "SYSTEM"
                rejReason = reason
            }
            "REEXAMINATION" -> {
                newStatus = CaseStatus.REEXAMINATION_REQUESTED
                newOwnerRole = "ASSIGNER"
                createChildTask(
                    parentCaseId = caseId,
                    taskType = TaskType.REEXAMINATION,
                    assignedRole = "ASSIGNER"
                )
            }
            else -> return Result.failure(IllegalArgumentException("Invalid action: $action"))
        }

        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "SENIOR_OFFICER",
            actorName = "Senior Officer",
            note = "Senior Officer decision: $action. ${reason ?: ""}".trim(),
            createdAt = getCurrentTimestamp()
        )

        val updated = casesMap[caseId]!!.copy(
            currentStatus = newStatus,
            currentOwnerRole = newOwnerRole,
            paymentStatus = newPayStatus,
            rejectionReason = rejReason,
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun updatePaymentStatus(
        caseId: String,
        newPaymentStatus: PaymentStatus
    ): Result<CaseModel> {
        val existing = casesMap[caseId] ?: return Result.failure(IllegalArgumentException("Case not found: $caseId"))

        val newStatus = if (newPaymentStatus == PaymentStatus.PAID) {
            CaseStatus.CLAIM_PAID
        } else {
            existing.currentStatus
        }

        val event = CaseTimelineEvent(
            eventId = "EVT-${System.currentTimeMillis()}",
            caseId = caseId,
            status = newStatus,
            actorRole = "PAYOUT",
            actorName = "Payout System",
            note = "Payment status updated to ${newPaymentStatus.label}.",
            createdAt = getCurrentTimestamp()
        )

        val updated = existing.copy(
            currentStatus = newStatus,
            paymentStatus = newPaymentStatus,
            updatedAt = getCurrentTimestamp(),
            timelineEvents = existing.timelineEvents + event
        )

        casesMap[caseId] = updated
        saveToPersistence()
        return Result.success(updated)
    }

    @Synchronized
    override fun addTimelineEvent(caseId: String, event: CaseTimelineEvent): CaseModel? {
        val existing = casesMap[caseId] ?: return null
        val updated = existing.copy(
            timelineEvents = existing.timelineEvents + event,
            updatedAt = getCurrentTimestamp()
        )
        casesMap[caseId] = updated
        saveToPersistence()
        return updated
    }
}
