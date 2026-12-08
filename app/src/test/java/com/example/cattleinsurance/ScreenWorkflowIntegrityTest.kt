package com.example.cattleinsurance

import com.example.cattleinsurance.model.CaseModel
import com.example.cattleinsurance.model.CaseStatus
import com.example.cattleinsurance.model.CaseType
import com.example.cattleinsurance.model.TaskType
import com.example.cattleinsurance.repository.UnifiedCaseRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ScreenWorkflowIntegrityTest {

    private lateinit var repo: UnifiedCaseRepository

    @Before
    fun setUp() {
        repo = UnifiedCaseRepository()
    }

    @Test
    fun testVetDashboard_queriesOnlyVetAssignedTasksAndRoutesByTaskType() {
        val vetCases = repo.getCasesByRole("VETERINARIAN")
        assertTrue("Vet cases should be retrieved for VETERINARIAN role", vetCases.isNotEmpty())

        val postmortemCase = vetCases.find { it.taskType == TaskType.POSTMORTEM }
        assertNotNull("Postmortem task should exist in Vet cases", postmortemCase)
        assertEquals("VETERINARIAN", postmortemCase?.currentOwnerRole)

        val supportCase = vetCases.find { it.taskType == TaskType.ENROLLMENT_SUPPORT || it.taskType == TaskType.MUZZLE_ENROLLMENT }
        if (supportCase != null) {
            assertEquals("VETERINARIAN", supportCase.currentOwnerRole)
        }
    }

    @Test
    fun testEaDashboard_queriesOnlyEaAssignedCasesAndPassesActualCaseId() {
        val eaCases = repo.getCasesByRole("EXTENSION_AGENT")
        assertTrue("EA cases should exist for EXTENSION_AGENT role", eaCases.isNotEmpty())

        val firstCase = eaCases.first()
        assertEquals("EXTENSION_AGENT", firstCase.currentOwnerRole)
        assertTrue("Actual case ID should be non-blank", firstCase.caseId.isNotBlank())
    }

    @Test
    fun testFarmerRequestSubmission_appearsInFarmerAndAssignerQueues() {
        val caseId = "REQ-INTEG-001"
        val requestCase = CaseModel(
            caseId = caseId,
            caseType = CaseType.SERVICE_REQUEST,
            taskType = TaskType.SERVICE_VISIT,
            farmerId = "FRM-000148",
            farmerName = "Ramesh H.",
            animalId = "KA-45217",
            cattleTag = "KA-45217",
            currentStatus = CaseStatus.REQUEST_SUBMITTED,
            currentOwnerRole = "ASSIGNER",
            notes = "Retagging: Damaged ear tag",
            createdAt = "02 Dec 2026",
            updatedAt = "02 Dec 2026"
        )

        repo.createCase(requestCase)

        val farmerRequests = repo.getCasesByFarmer("FRM-000148").filter { it.caseType == CaseType.SERVICE_REQUEST }
        assertTrue("Farmer requests list must contain newly submitted request", farmerRequests.any { it.caseId == caseId })

        val assignerQueue = repo.getCasesByRole("ASSIGNER")
        assertTrue("Assigner queue must contain newly submitted request", assignerQueue.any { it.caseId == caseId })
    }

    @Test
    fun testAssignmentHandoff_updatesOwnerRoleWithoutCompletingParentCase() {
        val caseId = "REQ-ASSIGN-001"
        val newCase = CaseModel(
            caseId = caseId,
            caseType = CaseType.SERVICE_REQUEST,
            taskType = TaskType.SERVICE_VISIT,
            farmerId = "FRM-000148",
            farmerName = "Ramesh H.",
            animalId = "KA-45217",
            cattleTag = "KA-45217",
            currentStatus = CaseStatus.REQUEST_SUBMITTED,
            currentOwnerRole = "ASSIGNER",
            createdAt = "02 Dec 2026",
            updatedAt = "02 Dec 2026"
        )
        repo.createCase(newCase)

        // Assign to Vet
        val assignResult = repo.assignPersonnel(
            caseId = caseId,
            assignedBy = "Office Assistant",
            assignedVetId = "VET-101",
            taskType = TaskType.SERVICE_VISIT
        )

        assertTrue(assignResult.isSuccess)
        val assignedCase = assignResult.getOrNull()!!
        assertEquals("VETERINARIAN", assignedCase.currentOwnerRole)
        assertEquals(CaseStatus.VET_ASSIGNED, assignedCase.currentStatus)

        // Verify assigned task appears only in Vet queue, not in Camp queue
        val vetQueue = repo.getCasesByRole("VETERINARIAN")
        assertTrue(vetQueue.any { it.caseId == caseId })

        val campQueue = repo.getCasesByRole("CAMP_INCHARGE")
        assertTrue(campQueue.none { it.caseId == caseId })
    }
}
