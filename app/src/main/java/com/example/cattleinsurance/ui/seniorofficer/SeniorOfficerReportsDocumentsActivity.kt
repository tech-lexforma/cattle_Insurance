package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerReportsDocumentsBinding
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.ui.seniorofficer.adapter.CaseDocumentsAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class SeniorOfficerReportsDocumentsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerReportsDocumentsBinding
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
        loadLiveDocuments()
    }

    private fun setupRecyclerView() {
        adapter = CaseDocumentsAdapter { doc ->
            val signedUrl = doc.url
            if (signedUrl.isNullOrBlank()) {
                Toast.makeText(this, "This document is no longer available. Refresh and try again.", Toast.LENGTH_LONG).show()
            } else {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(signedUrl)))
            }
        }
        binding.rvCaseDocuments.layoutManager = LinearLayoutManager(this)
        binding.rvCaseDocuments.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnBackToCaseReview.setOnClickListener { finish() }
    }

    private fun loadLiveDocuments() = lifecycleScope.launch {
        binding.tvCaseTitle.text = "Loading case…"
        binding.tvVetName.text = "Loading…"
        binding.tvExamDate.text = "Loading…"
        binding.tvAnimalTag.text = "Loading…"
        when (val result = ServiceLocator.getWorkflowRepository().case(caseId)) {
            is Resource.Success -> {
                val case = result.data
                binding.tvCaseTitle.text = case.caseNumber.ifBlank { case.id }
                binding.tvVetName.text = case.assignedVetName ?: "Not recorded"
                binding.tvExamDate.text = case.createdAt
                binding.tvAnimalTag.text = case.animalTagNumber ?: "Not recorded"
                binding.tvFindings.text = case.notes?.takeIf { it.isNotBlank() } ?: "No written findings were submitted."
                binding.tvRecommendation.text = when (case.status) {
                    "CAMP_REVIEW_APPROVED" -> "Camp review completed; ready for Senior Officer decision."
                    "CLAIM_APPROVED" -> "Claim approved."
                    "CLAIM_REJECTED" -> "Claim declined."
                    else -> "Workflow status: ${case.status.replace('_', ' ')}"
                }
                binding.tvExamVerifiedBadge.text = if (case.documents.isEmpty()) "No documents" else "${case.documents.size} uploaded"
                adapter.updateData(case.documents)
                binding.tvSupportingDocumentsTitle.text = "Supporting documents (${case.documents.size})"
                // RecyclerView inside a ScrollView otherwise measures just enough
                // children for the viewport. Give the parent scroll the full list
                // height so every evidence item, including the policy, is reachable.
                binding.rvCaseDocuments.post {
                    val rowHeight = (94 * resources.displayMetrics.density).toInt()
                    binding.rvCaseDocuments.layoutParams = binding.rvCaseDocuments.layoutParams.apply {
                        height = case.documents.size * rowHeight
                    }
                    binding.rvCaseDocuments.requestLayout()
                }
            }
            is Resource.Error -> {
                Toast.makeText(this@SeniorOfficerReportsDocumentsActivity, result.message, Toast.LENGTH_LONG).show()
                finish()
            }
            Resource.Loading -> Unit
        }
    }
}
