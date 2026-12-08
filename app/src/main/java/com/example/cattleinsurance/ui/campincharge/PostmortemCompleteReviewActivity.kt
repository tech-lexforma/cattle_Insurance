package com.example.cattleinsurance.ui.campincharge

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.model.WorkflowCaseDto
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils

class PostmortemCompleteReviewActivity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvWorkId: TextView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvCattleTag: TextView
    private lateinit var tvStatusText: TextView
    private lateinit var tvAnimalDetails: TextView
    private lateinit var tvAge: TextView
    private lateinit var tvClaimNo: TextView
    private lateinit var tvPolicyNo: TextView
    private lateinit var tvReportedDeath: TextView
    private lateinit var tvTimeDatePm: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvViewHistoryLink: TextView
    private lateinit var btnCancel: View
    private lateinit var btnSubmitReview: Button
    private lateinit var btnEditVetInformation: TextView
    private lateinit var btnRequestReexamination: TextView

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_complete_review)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateData()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvWorkId = findViewById(R.id.tvWorkId)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvCattleTag = findViewById(R.id.tvCattleTag)
        tvStatusText = findViewById(R.id.tvStatusText)
        tvAnimalDetails = findViewById(R.id.tvAnimalDetails)
        tvAge = findViewById(R.id.tvAge)
        tvClaimNo = findViewById(R.id.tvClaimNo)
        tvPolicyNo = findViewById(R.id.tvPolicyNo)
        tvReportedDeath = findViewById(R.id.tvReportedDeath)
        tvTimeDatePm = findViewById(R.id.tvTimeDatePm)
        tvLocation = findViewById(R.id.tvLocation)
        tvViewHistoryLink = findViewById(R.id.tvViewHistoryLink)
        btnCancel = findViewById(R.id.btnCancel)
        btnSubmitReview = findViewById(R.id.btnSubmitReview)
        btnEditVetInformation = findViewById(R.id.btnEditVetInformation)
        btnRequestReexamination = findViewById(R.id.btnRequestReexamination)
    }

    private fun populateData() {
        val workId = intent.getStringExtra("WORK_ID")
        if (workId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work ID missing. Please select a valid task."
            )
            return
        }
        tvWorkId.text = workId
        // Until the server response arrives, never show a plausible but false
        // sample record.
        tvFarmerName.text = "Loading…"
        tvCattleTag.text = "Loading…"
        lifecycleScope.launch {
            when (val response = ServiceLocator.getWorkflowRepository().case(workId)) {
                is Resource.Success -> bindCase(response.data)
                is Resource.Error -> Toast.makeText(this@PostmortemCompleteReviewActivity, response.message, Toast.LENGTH_LONG).show()
                Resource.Loading -> Unit
            }
        }
    }

    private fun bindCase(c: WorkflowCaseDto) {
        tvWorkId.text = c.caseNumber
        tvStatusText.text = c.status.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
        tvFarmerName.text = c.farmerName?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvCattleTag.text = c.animalTagNumber?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvAnimalDetails.text = listOfNotNull(c.animalSpecies?.takeIf { it.isNotBlank() }, c.animalBreed?.takeIf { it.isNotBlank() }).joinToString(" • ").ifBlank { "Not recorded" }
        tvAge.text = c.animalAge?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvClaimNo.text = c.caseNumber
        tvPolicyNo.text = c.policy?.policyNumber?.takeIf { it.isNotBlank() } ?: "Not recorded"
        val report = c.tasks.firstOrNull { it.taskType.contains("POSTMORTEM", true) }?.result
        tvReportedDeath.text = report?.value("incidentDate")?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvTimeDatePm.text = report?.value("examinationAtIso")?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvLocation.text = report?.value("placeOfDeath")?.takeIf { it.isNotBlank() }
            ?: c.farmerVillageName?.takeIf { it.isNotBlank() } ?: "Not recorded"
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        btnCancel.setOnClickListener { finish() }

        tvViewHistoryLink.setOnClickListener {
            val intent = Intent(this, PostmortemSummaryActivity::class.java).apply {
                putExtra("WORK_ID", tvWorkId.text.toString())
                putExtra("FARMER_NAME", tvFarmerName.text.toString())
                putExtra("CATTLE_TAG", tvCattleTag.text.toString())
            }
            startActivity(intent)
        }
        btnEditVetInformation.setOnClickListener { editVetInformation() }
        btnRequestReexamination.setOnClickListener { requestReexamination() }

        btnSubmitReview.setOnClickListener {
            val workId = tvWorkId.text.toString().trim()
            lifecycleScope.launch {
                val controlledEdit = tvStatusText.text.toString().equals("Vet edit requested", true)
                val action = if (controlledEdit) "CAMP_EDIT_APPROVE" else "CAMP_APPROVE"
                val payload = if (controlledEdit) WorkflowActionRequest(action, result = JsonObject().apply {
                    add("sections", com.google.gson.JsonArray().apply { add("Examination details") })
                }) else WorkflowActionRequest(action)
                when (val result = ServiceLocator.getWorkflowRepository().action(workId, payload)) {
                    is Resource.Success -> {
                        startActivity(Intent(this@PostmortemCompleteReviewActivity, CampInchargeRequestApprovedActivity::class.java).apply {
                            putExtra("WORK_CODE", workId); putExtra("FARMER_NAME", tvFarmerName.text.toString()); putExtra("CATTLE_TAG", tvCattleTag.text.toString()); putExtra("REQUESTED_BY", "Assigned veterinarian"); putExtra("REQUEST_ID", workId)
                            putExtra("RESULT_TITLE", if (controlledEdit) "Veterinarian edit approved" else "Postmortem report approved")
                        }); finish()
                    }
                    is Resource.Error -> android.widget.Toast.makeText(this@PostmortemCompleteReviewActivity, result.message, android.widget.Toast.LENGTH_LONG).show()
                    Resource.Loading -> Unit
                }
            }
        }
    }

    private fun editVetInformation() {
        val corrected = EditText(this).apply { hint = "Corrected report wording / recommendation"; minLines = 3 }
        val reason = EditText(this).apply { hint = "Mandatory reason for this Camp revision"; minLines = 2 }
        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 12, 48, 0)
            addView(corrected); addView(reason)
        }
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Edit Vet report information")
            .setMessage("Original Vet content remains in the audit history. GPS, evidence and signatures cannot be changed here.")
            .setView(container)
            .setPositiveButton("Save revision") { _, _ ->
                val text = corrected.text.toString().trim()
                val why = reason.text.toString().trim()
                if (text.isBlank() || why.isBlank()) { Toast.makeText(this, "Enter the correction and a reason.", Toast.LENGTH_LONG).show(); return@setPositiveButton }
                lifecycleScope.launch {
                    val patch = JsonObject().apply { addProperty("report_information", text) }
                    when (val result = ServiceLocator.getWorkflowRepository().action(tvWorkId.text.toString(), WorkflowActionRequest(action = "CAMP_UPDATE_REPORT", reason = why, note = why, result = patch))) {
                        is Resource.Success -> Toast.makeText(this@PostmortemCompleteReviewActivity, "Camp revision saved and logged.", Toast.LENGTH_LONG).show()
                        is Resource.Error -> Toast.makeText(this@PostmortemCompleteReviewActivity, result.message, Toast.LENGTH_LONG).show()
                        Resource.Loading -> Unit
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun requestReexamination() {
        val reason = EditText(this).apply { hint = "Reason for re-examination or Vet reassignment"; minLines = 3 }
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Request re-examination")
            .setMessage("This returns the case to the Assigner, who may select the same or a different area Vet.")
            .setView(reason)
            .setPositiveButton("Send to Assigner") { _, _ ->
                val text = reason.text.toString().trim()
                if (text.isBlank()) { Toast.makeText(this, "A reason is required.", Toast.LENGTH_LONG).show(); return@setPositiveButton }
                lifecycleScope.launch {
                    when (val result = ServiceLocator.getWorkflowRepository().action(tvWorkId.text.toString(), WorkflowActionRequest(action = "CAMP_REQUEST_REEXAMINATION", reason = text, note = text))) {
                        is Resource.Success -> { Toast.makeText(this@PostmortemCompleteReviewActivity, "Sent to Assigner for Vet assignment.", Toast.LENGTH_LONG).show(); finish() }
                        is Resource.Error -> Toast.makeText(this@PostmortemCompleteReviewActivity, result.message, Toast.LENGTH_LONG).show()
                        Resource.Loading -> Unit
                    }
                }
            }.setNegativeButton("Cancel", null).show()
    }
}

private fun JsonObject.value(key: String): String? = get(key)?.takeUnless { it.isJsonNull }?.asString
