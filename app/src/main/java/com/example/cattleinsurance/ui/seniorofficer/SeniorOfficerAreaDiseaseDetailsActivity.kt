package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerAreaDiseaseDetailsBinding
import com.example.cattleinsurance.model.AffectedFarmerSummary
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.ui.seniorofficer.adapter.AffectedFarmersAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import kotlinx.coroutines.launch

class SeniorOfficerAreaDiseaseDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerAreaDiseaseDetailsBinding
    private lateinit var adapter: AffectedFarmersAdapter
    private var relatedCaseIds: ArrayList<String> = arrayListOf()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerAreaDiseaseDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.HOME)

        setupRecyclerView()
        setupClickListeners()
        loadLiveAreaDetails()
    }

    private fun setupRecyclerView() {
        adapter = AffectedFarmersAdapter { farmerSummary ->
            val intent = Intent(this, SeniorOfficerTasksActivity::class.java).apply { putExtra("FARMER_ID", farmerSummary.farmerId) }
            startActivity(intent)
        }
        binding.rvAffectedFarmers.layoutManager = LinearLayoutManager(this)
        binding.rvAffectedFarmers.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnViewRelatedCases.setOnClickListener {
            val intent = Intent(this, SeniorOfficerTasksActivity::class.java).apply {
                putExtra("MPCS_ONLY", true)
                putStringArrayListExtra("CASE_IDS", relatedCaseIds)
            }
            startActivity(intent)
        }

        binding.btnBackToHeatmap.setOnClickListener { finish() }
    }

    private fun loadLiveAreaDetails() = lifecycleScope.launch {
        val selectedMpcsId = SessionManager(this@SeniorOfficerAreaDiseaseDetailsActivity).getMpcsId()
        if (selectedMpcsId <= 0L) return@launch
        val heatmap = ServiceLocator.getWorkflowRepository().heatmap(selectedMpcsId)
        val topCaseIds = (heatmap as? Resource.Success)?.data?.highSeverityCaseIds.orEmpty()
        when (val response = ServiceLocator.getWorkflowRepository().seniorMpcsQueue(selectedMpcsId)) {
            is Resource.Success -> {
                // The heat-map number is authoritative for this area.  Never
                // recalculate it from a broader MPCS queue or a claim-only subset.
                val cases = response.data.filter { it.id in topCaseIds }
                relatedCaseIds = ArrayList(topCaseIds)
                val completed = cases.count { it.status in setOf("CLAIM_PAID", "CLAIM_REJECTED", "REQUEST_RESOLVED") }
                val active = cases.size - completed
                // Must match the server heat-map thresholds: Low ≤10,
                // Moderate 11–50, High >50.
                val severity = when { active > 50 -> "High"; active > 10 -> "Moderate"; active > 0 -> "Low"; else -> "No active" }
                val farmers = cases.groupBy { it.farmerId }.map { (id, items) ->
                    AffectedFarmerSummary(items.first().farmerName ?: "Farmer ${id.take(8)}", 1,
                        items.count { it.status !in setOf("CLAIM_PAID", "CLAIM_REJECTED", "REQUEST_RESOLVED") }, id)
                }
                binding.tvAreaTitle.text = SessionManager(this@SeniorOfficerAreaDiseaseDetailsActivity).getMpcsName() ?: "Selected MPCS"
                binding.tvSocietyCamp.text = "MPCS-scoped live operational cases"
                binding.tvDiseaseSeverity.text = "Live operational cases in this area · $severity severity"
                binding.tvAffectedFarmers.text = farmers.size.toString()
                binding.tvAffectedLivestock.text = cases.map { it.animalId }.distinct().size.toString()
                binding.tvRelatedCases.text = topCaseIds.size.toString()
                binding.tvActiveCases.text = active.toString()
                binding.tvCompletedCases.text = completed.toString()
                binding.tvLastReported.text = cases.maxByOrNull { it.createdAt }?.createdAt?.let {
                    com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(it)
                } ?: "No cases reported"
                binding.tvMonitoringNotes.text = if (cases.isEmpty()) "No live cases are recorded for this MPCS." else "Cases and farmers shown below are restricted to the selected MPCS."
                binding.btnViewRelatedCases.text = "View all ${topCaseIds.size} related case${if (topCaseIds.size == 1) "" else "s"}"
                adapter.updateData(farmers)
            }
            is Resource.Error -> Toast.makeText(this@SeniorOfficerAreaDiseaseDetailsActivity, response.message, Toast.LENGTH_LONG).show()
            Resource.Loading -> Unit
        }
    }
}
