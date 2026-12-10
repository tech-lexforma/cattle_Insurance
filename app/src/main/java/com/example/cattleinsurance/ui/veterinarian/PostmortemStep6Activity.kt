package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.PdfHelper
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class PostmortemStep6Activity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvFarmerName: TextView
    private lateinit var tvWorkId: TextView
    private lateinit var btnBackToEdit: View
    private lateinit var btnSubmitReport: Button

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_step6)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvWorkId = findViewById(R.id.tvWorkId)
        btnBackToEdit = findViewById(R.id.btnBackToEdit)
        btnSubmitReport = findViewById(R.id.btnSubmitReport)

        val workId = intent.getStringExtra("WORK_ID")
        if (workId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work ID missing. Please select a valid task from your queue."
            )
            return
        }

        val farmerName = intent.getStringExtra("FARMER_NAME").orEmpty().ifBlank { "Farmer details unavailable" }

        tvWorkId.text = workId
        tvFarmerName.text = farmerName

        val draft = PostmortemDraft.load(this, workId)
        if (draft != null) {
            tvFarmerName.text = draft.farmerName.ifBlank { farmerName }
            findViewById<TextView>(R.id.tvReviewRequester).text = draft.farmerName.ifBlank { "Not recorded" }
            findViewById<TextView>(R.id.tvReviewVillage).text = draft.placeOfDeath.ifBlank { "Not recorded" }
            findViewById<TextView>(R.id.tvReviewTaluk).text = "GPS captured"
            findViewById<TextView>(R.id.tvReviewDistrict).text = "GPS verified"
            val gps = if (draft.examinationLatitude != null && draft.examinationLongitude != null) {
                "%.6f, %.6f • ±%d m".format(java.util.Locale.US, draft.examinationLatitude, draft.examinationLongitude, draft.examinationAccuracyMetres?.toInt() ?: 0)
            } else "GPS not captured"
            findViewById<TextView>(R.id.tvReviewLocation).text = gps
        }
        bindLivePostmortemHeader(workId)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        btnBackToEdit.setOnClickListener { finish() }

        btnSubmitReport.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()

            val draft = PostmortemDraft.load(this, workId)
            val missing = draft?.missingRequirements().orEmpty()
            if (draft == null || missing.isNotEmpty()) {
                // GPS can be unavailable during a field visit or on the demo device.
                // Do not let that permanently trap a completed report: the Vet may
                // record a verified address, which is visibly retained as manual.
                if (draft != null && missing.size == 1 &&
                    missing.single().contains("locked examination time and GPS location", true)) {
                    showManualLocationFallback(draft)
                    return@setOnClickListener
                }
                android.widget.Toast.makeText(this, "Complete: ${missing.joinToString()}", android.widget.Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            btnSubmitReport.isEnabled = false
            lifecycleScope.launch {
                // Evidence must live with the canonical workflow case, not only in the
                // Vet's local draft. Camp In-charge and Senior Officer review the exact
                // same server-side packet, including signatures and the final PDF.
                val reportFile = runCatching {
                    PdfHelper.createPostmortemReport(this@PostmortemStep6Activity, draft)
                }.getOrNull()
                if (reportFile == null || !reportFile.exists()) {
                    btnSubmitReport.isEnabled = true
                    android.widget.Toast.makeText(
                        this@PostmortemStep6Activity,
                        "Could not generate the signed postmortem report. Please try again.",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                // `WORK_ID` is usually a friendly reference such as WF-CLA-….
                // The evidence service, however, is intentionally keyed by the
                // immutable workflow UUID. Resolve that UUID before uploading so
                // a completed field report never fails merely because the UI is
                // showing the human-readable reference.
                val evidenceCaseId = when (val caseResult = ServiceLocator.getWorkflowRepository().case(workId)) {
                    is Resource.Success -> {
                        val status = caseResult.data.status.uppercase(java.util.Locale.US)
                        val blockedMessage = when {
                            status == "VET_REPORT_SUBMITTED" ->
                                "This postmortem report has already been submitted and is awaiting review."
                            status in setOf("CLAIM_PAID", "CLAIM_APPROVED", "CLAIM_REJECTED", "CANCELLED", "CLOSED") ->
                                "This claim is already ${status.replace('_', ' ').lowercase(java.util.Locale.US)} and cannot accept a new report."
                            status !in setOf("VET_ASSIGNED", "IN_PROGRESS", "POSTMORTEM_IN_PROGRESS") ->
                                "This postmortem is not ready for submission. Current status: ${status.replace('_', ' ').lowercase(java.util.Locale.US)}."
                            else -> null
                        }
                        if (blockedMessage != null) {
                            btnSubmitReport.isEnabled = true
                            android.widget.Toast.makeText(
                                this@PostmortemStep6Activity,
                                blockedMessage,
                                android.widget.Toast.LENGTH_LONG
                            ).show()
                            return@launch
                        }
                        caseResult.data.id
                    }
                    is Resource.Error -> {
                        btnSubmitReport.isEnabled = true
                        android.widget.Toast.makeText(
                            this@PostmortemStep6Activity,
                            "Could not prepare the case evidence: ${caseResult.message}",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }
                    Resource.Loading -> {
                        btnSubmitReport.isEnabled = true
                        return@launch
                    }
                }

                val uploadError = uploadSubmissionEvidence(evidenceCaseId, draft, reportFile)
                if (uploadError != null) {
                    btnSubmitReport.isEnabled = true
                    android.widget.Toast.makeText(
                        this@PostmortemStep6Activity,
                        "Evidence was not submitted: $uploadError",
                        android.widget.Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                when (val result = ServiceLocator.getWorkflowRepository().action(
                    workId,
                    WorkflowActionRequest(action = "SUBMIT_VET_REPORT", note = "Postmortem submitted — pending Camp In-charge review.", result = JsonParser.parseString(Gson().toJson(draft)).asJsonObject)
                )) {
                    is Resource.Success -> {
                        // Keep the signed local draft until the report reaches its
                        // final decision. If Camp authorizes a controlled edit, the
                        // Vet resumes the approved section with all prior evidence
                        // and findings intact; each re-submit is versioned server-side.
                        draft.save(this@PostmortemStep6Activity)
                        val intent = Intent(this@PostmortemStep6Activity, PostmortemSuccessActivity::class.java).apply {
                            putExtra("WORK_ID", workId)
                            putExtra("FARMER_NAME", farmerName)
                            putExtra("POSTMORTEM_PDF_PATH", reportFile.absolutePath)
                        }
                        startActivity(intent)
                        finish()
                    }
                    is Resource.Error -> {
                        btnSubmitReport.isEnabled = true
                        android.widget.Toast.makeText(this@PostmortemStep6Activity, result.message, android.widget.Toast.LENGTH_LONG).show()
                    }
                    Resource.Loading -> Unit
                }
            }
        }
    }

    private fun showManualLocationFallback(draft: PostmortemDraft) {
        val input = EditText(this).apply {
            hint = "Verified examination address or village"
            setText(draft.placeOfDeath)
            setSelection(text.length)
            minLines = 2
        }
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("GPS unavailable")
            .setMessage("Enter the verified examination location. The report will clearly retain this as a manually verified location.")
            .setView(input)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save location") { _, _ ->
                val address = input.text.toString().trim()
                if (address.isBlank()) {
                    android.widget.Toast.makeText(this, "Enter the examination location to continue.", android.widget.Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                draft.placeOfDeath = address
                if (draft.examinationAtIso.isBlank()) {
                    draft.examinationAtIso = java.text.SimpleDateFormat(
                        "yyyy-MM-dd'T'HH:mm:ssXXX", java.util.Locale.US
                    ).format(java.util.Date())
                    draft.deviceTimeZone = java.util.TimeZone.getDefault().id
                }
                draft.examinationLocationLocked = true
                draft.updatedAt = System.currentTimeMillis()
                draft.save(this)
                findViewById<TextView>(R.id.tvReviewVillage).text = "$address (manually verified)"
                findViewById<TextView>(R.id.tvReviewLocation).text = "Manual location verified"
                android.widget.Toast.makeText(
                    this,
                    "Location saved. Tap Submit Report again.",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
            .show()
    }

    /**
     * Upload every submitted artefact under an explicit filename. The filenames are
     * deliberately meaningful because they are used by Camp and Senior Officer to
     * identify evidence without opening each file blindly.
     */
    private suspend fun uploadSubmissionEvidence(
        workId: String,
        draft: PostmortemDraft,
        reportFile: File
    ): String? {
        val uploads = listOf(
            "postmortem_ear_tag_verification" to draft.earTagPhotoUri,
            "postmortem_carcass_evidence" to draft.carcassPhotoUri,
            "postmortem_muzzle_verification" to draft.muzzlePhotoUri,
            "postmortem_examination_evidence" to draft.certificatePhotoUri,
            "postmortem_finding" to draft.postmortemFindingPhotoUri,
            "postmortem_additional_supporting_document" to draft.additionalDocUri,
            "postmortem_owner_signature" to draft.ownerSignatureUri,
            "postmortem_veterinarian_signature" to draft.vetSignatureUri
        )

        for ((label, uriString) in uploads) {
            if (uriString.isNullOrBlank()) continue
            uploadEvidenceFile(workId, label, uriString)?.let { return it }
        }
        return uploadEvidenceFile(workId, "postmortem_signed_veterinary_report", reportFile.absolutePath)
    }

    private suspend fun uploadEvidenceFile(workId: String, label: String, source: String): String? {
        var cacheFile: File? = null
        return try {
            val sourceFile = File(source)
            val uploadFile: File
            val mime: String
            if (sourceFile.exists() && sourceFile.isFile) {
                uploadFile = sourceFile
                mime = if (sourceFile.extension.equals("pdf", ignoreCase = true)) "application/pdf" else "image/jpeg"
            } else {
                val uri = Uri.parse(source)
                mime = contentResolver.getType(uri) ?: "image/jpeg"
                val suffix = if (mime == "application/pdf") "pdf" else "jpg"
                cacheFile = File(cacheDir, "${label}_${System.currentTimeMillis()}.$suffix")
                contentResolver.openInputStream(uri)?.use { input ->
                    cacheFile.outputStream().use(input::copyTo)
                } ?: return "$label could not be read"
                uploadFile = cacheFile
            }
            val part = MultipartBody.Part.createFormData(
                "evidence_file",
                "${label}.${if (mime == "application/pdf") "pdf" else "jpg"}",
                uploadFile.asRequestBody(mime.toMediaTypeOrNull())
            )
            when (val result = ServiceLocator.getWorkflowRepository().uploadEvidence(
                workId.toRequestBody("text/plain".toMediaTypeOrNull()),
                part
            )) {
                is Resource.Success -> null
                is Resource.Error -> "$label (${result.message})"
                Resource.Loading -> "$label is still uploading"
            }
        } catch (_: Exception) {
            "$label could not be uploaded"
        } finally {
            cacheFile?.delete()
        }
    }
}
