package com.example.cattleinsurance

import com.example.cattleinsurance.model.CaseModel
import com.example.cattleinsurance.model.CaseStatus
import com.example.cattleinsurance.model.CaseType
import com.example.cattleinsurance.model.QuoteStatus
import com.example.cattleinsurance.model.TaskType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValuationQuoteTest {

    @Test
    fun testCaseModel_quoteFieldsDefaultToNullAndPendingConfiguration() {
        val caseModel = CaseModel(
            caseId = "ENR-VAL-001",
            caseType = CaseType.ENROLLMENT,
            taskType = TaskType.FIELD_ENROLLMENT,
            farmerId = "FRM-001",
            farmerName = "Test Farmer",
            animalId = "KA-99001",
            cattleTag = "KA-99001",
            currentStatus = CaseStatus.ENROLLMENT_IN_PROGRESS,
            currentOwnerRole = "EXTENSION_AGENT",
            createdAt = "02 Dec 2026",
            updatedAt = "02 Dec 2026"
        )

        // Verify quote fields are null by default (no fabricated amount)
        assertNull(caseModel.sumInsured)
        assertNull(caseModel.premiumAmount)
        assertNull(caseModel.subsidyAmount)
        assertNull(caseModel.farmerPayableAmount)
        assertEquals(QuoteStatus.PENDING_CONFIGURATION, caseModel.quoteStatus)
    }

    @Test
    fun testCaseModel_populatesQuoteFieldsWhenPricingApiSupplied() {
        val quotedCase = CaseModel(
            caseId = "ENR-VAL-002",
            caseType = CaseType.ENROLLMENT,
            taskType = TaskType.FIELD_ENROLLMENT,
            farmerId = "FRM-002",
            farmerName = "Quoted Farmer",
            animalId = "KA-88002",
            cattleTag = "KA-88002",
            currentStatus = CaseStatus.ENROLLMENT_APPROVED,
            currentOwnerRole = "SYSTEM",
            createdAt = "02 Dec 2026",
            updatedAt = "02 Dec 2026",
            sumInsured = "₹75,000",
            premiumAmount = "₹3,000",
            subsidyAmount = "₹1,500",
            farmerPayableAmount = "₹1,500",
            quoteStatus = QuoteStatus.APPROVED
        )

        assertEquals("₹75,000", quotedCase.sumInsured)
        assertEquals("₹3,000", quotedCase.premiumAmount)
        assertEquals("₹1,500", quotedCase.subsidyAmount)
        assertEquals("₹1,500", quotedCase.farmerPayableAmount)
        assertEquals(QuoteStatus.APPROVED, quotedCase.quoteStatus)
    }
}
