package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowCaseDto
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch

class ExtendedAgentTasksActivity : AppCompatActivity() {

    private lateinit var etSearchTasks: EditText
    private lateinit var chipGroupFilter: ChipGroup
    private lateinit var chipAll: Chip
    private lateinit var chipCompleted: Chip
    private lateinit var chipInProgress: Chip
    private lateinit var chipAssigned: Chip
    private lateinit var rvTasks: RecyclerView
    private lateinit var tvEmptyState: TextView

    private lateinit var adapter: ExtendedAgentTaskAdapter
    private var currentFilter: TaskStatus = TaskStatus.ALL
    private var currentQuery: String = ""
    private var liveCases: List<WorkflowCaseDto> = emptyList()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_extended_agent_tasks)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        initializeViews()
        setupRecyclerView()
        setupFilterChips()
        setupSearch()
        handleIntentFilter()
        loadLiveQueue()
    }

    private fun initializeViews() {
        etSearchTasks = findViewById(R.id.etSearchTasks)
        chipGroupFilter = findViewById(R.id.chipGroupFilter)
        chipAll = findViewById(R.id.chipAll)
        chipCompleted = findViewById(R.id.chipCompleted)
        chipInProgress = findViewById(R.id.chipInProgress)
        chipAssigned = findViewById(R.id.chipAssigned)
        rvTasks = findViewById(R.id.rvTasks)
        tvEmptyState = findViewById(R.id.tvEmptyState)
    }

    private fun setupRecyclerView() {
        adapter = ExtendedAgentTaskAdapter(emptyList()) { task ->
            val intent = Intent(this, ExtendedAgentTaskDetailActivity::class.java).apply {
                putExtra("TASK_ID", task.id)
                putExtra("CASE_TYPE", task.caseType)
                putExtra("TASK_TITLE", task.title)
                putExtra("FARMER_NAME", task.farmerName)
                putExtra("FARMER_CODE", task.farmerCode)
                putExtra("FARMER_PHONE", task.farmerPhone)
                putExtra("CATTLE_TAG", task.cattleTag)
                putExtra("LOCATION", task.location)
                putExtra("SCHEDULE", task.scheduleTime)
                putExtra("TASK_BADGE", task.badgeText)
            }
            startActivity(intent)
        }
        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = adapter
    }

    private fun setupFilterChips() {
        chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            currentFilter = when {
                checkedIds.contains(R.id.chipCompleted) -> TaskStatus.COMPLETED
                checkedIds.contains(R.id.chipInProgress) -> TaskStatus.IN_PROGRESS
                checkedIds.contains(R.id.chipAssigned) -> TaskStatus.ASSIGNED
                else -> TaskStatus.ALL
            }
            filterAndDisplayTasks()
        }
    }

    private fun setupSearch() {
        etSearchTasks.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentQuery = s?.toString()?.trim() ?: ""
                filterAndDisplayTasks()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun handleIntentFilter() {
        val filterStr = intent.getStringExtra("FILTER_STATUS") ?: "ALL"
        when (filterStr) {
            "COMPLETED" -> {
                chipCompleted.isChecked = true
                currentFilter = TaskStatus.COMPLETED
            }
            "IN_PROGRESS" -> {
                chipInProgress.isChecked = true
                currentFilter = TaskStatus.IN_PROGRESS
            }
            "ASSIGNED" -> {
                chipAssigned.isChecked = true
                currentFilter = TaskStatus.ASSIGNED
            }
            else -> {
                chipAll.isChecked = true
                currentFilter = TaskStatus.ALL
            }
        }
        filterAndDisplayTasks()
    }

    override fun onResume() {
        super.onResume()
        loadLiveQueue()
    }

    private fun getEaTasksFromRepository(): List<ExtendedAgentTaskModel> {
        return liveCases.map { caseModel ->
            val isEnrollmentWork = routesThroughEnrollment(caseModel)
            val status = when {
                caseModel.status.contains("APPROVED") || caseModel.status.contains("COMPLETED") -> TaskStatus.COMPLETED
                caseModel.status.contains("ASSIGNED") -> TaskStatus.ASSIGNED
                else -> TaskStatus.IN_PROGRESS
            }
            ExtendedAgentTaskModel(
                id = caseModel.id,
                // Farmer-created new-cattle registrations begin as SERVICE_REQUEST
                // until the Assigner assigns an Extension Agent.  From that point
                // they must continue through the enrollment workflow, not a generic
                // service-visit screen.
                caseType = if (isEnrollmentWork) "ENROLLMENT" else caseModel.caseType,
                title = caseModel.requestPurpose?.takeIf { it.isNotBlank() }
                    ?: caseModel.notes?.take(40)
                    ?: "${caseModel.caseType.replace('_', ' ')} • ${caseModel.caseNumber}",
                farmerName = caseModel.farmerName.orEmpty().ifBlank { "Farmer details unavailable" },
                farmerCode = caseModel.farmerCode.orEmpty().ifBlank { caseModel.farmerId },
                farmerPhone = caseModel.farmerPhone.orEmpty(),
                cattleTag = caseModel.animalTagNumber.orEmpty().ifBlank { "Tag unavailable" },
                cattleBreed = caseModel.animalBreed.orEmpty().ifBlank { "Breed unavailable" },
                location = caseModel.farmerVillageName.orEmpty().ifBlank { "Location unavailable" },
                scheduleTime = caseModel.dueAt?.let { com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(it) }
                    ?: "Not scheduled",
                badgeText = caseModel.status.replace('_', ' '),
                status = status
            )
        }
    }

    private fun isAssignedToExtensionAgent(caseModel: WorkflowCaseDto): Boolean =
        caseModel.ownerRole == "EXTENSION_AGENT" ||
            caseModel.tasks.any { task -> task.assignedRole == "EXTENSION_AGENT" }

    private fun routesThroughEnrollment(caseModel: WorkflowCaseDto): Boolean {
        val requestText = listOfNotNull(caseModel.requestPurpose, caseModel.notes)
            .joinToString(" ")
        val tagText = caseModel.animalTagNumber.orEmpty()
        return caseModel.caseType == "ENROLLMENT" ||
            requestText.contains("renewal", ignoreCase = true) ||
            requestText.contains("new cattle", ignoreCase = true) ||
            requestText.contains("new insurance", ignoreCase = true) ||
            requestText.contains("insurance enrollment", ignoreCase = true) ||
            tagText.contains("new cattle", ignoreCase = true) ||
            tagText.contains("tag pending", ignoreCase = true)
    }

    private fun loadLiveQueue() {
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().mappedQueue("mine")) {
                is Resource.Success -> {
                    // An initial new-cattle registration is stored as SERVICE_REQUEST
                    // before assignment.  Do not hide it: the Extension Agent must
                    // receive it and complete the enrollment journey.
                    liveCases = result.data.filter {
                        isAssignedToExtensionAgent(it) && it.caseType != "CLAIM"
                    }
                    filterAndDisplayTasks()
                }
                is Resource.Error -> {
                    liveCases = emptyList()
                    filterAndDisplayTasks()
                    android.widget.Toast.makeText(this@ExtendedAgentTasksActivity, result.message, android.widget.Toast.LENGTH_LONG).show()
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun filterAndDisplayTasks() {
        val baseList = getEaTasksFromRepository().filter { task ->
            when (currentFilter) {
                TaskStatus.ALL -> true
                TaskStatus.COMPLETED -> task.status == TaskStatus.COMPLETED
                TaskStatus.IN_PROGRESS -> task.status == TaskStatus.IN_PROGRESS
                TaskStatus.ASSIGNED -> task.status == TaskStatus.ASSIGNED
            }
        }
        val filteredList = if (currentQuery.isBlank()) {
            baseList
        } else {
            baseList.filter { task ->
                task.id.contains(currentQuery, ignoreCase = true) ||
                        task.farmerName.contains(currentQuery, ignoreCase = true) ||
                        task.title.contains(currentQuery, ignoreCase = true) ||
                        task.location.contains(currentQuery, ignoreCase = true) ||
                        task.village.contains(currentQuery, ignoreCase = true)
            }
        }

        adapter.updateList(filteredList)
        if (filteredList.isEmpty()) {
            rvTasks.visibility = View.GONE
            tvEmptyState.visibility = View.VISIBLE
        } else {
            rvTasks.visibility = View.VISIBLE
            tvEmptyState.visibility = View.GONE
        }
    }
}
