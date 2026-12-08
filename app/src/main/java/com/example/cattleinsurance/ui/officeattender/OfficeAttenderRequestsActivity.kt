package com.example.cattleinsurance.ui.officeattender

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ActivityOfficeAttenderRequestsBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.ui.officeattender.adapter.AttenderRequestsAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.OfficeAttenderViewModel

class OfficeAttenderRequestsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOfficeAttenderRequestsBinding
    private val viewModel: OfficeAttenderViewModel by viewModels()
    private lateinit var adapter: AttenderRequestsAdapter
    private var selectedFilter = "All"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityOfficeAttenderRequestsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        intent.getStringExtra("FILTER_STATUS")?.let {
            selectedFilter = it
        }

        setupRecyclerView()
        setupClickListeners()
        setupSearch()
        observeViewModel()

        selectFilter(selectedFilter)
    }

    override fun onResume() {
        super.onResume()
        refreshList()
    }

    private fun setupRecyclerView() {
        adapter = AttenderRequestsAdapter { item ->
            val intent = Intent(this, OfficeAttenderRequestDetailsActivity::class.java).apply {
                putExtra("REQUEST_ID", item.requestId)
            }
            startActivity(intent)
        }
        binding.rvRequests.layoutManager = LinearLayoutManager(this)
        binding.rvRequests.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            refreshList()
        }

        binding.btnCreateNewRequest.setOnClickListener {
            val intent = Intent(this, OfficeAttenderNewRequestActivity::class.java)
            startActivity(intent)
        }

        binding.chipAll.setOnClickListener { selectFilter("All") }
        binding.chipOpen.setOnClickListener { selectFilter("Open") }
        binding.chipInProgress.setOnClickListener { selectFilter("In progress") }
        binding.chipResolved.setOnClickListener { selectFilter("Resolved") }
    }

    private fun setupSearch() {
        binding.etSearchRequests.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                refreshList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun selectFilter(filter: String) {
        selectedFilter = filter

        binding.chipAll.setBackgroundResource(if (filter.equals("All", true)) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipAll.setTextColor(if (filter.equals("All", true)) getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipOpen.setBackgroundResource(if (filter.equals("Open", true)) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipOpen.setTextColor(if (filter.equals("Open", true)) getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipInProgress.setBackgroundResource(if (filter.equals("In progress", true) || filter.equals("in_progress", true)) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipInProgress.setTextColor(if (filter.equals("In progress", true) || filter.equals("in_progress", true)) getColor(R.color.white) else getColor(R.color.grayText))

        binding.chipResolved.setBackgroundResource(if (filter.equals("Resolved", true)) R.drawable.bg_chip_active else R.drawable.bg_chip_inactive)
        binding.chipResolved.setTextColor(if (filter.equals("Resolved", true)) getColor(R.color.white) else getColor(R.color.grayText))

        refreshList()
    }

    private fun refreshList() {
        val query = binding.etSearchRequests.text.toString().trim()
        viewModel.loadRequests(selectedFilter, query)
    }

    private fun observeViewModel() {
        viewModel.requestsState.observe(this) { state ->
            binding.swipeRefreshLayout.isRefreshing = false
            when (state) {
                is UiState.Success -> {
                    val list = state.data
                    binding.tvRequestListHeader.text = "${list.size} requests"
                    if (list.isNotEmpty()) {
                        binding.rvRequests.visibility = View.VISIBLE
                        binding.layoutEmptyState.visibility = View.GONE
                        adapter.updateData(list)
                    } else {
                        binding.rvRequests.visibility = View.GONE
                        binding.layoutEmptyState.visibility = View.VISIBLE
                    }
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
