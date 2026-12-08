package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerRequestsBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.ui.seniorofficer.adapter.SeniorOfficerRequestsAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel

class SeniorOfficerRequestsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerRequestsBinding
    private val viewModel: SeniorOfficerViewModel by viewModels()
    private lateinit var adapter: SeniorOfficerRequestsAdapter
    private var selectedFilter = "All"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerRequestsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        setupRecyclerView()
        setupClickListeners()
        setupSearch()
        observeViewModel()

        selectFilter("All")
    }

    private fun setupRecyclerView() {
        adapter = SeniorOfficerRequestsAdapter { requestItem ->
            if (requestItem.category.lowercase().contains("re-examination") || requestItem.status.lowercase().contains("pending")) {
                val intent = Intent(this, SeniorOfficerReviewUpdatedReportActivity::class.java).apply {
                    putExtra("CASE_ID", requestItem.caseId)
                }
                startActivity(intent)
            } else {
                val intent = Intent(this, SeniorOfficerCaseReviewActivity::class.java).apply {
                    putExtra("CASE_ID", requestItem.caseId)
                }
                startActivity(intent)
            }
        }
        binding.rvRequests.layoutManager = LinearLayoutManager(this)
        binding.rvRequests.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.chipAll.setOnClickListener { selectFilter("All") }
        binding.chipPending.setOnClickListener { selectFilter("Pending") }
        binding.chipApproved.setOnClickListener { selectFilter("Approved") }
        binding.chipDeclined.setOnClickListener { selectFilter("Declined") }
    }

    private fun setupSearch() {
        binding.etSearchRequests.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.loadRequests(selectedFilter, s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun selectFilter(filter: String) {
        selectedFilter = filter

        binding.chipAll.setBackgroundResource(if (filter == "All") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipAll.setTextColor(if (filter == "All") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipPending.setBackgroundResource(if (filter == "Pending") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipPending.setTextColor(if (filter == "Pending") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipApproved.setBackgroundResource(if (filter == "Approved") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipApproved.setTextColor(if (filter == "Approved") getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipDeclined.setBackgroundResource(if (filter == "Declined") R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipDeclined.setTextColor(if (filter == "Declined") getColor(R.color.white) else getColor(R.color.grayText))

        val searchQuery = binding.etSearchRequests.text.toString().trim()
        viewModel.loadRequests(selectedFilter, searchQuery)
    }

    private fun observeViewModel() {
        viewModel.requestsState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    adapter.updateData(state.data)
                    binding.tvSubtitle.text = "${state.data.size} requests need your attention"
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
