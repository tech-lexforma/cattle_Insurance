package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.R
import com.example.cattleinsurance.repository.SessionRepository
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExtendedAgentDashboardActivity : AppCompatActivity() {

    private lateinit var tvAgentName: TextView
    private lateinit var tvAgentSubtitle: TextView
    private lateinit var ivAgentAvatar: ImageView
    private lateinit var btnSyncIcon: ImageView

    private lateinit var cardAssigned: MaterialCardView
    private lateinit var cardInProgress: MaterialCardView
    private lateinit var cardCompleted: MaterialCardView
    private lateinit var tvCountAssigned: TextView
    private lateinit var tvCountInProgress: TextView
    private lateinit var tvCountCompleted: TextView

    private lateinit var tvTodayAppId: TextView
    private lateinit var tvTodayVisitSection: TextView
    private lateinit var cardTodayVisit: MaterialCardView
    private lateinit var tvTodayBadge: TextView
    private lateinit var tvTodayTaskTitle: TextView
    private lateinit var tvTodayFarmer: TextView
    private lateinit var tvTodayCattle: TextView
    private lateinit var tvTodayLocation: TextView
    private lateinit var btnCallFarmer: MaterialButton
    private lateinit var btnViewTask: MaterialButton

    private lateinit var tvViewAllTasks: TextView
    private lateinit var layoutUpcomingTasksSection: View
    private lateinit var cardUpcomingTask: MaterialCardView
    private lateinit var tvUpcomingAppId: TextView
    private lateinit var tvUpcomingBadge: TextView
    private lateinit var tvUpcomingTaskTitle: TextView
    private lateinit var tvUpcomingSubtitle: TextView
    private lateinit var tvSyncBannerText: TextView

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_extended_agent_dashboard)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.HOME)

        initializeViews()
        setupListeners()
        loadUserData()
    }

    private fun initializeViews() {
        tvAgentName = findViewById(R.id.tvAgentName)
        tvAgentSubtitle = findViewById(R.id.tvAgentSubtitle)
        ivAgentAvatar = findViewById(R.id.ivAgentAvatar)
        btnSyncIcon = findViewById(R.id.btnSyncIcon)

        cardAssigned = findViewById(R.id.cardAssigned)
        cardInProgress = findViewById(R.id.cardInProgress)
        cardCompleted = findViewById(R.id.cardCompleted)
        tvCountAssigned = findViewById(R.id.tvCountAssigned)
        tvCountInProgress = findViewById(R.id.tvCountInProgress)
        tvCountCompleted = findViewById(R.id.tvCountCompleted)

        tvTodayVisitSection = findViewById(R.id.tvTodayVisitSection)
        cardTodayVisit = findViewById(R.id.cardTodayVisit)
        tvTodayAppId = findViewById(R.id.tvTodayAppId)
        tvTodayBadge = findViewById(R.id.tvTodayBadge)
        tvTodayTaskTitle = findViewById(R.id.tvTodayTaskTitle)
        tvTodayFarmer = findViewById(R.id.tvTodayFarmer)
        tvTodayCattle = findViewById(R.id.tvTodayCattle)
        tvTodayLocation = findViewById(R.id.tvTodayLocation)
        btnCallFarmer = findViewById(R.id.btnCallFarmer)
        btnViewTask = findViewById(R.id.btnViewTask)

        layoutUpcomingTasksSection = findViewById(R.id.layoutUpcomingTasksSection)
        tvViewAllTasks = findViewById(R.id.tvViewAllTasks)
        cardUpcomingTask = findViewById(R.id.cardUpcomingTask)
        tvUpcomingAppId = findViewById(R.id.tvUpcomingAppId)
        tvUpcomingBadge = findViewById(R.id.tvUpcomingBadge)
        tvUpcomingTaskTitle = findViewById(R.id.tvUpcomingTaskTitle)
        tvUpcomingSubtitle = findViewById(R.id.tvUpcomingSubtitle)
        tvSyncBannerText = findViewById(R.id.tvSyncBannerText)
    }

    private var activeTodayTaskId: String = ""
    private var activeUpcomingTaskId: String = ""
    private var activeTodayTitle: String = ""
    private var activeTodayFarmer: String = ""
    private var activeTodayFarmerCode: String = ""
    private var activeTodayFarmerPhone: String = ""
    private var activeTodayAnimal: String = ""
    private var activeTodayLocation: String = ""
    private var activeTodaySchedule: String = ""
    private var activeTodayCaseType: String = "ENROLLMENT"

    override fun onResume() {
        super.onResume()
        tvSyncBannerText.text = "All field data synced • ${SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())}"
        refreshServerProfile()
        loadDashboardTaskCards()
    }

    /**
     * Dashboard and Profile must always render the same server-authoritative
     * identity, scope and signed avatar URL.  This also refreshes a signed
     * Storage URL after the app has been left open for a while.
     */
    private fun refreshServerProfile() {
        lifecycleScope.launch {
            when (val result = SessionRepository().bootstrap()) {
                is Resource.Success -> {
                    SessionManager(this@ExtendedAgentDashboardActivity).saveBootstrap(result.data)
                    loadUserData()
                }
                else -> loadUserData() // Use the last verified profile while offline.
            }
        }
    }

    private fun loadDashboardTaskCards() {
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().mappedQueue("mine")) {
                is Resource.Success -> {
                    // New-cattle registrations are SERVICE_REQUEST while they wait
                    // for assignment; once assigned to an Extension Agent they are
                    // valid enrollment work and must be visible here.
                    val cases = result.data.filter {
                        (it.ownerRole == "EXTENSION_AGENT" ||
                            it.tasks.any { task -> task.assignedRole == "EXTENSION_AGENT" }) &&
                            it.caseType != "CLAIM"
                    }
                    val completed = cases.count { it.status.contains("APPROVED") || it.status.contains("COMPLETED") || it.status.contains("RESOLVED") }
                    val assigned = cases.count { it.status.contains("ASSIGNED") }
                    tvCountCompleted.text = completed.toString()
                    tvCountAssigned.text = assigned.toString()
                    tvCountInProgress.text = (cases.size - completed - assigned).coerceAtLeast(0).toString()
                    val first = cases.firstOrNull()
                    if (first == null) {
                        clearTaskCards()
                        return@launch
                    }
                    tvTodayVisitSection.visibility = View.VISIBLE
                    cardTodayVisit.visibility = View.VISIBLE
                    activeTodayTaskId = first.id
                    activeTodayTitle = first.requestPurpose?.takeIf { it.isNotBlank() }
                        ?: first.notes?.take(35)
                        ?: first.caseType.replace('_', ' ')
                    activeTodayFarmer = first.farmerName.orEmpty().ifBlank { "Farmer details unavailable" }
                    activeTodayFarmerCode = first.farmerCode.orEmpty().ifBlank { first.farmerId }
                    activeTodayFarmerPhone = first.farmerPhone.orEmpty()
                    activeTodayAnimal = first.animalTagNumber.orEmpty().ifBlank { "New cattle — tag pending" }
                    activeTodayLocation = first.farmerVillageName.orEmpty().ifBlank { "Location unavailable" }
                    activeTodaySchedule = first.dueAt?.let { com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(it) }
                        ?: "Not scheduled"
                    activeTodayCaseType = if (routesThroughEnrollment(first)) "ENROLLMENT" else first.caseType
                    tvTodayAppId.text = first.caseNumber
                    tvTodayBadge.text = first.status.replace('_', ' ')
                    tvTodayTaskTitle.text = activeTodayTitle
                    tvTodayFarmer.text = activeTodayFarmer
                    tvTodayCattle.text = activeTodayAnimal
                    cases.getOrNull(1)?.let { second ->
                        layoutUpcomingTasksSection.visibility = View.VISIBLE
                        cardUpcomingTask.visibility = View.VISIBLE
                        activeUpcomingTaskId = second.id
                        tvUpcomingAppId.text = second.caseNumber
                        tvUpcomingBadge.text = second.status.replace('_', ' ')
                        tvUpcomingTaskTitle.text = second.notes?.take(35) ?: second.caseType.replace('_', ' ')
                        tvUpcomingSubtitle.text = "Farmer ${second.farmerId.take(8)} • ${second.animalId}"
                    } ?: run {
                        activeUpcomingTaskId = ""
                        layoutUpcomingTasksSection.visibility = View.GONE
                        cardUpcomingTask.visibility = View.GONE
                    }
                }
                is Resource.Error -> {
                    clearTaskCards()
                    Toast.makeText(this@ExtendedAgentDashboardActivity, result.message, Toast.LENGTH_LONG).show()
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun clearTaskCards() {
        activeTodayTaskId = ""
        activeUpcomingTaskId = ""
        tvTodayVisitSection.visibility = View.GONE
        cardTodayVisit.visibility = View.GONE
        layoutUpcomingTasksSection.visibility = View.GONE
        cardUpcomingTask.visibility = View.GONE
    }

    private fun routesThroughEnrollment(caseModel: com.example.cattleinsurance.model.WorkflowCaseDto): Boolean {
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

    private fun setupListeners() {
        btnSyncIcon.setOnClickListener {
            val intent = Intent(this, SyncDataActivity::class.java)
            startActivity(intent)
        }

        cardAssigned.setOnClickListener {
            openTasksScreen("ASSIGNED")
        }

        cardInProgress.setOnClickListener {
            openTasksScreen("IN_PROGRESS")
        }

        cardCompleted.setOnClickListener {
            openTasksScreen("COMPLETED")
        }

        btnCallFarmer.setOnClickListener {
            val phone = activeTodayFarmerPhone.trim()
            if (phone.isBlank()) {
                Toast.makeText(this, "The farmer has not recorded a mobile number.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val cleanPhone = phone.filter(Char::isDigit)
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone")))
        }

        btnViewTask.setOnClickListener {
            if (activeTodayTaskId.isNotBlank()) openTaskDetail(activeTodayTaskId)
        }

        tvViewAllTasks.setOnClickListener {
            openTasksScreen("ALL")
        }

        cardUpcomingTask.setOnClickListener {
            if (activeUpcomingTaskId.isNotBlank()) openTaskDetail(activeUpcomingTaskId)
        }
    }

    private fun loadUserData() {
        val sessionManager = SessionManager(this)
        val name = sessionManager.getFullName()
        if (!name.isNullOrEmpty()) {
            tvAgentName.text = name
        }
        val scope = listOfNotNull(
            "Extension Agent",
            sessionManager.getVillageName(),
            sessionManager.getMpcsName()
        ).filter { it.isNotBlank() }
        tvAgentSubtitle.text = scope.joinToString(" • ")

        val profileUrl = sessionManager.getProfilePicture()
        Glide.with(this)
            .load(profileUrl?.takeIf { it.isNotBlank() })
            .placeholder(R.drawable.ic_role_farmer)
            .error(R.drawable.ic_role_farmer)
            .centerCrop()
            .into(ivAgentAvatar)
    }

    private fun openTasksScreen(filterStatus: String) {
        val intent = Intent(this, ExtendedAgentTasksActivity::class.java).apply {
            putExtra("FILTER_STATUS", filterStatus)
        }
        startActivity(intent)
    }

    private fun openTaskDetail(taskId: String) {
        val intent = Intent(this, ExtendedAgentTaskDetailActivity::class.java).apply {
            putExtra("TASK_ID", taskId)
            if (taskId == activeTodayTaskId) {
                putExtra("TASK_TITLE", activeTodayTitle)
                putExtra("FARMER_NAME", activeTodayFarmer)
                putExtra("FARMER_CODE", activeTodayFarmerCode)
                putExtra("FARMER_PHONE", activeTodayFarmerPhone)
                putExtra("CATTLE_TAG", activeTodayAnimal)
                putExtra("LOCATION", activeTodayLocation)
                putExtra("SCHEDULE", activeTodaySchedule)
                putExtra("CASE_TYPE", activeTodayCaseType)
            }
        }
        startActivity(intent)
    }
}
