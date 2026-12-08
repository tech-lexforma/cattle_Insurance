package com.example.cattleinsurance.ui.assigner

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.AssignerWorkModel
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.AssignerViewModel
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class AssignerWorksActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var etSearch: EditText
    private lateinit var chipAll: TextView
    private lateinit var chipAssigned: TextView
    private lateinit var chipPending: TextView
    private lateinit var chipCompleted: TextView
    private lateinit var layoutLoading: LinearLayout
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var rvAssignerWorks: RecyclerView

    private lateinit var worksAdapter: AssignerWorksAdapter
    private var allWorks = listOf<AssignerWorkModel>()
    private var selectedFilter = "all"

    private val viewModel: AssignerViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assigner_works)

        NavigationUtils.applyWindowInsets(this)

        val initialTab = intent.getStringExtra("INITIAL_TAB") ?: "Active"
        selectedFilter = mapCategory(initialTab)

        initializeViews()
        setupWorksList()
        setupFilterChips()
        applyCategoryFilter(selectedFilter)
        setupSearch()

        val personnelName = intent.getStringExtra("PERSONNEL_NAME")
        if (!personnelName.isNullOrBlank()) {
            Toast.makeText(this, "Showing cases assigned to $personnelName", Toast.LENGTH_SHORT).show()
            etSearch.setText(personnelName)
        }

        observeWorkCategoryState()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    override fun onResume() {
        super.onResume()
        val apiCategory = getApiCategoryForFilter(selectedFilter)
        viewModel.loadWorkCategory(apiCategory)
    }

    private fun mapCategory(tabName: String): String {
        return when (tabName.lowercase()) {
            "all", "active" -> "all"
            "assigned" -> "assigned"
            "pending" -> "pending"
            "completed" -> "completed"
            else -> "all"
        }
    }

    private fun getApiCategoryForFilter(filterKey: String): String {
        return when (filterKey) {
            "all", "assigned" -> "active"
            "pending" -> "pending"
            "completed" -> "completed"
            else -> "active"
        }
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        etSearch = findViewById(R.id.etSearch)
        chipAll = findViewById(R.id.chipAll)
        chipAssigned = findViewById(R.id.chipAssigned)
        chipPending = findViewById(R.id.chipPending)
        chipCompleted = findViewById(R.id.chipCompleted)
        layoutLoading = findViewById(R.id.layoutLoading)
        layoutEmpty = findViewById(R.id.layoutEmpty)
        rvAssignerWorks = findViewById(R.id.rvAssignerWorks)

        btnBack.setOnClickListener { finish() }
    }

    private fun setupWorksList() {
        allWorks = emptyList()

        worksAdapter = AssignerWorksAdapter(this, allWorks) { selectedWork ->
            val intent = Intent(this, AssignerWorkDetailsActivity::class.java).apply {
                putExtra("WORK_ID", selectedWork.workId)
                putExtra("TITLE", selectedWork.title)
                putExtra("STATUS", selectedWork.status)
                putExtra("ASSIGNED_VET", selectedWork.assignedVet)
                putExtra("FIELD_AGENT", selectedWork.fieldAgent)
                putExtra("FARMER_NAME", selectedWork.farmerName)
            }
            startActivity(intent)
        }

        rvAssignerWorks.layoutManager = LinearLayoutManager(this)
        rvAssignerWorks.adapter = worksAdapter
    }

    private fun setupFilterChips() {
        chipAll.setOnClickListener { applyCategoryFilter("all") }
        chipAssigned.setOnClickListener { applyCategoryFilter("assigned") }
        chipPending.setOnClickListener { applyCategoryFilter("pending") }
        chipCompleted.setOnClickListener { applyCategoryFilter("completed") }
    }

    private fun applyCategoryFilter(filterKey: String) {
        selectedFilter = filterKey

        val allChips = mapOf(
            "all" to chipAll,
            "assigned" to chipAssigned,
            "pending" to chipPending,
            "completed" to chipCompleted
        )

        val paddingHorizontal = (16 * resources.displayMetrics.density).toInt()

        allChips.forEach { (key, chip) ->
            if (key == filterKey) {
                chip.setBackgroundResource(R.drawable.bg_chip_active)
                chip.setTextColor(Color.WHITE)
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_inactive)
                chip.setTextColor(Color.parseColor("#795548"))
            }
            chip.setPadding(paddingHorizontal, 0, paddingHorizontal, 0)
        }

        val apiCategory = getApiCategoryForFilter(filterKey)
        viewModel.loadWorkCategory(apiCategory)
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterAndSearch()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun observeWorkCategoryState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.workCategoryState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            layoutLoading.visibility = View.VISIBLE
                            rvAssignerWorks.visibility = View.GONE
                            layoutEmpty.visibility = View.GONE
                        }
                        is Resource.Success -> {
                            layoutLoading.visibility = View.GONE
                            val categoryData = resource.data.data
                            val workList = categoryData?.work ?: emptyList()
                            allWorks = workList
                            filterAndSearch()
                        }
                        is Resource.Error -> {
                            layoutLoading.visibility = View.GONE
                            Toast.makeText(this@AssignerWorksActivity, resource.message, Toast.LENGTH_SHORT).show()
                            if (allWorks.isEmpty()) {
                                layoutEmpty.visibility = View.VISIBLE
                                rvAssignerWorks.visibility = View.GONE
                            }
                        }
                    }
                }
            }
        }
    }

    private fun filterAndSearch() {
        val query = etSearch.text.toString().lowercase().trim()
        val filterPersonnelName = intent.getStringExtra("PERSONNEL_NAME")?.lowercase()?.trim()

        val filtered = allWorks.filter { item ->
            val matchesCategory = when (selectedFilter) {
                "assigned" -> {
                    val statusLower = item.status.lowercase()
                    statusLower.contains("assigned") || statusLower.contains("in_progress") || statusLower.contains("active") || !item.assignedVet.isNullOrBlank() || !item.fieldAgent.isNullOrBlank()
                }
                "pending" -> {
                    val statusLower = item.status.lowercase()
                    statusLower.contains("pending") || statusLower.contains("open") || (item.assignedVet.isNullOrBlank() && item.fieldAgent.isNullOrBlank())
                }
                "completed" -> {
                    val statusLower = item.status.lowercase()
                    statusLower.contains("completed") || statusLower.contains("resolved") || statusLower.contains("closed")
                }
                else -> true
            }

            val matchesPersonnel = if (!filterPersonnelName.isNullOrBlank() && query.contains(filterPersonnelName)) {
                (item.assignedVet?.lowercase()?.contains(filterPersonnelName) == true) ||
                (item.fieldAgent?.lowercase()?.contains(filterPersonnelName) == true)
            } else true

            val matchesQuery = query.isEmpty() ||
                    item.workId.lowercase().contains(query) ||
                    item.title.lowercase().contains(query) ||
                    (item.farmerName?.lowercase()?.contains(query) == true) ||
                    (item.assignedVet?.lowercase()?.contains(query) == true) ||
                    (item.fieldAgent?.lowercase()?.contains(query) == true) ||
                    (item.description?.lowercase()?.contains(query) == true)

            matchesCategory && matchesPersonnel && matchesQuery
        }

        if (filtered.isEmpty() && layoutLoading.visibility != View.VISIBLE) {
            layoutEmpty.visibility = View.VISIBLE
            rvAssignerWorks.visibility = View.GONE
        } else if (layoutLoading.visibility != View.VISIBLE) {
            layoutEmpty.visibility = View.GONE
            rvAssignerWorks.visibility = View.VISIBLE
        }

        worksAdapter.updateList(filtered)
    }
}
