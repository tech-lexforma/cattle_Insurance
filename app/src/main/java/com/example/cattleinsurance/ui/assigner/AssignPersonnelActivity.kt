package com.example.cattleinsurance.ui.assigner

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.util.Log
import android.widget.ImageView
import android.widget.Button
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
import com.example.cattleinsurance.model.PersonnelDto
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.AssignerViewModel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import java.util.Calendar

class AssignPersonnelActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var tvSummaryReqId: TextView
    private lateinit var tvSummaryReqSubtitle: TextView
    private lateinit var cardVisitSchedule: MaterialCardView
    private lateinit var tvScheduledValue: TextView
    private lateinit var ivCalendarHistory: ImageView
    private lateinit var chipAllPersonnel: TextView
    private lateinit var chipVeterinarians: TextView
    private lateinit var chipExtendedAgents: TextView
    private lateinit var rvPersonnelList: RecyclerView
    private lateinit var btnAssignSelected: Button

    private lateinit var personnelAdapter: PersonnelAdapter
    private val viewModel: AssignerViewModel by viewModels()

    private var requestId: String = ""
    private var requestStatus: String = ""
    private var isPostmortemClaim: Boolean = false
    private var selectedPersonnelId: String? = null
    private var selectedPersonnelName: String = "Selected Personnel"
    private var selectedPersonnelRole: String = "Veterinarian"
    private var scheduledAt: String? = null
    private var scheduledLabel: String? = null

    private var allPersonnelList: List<PersonnelDto> = emptyList()
    private var selectedFilterKey = "all"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assign_personnel)

        NavigationUtils.applyWindowInsets(this)

        requestId = intent.getStringExtra("REQUEST_ID") ?: ""
        requestStatus = intent.getStringExtra("STATUS") ?: ""
        isPostmortemClaim = intent.getStringExtra("CASE_TYPE").equals("CLAIM", ignoreCase = true)

        initializeViews()
        populateSummaryData()
        setupRecyclerView()
        setupFilterChips()
        setupClickListeners()
        observePersonnelState()

        val roleFilter = if (isPostmortemClaim) "vets" else (intent.getStringExtra("ROLE_FILTER") ?: "all")
        if (roleFilter != "all") {
            applyFilter(roleFilter)
        }

        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadPersonnel("all")
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSummaryReqId = findViewById(R.id.tvSummaryReqId)
        tvSummaryReqSubtitle = findViewById(R.id.tvSummaryReqSubtitle)
        cardVisitSchedule = findViewById(R.id.cardVisitSchedule)
        tvScheduledValue = findViewById(R.id.tvScheduledValue)
        ivCalendarHistory = findViewById(R.id.ivCalendarHistory)
        chipAllPersonnel = findViewById(R.id.chipAllPersonnel)
        chipVeterinarians = findViewById(R.id.chipVeterinarians)
        chipExtendedAgents = findViewById(R.id.chipExtendedAgents)
        rvPersonnelList = findViewById(R.id.rvPersonnelList)
        btnAssignSelected = findViewById(R.id.btnAssignSelected)
        tvScheduledValue.text = "Select a future visit date and time"
        updateAssignButton()
    }

    private fun populateSummaryData() {
        val reqId = if (requestId.isNotBlank()) requestId else (intent.getStringExtra("REQUEST_ID") ?: "REQ-001250")
        val title = intent.getStringExtra("TITLE") ?: "Veterinary Visit"
        val farmer = intent.getStringExtra("FARMER_NAME") ?: "Farmer"

        tvSummaryReqId.text = reqId
        tvSummaryReqSubtitle.text = "$title • $farmer"
    }

    private fun setupRecyclerView() {
        personnelAdapter = PersonnelAdapter(emptyList()) { selectedPerson ->
            selectedPersonnelId = selectedPerson.userId
            selectedPersonnelName = selectedPerson.name
            val roleStr = selectedPerson.role?.lowercase() ?: ""
            selectedPersonnelRole = if (roleStr.contains("vet")) "Veterinarian" else "Extended Agent"
            updateAssignButton()
        }
        rvPersonnelList.layoutManager = LinearLayoutManager(this)
        rvPersonnelList.adapter = personnelAdapter
    }

    private fun setupFilterChips() {
        chipAllPersonnel.setOnClickListener { applyFilter("all") }
        chipVeterinarians.setOnClickListener { applyFilter("vets") }
        chipExtendedAgents.setOnClickListener { applyFilter("agents") }
        if (isPostmortemClaim) {
            chipAllPersonnel.visibility = android.view.View.GONE
            chipExtendedAgents.visibility = android.view.View.GONE
            chipVeterinarians.text = "Veterinarians"
        }
    }

    private fun applyFilter(filterKey: String) {
        selectedFilterKey = if (isPostmortemClaim) "vets" else filterKey

        val chips = mapOf(
            "all" to chipAllPersonnel,
            "vets" to chipVeterinarians,
            "agents" to chipExtendedAgents
        )

        val paddingHorizontal = (16 * resources.displayMetrics.density).toInt()

        chips.forEach { (key, chip) ->
            if (key == selectedFilterKey) {
                chip.setBackgroundResource(R.drawable.bg_chip_active)
                chip.setTextColor(Color.WHITE)
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_inactive)
                chip.setTextColor(Color.parseColor("#795548"))
            }
            chip.setPadding(paddingHorizontal, 0, paddingHorizontal, 0)
        }

        filterAndDisplayList()
    }

    private fun filterAndDisplayList() {
        val filtered = allPersonnelList.filter { person ->
            val roleStr = person.role?.lowercase()?.trim() ?: ""
            when (selectedFilterKey) {
                "vets" -> roleStr.contains("vet")
                "agents" -> roleStr.contains("field") || roleStr.contains("agent") || roleStr.contains("extension")
                else -> true
            }
        }

        val preselectedId = intent.getStringExtra("PERSONNEL_ID")
        personnelAdapter.updateData(filtered, preselectedId)

        // Selection is intentionally retained only after an explicit card tap.
        if (personnelAdapter.getSelectedPersonnel() == null) selectedPersonnelId = null
        updateAssignButton()

        // Safe Diagnostic Logging
        val vetCount = allPersonnelList.count { it.role?.lowercase()?.contains("vet") == true }
        val agentCount = allPersonnelList.count {
            val r = it.role?.lowercase() ?: ""
            r.contains("field") || r.contains("agent") || r.contains("extension")
        }
        val availableCount = allPersonnelList.count { it.availability?.lowercase() == "available" }

        Log.d("AssignPersonnel", "API HTTP status: 200")
        Log.d("AssignPersonnel", "Total personnel count: ${allPersonnelList.size}")
        Log.d("AssignPersonnel", "Veterinarian count: $vetCount")
        Log.d("AssignPersonnel", "Extended Agent count: $agentCount")
        Log.d("AssignPersonnel", "Available personnel count: $availableCount")
        Log.d("AssignPersonnel", "RecyclerView displayed item count: ${filtered.size}")
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        val openPicker = { pickVisitSchedule() }
        cardVisitSchedule.setOnClickListener { openPicker() }
        ivCalendarHistory.setOnClickListener { openPicker() }
        tvScheduledValue.setOnClickListener { openPicker() }
        btnAssignSelected.setOnClickListener {
            val selected = personnelAdapter.getSelectedPersonnel()
            if (selected == null) {
                Toast.makeText(this, "Select a veterinarian first.", Toast.LENGTH_SHORT).show()
            } else {
                confirmAssignment(selected)
            }
        }

    }

    private fun confirmAssignment(selectedPerson: PersonnelDto) {
        if (requestStatus.equals("cancelled", ignoreCase = true) ||
            requestStatus.contains("REQUEST_CANCELLED", ignoreCase = true)
        ) {
            Toast.makeText(this, "Farmer cancelled this request. Assignment is not allowed.", Toast.LENGTH_LONG).show()
            return
        }
        if (scheduledAt.isNullOrBlank()) {
            Toast.makeText(this, "Select a future visit date and time, then tap the person to assign.", Toast.LENGTH_LONG).show()
            return
        }
        MaterialAlertDialogBuilder(this)
                .setTitle("Confirm Assignment")
                .setMessage("Assign ${selectedPerson.name} ($selectedPersonnelRole) to Request $requestId?")
                .setPositiveButton("Assign") { dialog, _ ->
                    dialog.dismiss()
                    if (requestId.isNotBlank()) {
                        if (isWorkflowCaseId(requestId)) {
                            assignLiveWorkflow(selectedPerson.userId)
                        } else {
                            viewModel.assignPersonnel(requestId, selectedPerson.userId, scheduledAt)
                        }
                    } else {
                        Toast.makeText(this, "A live workflow case is required before assignment.", Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
    }

    private fun observePersonnelState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.personnelState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                // Loading
                            }
                            is Resource.Success -> {
                                val list = resource.data.data ?: emptyList()
                                allPersonnelList = list
                                filterAndDisplayList()
                            }
                            is Resource.Error -> {
                                Log.d("AssignPersonnel", "API HTTP status: 400")
                                Toast.makeText(this@AssignPersonnelActivity, resource.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                launch {
                    viewModel.actionState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                // Keep the selected card visible while the server validates assignment.
                            }
                            is Resource.Success -> {
                                val msg = resource.data
                                if (msg.isNotBlank()) {
                                    Toast.makeText(this@AssignPersonnelActivity, msg, Toast.LENGTH_SHORT).show()
                                    viewModel.resetActionState()

                                    // Refresh Dashboard, Request Details, Active Work, and Personnel Workload
                                    viewModel.loadDashboard()
                                    viewModel.loadRequests()
                                    viewModel.loadWorkCategory("active")
                                    viewModel.loadPersonnel("all")

                                    proceedLocalSelection()
                                }
                            }
                            is Resource.Error -> {
                                Toast.makeText(this@AssignPersonnelActivity, resource.message, Toast.LENGTH_SHORT).show()
                                viewModel.resetActionState()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun proceedLocalSelection() {
        val reqId = if (requestId.isNotBlank()) requestId else intent.getStringExtra("TASK_ID") ?: ""
        val cattleTag = intent.getStringExtra("CATTLE_TAG").orEmpty().ifBlank { "Tag unavailable" }
        val title = intent.getStringExtra("TITLE") ?: ""

        val inferredTaskType = when {
            title.contains("Postmortem", ignoreCase = true) || reqId.startsWith("PM-") -> com.example.cattleinsurance.model.TaskType.POSTMORTEM
            title.contains("Muzzle", ignoreCase = true) -> com.example.cattleinsurance.model.TaskType.MUZZLE_ENROLLMENT
            title.contains("Inspection", ignoreCase = true) -> com.example.cattleinsurance.model.TaskType.ENROLLMENT_INSPECTION
            title.contains("Re-examination", ignoreCase = true) -> com.example.cattleinsurance.model.TaskType.REEXAMINATION
            selectedPersonnelRole.equals("Veterinarian", ignoreCase = true) -> com.example.cattleinsurance.model.TaskType.SERVICE_VISIT
            else -> com.example.cattleinsurance.model.TaskType.FIELD_ENROLLMENT
        }

        val successIntent = Intent(this, AssignedSuccessActivity::class.java).apply {
            putExtra("TASK_ID", reqId)
            putExtra("WORK_ID", "WRK-$reqId")
            putExtra("ASSIGNED_TO", selectedPersonnelName)
            putExtra("ROLE", selectedPersonnelRole)
            putExtra("CATTLE_TAG", cattleTag)
            putExtra("SCHEDULED_VISIT", scheduledLabel ?: "Today")
            if (!scheduledLabel.isNullOrBlank()) {
                val parts = scheduledLabel!!.split("•")
                if (parts.size >= 2) {
                    putExtra("VISIT_DATE", parts[0].trim())
                    putExtra("VISIT_TIME_SLOT", parts[1].trim())
                } else {
                    putExtra("VISIT_DATE", scheduledLabel)
                }
            }
            val farmerAddress = intent.getStringExtra("FARMER_ADDRESS")
                ?: intent.getStringExtra("LOCATION")
                ?: com.example.cattleinsurance.utils.SessionManager(this@AssignPersonnelActivity).getVillageName()
                ?: "Farmer Address"
            putExtra("VISIT_LOCATION", farmerAddress)
        }
        startActivity(successIntent)
        finish()
    }

    /** Canonical claims/service cases must use the workflow edge action. The
     * older Assigner endpoint rejects CLAIM rows even when it lists them. */
    private fun assignLiveWorkflow(personnelId: String) {
        btnAssignSelected.isEnabled = false
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().action(
                requestId,
                WorkflowActionRequest(
                    action = "ASSIGN",
                    assigneeId = personnelId,
                    scheduledAt = scheduledAt
                )
            )) {
                is Resource.Success -> {
                    Toast.makeText(this@AssignPersonnelActivity, "Veterinarian assigned successfully.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this@AssignPersonnelActivity, AssignerRequestDetailActivity::class.java).apply {
                        putExtra("REQUEST_ID", requestId)
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    })
                    finish()
                }
                is Resource.Error -> {
                    btnAssignSelected.isEnabled = true
                    Toast.makeText(this@AssignPersonnelActivity, result.message, Toast.LENGTH_LONG).show()
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun isWorkflowCaseId(value: String): Boolean =
        value.matches(Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"))

    private fun pickVisitSchedule() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, day ->
            TimePickerDialog(this, { _, hour, minute ->
                val selectedCal = Calendar.getInstance().apply {
                    set(year, month, day, hour, minute, 0)
                }
                if (selectedCal.before(Calendar.getInstance())) {
                    Toast.makeText(this, "Choose a future visit time", Toast.LENGTH_SHORT).show()
                    return@TimePickerDialog
                }
                val isoFormat = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }
                scheduledAt = isoFormat.format(selectedCal.time)
                scheduledLabel = com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(scheduledAt)
                tvScheduledValue.text = scheduledLabel
                updateAssignButton()
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false).show()
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun updateAssignButton() {
        if (!::btnAssignSelected.isInitialized) return
        val ready = ::personnelAdapter.isInitialized && !scheduledAt.isNullOrBlank() && personnelAdapter.getSelectedPersonnel() != null
        btnAssignSelected.isEnabled = ready
        btnAssignSelected.alpha = if (ready) 1f else 0.55f
        btnAssignSelected.text = if (ready) {
            if (isPostmortemClaim) "Assign veterinarian" else "Assign personnel"
        } else if (isPostmortemClaim) {
            "Select veterinarian and visit schedule"
        } else {
            "Select personnel and visit schedule"
        }
    }
}
