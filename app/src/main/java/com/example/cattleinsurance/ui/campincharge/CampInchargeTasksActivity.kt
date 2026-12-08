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
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.CampTaskType
import com.example.cattleinsurance.model.CampInchargeTaskModel
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class CampInchargeTasksActivity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var chipAll: TextView
    private lateinit var chipEnrollment: TextView
    private lateinit var chipPostmortem: TextView
    private lateinit var rvTasks: RecyclerView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var pbLoading: ProgressBar
    private lateinit var layoutEmptyState: View
    private lateinit var tvEmptyMessage: TextView
    private lateinit var layoutErrorState: View
    private lateinit var tvErrorMessage: TextView
    private lateinit var btnRetry: Button

    private lateinit var tasksAdapter: CampInchargeTasksListAdapter
    private var selectedFilter = "All"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Kept only as a compatibility route for old intents. Camp decisions
        // now have one source of truth: Requests → Pending.
        startActivity(Intent(this, CampInchargeRequestsActivity::class.java).apply {
            putExtra("FILTER", "Pending")
            flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        })
        finish()
        return
        setContentView(R.layout.activity_camp_incharge_tasks)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupRecyclerView()
        setupFilterChips()
        setupSwipeRefresh()
        loadLiveTasks()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        chipAll = findViewById(R.id.chipAll)
        chipEnrollment = findViewById(R.id.chipEnrollment)
        chipPostmortem = findViewById(R.id.chipPostmortem)
        rvTasks = findViewById(R.id.rvTasks)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        pbLoading = findViewById(R.id.pbLoading)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage)
        layoutErrorState = findViewById(R.id.layoutErrorState)
        tvErrorMessage = findViewById(R.id.tvErrorMessage)
        btnRetry = findViewById(R.id.btnRetry)

        btnBack.setOnClickListener { finish() }
        btnRetry.setOnClickListener { loadLiveTasks() }
    }

    private fun setupRecyclerView() {
        tasksAdapter = CampInchargeTasksListAdapter { selectedTask ->
            val target = if (selectedTask.type == CampTaskType.ENROLLMENT) CampEnrollmentReviewActivity::class.java else PostmortemCompleteReviewActivity::class.java
            val intent = Intent(this, target).apply {
                putExtra("WORK_ID", selectedTask.extraId)
                putExtra("FARMER_NAME", selectedTask.farmerName)
                putExtra("CATTLE_TAG", "Not available")
            }
            startActivity(intent)
        }
        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = tasksAdapter
    }

    private fun setupFilterChips() {
        val filterMap = mapOf(
            "All" to chipAll,
            "Enrollment" to chipEnrollment,
            "Postmortem" to chipPostmortem
        )

        filterMap.forEach { (key, chip) ->
            chip.setOnClickListener {
                selectedFilter = key
                updateFilterChipSelection(key)
                loadLiveTasks()
            }
        }
    }

    private fun setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener {
            loadLiveTasks()
        }
    }

    private fun loadLiveTasks() {
        lifecycleScope.launch {
            pbLoading.visibility = View.VISIBLE
            when (val state = ServiceLocator.getWorkflowRepository().mappedQueue("role")) {
                is Resource.Success -> {
                    val list = state.data.filter { it.ownerRole == "CAMP_INCHARGE" }
                        .filter { it.isCampReviewable() }
                        .filter { selectedFilter == "All" || (selectedFilter == "Enrollment" && it.caseType == "ENROLLMENT") || (selectedFilter == "Postmortem" && it.caseType == "CLAIM") }
                        .map { item -> CampInchargeTaskModel(
                            item.id,
                            if (item.caseType == "ENROLLMENT") CampTaskType.ENROLLMENT else CampTaskType.POSTMORTEM,
                            "${item.caseType.replace('_', ' ')} • ${item.caseNumber}",
                            item.status.replace('_', ' '),
                            item.farmerName?.takeIf { it.isNotBlank() } ?: "Farmer details unavailable",
                            item.farmerVillageName?.takeIf { it.isNotBlank() }
                                ?: item.farmerMpcsName?.takeIf { it.isNotBlank() }
                                ?: "Location not recorded",
                            item.id
                        ) }
                    pbLoading.visibility = View.GONE
                    swipeRefresh.isRefreshing = false
                    layoutErrorState.visibility = View.GONE
                    tasksAdapter.submitList(list)
                    rvTasks.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
                    layoutEmptyState.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                    tvEmptyMessage.text = getString(R.string.no_camp_tasks_found)
                }
                is Resource.Error -> {
                    pbLoading.visibility = View.GONE
                    swipeRefresh.isRefreshing = false
                    rvTasks.visibility = View.GONE
                    layoutEmptyState.visibility = View.GONE
                    layoutErrorState.visibility = View.VISIBLE
                    tvErrorMessage.text = state.message
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun updateFilterChipSelection(selectedFilter: String) {
        val filterMap = mapOf(
            "All" to chipAll,
            "Enrollment" to chipEnrollment,
            "Postmortem" to chipPostmortem
        )

        val activeBg = ContextCompat.getDrawable(this, R.drawable.bg_chip_active)
        val inactiveBg = ContextCompat.getDrawable(this, R.drawable.bg_chip_inactive)
        val brownColor = Color.parseColor("#795548")

        filterMap.forEach { (key, chip) ->
            if (key.equals(selectedFilter, ignoreCase = true)) {
                chip.background = activeBg
                chip.setTextColor(Color.WHITE)
            } else {
                chip.background = inactiveBg
                chip.setTextColor(brownColor)
            }
        }
    }
}
