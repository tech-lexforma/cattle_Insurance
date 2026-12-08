package com.example.cattleinsurance.ui.campincharge

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.ReexaminationRequest
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.CampInchargeRequestsViewModel
import kotlinx.coroutines.launch

class CampInchargeRequestsActivity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var chipAll: TextView
    private lateinit var chipPending: TextView
    private lateinit var chipApproved: TextView
    private lateinit var chipDeclined: TextView
    private lateinit var rvRequests: RecyclerView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var pbLoading: ProgressBar
    private lateinit var layoutEmptyState: View
    private lateinit var tvEmptyMessage: TextView
    private lateinit var layoutErrorState: View
    private lateinit var tvErrorMessage: TextView
    private lateinit var btnRetry: Button
    private lateinit var tvRequestCount: TextView

    private lateinit var requestsAdapter: CampInchargeRequestsListAdapter
    private val viewModel: CampInchargeRequestsViewModel by viewModels {
        viewModelFactory {
            initializer {
                CampInchargeRequestsViewModel(createSavedStateHandle())
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camp_incharge_requests)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupRecyclerView()
        setupFilterChips()
        setupSwipeRefresh()
        observeViewModel()

        val initialFilter = intent.getStringExtra("FILTER")
        if (!initialFilter.isNullOrBlank() && savedInstanceState == null) {
            viewModel.setFilter(initialFilter)
        }

        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        chipAll = findViewById(R.id.chipAll)
        chipPending = findViewById(R.id.chipPending)
        chipApproved = findViewById(R.id.chipApproved)
        chipDeclined = findViewById(R.id.chipDeclined)
        rvRequests = findViewById(R.id.rvRequests)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        pbLoading = findViewById(R.id.pbLoading)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage)
        layoutErrorState = findViewById(R.id.layoutErrorState)
        tvErrorMessage = findViewById(R.id.tvErrorMessage)
        btnRetry = findViewById(R.id.btnRetry)
        tvRequestCount = findViewById(R.id.tvRequestCount)

        btnBack.setOnClickListener { finish() }
        btnRetry.setOnClickListener { viewModel.loadRequests() }
    }

    private fun setupRecyclerView() {
        requestsAdapter = CampInchargeRequestsListAdapter { selectedReq ->
            val intent = Intent(this, CampInchargeReviewRequestActivity::class.java).apply {
                putExtra("REQUEST_ID", selectedReq.id)
                putExtra("TITLE", selectedReq.title)
                putExtra("WORK_CODE", selectedReq.workCode)
                putExtra("STATUS_TEXT", selectedReq.statusText)
                putExtra("FARMER_NAME", selectedReq.farmerName)
                putExtra("CATTLE_TAG", selectedReq.cattleTag)
                putExtra("REQUESTED_BY", selectedReq.requestedBy)
                putExtra("REASON_NOTE", selectedReq.reasonNote)
                putStringArrayListExtra("EDIT_SECTIONS", ArrayList(selectedReq.editSections))
            }
            startActivity(intent)
        }
        rvRequests.layoutManager = LinearLayoutManager(this)
        rvRequests.adapter = requestsAdapter
    }

    private fun setupFilterChips() {
        val filterChipsMap = mapOf(
            "All" to chipAll,
            "Pending" to chipPending,
            "Approved" to chipApproved,
            "Declined" to chipDeclined
        )

        filterChipsMap.forEach { (statusKey, chipView) ->
            chipView.setOnClickListener {
                viewModel.setFilter(statusKey)
            }
        }
    }

    private fun setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.requestsState.collect { state ->
                    swipeRefresh.isRefreshing = false
                    updateFilterChipSelection(viewModel.selectedFilterStatus)

                    when (state) {
                        is UiState.Loading -> {
                            pbLoading.visibility = View.VISIBLE
                            rvRequests.visibility = View.GONE
                            layoutEmptyState.visibility = View.GONE
                            layoutErrorState.visibility = View.GONE
                        }
                        is UiState.Success -> {
                            pbLoading.visibility = View.GONE
                            layoutErrorState.visibility = View.GONE
                            val list = state.data
                            tvRequestCount.visibility = View.VISIBLE
                            tvRequestCount.text = when (list.size) {
                                1 -> "1 review request"
                                else -> "${list.size} review requests"
                            }
                            if (list.isEmpty()) {
                                rvRequests.visibility = View.GONE
                                layoutEmptyState.visibility = View.VISIBLE
                                tvEmptyMessage.text = getString(R.string.no_camp_requests_found)
                            } else {
                                layoutEmptyState.visibility = View.GONE
                                rvRequests.visibility = View.VISIBLE
                                // This screen deliberately uses a parent ScrollView so
                                // its filters and disclaimer travel with the cards. A
                                // wrap-content RecyclerView may measure only its first
                                // visible children in that arrangement. Reserve enough
                                // space for every card so the parent can scroll all live
                                // requests instead of silently stopping after two.
                                val cardHeightPx = (300 * resources.displayMetrics.density).toInt()
                                rvRequests.layoutParams = rvRequests.layoutParams.apply {
                                    height = list.size * cardHeightPx
                                }
                                requestsAdapter.submitList(list) {
                                    // Replace the conservative fallback with the actual
                                    // measured card height, so no cards are clipped when
                                    // a real request has a longer reason or farmer name.
                                    rvRequests.post {
                                        val measuredCard = rvRequests.getChildAt(0)?.height ?: return@post
                                        rvRequests.layoutParams = rvRequests.layoutParams.apply {
                                            height = measuredCard * list.size
                                        }
                                        rvRequests.requestLayout()
                                    }
                                }
                            }
                        }
                        is UiState.Empty -> {
                            tvRequestCount.visibility = View.GONE
                            pbLoading.visibility = View.GONE
                            rvRequests.visibility = View.GONE
                            layoutErrorState.visibility = View.GONE
                            layoutEmptyState.visibility = View.VISIBLE
                            tvEmptyMessage.text = getString(R.string.no_camp_requests_found)
                        }
                        is UiState.Error -> {
                            tvRequestCount.visibility = View.GONE
                            pbLoading.visibility = View.GONE
                            rvRequests.visibility = View.GONE
                            layoutEmptyState.visibility = View.GONE
                            layoutErrorState.visibility = View.VISIBLE
                            tvErrorMessage.text = state.message
                        }
                    }
                }
            }
        }
    }

    private fun updateFilterChipSelection(selectedStatus: String) {
        val filterChipsMap = mapOf(
            "All" to chipAll,
            "Pending" to chipPending,
            "Approved" to chipApproved,
            "Declined" to chipDeclined
        )

        val activeBg = ContextCompat.getDrawable(this, R.drawable.bg_chip_active)
        val inactiveBg = ContextCompat.getDrawable(this, R.drawable.bg_chip_inactive)
        val brownColor = Color.parseColor("#795548")

        filterChipsMap.forEach { (statusKey, chipView) ->
            if (statusKey.equals(selectedStatus, ignoreCase = true)) {
                chipView.background = activeBg
                chipView.setTextColor(Color.WHITE)
            } else {
                chipView.background = inactiveBg
                chipView.setTextColor(brownColor)
            }
        }
    }
}
