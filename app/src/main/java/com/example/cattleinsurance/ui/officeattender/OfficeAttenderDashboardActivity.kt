package com.example.cattleinsurance.ui.officeattender

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.cattleinsurance.databinding.ActivityOfficeAttenderDashboardBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.ui.officeattender.adapter.AttenderRequestsAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.OfficeAttenderViewModel
import com.example.cattleinsurance.repository.SessionRepository
import com.example.cattleinsurance.model.Resource
import kotlinx.coroutines.launch

class OfficeAttenderDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOfficeAttenderDashboardBinding
    private val viewModel: OfficeAttenderViewModel by viewModels()
    private lateinit var adapter: AttenderRequestsAdapter

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityOfficeAttenderDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.HOME)

        val sessionManager = com.example.cattleinsurance.utils.SessionManager(this)
        val name = sessionManager.getFullName()?.ifEmpty { "Suresh" } ?: "Suresh"
        binding.tvUserName.text = name
        binding.tvUserRole.text = "Office Attender"
        loadProfilePicture()

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadDashboardData()
        refreshProfilePicture()
    }

    private fun loadProfilePicture() {
        val url = com.example.cattleinsurance.utils.SessionManager(this).getProfilePicture()
        if (!url.isNullOrBlank()) {
            Glide.with(this)
                .load(url)
                .placeholder(com.example.cattleinsurance.R.drawable.ic_avatar_placeholder)
                .error(com.example.cattleinsurance.R.drawable.ic_avatar_placeholder)
                .centerCrop()
                .into(binding.ivUserAvatar)
        }
    }

    /** Bootstrap returns a fresh signed Storage URL, so a private avatar survives
     * process death and a later login without retaining a stale local URI. */
    private fun refreshProfilePicture() {
        lifecycleScope.launch {
            when (val result = SessionRepository().bootstrap()) {
                is Resource.Success -> {
                    com.example.cattleinsurance.utils.SessionManager(this@OfficeAttenderDashboardActivity)
                        .saveBootstrap(result.data)
                    loadProfilePicture()
                }
                else -> Unit
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = AttenderRequestsAdapter { item ->
            val intent = Intent(this, OfficeAttenderRequestDetailsActivity::class.java).apply {
                putExtra("REQUEST_ID", item.requestId)
            }
            startActivity(intent)
        }
        binding.rvRecentRequests.layoutManager = LinearLayoutManager(this)
        binding.rvRecentRequests.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.loadDashboardData()
        }

        binding.btnViewAllRecent.setOnClickListener {
            openRequestsWithFilter("All")
        }

        binding.cardTotalRequests.setOnClickListener {
            openRequestsWithFilter("All")
        }

        binding.cardOpenRequests.setOnClickListener {
            openRequestsWithFilter("Open")
        }

        binding.cardInProgressRequests.setOnClickListener {
            openRequestsWithFilter("In progress")
        }

        binding.cardResolvedRequests.setOnClickListener {
            openRequestsWithFilter("Resolved")
        }
    }

    private fun openRequestsWithFilter(filter: String) {
        val intent = Intent(this, OfficeAttenderRequestsActivity::class.java).apply {
            putExtra("FILTER_STATUS", filter)
        }
        startActivity(intent)
    }

    private fun observeViewModel() {
        viewModel.statsState.observe(this) { state ->
            binding.swipeRefreshLayout.isRefreshing = false
            when (state) {
                is UiState.Success -> {
                    val stats = state.data
                    binding.tvTotalRequestsCount.text = stats.totalRequests.toString()
                    binding.tvOpenRequestsCount.text = stats.openRequests.toString()
                    binding.tvInProgressRequestsCount.text = stats.inProgressRequests.toString()
                    binding.tvResolvedRequestsCount.text = stats.resolvedRequests.toString()
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        viewModel.recentRequestsState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    adapter.updateData(state.data)
                }
                else -> {}
            }
        }
    }
}
