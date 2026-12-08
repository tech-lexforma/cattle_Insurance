package com.example.cattleinsurance

import com.example.cattleinsurance.model.CaseModel
import com.example.cattleinsurance.model.CaseStatus
import com.example.cattleinsurance.model.CaseType
import com.example.cattleinsurance.model.PaymentStatus
import com.example.cattleinsurance.model.TaskType
import com.example.cattleinsurance.repository.UnifiedCaseRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UnifiedCaseRepositoryTest {

    private lateinit var repository: UnifiedCaseRepository

    @Before
    fun setUp() {
        repository = UnifiedCaseRepository()
    }

    @Test
    fun `test initial seed data loaded correctly`() {
        val cases = repository.getAllCases()
        assertTrue("Seed data should contain cases", cases.isNotEmpty())
        val appCase = repository.getCaseById("APP-24521")
        assertNotNull("APP-24521 should exist in seed data", appCase)
        assertEquals(CaseType.ENROLLMENT, appCase?.caseType)
    }

    @Test
    fun `test parent case and child task modeling`() {
        val parentCase = CaseModel(
            caseId = "ENR-PARENT-001",
            caseType = CaseType.ENROLLMENT,
            taskType = TaskType.FIELD_ENROLLMENT,
            farmerId = "FRM-101",
            farmerName = "Parent Farmer",
            animalId = "KA-11001",
            cattleTag = "KA-11001",
            currentStatus = CaseStatus.ENROLLMENT_IN_PROGRESS,
            currentOwnerRole = "EXTENSION_AGENT",
            createdAt = "01 Dec 2026",
            updatedAt = "01 Dec 2026"
        )
        repository.createCase(parentCase)

        val childTaskResult = repository.createChildTask(
            parentCaseId = "ENR-PARENT-001",
            taskType = TaskType.MUZZLE_ENROLLMENT,
            assignedRole = "VETERINARIAN",
            assignedUserId = "VET-505"
        )
        assertTrue(childTaskResult.isSuccess)
        val childTask = childTaskResult.getOrNull()!!
        assertEquals("ENR-PARENT-001", childTask.parentCaseId)
        assertEquals(CaseStatus.MUZZLE_VET_ASSIGNED, childTask.status)

        val updatedParent = repository.getCaseById("ENR-PARENT-001")
        assertNotNull(updatedParent)
        assertEquals(1, updatedParent?.childTasks?.size)

        val updateTaskResult = repository.updateChildTaskStatus(
            taskId = childTask.taskId,
            newStatus = CaseStatus.MUZZLE_VERIFIED,
            notes = "Muzzle verified by Dr. Suresh"
        )
        assertTrue(updateTaskResult.isSuccess)
        val updatedChildTask = updateTaskResult.getOrNull()!!
        assertEquals(CaseStatus.MUZZLE_VERIFIED, updatedChildTask.status)

        val reloadedParent = repository.getCaseById("ENR-PARENT-001")
        assertEquals(CaseStatus.ENROLLMENT_IN_PROGRESS, reloadedParent?.currentStatus)
    }

    @Test
    fun `test EA vet support request and finding return cycle`() {
        val eaEnrollment = CaseModel(
            caseId = "ENR-SUPP-001",
            caseType = CaseType.ENROLLMENT,
            taskType = TaskType.FIELD_ENROLLMENT,
            farmerId = "FRM-202",
            farmerName = "Support Farmer",
            animalId = "KA-22002",
            cattleTag = "KA-22002",
            currentStatus = CaseStatus.ENROLLMENT_IN_PROGRESS,
            currentOwnerRole = "EXTENSION_AGENT",
            createdAt = "01 Dec 2026",
            updatedAt = "01 Dec 2026"
        )
        repository.createCase(eaEnrollment)

        // 1. EA requests Vet support -> parent status = SUPPORT_IN_PROGRESS, owner = EXTENSION_AGENT
        val reqSupportResult = repository.requestVetSupport(
            caseId = "ENR-SUPP-001",
            actorName = "Anil EA",
            reason = "Muzzle issue",
            notes = "Blurry image capture"
        )
        assertTrue(reqSupportResult.isSuccess)
        val caseInSupport = reqSupportResult.getOrNull()!!
        assertEquals(CaseStatus.SUPPORT_IN_PROGRESS, caseInSupport.currentStatus)
        assertEquals("EXTENSION_AGENT", caseInSupport.currentOwnerRole)
        val supportTask = caseInSupport.childTasks.find { it.taskType == TaskType.ENROLLMENT_SUPPORT }
        assertNotNull(supportTask)

        // 2. Vet submits support finding -> child task = SUPPORT_COMPLETED, parent status reverts to ENROLLMENT_IN_PROGRESS, owner = EXTENSION_AGENT
        val vetFindingResult = repository.submitVetSupportResult(
            caseId = "ENR-SUPP-001",
            actorName = "Dr. Suresh",
            notes = "Muzzle print re-scanned and validated."
        )
        assertTrue(vetFindingResult.isSuccess)
        val returnedCase = vetFindingResult.getOrNull()!!
        assertEquals(CaseStatus.ENROLLMENT_IN_PROGRESS, returnedCase.currentStatus)
        assertEquals("EXTENSION_AGENT", returnedCase.currentOwnerRole)

        // 3. EA completes checklist and approves -> ENROLLMENT_APPROVED (policy ACTIVE)
        val approveResult = repository.approveEnrollmentByEa(
            caseId = "ENR-SUPP-001",
            actorName = "Anil EA"
        )
        assertTrue(approveResult.isSuccess)
        val finalApproved = approveResult.getOrNull()!!
        assertEquals(CaseStatus.ENROLLMENT_APPROVED, finalApproved.currentStatus)
        assertEquals("SYSTEM", finalApproved.currentOwnerRole)
    }

    @Test
    fun `test normal EA enrollment approves directly to ACTIVE policy without Camp review`() {
        val newEnrollment = CaseModel(
            caseId = "ENR-DIRECT-001",
            caseType = CaseType.ENROLLMENT,
            taskType = TaskType.FIELD_ENROLLMENT,
            farmerId = "FRM-001",
            farmerName = "Direct Farmer",
            animalId = "KA-99001",
            cattleTag = "KA-99001",
            currentStatus = CaseStatus.ENROLLMENT_IN_PROGRESS,
            currentOwnerRole = "EXTENSION_AGENT",
            createdAt = "01 Dec 2026",
            updatedAt = "01 Dec 2026"
        )
        repository.createCase(newEnrollment)

        val approveResult = repository.approveEnrollmentByEa(
            caseId = "ENR-DIRECT-001",
            actorName = "Anil EA"
        )
        assertTrue(approveResult.isSuccess)
        val approvedCase = approveResult.getOrNull()!!
        assertEquals(CaseStatus.ENROLLMENT_APPROVED, approvedCase.currentStatus)
        assertEquals("SYSTEM", approvedCase.currentOwnerRole)
    }

    @Test
    fun `test vet muzzle verification flow`() {
        val caseModel = CaseModel(
            caseId = "MUZ-TEST-001",
            caseType = CaseType.ENROLLMENT,
            taskType = TaskType.ENROLLMENT_SUPPORT,
            farmerId = "FRM-002",
            farmerName = "Farmer Joe",
            animalId = "KA-88002",
            cattleTag = "KA-88002",
            currentStatus = CaseStatus.SUPPORT_IN_PROGRESS,
            currentOwnerRole = "EXTENSION_AGENT",
            createdAt = "01 Dec 2026",
            updatedAt = "01 Dec 2026"
        )
        repository.createCase(caseModel)

        val result = repository.submitVetMuzzleVerification(
            caseId = "MUZ-TEST-001",
            actorName = "Dr. Suresh",
            isVerified = true,
            notes = "Muzzle pattern quality verified."
        )
        assertTrue(result.isSuccess)
        val updated = result.getOrNull()!!
        assertEquals(CaseStatus.ENROLLMENT_IN_PROGRESS, updated.currentStatus)
        assertEquals("EXTENSION_AGENT", updated.currentOwnerRole)
    }

    @Test
    fun `test vet enrollment inspection flow and camp decision`() {
        val caseModel = CaseModel(
            caseId = "INS-TEST-001",
            caseType = CaseType.ENROLLMENT,
            taskType = TaskType.ENROLLMENT_INSPECTION,
            farmerId = "FRM-003",
            farmerName = "Suresh",
            animalId = "KA-77003",
            cattleTag = "KA-77003",
            currentStatus = CaseStatus.ENROLLMENT_VET_ASSIGNED,
            currentOwnerRole = "VETERINARIAN",
            createdAt = "01 Dec 2026",
            updatedAt = "01 Dec 2026"
        )
        repository.createCase(caseModel)

        val result = repository.submitVetEnrollmentInspection(
            caseId = "INS-TEST-001",
            actorName = "Dr. Kumar",
            notes = "Physical health examination complete."
        )
        assertTrue(result.isSuccess)
        val updated = result.getOrNull()!!
        assertEquals(CaseStatus.ENROLLMENT_VET_REPORT_SUBMITTED, updated.currentStatus)
        assertEquals("CAMP_INCHARGE", updated.currentOwnerRole)

        val campApprove = repository.reviewByCampIncharge(
            caseId = "INS-TEST-001",
            action = "APPROVE"
        )
        assertTrue(campApprove.isFailure)

        val eaApprove = repository.approveEnrollmentByEa(
            caseId = "INS-TEST-001",
            actorName = "Anil EA"
        )
        assertTrue(eaApprove.isSuccess)
        assertEquals(CaseStatus.ENROLLMENT_APPROVED, eaApprove.getOrNull()?.currentStatus)
    }

    @Test
    fun `test claim evidence resubmission and camp review rejection`() {
        val claim = CaseModel(
            caseId = "CLM-EVID-001",
            caseType = CaseType.CLAIM,
            taskType = TaskType.POSTMORTEM,
            farmerId = "FRM-007",
            farmerName = "Anitha",
            animalId = "KA-33007",
            cattleTag = "KA-33007",
            currentStatus = CaseStatus.CLAIM_CORRECTION_REQUIRED,
            currentOwnerRole = "EXTENSION_AGENT",
            createdAt = "01 Dec 2026",
            updatedAt = "01 Dec 2026"
        )
        repository.createCase(claim)

        val resubResult = repository.submitEaCompletion(
            caseId = "CLM-EVID-001",
            actorName = "EA Agent",
            notes = "Re-uploaded clear cattle tag photo"
        )
        assertTrue(resubResult.isSuccess)
        val resubCase = resubResult.getOrNull()!!
        assertEquals(CaseStatus.CLAIM_EVIDENCE_RESUBMITTED, resubCase.currentStatus)
        assertEquals("CAMP_INCHARGE", resubCase.currentOwnerRole)

        val rejResult = repository.reviewByCampIncharge(
            caseId = "CLM-EVID-001",
            action = "REJECT",
            reason = "Tag mismatch in evidence photo"
        )
        assertTrue(rejResult.isSuccess)
        val rejCase = rejResult.getOrNull()!!
        assertEquals(CaseStatus.CAMP_REVIEW_REJECTED, rejCase.currentStatus)
        assertEquals("Tag mismatch in evidence photo", rejCase.rejectionReason)
    }

    @Test
    fun `test reexamination requested full cycle`() {
        val claim = CaseModel(
            caseId = "CLM-REEX-001",
            caseType = CaseType.CLAIM,
            taskType = TaskType.POSTMORTEM,
            farmerId = "FRM-008",
            farmerName = "Gowramma",
            animalId = "KA-22008",
            cattleTag = "KA-22008",
            currentStatus = CaseStatus.CAMP_REVIEW_APPROVED,
            currentOwnerRole = "SENIOR_OFFICER",
            createdAt = "01 Dec 2026",
            updatedAt = "01 Dec 2026"
        )
        repository.createCase(claim)

        val reexamRequest = repository.finalDecisionBySeniorOfficer(
            caseId = "CLM-REEX-001",
            action = "REEXAMINATION",
            reason = "Re-check ear tag photo and doctor notes"
        )
        assertTrue(reexamRequest.isSuccess)
        val reqCase = reexamRequest.getOrNull()!!
        assertEquals(CaseStatus.REEXAMINATION_REQUESTED, reqCase.currentStatus)
        assertEquals("ASSIGNER", reqCase.currentOwnerRole)

        val assignVet = repository.assignPersonnel(
            caseId = "CLM-REEX-001",
            assignedBy = "Office Assistant",
            assignedVetId = "VET-303",
            taskType = TaskType.REEXAMINATION
        )
        assertTrue(assignVet.isSuccess)
        assertEquals(CaseStatus.REEXAMINATION_REQUESTED, assignVet.getOrNull()?.currentStatus)
        assertEquals("VETERINARIAN", assignVet.getOrNull()?.currentOwnerRole)

        val vetReport = repository.submitVetReport(
            caseId = "CLM-REEX-001",
            actorName = "Dr. Suresh",
            notes = "Re-examination complete. Tag verified."
        )
        assertTrue(vetReport.isSuccess)
        assertEquals(CaseStatus.VET_REPORT_SUBMITTED, vetReport.getOrNull()?.currentStatus)
        assertEquals("CAMP_INCHARGE", vetReport.getOrNull()?.currentOwnerRole)

        val campApprove = repository.reviewByCampIncharge(
            caseId = "CLM-REEX-001",
            action = "APPROVE"
        )
        assertTrue(campApprove.isSuccess)
        assertEquals(CaseStatus.CAMP_REVIEW_APPROVED, campApprove.getOrNull()?.currentStatus)

        val seniorApprove = repository.finalDecisionBySeniorOfficer(
            caseId = "CLM-REEX-001",
            action = "APPROVE"
        )
        assertTrue(seniorApprove.isSuccess)
        assertEquals(CaseStatus.CLAIM_APPROVED, seniorApprove.getOrNull()?.currentStatus)
        assertEquals(PaymentStatus.PENDING, seniorApprove.getOrNull()?.paymentStatus)
    }
}
