package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerCaseHistoryBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.ui.seniorofficer.adapter.CaseHistoryAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel

class SeniorOfficerCaseHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerCaseHistoryBinding
    private val viewModel: SeniorOfficerViewModel by viewModels()
    private lateinit var adapter: CaseHistoryAdapter
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerCaseHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        viewModel.loadCaseHistory(caseId)
    }

    private fun setupRecyclerView() {
        adapter = CaseHistoryAdapter()
        binding.rvCaseHistory.layoutManager = LinearLayoutManager(this)
        binding.rvCaseHistory.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnBackToCaseReview.setOnClickListener { finish() }
    }

    private fun observeViewModel() {
        viewModel.caseHistoryState.observe(this) { state ->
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
    }
}
