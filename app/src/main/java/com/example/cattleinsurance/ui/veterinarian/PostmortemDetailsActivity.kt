package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.DateTimeUtils
import com.example.cattleinsurance.utils.SessionManager
import kotlinx.coroutines.launch

class PostmortemDetailsActivity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvWorkId: TextView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerMobile: TextView
    private lateinit var tvFarmerId: TextView
    private lateinit var tvVillage: TextView
    private lateinit var tvCattleTag: TextView
    private lateinit var tvAnimalDetails: TextView
    private lateinit var tvStatusBadge: TextView
    private lateinit var tvWorkTitle: TextView
    private lateinit var tvClaimNoLink: TextView
    private lateinit var tvPolicyNo: TextView
    private lateinit var tvClaimStage: TextView
    private lateinit var tvAssignedVet: TextView
    private lateinit var tvFieldAgent: TextView
    private lateinit var tvReportedDeath: TextView
    private lateinit var tvReportedUnic: TextView
    private lateinit var tvVisitSchedule: TextView
    private lateinit var tvVisitScheduleInline: TextView
    private lateinit var btnContactFarmer: View
    private lateinit var btnStartPostmortem: Button
    private lateinit var pmChecklist: List<TextView>
    private lateinit var pmChecklistStatuses: List<TextView>
    /** A submitted report is immutable until Camp authorizes a correction. */
    private var postmortemLockedForReview = false
    private var campEditApproved = false
    /** API calls must use the stable UUID even while the UI displays a friendly case number. */
    private var workflowCaseId: String = ""

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_details)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvWorkId = findViewById(R.id.tvWorkId)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerMobile = findViewById(R.id.tvFarmerMobile)
        tvFarmerId = findViewById(R.id.tvFarmerId)
        tvVillage = findViewById(R.id.tvVillage)
        tvCattleTag = findViewById(R.id.tvCattleTag)
        tvAnimalDetails = findViewById(R.id.tvAnimalDetails)
        tvStatusBadge = findViewById(R.id.tvStatusBadge)
        tvWorkTitle = findViewById(R.id.tvWorkTitle)
        tvClaimNoLink = findViewById(R.id.tvClaimNoLink)
        tvPolicyNo = findViewById(R.id.tvPolicyNo)
        tvClaimStage = findViewById(R.id.tvClaimStage)
        tvAssignedVet = findViewById(R.id.tvAssignedVet)
        tvFieldAgent = findViewById(R.id.tvFieldAgent)
        tvReportedDeath = findViewById(R.id.tvReportedDeath)
        tvReportedUnic = findViewById(R.id.tvReportedUnic)
        tvVisitSchedule = findViewById(R.id.tvVisitSchedule)
        tvVisitScheduleInline = findViewById(R.id.tvVisitScheduleInline)
        btnContactFarmer = findViewById(R.id.btnContactFarmer)
        btnStartPostmortem = findViewById(R.id.btnStartPostmortem)
        pmChecklist = listOf(
            findViewById(R.id.tvPmChecklist1), findViewById(R.id.tvPmChecklist2),
            findViewById(R.id.tvPmChecklist3), findViewById(R.id.tvPmChecklist4),
            findViewById(R.id.tvPmChecklist5), findViewById(R.id.tvPmChecklist6),
            findViewById(R.id.tvPmChecklist7), findViewById(R.id.tvPmChecklist8)
        )
        pmChecklistStatuses = listOf(
            findViewById(R.id.tvPmStatus1), findViewById(R.id.tvPmStatus2),
            findViewById(R.id.tvPmStatus3), findViewById(R.id.tvPmStatus4),
            findViewById(R.id.tvPmStatus5), findViewById(R.id.tvPmStatus6),
            findViewById(R.id.tvPmStatus7), findViewById(R.id.tvPmStatus8)
        )

        val workId = intent.getStringExtra("WORK_ID")
        if (workId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Postmortem Work ID missing. Please select a valid task from your queue."
            )
            return
        }

        workflowCaseId = workId

        val farmerName = intent.getStringExtra("FARMER_NAME").orEmpty().ifBlank { "Farmer details unavailable" }

        tvWorkId.text = workId
        tvFarmerName.text = farmerName
        loadLiveCase(workId)

        val draft = PostmortemDraft.load(this, workId)
        val savedStep = draft?.currentStep ?: 0
        if (savedStep > 0) {
            btnStartPostmortem.text = "Resume Postmortem (Step $savedStep)"
        } else {
            btnStartPostmortem.text = "Start Postmortem Examination"
        }
        bindChecklist(draft)
    }

    /** The initial intent only gets the Vet to this page. All displayed case
     * details come from the authoritative workflow record, never XML samples. */
    private fun loadLiveCase(workId: String) {
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().case(workId)) {
                is Resource.Success -> {
                    val c = result.data
                    // A draft is freely editable while the Vet is completing it.  Once it
                    // reaches Camp, only Camp's section-level approval can reopen it.
                    postmortemLockedForReview = c.status in setOf(
                        "VET_REPORT_SUBMITTED", "VET_EDIT_REQUESTED", "CAMP_APPROVED",
                        "CAMP_REVIEW_APPROVED", "SENIOR_PENDING", "CLAIM_APPROVED", "CLAIM_PAID"
                    )
                    campEditApproved = c.status == "VET_EDIT_APPROVED"
                    val localDraft = PostmortemDraft.load(this@PostmortemDetailsActivity, workflowCaseId)
                    val savedEditStep = localDraft?.currentStep ?: 1
                    btnStartPostmortem.text = when {
                        campEditApproved -> "Resume approved edit (Step $savedEditStep)"
                        postmortemLockedForReview -> "Postmortem submitted — Camp review pending"
                        savedEditStep > 0 -> "Resume Postmortem (Step $savedEditStep)"
                        else -> "Start Postmortem Examination"
                    }
                    tvWorkId.text = c.caseNumber
                    tvWorkTitle.text = "Postmortem examination"
                    tvStatusBadge.text = c.status.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
                    tvClaimNoLink.text = c.caseNumber
                    tvClaimStage.text = c.status.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
                    tvPolicyNo.text = c.policy?.policyNumber ?: "Not available"
                    tvAssignedVet.text = SessionManager(this@PostmortemDetailsActivity).getFullName().orEmpty().ifBlank { "Assigned veterinarian" }
                    tvFieldAgent.text = "Not assigned"
                    tvFarmerName.text = c.farmerName.orEmpty().ifBlank { "Farmer record unavailable" }
                    tvFarmerId.text = c.farmerCode ?: c.farmerId
                    tvFarmerMobile.text = c.farmerPhone.orEmpty().ifBlank { "Not recorded" }
                    tvVillage.text = c.farmerVillageName.orEmpty().ifBlank { "Not recorded" }
                    tvCattleTag.text = c.animalTagNumber ?: c.animalId
                    val animalParts = listOfNotNull(
                        c.animalSpecies?.takeIf { it.isNotBlank() },
                        c.animalBreed?.takeIf { it.isNotBlank() },
                        c.animalAge?.takeIf { it.isNotBlank() }?.let { "$it yrs" }
                    )
                    tvAnimalDetails.text = animalParts.joinToString(" • ").ifBlank { "Animal details not recorded" }
                    val reportedAt = DateTimeUtils.formatToIst(c.createdAt)
                    tvReportedDeath.text = reportedAt
                    tvReportedUnic.text = reportedAt
                    val visitAt = c.dueAt?.let(DateTimeUtils::formatToIst) ?: "Not scheduled"
                    tvVisitSchedule.text = visitAt
                    tvVisitScheduleInline.text = visitAt
                    bindChecklist(localDraft)
                }
                is Resource.Error -> Unit // retain the navigation values while offline
                Resource.Loading -> Unit
            }
        }
    }

    private fun bindChecklist(draft: PostmortemDraft?) {
        val currentStep = draft?.currentStep ?: 1
        val done = listOf(
            !draft?.examinationAtIso.orEmpty().isBlank() && draft?.examinationLocationLocked == true,
            !draft?.cattleTag.orEmpty().isBlank(),
            !draft?.externalExamNotes.orEmpty().isBlank(),
            !draft?.internalExamNotes.orEmpty().isBlank() || !draft?.organConditions.orEmpty().isBlank(),
            !draft?.muzzlePhotoUri.isNullOrBlank() && !draft?.postmortemFindingPhotoUri.isNullOrBlank(),
            !draft?.ownerSignatureUri.isNullOrBlank(),
            !draft?.vetSignatureUri.isNullOrBlank() && draft?.isFinalDeclarationConfirmed == true,
            false
        )
        pmChecklistStatuses.forEachIndexed { index, statusView ->
            // Submission is a server-owned terminal state. The local draft is
            // deliberately cleared after submit, so it must never make a
            // submitted report look partially in progress on this screen.
            val submittedForCampReview = postmortemLockedForReview && !campEditApproved
            val sectionDone = done[index] || (submittedForCampReview && index < 7)
            statusView.text = when {
                submittedForCampReview && index == 7 -> "Submitted ✓"
                submittedForCampReview -> "Completed ✓"
                sectionDone -> "Completed ✓"
                currentStep == index + 1 -> "In Progress"
                else -> "Not Started"
            }
            statusView.setTextColor(
                if (submittedForCampReview || sectionDone) android.graphics.Color.parseColor("#16A34A")
                else if (currentStep == index + 1) android.graphics.Color.parseColor("#0284C7")
                else android.graphics.Color.parseColor("#C85A32")
            )
            val row = statusView.parent as? android.widget.LinearLayout
            row?.findViewWithTag<View>("edit_$index")?.let { row.removeView(it) }
            if (sectionDone && postmortemLockedForReview && !campEditApproved) {
                Button(this).apply {
                    tag = "edit_$index"
                    text = "Request edit"
                    textSize = 12f
                    setTextColor(android.graphics.Color.parseColor("#C85A32"))
                    setBackgroundColor(android.graphics.Color.TRANSPARENT)
                    setPadding(12, 0, 0, 0)
                    setOnClickListener { requestSectionEdit(index) }
                    row?.addView(this)
                }
            }
            (statusView.parent as? android.widget.LinearLayout)?.apply {
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    if (postmortemLockedForReview && !campEditApproved) {
                        if (done[index]) requestSectionEdit(index)
                        else Toast.makeText(this@PostmortemDetailsActivity, "This submitted report is awaiting Camp review.", Toast.LENGTH_LONG).show()
                    } else {
                        // During an active draft, completed sections remain directly editable.
                        openChecklistStep(index)
                    }
                }
            }
        }
    }

    private fun openChecklistStep(index: Int) {
        val workId = workflowCaseId
        val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = tvFarmerName.text.toString())
        // The existing six guided screens contain the eight operational checklist
        // sections: Step 1 Verify, Step 2 History, Step 3 Findings, Step 4 Evidence,
        // Step 5 Assess/signatures, Step 6 Review.
        val target = when (index) {
            0, 1 -> { draft.currentStep = 1; PostmortemStep1Activity::class.java }
            2, 3 -> { draft.currentStep = 3; PostmortemStep3Activity::class.java }
            4 -> { draft.currentStep = 4; PostmortemStep4Activity::class.java }
            5, 6 -> { draft.currentStep = 5; PostmortemStep5Activity::class.java }
            else -> { draft.currentStep = 6; PostmortemStep6Activity::class.java }
        }
        draft.save(this)
        startActivity(Intent(this, target).apply {
            putExtra("WORK_ID", workId)
            putExtra("FARMER_NAME", tvFarmerName.text.toString())
        })
    }

    private fun requestSectionEdit(index: Int) {
        if (!postmortemLockedForReview || campEditApproved) {
            openChecklistStep(index)
            return
        }
        val sections = arrayOf("Examination details", "Animal identity", "External examination", "Internal examination", "Muzzle verification and evidence", "Owner acknowledgement", "Vet declaration", "Review and submit")
        val reason = EditText(this).apply { hint = "Mandatory reason for editing ${sections[index]}"; minLines = 3 }
        AlertDialog.Builder(this).setTitle("Request edit from Camp In-charge").setMessage("Only this completed section will be unlocked if Camp approves.").setView(reason)
            .setPositiveButton("Send request") { _, _ ->
                val text = reason.text.toString().trim()
                if (text.isBlank()) { Toast.makeText(this, "An edit reason is required.", Toast.LENGTH_LONG).show(); return@setPositiveButton }
                // Save the exact requested destination. Camp approval returns the
                // Vet to this stage rather than a misleading generic Step 2.
                PostmortemDraft.load(this, workflowCaseId)?.let { draft ->
                    draft.currentStep = checklistStep(index)
                    draft.save(this)
                }
                lifecycleScope.launch {
                    val sectionsJson = JsonArray().apply { add(sections[index]) }
                    when (val result = ServiceLocator.getWorkflowRepository().action(workflowCaseId, WorkflowActionRequest(action = "REQUEST_VET_EDIT", reason = text, result = JsonObject().apply { add("sections", sectionsJson) }))) {
                        is Resource.Success -> Toast.makeText(this@PostmortemDetailsActivity, "Edit request sent to Camp In-charge.", Toast.LENGTH_LONG).show()
                        is Resource.Error -> Toast.makeText(this@PostmortemDetailsActivity, result.message, Toast.LENGTH_LONG).show()
                        Resource.Loading -> Unit
                    }
                }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun checklistStep(index: Int) = when (index) {
        0, 1 -> 1
        2, 3 -> 3
        4 -> 4
        5, 6 -> 5
        else -> 6
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        btnContactFarmer.setOnClickListener {
            val phone = tvFarmerMobile.text.toString().trim()
            if (phone.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                startActivity(intent)
            } else {
                Toast.makeText(this, "Calling farmer...", Toast.LENGTH_SHORT).show()
            }
        }

        btnStartPostmortem.setOnClickListener {
            if (postmortemLockedForReview && !campEditApproved) {
                Toast.makeText(this, "This submitted report is locked for Camp review. Request an edit from the relevant checklist section.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val workId = workflowCaseId
            val draft = PostmortemDraft.load(this, workId)
            val savedStep = draft?.currentStep ?: 1
            val targetClass = when (savedStep) {
                2 -> PostmortemStep2Activity::class.java
                3 -> PostmortemStep3Activity::class.java
                4 -> PostmortemStep4Activity::class.java
                5 -> PostmortemStep5Activity::class.java
                6 -> PostmortemStep6Activity::class.java
                else -> PostmortemStep1Activity::class.java
            }
            val intent = Intent(this, targetClass).apply {
                putExtra("WORK_ID", workId)
                putExtra("FARMER_NAME", tvFarmerName.text.toString())
            }
            startActivity(intent)
        }

    }
}
