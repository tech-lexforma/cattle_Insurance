package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerReviewUpdatedReportBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class SeniorOfficerReviewUpdatedReportActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerReviewUpdatedReportBinding
    private val viewModel: SeniorOfficerViewModel by viewModels()
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerReviewUpdatedReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }

        setupClickListeners()
        observeViewModel()

        viewModel.loadReexaminationReport(caseId)
        loadLivePolicyDetails()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnOpenReport.setOnClickListener {
            val intent = Intent(this, com.example.cattleinsurance.ui.PdfViewerActivity::class.java).apply {
                putExtra("PDF_TITLE", "Updated report.pdf")
                putExtra("PDF_FILE_NAME", "updated_report_re0068.pdf")
            }
            startActivity(intent)
        }

        binding.btnOpenImages.setOnClickListener {
            val intent = Intent(this, com.example.cattleinsurance.ui.PdfViewerActivity::class.java).apply {
                putExtra("PDF_TITLE", "Supporting images • 3")
                putExtra("PDF_FILE_NAME", "supporting_images_re0068.pdf")
            }
            startActivity(intent)
        }

        binding.btnVerifyProceed.setOnClickListener {
            val intent = Intent(this, SeniorOfficerFinalDecisionActivity::class.java).apply {
                putExtra("CASE_ID", caseId)
            }
            startActivity(intent)
        }

        binding.btnViewReexamHistory.setOnClickListener {
            val intent = Intent(this, SeniorOfficerCaseHistoryActivity::class.java).apply {
                putExtra("CASE_ID", caseId)
            }
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.reexaminationReportState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    val details = state.data
                    binding.tvCaseTitle.text = "${details.caseId} · ${details.farmerName}"
                    binding.tvCaseSub.text = "Postmortem claim • Ear tag ${details.earTag}"
                    binding.tvCampName.text = details.campName
                    binding.tvSocietyName.text = details.societyName
                    binding.tvVetName.text = details.assignedVet
                    binding.tvSubmittedTime.text = details.submitTimestamp
                    binding.tvOfficersRequest.text = details.instructions
                    binding.tvVetResponse.text = details.vetResponseText
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    private fun loadLivePolicyDetails() = lifecycleScope.launch {
        when (val result = ServiceLocator.getWorkflowRepository().mappedQueue("all")) {
            is Resource.Success -> {
                val case = result.data.firstOrNull { it.id == caseId || it.caseNumber == caseId }
                val policy = case?.policy ?: return@launch
                val money = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
                binding.cardInsuranceDetails.visibility = android.view.View.VISIBLE
                binding.tvPolicyNumber.text = "Policy: ${policy.policyNumber ?: "Not recorded"} • ${policy.status ?: "ACTIVE"}"
                binding.tvSumInsured.text = "Sum insured: ${policy.sumInsured?.let(money::format) ?: "Not recorded"}"
                binding.tvPolicyMeta.text = "Premium: ${policy.premiumPaid?.let(money::format) ?: "Not recorded"} • Valid until: ${policy.validUntil ?: "Not recorded"}\n${policy.coverageType ?: "Cattle insurance"}"
            }
            else -> Unit
        }
    }
}
