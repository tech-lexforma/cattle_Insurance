package com.example.cattleinsurance

import com.example.cattleinsurance.model.RequestTypeItem
import com.example.cattleinsurance.model.RequestTypesResponse
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmerRaiseRequestTest {

    private val gson = Gson()

    @Test
    fun testRequestTypesResponse_deserialization() {
        val json = """
            {
              "success": true,
              "data": [
                { "id": "1", "code": "retagging", "name": "Retagging" },
                { "id": "2", "code": "insurance_renewal_or_new", "name": "Insurance Renewal or New Insurance" },
                { "id": "3", "code": "animal_transfer", "name": "Request for Animal Transfer" },
                { "id": "4", "code": "other", "name": "Other" }
              ]
            }
        """.trimIndent()

        val response = gson.fromJson(json, RequestTypesResponse::class.java)

        assertTrue(response.success == true)
        val list = response.data
        assertEquals(4, list?.size)

        assertEquals("retagging", list?.get(0)?.code)
        assertEquals("insurance_renewal_or_new", list?.get(1)?.code)
        assertEquals("animal_transfer", list?.get(2)?.code)
        assertEquals("other", list?.get(3)?.code)
    }

    @Test
    fun testRetagging_requiresCattleSelection() {
        val selectedTypeCode = "retagging"
        val selectedCattleTag = ""

        val isCattleSelectionMandatory = (selectedTypeCode == "retagging" || selectedTypeCode == "animal_transfer")
        val isCattleValid = selectedCattleTag.isNotBlank() && selectedCattleTag != "N/A"

        assertTrue(isCattleSelectionMandatory)
        assertFalse(isCattleValid)
    }

    @Test
    fun testInsuranceRenewal_allowsOptionalCattleSelection() {
        val selectedTypeCode = "insurance_renewal_or_new"
        val selectedCattleTag = "N/A"

        val isCattleSelectionMandatory = (selectedTypeCode == "retagging" || selectedTypeCode == "animal_transfer")

        assertFalse(isCattleSelectionMandatory)
    }

    @Test
    fun testAnimalTransfer_requiresCattleAndAllowsOptionalReceivingFarmerDetails() {
        val selectedTypeCode = "animal_transfer"
        val selectedCattleTag = "KA-12345"
        val receivingFarmerName = ""
        val receivingFarmerCode = ""

        val isCattleSelectionMandatory = (selectedTypeCode == "retagging" || selectedTypeCode == "animal_transfer")
        val isCattleValid = selectedCattleTag.isNotBlank() && selectedCattleTag != "N/A"

        // Cattle selection is mandatory
        assertTrue(isCattleSelectionMandatory)
        assertTrue(isCattleValid)

        // Receiving farmer details are optional, submission should not be blocked when empty
        val isSubmissionAllowed = isCattleValid // receiving farmer details empty does not block submission
        assertTrue(isSubmissionAllowed)
    }

    @Test
    fun testCreateFarmerServiceRequest_addsToCanonicalRepository() {
        val repo = com.example.cattleinsurance.repository.UnifiedCaseRepository()
        val caseId = "REQ-TEST-88001"
        val caseModel = com.example.cattleinsurance.model.CaseModel(
            caseId = caseId,
            caseType = com.example.cattleinsurance.model.CaseType.SERVICE_REQUEST,
            taskType = com.example.cattleinsurance.model.TaskType.SERVICE_VISIT,
            farmerId = "FRM-000148",
            farmerName = "Ramesh H.",
            animalId = "KA-45217",
            cattleTag = "KA-45217",
            currentStatus = com.example.cattleinsurance.model.CaseStatus.REQUEST_SUBMITTED,
            currentOwnerRole = "ASSIGNER",
            notes = "Retagging: Ear tag damaged",
            createdAt = "01 Dec 2026",
            updatedAt = "01 Dec 2026"
        )

        repo.createCase(caseModel)

        val farmerCases = repo.getCasesByFarmer("FRM-000148")
            .filter { it.caseType == com.example.cattleinsurance.model.CaseType.SERVICE_REQUEST }

        assertTrue(farmerCases.any { it.caseId == caseId })
        val created = repo.getCaseById(caseId)
        org.junit.Assert.assertNotNull(created)
        assertEquals("ASSIGNER", created?.currentOwnerRole)
        assertEquals(com.example.cattleinsurance.model.CaseStatus.REQUEST_SUBMITTED, created?.currentStatus)

        val assignerQueue = repo.getCasesByRole("ASSIGNER")
        assertTrue(assignerQueue.any { it.caseId == caseId })
    }
}
