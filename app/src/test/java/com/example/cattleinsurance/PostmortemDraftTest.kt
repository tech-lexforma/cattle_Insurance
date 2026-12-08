package com.example.cattleinsurance

import com.example.cattleinsurance.ui.veterinarian.PostmortemDraft
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PostmortemDraftTest {

    @Test
    fun `test postmortem draft serialization and full control field persistence across steps 1 to 6`() {
        val gson = Gson()
        val draft = PostmortemDraft(
            workId = "PM-TEST-99001",
            farmerName = "Savitha Naik",
            farmerMobile = "+91 98450 11223",
            cattleTag = "KA-09-MD-99001",
            incidentDate = "01 Dec 2026",
            incidentTime = "02:30 PM",
            placeOfDeath = "Shed 02, Mandya",
            symptomsObserved = "Bloating and sudden collapse",
            externalExamNotes = "Rigor mortis present in limbs",
            rigorMortisStatus = "Complete",
            visibleInjuries = "Abrasions on right flank",
            internalExamNotes = "Lungs congested, heart enlarged",
            organConditions = "Liver pale, spleen normal",
            rumenContents = "Fermented feed observed",
            tentativeCauseOfDeath = "Acute bloat / Cardiorespiratory failure",
            diagnosticNotes = "Sample sent to Mandya vet lab",
            certificatePhotoUri = "file:///storage/pm_cert.jpg",
            earTagPhotoUri = "file:///storage/eartag_photo.jpg",
            additionalDocUri = "file:///storage/lab_report.pdf",
            summaryNotes = "Postmortem examination completed by Dr. Kumar V.",
            isFinalDeclarationConfirmed = true,
            currentStep = 5
        )

        // Serialize to JSON
        val json = gson.toJson(draft)
        assertNotNull(json)

        // Deserialize back
        val restored = gson.fromJson(json, PostmortemDraft::class.java)
        assertEquals("PM-TEST-99001", restored.workId)
        assertEquals("Savitha Naik", restored.farmerName)
        assertEquals("Shed 02, Mandya", restored.placeOfDeath)
        assertEquals("Bloating and sudden collapse", restored.symptomsObserved)
        assertEquals("Rigor mortis present in limbs", restored.externalExamNotes)
        assertEquals("Complete", restored.rigorMortisStatus)
        assertEquals("Lungs congested, heart enlarged", restored.internalExamNotes)
        assertEquals("Acute bloat / Cardiorespiratory failure", restored.tentativeCauseOfDeath)
        assertEquals("file:///storage/pm_cert.jpg", restored.certificatePhotoUri)
        assertEquals("file:///storage/lab_report.pdf", restored.additionalDocUri)
        assertTrue(restored.isFinalDeclarationConfirmed)
        assertEquals(5, restored.currentStep)

        // Advance to step 6
        restored.currentStep = 6
        val updatedJson = gson.toJson(restored)

        val finalDraft = gson.fromJson(updatedJson, PostmortemDraft::class.java)
        assertEquals(6, finalDraft.currentStep)
        assertEquals("Postmortem examination completed by Dr. Kumar V.", finalDraft.summaryNotes)
    }

    @Test
    fun `test postmortem draft attachment URI save and restore`() {
        val draft = PostmortemDraft(
            workId = "PM-URI-001",
            farmerName = "Savitha Naik",
            certificatePhotoUri = "content://media/external/images/media/101",
            earTagPhotoUri = "content://media/external/images/media/102",
            additionalDocUri = "content://media/external/docs/media/103",
            currentStep = 5
        )

        val gson = Gson()
        val json = gson.toJson(draft)
        val restored = gson.fromJson(json, PostmortemDraft::class.java)

        assertEquals("content://media/external/images/media/101", restored.certificatePhotoUri)
        assertEquals("content://media/external/images/media/102", restored.earTagPhotoUri)
        assertEquals("content://media/external/docs/media/103", restored.additionalDocUri)
    }
}
