package com.example.cattleinsurance.ui.campincharge

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.model.WorkflowCaseDto
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class CampInchargeReviewRequestActivity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvWorkTitle: TextView
    private lateinit var tvWorkCode: TextView
    private lateinit var tvStatusText: TextView

    private lateinit var tvFarmerName: TextView
    private lateinit var tvCattleTag: TextView
    private lateinit var tvRequestedBy: TextView
    private lateinit var tvVetCode: TextView
    private lateinit var tvEditReason: TextView
    private lateinit var tvEditSections: TextView
    private lateinit var tvReportContext: TextView
    private lateinit var btnViewSubmittedReport: TextView
    private lateinit var tvReviewCaseNumber: TextView
    private lateinit var tvReviewAnimalDetails: TextView
    private lateinit var tvReviewPolicyNumber: TextView
    private lateinit var tvReviewSumInsured: TextView

    private lateinit var etRemarks: EditText
    private lateinit var cardRemarks: View
    private lateinit var tvDeclineReasonHint: TextView
    private lateinit var layoutDecisionActions: View
    private lateinit var btnDeclineRequest: View
    private lateinit var btnApproveRequest: Button
    private var resolvedCaseId: String? = null
    private var resolvedEditSections: List<String> = emptyList()
    private var reviewIsPending = false
    private var isVetEditRequest = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camp_incharge_review_request)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateData()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvWorkTitle = findViewById(R.id.tvWorkTitle)
        tvWorkCode = findViewById(R.id.tvWorkCode)
        tvStatusText = findViewById(R.id.tvStatusText)

        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvCattleTag = findViewById(R.id.tvCattleTag)
        tvRequestedBy = findViewById(R.id.tvRequestedBy)
        tvVetCode = findViewById(R.id.tvVetCode)
        tvEditReason = findViewById(R.id.tvEditReason)
        tvEditSections = findViewById(R.id.tvEditSections)
        tvReportContext = findViewById(R.id.tvReportContext)
        btnViewSubmittedReport = findViewById(R.id.btnViewSubmittedReport)
        tvReviewCaseNumber = findViewById(R.id.tvReviewCaseNumber)
        tvReviewAnimalDetails = findViewById(R.id.tvReviewAnimalDetails)
        tvReviewPolicyNumber = findViewById(R.id.tvReviewPolicyNumber)
        tvReviewSumInsured = findViewById(R.id.tvReviewSumInsured)

        etRemarks = findViewById(R.id.etRemarks)
        cardRemarks = findViewById(R.id.cardRemarks)
        tvDeclineReasonHint = findViewById(R.id.tvDeclineReasonHint)
        layoutDecisionActions = findViewById(R.id.layoutDecisionActions)
        btnDeclineRequest = findViewById(R.id.btnDeclineRequest)
        btnApproveRequest = findViewById(R.id.btnApproveRequest)
    }

    private fun populateData() {
        val workCode = intent.getStringExtra("WORK_CODE") ?: intent.getStringExtra("REQUEST_ID")
        if (workCode.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work Code missing. Please select a valid task."
            )
            return
        }
        val title = intent.getStringExtra("TITLE") ?: "Veterinary Visit"
        val statusText = intent.getStringExtra("STATUS_TEXT") ?: "Pending approval"
        val farmerName = intent.getStringExtra("FARMER_NAME") ?: "Loading…"
        val cattleTag = intent.getStringExtra("CATTLE_TAG") ?: "Loading…"
        val requestedBy = intent.getStringExtra("REQUESTED_BY") ?: "Loading…"

        tvWorkTitle.text = title
        tvWorkCode.text = workCode
        tvStatusText.text = statusText
        tvFarmerName.text = farmerName
        tvCattleTag.text = cattleTag
        tvRequestedBy.text = requestedBy
        tvVetCode.text = "Loading…"
        tvReviewCaseNumber.text = workCode
        tvReviewAnimalDetails.text = "Loading…"
        tvReviewPolicyNumber.text = "Loading…"
        tvReviewSumInsured.text = "Loading…"
        tvEditReason.text = intent.getStringExtra("REASON_NOTE")?.takeIf { it.isNotBlank() } ?: "No reason recorded"
        val requestedSections = intent.getStringArrayListExtra("EDIT_SECTIONS").orEmpty()
        resolvedEditSections = requestedSections
        tvEditSections.text = requestedSections.joinToString().ifBlank { "Report review / all submitted information" }
        tvReportContext.text = "Loading submitted report…"
        // Never expose an approve/decline action until the live case tells us
        // that this Camp user still owns a pending decision.
        setDecisionControlsVisible(false)

        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().case(workCode)) {
                is Resource.Success -> bindLiveCase(result.data)
                is Resource.Error -> {
                    tvReportContext.text = "The submitted report could not be loaded. Please retry before deciding."
                    btnApproveRequest.isEnabled = false
                    btnDeclineRequest.isEnabled = false
                }
                Resource.Loading -> Unit
            }
        }

        etRemarks.doAfterTextChanged { _ -> Unit }
    }

    private fun bindLiveCase(case: WorkflowCaseDto) {
        resolvedCaseId = case.id
        tvWorkCode.text = case.caseNumber
        tvReviewCaseNumber.text = case.caseNumber
        // Prefer the server's explicit Camp decision. The terminal workflow
        // state is a defensive fallback for older rows created before the
        // history field existed; neither may ever expose a second decision.
        val alreadyDecided = case.campReviewStatus in setOf("APPROVED", "DECLINED") ||
            case.status in setOf(
                "VET_EDIT_APPROVED",
                "CAMP_REVIEW_APPROVED",
                "CAMP_REVIEW_REJECTED",
                "CLAIM_CORRECTION_REQUIRED",
                "REQUEST_RESOLVED",
                "REQUEST_REJECTED",
                "CLAIM_APPROVED",
                "CLAIM_PAID"
            )
        reviewIsPending = !alreadyDecided
        isVetEditRequest = case.status == "VET_EDIT_REQUESTED"
        tvStatusText.text = when {
            case.campReviewStatus == "APPROVED" || case.status in setOf("VET_EDIT_APPROVED", "CAMP_REVIEW_APPROVED", "REQUEST_RESOLVED", "CLAIM_APPROVED", "CLAIM_PAID") -> "Approved"
            case.campReviewStatus == "DECLINED" || case.status in setOf("CAMP_REVIEW_REJECTED", "CLAIM_CORRECTION_REQUIRED", "REQUEST_REJECTED") -> "Declined"
            else -> "Pending"
        }
        setDecisionControlsVisible(reviewIsPending)
        tvFarmerName.text = case.farmerName?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvCattleTag.text = case.animalTagNumber?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvRequestedBy.text = case.assignedVetName?.takeIf { it.isNotBlank() } ?: "Assigned veterinarian"
        tvVetCode.text = case.assignedVetCode?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvReviewAnimalDetails.text = listOfNotNull(
            case.animalSpecies?.takeIf { it.isNotBlank() },
            case.animalBreed?.takeIf { it.isNotBlank() },
            case.animalAge?.takeIf { it.isNotBlank() }?.let { "$it years" }
        ).joinToString(" • ").ifBlank { "Not recorded" }
        tvReviewPolicyNumber.text = case.policy?.policyNumber?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvReviewSumInsured.text = case.policy?.sumInsured?.let {
            NumberFormat.getCurrencyInstance(Locale("en", "IN")).format(it)
        } ?: "Not recorded"
        tvEditReason.text = case.editReason?.takeIf { it.isNotBlank() }
            ?: intent.getStringExtra("REASON_NOTE")?.takeIf { it.isNotBlank() }
            ?: "No reason recorded"
        resolvedEditSections = case.editSections.ifEmpty { resolvedEditSections }
        tvEditSections.text = resolvedEditSections.joinToString().ifBlank { "Report review / all submitted information" }

        val report = case.tasks.firstOrNull { it.taskType.contains("POSTMORTEM", true) }?.result
        val summary = listOfNotNull(
            report?.stringValue("tentativeCauseOfDeath")?.takeIf { it.isNotBlank() }?.let { "Cause: $it" },
            report?.stringValue("examinationAtIso")?.takeIf { it.isNotBlank() }?.let { "Examined: $it" },
            report?.stringValue("placeOfDeath")?.takeIf { it.isNotBlank() }?.let { "Location: $it" },
            report?.stringValue("diagnosticNotes")?.takeIf { it.isNotBlank() }?.let { "Findings: $it" },
            case.documents.size.takeIf { it > 0 }?.let { "$it uploaded evidence file${if (it == 1) "" else "s"}" }
        )
        tvReportContext.text = summary.joinToString("\n").ifBlank { "No examination fields were supplied with this report." }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        btnViewSubmittedReport.setOnClickListener {
            val caseId = resolvedCaseId ?: return@setOnClickListener
            startActivity(Intent(this, PostmortemSummaryActivity::class.java).apply {
                putExtra("WORK_ID", caseId)
                putExtra("FARMER_NAME", tvFarmerName.text.toString())
                putExtra("CATTLE_TAG", tvCattleTag.text.toString())
            })
        }

        btnDeclineRequest.setOnClickListener {
            val remarks = etRemarks.text.toString().trim()
            if (remarks.isEmpty()) {
                etRemarks.error = "Please provide a reason if declining this request."
                etRemarks.requestFocus()
                return@setOnClickListener
            }
            performDecision("CAMP_REJECT", remarks)
        }

        btnApproveRequest.setOnClickListener {
            performDecision("CAMP_APPROVE", etRemarks.text.toString().trim())
        }
    }

    private fun performDecision(action: String, remarks: String) {
        if (!reviewIsPending) {
            Toast.makeText(this, "This review has already been decided.", Toast.LENGTH_SHORT).show()
            return
        }
        val caseId = resolvedCaseId ?: run {
            Toast.makeText(this, "Case details are still loading. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }
        val effectiveAction = when {
            !isVetEditRequest -> action
            action == "CAMP_APPROVE" -> "CAMP_EDIT_APPROVE"
            else -> "CAMP_EDIT_REJECT"
        }
        val payload = if (effectiveAction == "CAMP_EDIT_APPROVE") {
            val approvedSections = resolvedEditSections.takeIf { it.isNotEmpty() }
                ?: listOf("Examination details")
            // The requested workflow currently carries the specific section in
            // its audit record. This screen opens the originating examination
            // section; Camp can never unlock GPS, timestamp or evidence locks.
            WorkflowActionRequest(effectiveAction, reason = remarks, result = JsonObject().apply {
                add("sections", JsonArray().apply { approvedSections.forEach(::add) })
            })
        } else {
            WorkflowActionRequest(action = effectiveAction, note = remarks, reason = remarks)
        }
        btnApproveRequest.isEnabled = false
        btnDeclineRequest.isEnabled = false
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().action(
                caseId,
                payload
            )) {
                is Resource.Success -> {
                    if (effectiveAction == "CAMP_APPROVE" || effectiveAction == "CAMP_EDIT_APPROVE") {
                        startActivity(Intent(this@CampInchargeReviewRequestActivity, CampInchargeRequestApprovedActivity::class.java).apply {
                            putExtra("WORK_CODE", caseId)
                            putExtra("FARMER_NAME", tvFarmerName.text.toString())
                            putExtra("CATTLE_TAG", tvCattleTag.text.toString())
                            putExtra("REQUESTED_BY", tvRequestedBy.text.toString())
                            putExtra("REQUEST_ID", caseId)
                        })
                    } else {
                        Toast.makeText(this@CampInchargeReviewRequestActivity, "Request declined and farmer notified.", Toast.LENGTH_SHORT).show()
                    }
                    finish()
                }
                is Resource.Error -> Toast.makeText(this@CampInchargeReviewRequestActivity, result.message, Toast.LENGTH_LONG).show()
                Resource.Loading -> Unit
            }
            btnApproveRequest.isEnabled = true
            btnDeclineRequest.isEnabled = true
        }
    }

    private fun setDecisionControlsVisible(visible: Boolean) {
        val value = if (visible) View.VISIBLE else View.GONE
        cardRemarks.visibility = value
        tvDeclineReasonHint.visibility = value
        layoutDecisionActions.visibility = value
    }
}

private fun JsonObject.stringValue(key: String): String? = get(key)?.takeUnless { it.isJsonNull }?.asString
