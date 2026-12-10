package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerCaseReviewBinding
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowCaseDto
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.DateTimeUtils
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class SeniorOfficerCaseReviewActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerCaseReviewBinding
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerCaseReviewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }
        // Camp controls report corrections. Senior Officer only makes the final
        // claim decision or requests re-examination.
        binding.btnEditInfo.visibility = View.GONE

        setupClickListeners()
        loadLiveCase()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        // A case may have photos, PDFs, or no submitted documents.  The
        // document screen receives the signed URLs from the live case record;
        // never generate a sample PDF for a real workflow case.
        binding.btnPdfIcon.setOnClickListener { openReportsAndDocuments() }

        binding.btnDocsCount.setOnClickListener {
            openReportsAndDocuments()
        }

        binding.btnReviewDocs.setOnClickListener {
            openReportsAndDocuments()
        }

        binding.btnEditInfo.setOnClickListener {
            val intent = Intent(this, SeniorOfficerEditCaseActivity::class.java).apply {
                putExtra("CASE_ID", caseId)
            }
            startActivity(intent)
        }

        binding.btnRequestReexam.setOnClickListener {
            val intent = Intent(this, SeniorOfficerRequestReexaminationActivity::class.java).apply {
                putExtra("CASE_ID", caseId)
            }
            startActivity(intent)
        }

        binding.btnProceedFinalDecision.setOnClickListener {
            val intent = Intent(this, SeniorOfficerFinalDecisionActivity::class.java).apply {
                putExtra("CASE_ID", caseId)
            }
            startActivity(intent)
        }
    }

    private fun openReportsAndDocuments() {
        val intent = Intent(this, SeniorOfficerReportsDocumentsActivity::class.java).apply {
            putExtra("CASE_ID", caseId)
        }
        startActivity(intent)
    }

    private fun loadLiveCase() {
        showLoadingState()
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().case(caseId)) {
                is Resource.Success -> bindLiveCase(result.data)
                is Resource.Error -> {
                    Toast.makeText(this@SeniorOfficerCaseReviewActivity, result.message, Toast.LENGTH_LONG).show()
                    finish()
                }
                Resource.Loading -> Unit
            }
        }
    }

    /** Never expose layout sample values while the authoritative record loads. */
    private fun showLoadingState() {
        binding.tvCaseTitle.text = "Loading case…"
        binding.tvCaseSub.text = "Retrieving live workflow details"
        listOf(
            binding.tvSocietyName, binding.tvCampName, binding.tvCampInchargeName,
            binding.tvFarmerName, binding.tvFarmerId, binding.tvMobile, binding.tvVillage,
            binding.tvCattleTag, binding.tvAnimalType, binding.tvAge,
            binding.tvFarmerLivestockStatus, binding.tvVetExamStatus,
            binding.tvCampInchargeReview, binding.tvDoctorExamDate,
        ).forEach { it.text = "Loading…" }
        binding.btnDocsCount.visibility = View.GONE
        binding.btnReviewDocs.visibility = View.GONE
        binding.btnPdfIcon.visibility = View.GONE
        binding.btnRequestReexam.visibility = View.GONE
        binding.btnProceedFinalDecision.visibility = View.GONE
    }

    private fun bindLiveCase(case: WorkflowCaseDto) {
        binding.tvCaseTitle.text = case.caseNumber.ifBlank { case.id }
        binding.tvCaseSub.text = "${case.caseType.replace('_', ' ')} • ${case.status.replace('_', ' ')}"
        binding.tvSocietyName.text = case.farmerMpcsName ?: "Selected MPCS"
        binding.tvCampName.text = case.farmerVillageName ?: "Not recorded"
        binding.tvCampInchargeName.text = case.campInchargeName ?: "No Camp decision recorded"

        binding.tvFarmerName.text = case.farmerName ?: "Not recorded"
        binding.tvFarmerId.text = case.farmerCode ?: "Not recorded"
        binding.tvMobile.text = case.farmerPhone ?: "Not recorded"
        binding.tvVillage.text = case.farmerVillageName ?: "Not recorded"
        binding.tvCattleTag.text = case.animalTagNumber ?: "Not recorded"
        binding.tvAnimalType.text = listOfNotNull(case.animalSpecies, case.animalBreed).joinToString(" • ").ifBlank { "Not recorded" }
        binding.tvAge.text = case.animalAge ?: "Not recorded"

        binding.tvFarmerLivestockStatus.text = case.policy?.status?.replace('_', ' ') ?: "Not recorded"
        binding.tvVetExamStatus.text = case.veterinaryExaminationStatus()
        binding.btnDocsCount.text = "${case.documents.size} document${if (case.documents.size == 1) "" else "s"} ›"
        binding.tvCampInchargeReview.text = when (case.status) {
            "VET_EDIT_APPROVED" -> "Waiting for veterinarian resubmission"
            "VET_EDIT_REQUESTED" -> "Waiting for Camp In-charge decision"
            else -> case.campReviewStatus?.replace('_', ' ') ?: "Not required"
        }
        binding.tvDoctorExamDate.text = case.assignedVetName?.let { "Veterinarian: $it" } ?: "Veterinarian not assigned"

        // Only claims can reach Senior Officer final review. Enrollment and
        // service work remain visible in the farmer journey, but are read-only.
        val isClaim = case.caseType.equals("CLAIM", ignoreCase = true)
        binding.btnDocsCount.visibility = View.VISIBLE
        binding.btnReviewDocs.visibility = View.VISIBLE
        val isDecisionPending = case.status.equals("CAMP_REVIEW_APPROVED", ignoreCase = true)
        binding.btnRequestReexam.visibility = if (isClaim && isDecisionPending) View.VISIBLE else View.GONE
        binding.btnProceedFinalDecision.visibility = if (isClaim && isDecisionPending) View.VISIBLE else View.GONE
        binding.btnPdfIcon.visibility = if (case.documents.isNotEmpty()) View.VISIBLE else View.GONE
    }
}

/** The assignment alone is not the examination status. Show the completed report
 * and the Camp decision once they exist, so review rows cannot look stale. */
private fun WorkflowCaseDto.veterinaryExaminationStatus(): String = when (status.uppercase()) {
    "CAMP_REVIEW_APPROVED", "CLAIM_APPROVED", "CLAIM_PAID" -> "Approved"
    "VET_REPORT_SUBMITTED", "ENROLLMENT_VET_REPORT_SUBMITTED" -> "Submitted"
    "VET_EDIT_REQUESTED" -> "Edit requested"
    "VET_EDIT_APPROVED" -> "Revision approved"
    "CAMP_REVIEW_REJECTED", "CLAIM_CORRECTION_REQUIRED" -> "Correction required"
    else -> if (assignedVetName.isNullOrBlank()) "Not assigned" else "Assigned"
}
