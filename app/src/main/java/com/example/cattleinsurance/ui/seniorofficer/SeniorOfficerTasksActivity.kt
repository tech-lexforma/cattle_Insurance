package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerTasksBinding
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.SeniorOfficerCaseItem
import com.example.cattleinsurance.ui.seniorofficer.adapter.SeniorOfficerTasksAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.DateTimeUtils
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import kotlinx.coroutines.launch

class SeniorOfficerTasksActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerTasksBinding
    private lateinit var adapter: SeniorOfficerTasksAdapter
    private var selectedFilter = "All"
    private var farmerIdFilter: String? = null
    private var operationalScope = false
    private var caseIdScope: Set<String> = emptySet()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerTasksBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        intent.getStringExtra("FILTER")?.let {
            selectedFilter = it
        }
        farmerIdFilter = intent.getStringExtra("FARMER_ID")
        operationalScope = intent.getBooleanExtra("MPCS_ONLY", false)
        caseIdScope = intent.getStringArrayListExtra("CASE_IDS")?.toSet().orEmpty()

        setupRecyclerView()
        binding.tvHeaderTitle.text = when {
            farmerIdFilter != null -> "Farmer journey"
            operationalScope -> "MPCS operational cases"
            else -> "Work"
        }
        binding.tvCampName.text = SessionManager(this).getMpcsName() ?: "Select MPCS from Home"
        // Scope is selected once on Home; Work is a straight searchable case
        // register and must not look like it has a second dropdown.
        binding.cardSelectCamp.visibility = android.view.View.GONE
        setupClickListeners()
        setupSearch()
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadLiveTasks()
        }

        selectFilter(selectedFilter)
    }

    private fun setupRecyclerView() {
        adapter = SeniorOfficerTasksAdapter { task ->
            val intent = if (task.isFarmerSummary) {
                Intent(this, SeniorOfficerTasksActivity::class.java).apply {
                    putExtra("FARMER_ID", task.caseId)
                }
            } else Intent(this, SeniorOfficerCaseReviewActivity::class.java).apply {
                putExtra("CASE_ID", task.caseId)
            }
            startActivity(intent)
        }
        binding.rvMyTasks.layoutManager = LinearLayoutManager(this)
        binding.rvMyTasks.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.cardSelectCamp.setOnClickListener {
            Toast.makeText(this, "Select the MPCS from Home to change this live queue.", Toast.LENGTH_SHORT).show()
        }

        binding.chipAll.setOnClickListener { selectFilter("All") }
        binding.chipAssigned.setOnClickListener { selectFilter("Assigned") }
        binding.chipInProgress.setOnClickListener { selectFilter("In progress") }
        binding.chipCompleted.setOnClickListener { selectFilter("Completed") }
        binding.chipInreview.setOnClickListener { selectFilter("Inreview") }
    }

    private fun setupSearch() {
        binding.etSearchTasks.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                loadLiveTasks()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun selectFilter(filter: String) {
        selectedFilter = filter

        binding.chipAll.setBackgroundResource(if (filter == "All") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipAll.setTextColor(if (filter == "All") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipAssigned.setBackgroundResource(if (filter == "Assigned") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipAssigned.setTextColor(if (filter == "Assigned") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipInProgress.setBackgroundResource(if (filter == "In progress") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipInProgress.setTextColor(if (filter == "In progress") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipCompleted.setBackgroundResource(if (filter == "Completed") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipCompleted.setTextColor(if (filter == "Completed") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipInreview.setBackgroundResource(if (filter == "Inreview") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipInreview.setTextColor(if (filter == "Inreview") getColor(R.color.white) else getColor(R.color.grayText))

        loadLiveTasks()
    }

    private fun loadLiveTasks() {
        lifecycleScope.launch {
            val selectedMpcsId = SessionManager(this@SeniorOfficerTasksActivity).getMpcsId()
            if (selectedMpcsId <= 0L) { adapter.updateData(emptyList()); return@launch }
            when (val state = ServiceLocator.getWorkflowRepository().seniorMpcsQueue(selectedMpcsId)) {
                is Resource.Success -> {
                    val search = binding.etSearchTasks.text.toString().trim()
                    val caseItems = state.data
                        // Area details hands us the exact IDs counted by the
                        // heat-map. Do not silently convert that set to claims
                        // only, otherwise “View all N related cases” lies.
                        .filter { caseIdScope.isEmpty() || it.id in caseIdScope }
                        .filter { farmerIdFilter == null || it.farmerId == farmerIdFilter }
                        .filter { search.isBlank() || it.id.contains(search, true) || it.caseNumber.contains(search, true) || it.farmerName.orEmpty().contains(search, true) || it.animalTagNumber.orEmpty().contains(search, true) }
                        // This is the MPCS case register. It deliberately shows
                        // every operational case counted on Home/Area details;
                        // action availability remains controlled by the server.
                        .filter { it.caseType == "CLAIM" || it.caseType == "SERVICE_REQUEST" || it.caseType == "ENROLLMENT" }
                        .map {
                            SeniorOfficerCaseItem(
                                caseId = it.id,
                                farmerName = it.farmerName ?: "Farmer ${it.farmerId.take(8)}",
                                workflowFarmerId = it.farmerId,
                                farmerId = it.farmerPhone ?: it.farmerCode ?: it.farmerId,
                                cattleTag = it.animalTagNumber ?: it.animalId,
                                category = "${it.caseType.replace('_', ' ').lowercase().replaceFirstChar { c -> c.titlecase() }} • ${it.caseNumber}",
                                status = it.status.replace('_', ' '),
                                updatedTime = DateTimeUtils.formatToIst(it.createdAt)
                            )
                        }
                        .filter {
                            when (selectedFilter) {
                                "All" -> true
                                "Completed" -> it.status.contains("PAID", true) || it.status.contains("REJECTED", true)
                                "Assigned" -> it.status.contains("CAMP REVIEW APPROVED", true) || it.status.contains("APPROVED", true)
                                "In progress" -> !(it.status.contains("PAID", true) || it.status.contains("REJECTED", true))
                                else -> it.status.contains(selectedFilter, true)
                            }
                        }
                    val items = if (farmerIdFilter != null || operationalScope || caseIdScope.isNotEmpty()) {
                        caseItems
                    } else if (search.isNotBlank()) {
                        // A direct search is a case lookup, not a farmer grouping.
                        caseItems
                    } else {
                        caseItems.groupBy { it.workflowFarmerId }.map { (farmerId, farmerCases) ->
                            val latest = farmerCases.first()
                            val completed = farmerCases.count {
                                it.status.contains("PAID", true) || it.status.contains("REJECTED", true)
                            }
                            val active = farmerCases.size - completed
                            latest.copy(
                                caseId = farmerId,
                                category = "Farmer journey",
                                status = if (active > 0) "IN PROGRESS" else "COMPLETED",
                                statusText = "${farmerCases.size} case${if (farmerCases.size == 1) "" else "s"} • $active active • $completed completed",
                                isFarmerSummary = true,
                            )
                        }
                    }
                    adapter.updateData(items)
                    binding.tvLiveCaseCount.text = if (search.isNotBlank()) {
                        "${items.size} matching case${if (items.size == 1) "" else "s"} in this MPCS"
                    } else if (farmerIdFilter != null) {
                        "${items.size} workflow step${if (items.size == 1) "" else "s"} for this farmer"
                    } else if (operationalScope) {
                        "${items.size} related case${if (items.size == 1) "" else "s"} in this affected area"
                    } else {
                        "${items.size} farmer${if (items.size == 1) "" else "s"} with live work in this MPCS"
                    }
                    binding.swipeRefreshLayout.isRefreshing = false
                }
                is Resource.Error -> {
                    binding.swipeRefreshLayout.isRefreshing = false
                    Toast.makeText(this@SeniorOfficerTasksActivity, state.message, Toast.LENGTH_LONG).show()
                    adapter.updateData(emptyList())
                    binding.tvLiveCaseCount.text = "Unable to load MPCS cases"
                }
                Resource.Loading -> Unit
            }
        }
    }
}
