package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.VeterinarianTaskModel
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.DateTimeUtils
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class VeterinarianTasksActivity : AppCompatActivity() {

    private lateinit var etSearchTasks: EditText
    private lateinit var chipAll: TextView
    private lateinit var chipAssigned: TextView
    private lateinit var chipInProgress: TextView
    private lateinit var chipCompleted: TextView
    private lateinit var chipInreview: TextView
    private lateinit var tvSectionTitle: TextView
    private lateinit var rvTasks: RecyclerView

    private lateinit var taskAdapter: VeterinarianTaskAdapter
    private val allTasksList = mutableListOf<VeterinarianTaskModel>()
    private var selectedCategoryFilter: String = "All"
    private var searchQuery: String = ""

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_veterinarian_tasks)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        selectedCategoryFilter = intent.getStringExtra("TASK_FILTER") ?: "All"
        setupRecyclerView()
        loadTasksData()
        setupFilterChips()
        setupSearch()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    override fun onResume() {
        super.onResume()
        loadTasksData()
        applyFilterAndSearch()
    }

    private fun initializeViews() {
        etSearchTasks = findViewById(R.id.etSearchTasks)
        chipAll = findViewById(R.id.chipAll)
        chipAssigned = findViewById(R.id.chipAssigned)
        chipInProgress = findViewById(R.id.chipInProgress)
        chipCompleted = findViewById(R.id.chipCompleted)
        chipInreview = findViewById(R.id.chipInreview)
        tvSectionTitle = findViewById(R.id.tvSectionTitle)
        rvTasks = findViewById(R.id.rvTasks)

        // Update chip labels for category filters
        chipAll.text = "All"
        chipAssigned.text = "Postmortem"
        chipInProgress.text = "Vet support"
        chipInreview.text = "Muzzle"
        chipCompleted.text = "Done"
    }

    private fun loadTasksData() {
        allTasksList.clear()

        lifecycleScope.launch {
            when (val response = ServiceLocator.getWorkflowRepository().mappedQueue("mine")) {
                is Resource.Success -> {
                    allTasksList.clear()
                    response.data.forEach { c ->
                        // The live queue already limits cases to the signed-in Vet.
                        // Use the active Vet task, never a case-type guess or mock title.
                        val task = c.tasks.firstOrNull { it.assignedRole == "VETERINARIAN" && it.assignedUserId != null }
                            ?: c.tasks.firstOrNull { it.assignedRole == "VETERINARIAN" }
                            ?: return@forEach
                        allTasksList += VeterinarianTaskModel(
                            workId = c.id,
                            title = "${displayWorkTitle(c.requestPurpose, c.caseType, task.taskType)} • ${c.caseNumber}",
                            farmerName = c.farmerName ?: "Farmer record",
                            cattleTag = c.animalTagNumber ?: c.animalId,
                            location = c.farmerVillageName?.takeIf { it.isNotBlank() } ?: "Farmer location unavailable",
                            // The schedule is set by the Assigner. Created-at is
                            // audit information, not the field visit appointment.
                            scheduleTime = c.dueAt?.let(DateTimeUtils::formatToIst) ?: "Not scheduled",
                            claimInfo = if (c.caseType == "CLAIM") "Claim ${c.caseNumber}" else null,
                            status = task.status.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() },
                            taskType = task.taskType,
                            caseType = c.caseType
                        )
                    }
                    taskAdapter.updateData(allTasksList)
                    applyFilterAndSearch()
                }
                is Resource.Error -> { /* Existing local cache remains available offline. */ }
                Resource.Loading -> Unit
            }
        }

    }

    private fun displayWorkTitle(requestPurpose: String?, caseType: String, taskType: String): String {
        requestPurpose?.takeIf {
            it.isNotBlank() && !it.equals("Farmer service request", ignoreCase = true)
        }?.let { return it }
        return when (caseType) {
            "SERVICE_REQUEST" -> "Service request"
            "ENROLLMENT" -> "Insurance enrollment"
            "CLAIM" -> "Postmortem examination"
            else -> taskType.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = VeterinarianTaskAdapter(allTasksList) { selectedTask ->
            val isPostmortem = selectedTask.taskType == "POSTMORTEM" || selectedTask.caseType == "CLAIM"

            if (isPostmortem) {
                val intent = Intent(this, PostmortemDetailsActivity::class.java).apply {
                    putExtra("WORK_ID", selectedTask.workId)
                    putExtra("TITLE", selectedTask.title)
                    putExtra("FARMER_NAME", selectedTask.farmerName)
                    putExtra("CATTLE_TAG", selectedTask.cattleTag)
                }
                startActivity(intent)
            } else {
                // Start from the Vet task detail. It selects the shared
                // enrollment flow only for insurance/enrollment work; normal
                // transfer, retagging and service tasks remain Vet visits.
                val intent = Intent(this, VeterinaryVisitDetailsActivity::class.java).apply {
                    putExtra("WORK_ID", selectedTask.workId)
                    putExtra("TITLE", selectedTask.title)
                    putExtra("FARMER_NAME", selectedTask.farmerName)
                    putExtra("CATTLE_TAG", selectedTask.cattleTag)
                    putExtra("STATUS", selectedTask.status)
                }
                startActivity(intent)
            }
        }
        rvTasks.layoutManager = LinearLayoutManager(this)
        rvTasks.adapter = taskAdapter
    }

    private fun setupFilterChips() {
        val filterChipsMap = mapOf(
            "All" to chipAll,
            "Postmortem" to chipAssigned,
            "Vet support" to chipInProgress,
            "Muzzle" to chipInreview,
            "Done" to chipCompleted
        )

        filterChipsMap.forEach { (categoryKey, chipView) ->
            chipView.setOnClickListener {
                selectedCategoryFilter = categoryKey
                applyFilterAndSearch()
            }
        }
    }

    private fun setupSearch() {
        etSearchTasks.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                applyFilterAndSearch()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun applyFilterAndSearch() {
        val filterChipsMap = mapOf(
            "All" to chipAll,
            "Postmortem" to chipAssigned,
            "Vet support" to chipInProgress,
            "Muzzle" to chipInreview,
            "Done" to chipCompleted
        )

        val activeBg = ContextCompat.getDrawable(this, R.drawable.bg_chip_active)
        val inactiveBg = ContextCompat.getDrawable(this, R.drawable.bg_chip_inactive)
        val brownColor = Color.parseColor("#795548")

        filterChipsMap.forEach { (categoryKey, chipView) ->
            if (categoryKey.equals(selectedCategoryFilter, ignoreCase = true)) {
                chipView.background = activeBg
                chipView.setTextColor(Color.WHITE)
            } else {
                chipView.background = inactiveBg
                chipView.setTextColor(brownColor)
            }
        }

        tvSectionTitle.text = when (selectedCategoryFilter) {
            "Postmortem" -> "Postmortem claims"
            "Vet support" -> "Extension Agent support requests"
            "Muzzle" -> "Muzzle verification tasks"
            "Done" -> "Completed veterinary work"
            else -> "My active veterinary work"
        }

        val filteredList = allTasksList.filter { item ->
            val matchesCategory = when (selectedCategoryFilter) {
                "Postmortem" -> item.taskType == "POSTMORTEM" || item.caseType == "CLAIM"
                "Vet support" -> item.taskType == "ENROLLMENT_SUPPORT"
                "Muzzle" -> item.taskType.contains("MUZZLE")
                "Done" -> item.status.contains("Completed", ignoreCase = true) || item.status.contains("Verified", ignoreCase = true) || item.status.contains("Submitted", ignoreCase = true)
                else -> true
            }

            val matchesSearch = if (searchQuery.isBlank()) {
                true
            } else {
                item.farmerName.contains(searchQuery, ignoreCase = true) ||
                        item.cattleTag.contains(searchQuery, ignoreCase = true) ||
                        item.workId.contains(searchQuery, ignoreCase = true) ||
                        item.title.contains(searchQuery, ignoreCase = true) ||
                        item.location.contains(searchQuery, ignoreCase = true)
            }

            matchesCategory && matchesSearch
        }

        taskAdapter.updateData(filteredList)
    }
}
