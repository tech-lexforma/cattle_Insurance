package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerCaseActivitiesBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.ui.seniorofficer.adapter.CaseActivitiesAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel

class SeniorOfficerCaseActivitiesActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerCaseActivitiesBinding
    private val viewModel: SeniorOfficerViewModel by viewModels()
    private lateinit var adapter: CaseActivitiesAdapter
    private var selectedFilter = "All"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerCaseActivitiesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.HOME)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        viewModel.loadCaseActivities(selectedFilter)
    }

    private fun setupRecyclerView() {
        adapter = CaseActivitiesAdapter { activityItem ->
            val intent = Intent(this, SeniorOfficerCaseReviewActivity::class.java).apply {
                putExtra("CASE_ID", "CASE-24521")
            }
            startActivity(intent)
        }
        binding.rvCaseActivities.layoutManager = LinearLayoutManager(this)
        binding.rvCaseActivities.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.chipAll.setOnClickListener { selectFilter("All") }
        binding.chipSubmitted.setOnClickListener { selectFilter("Submitted") }
        binding.chipReexamination.setOnClickListener { selectFilter("Re-examination") }
        binding.chipFinalDecisions.setOnClickListener { selectFilter("Final decisions") }
    }

    private fun selectFilter(filter: String) {
        selectedFilter = filter

        binding.chipAll.setBackgroundResource(if (filter == "All") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipAll.setTextColor(if (filter == "All") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipSubmitted.setBackgroundResource(if (filter == "Submitted") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipSubmitted.setTextColor(if (filter == "Submitted") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipReexamination.setBackgroundResource(if (filter == "Re-examination") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipReexamination.setTextColor(if (filter == "Re-examination") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipFinalDecisions.setBackgroundResource(if (filter == "Final decisions") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipFinalDecisions.setTextColor(if (filter == "Final decisions") getColor(R.color.white) else getColor(R.color.grayText))

        viewModel.loadCaseActivities(selectedFilter)
    }

    private fun observeViewModel() {
        viewModel.caseActivitiesState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    adapter.updateData(state.data)
                    binding.tvShowingCount.text = "Showing ${state.data.size} of 23 activities"
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
