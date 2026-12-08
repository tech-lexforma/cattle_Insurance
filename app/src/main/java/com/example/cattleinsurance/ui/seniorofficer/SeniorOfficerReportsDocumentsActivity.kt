package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerReportsDocumentsBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.ui.seniorofficer.adapter.CaseDocumentsAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel

class SeniorOfficerReportsDocumentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerReportsDocumentsBinding
    private val viewModel: SeniorOfficerViewModel by viewModels()
    private lateinit var adapter: CaseDocumentsAdapter
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerReportsDocumentsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        viewModel.loadCaseDocuments(caseId)
        viewModel.loadCaseReview(caseId)
    }

    private fun setupRecyclerView() {
        adapter = CaseDocumentsAdapter { docItem ->
            val intent = android.content.Intent(this, com.example.cattleinsurance.ui.PdfViewerActivity::class.java).apply {
                putExtra("PDF_TITLE", docItem.title)
                putExtra("PDF_FILE_NAME", "${docItem.id}_document.pdf")
            }
            startActivity(intent)
        }
        binding.rvCaseDocuments.layoutManager = LinearLayoutManager(this)
        binding.rvCaseDocuments.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnBackToCaseReview.setOnClickListener { finish() }
    }

    private fun observeViewModel() {
        viewModel.caseDocumentsState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    adapter.updateData(state.data)
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        viewModel.caseReviewState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    val review = state.data
                    binding.tvCaseTitle.text = review.caseId
                    binding.tvVetName.text = review.examDoctorName
                    binding.tvExamDate.text = review.examDate
                    binding.tvAnimalTag.text = review.cattleTag
                }
                else -> {}
            }
        }
    }
}
