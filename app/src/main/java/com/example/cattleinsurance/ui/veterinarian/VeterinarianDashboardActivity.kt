package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.VeterinarianWorkModel
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.ui.ProfileActivity
import com.bumptech.glide.Glide
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VeterinarianDashboardActivity : AppCompatActivity() {

    private lateinit var tvAvatarInitials: TextView
    private lateinit var ivVetAvatar: ImageView
    private lateinit var tvVetName: TextView
    private lateinit var tvVetRole: TextView
    private lateinit var tvTodayDate: TextView

    private lateinit var cardMetricsAssigned: MaterialCardView
    private lateinit var cardMetricsInProgress: MaterialCardView
    private lateinit var cardMetricsCompleted: MaterialCardView

    private lateinit var tvCountAssigned: TextView
    private lateinit var tvCountInProgress: TextView
    private lateinit var tvCountCompleted: TextView

    private lateinit var tvViewAllAssignedWork: TextView
    private lateinit var rvAssignedWork: RecyclerView

    private lateinit var workAdapter: VeterinarianWorkAdapter

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_veterinarian_dashboard)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupUserInfo()
        setupWorkList()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.HOME)
    }

    override fun onResume() {
        super.onResume()
        refreshProfilePicture()
        setupWorkList()
    }

    private fun initializeViews() {
        tvAvatarInitials = findViewById(R.id.tvAvatarInitials)
        ivVetAvatar = findViewById(R.id.ivVetAvatar)
        tvVetName = findViewById(R.id.tvVetName)
        tvVetRole = findViewById(R.id.tvVetRole)
        tvTodayDate = findViewById(R.id.tvTodayDate)

        cardMetricsAssigned = findViewById(R.id.cardMetricsAssigned)
        cardMetricsInProgress = findViewById(R.id.cardMetricsInProgress)
        cardMetricsCompleted = findViewById(R.id.cardMetricsCompleted)

        tvCountAssigned = findViewById(R.id.tvCountAssigned)
        tvCountInProgress = findViewById(R.id.tvCountInProgress)
        tvCountCompleted = findViewById(R.id.tvCountCompleted)

        tvViewAllAssignedWork = findViewById(R.id.tvViewAllAssignedWork)
        rvAssignedWork = findViewById(R.id.rvAssignedWork)
    }

    private fun setupUserInfo() {
        val sessionManager = SessionManager(this)
        val name = sessionManager.getFullName()?.ifEmpty { "Dr. Kumar V." } ?: "Dr. Kumar V."
        tvVetName.text = name

        val initials = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")

        tvAvatarInitials.text = if (initials.isNotBlank()) initials else "KV"
        loadProfilePicture()
        tvVetRole.text = "Veterinarian"

        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH)
        tvTodayDate.text = sdf.format(Date())
    }

    /** Both the Vet header and the shared Profile screen render the signed URL saved in session. */
    private fun loadProfilePicture() {
        val url = SessionManager(this).getProfilePicture()?.takeIf { it.isNotBlank() }
        if (url == null) {
            ivVetAvatar.visibility = View.GONE
            tvAvatarInitials.visibility = View.VISIBLE
            return
        }
        ivVetAvatar.visibility = View.VISIBLE
        tvAvatarInitials.visibility = View.GONE
        Glide.with(this)
            .load(url)
            .placeholder(R.drawable.ic_avatar_placeholder)
            .error(R.drawable.ic_avatar_placeholder)
            .centerCrop()
            .into(ivVetAvatar)
    }

    /** Refreshes expiring signed Storage URLs whenever the dashboard becomes visible. */
    private fun refreshProfilePicture() {
        lifecycleScope.launch {
            when (val result = com.example.cattleinsurance.repository.SessionRepository().bootstrap()) {
                is Resource.Success -> {
                    SessionManager(this@VeterinarianDashboardActivity).saveBootstrap(result.data)
                    setupUserInfo()
                }
                else -> loadProfilePicture()
            }
        }
    }

    private fun setupWorkList() {
        lifecycleScope.launch {
            when (val response = ServiceLocator.getWorkflowRepository().mappedQueue("mine")) {
                is Resource.Success -> {
                    val liveWork = response.data.mapNotNull { c ->
                        val task = c.tasks.firstOrNull { it.assignedRole == "VETERINARIAN" && it.assignedUserId != null }
                            ?: c.tasks.firstOrNull { it.assignedRole == "VETERINARIAN" }
                            ?: return@mapNotNull null
                        Triple(c, task, VeterinarianWorkModel(
                            workId = c.id,
                            title = displayWorkTitle(c.requestPurpose, c.caseType, task.taskType),
                            farmerName = c.farmerName ?: "Farmer record",
                            cattleTag = c.animalTagNumber ?: c.animalId,
                            location = c.farmerVillageName?.takeIf { it.isNotBlank() } ?: "Farmer location unavailable",
                            linkedClaim = if (c.caseType == "CLAIM") c.caseNumber else null,
                            buttonText = when {
                                task.status.contains("SUBMITTED") || task.status.contains("COMPLETED") || task.status.contains("VERIFIED") -> "View submitted report"
                                task.taskType == "POSTMORTEM" -> "Open postmortem work"
                                else -> "Open task"
                            },
                            statusLabel = when {
                                task.status.contains("SUBMITTED") -> "Submitted — awaiting Camp review"
                                task.status.contains("COMPLETED") || task.status.contains("VERIFIED") -> "Completed"
                                task.status.contains("ASSIGNED") || task.status.contains("REQUESTED") -> "Assigned"
                                else -> "In progress"
                            }
                        ))
                    }
                    val active = liveWork.filter { (_, task) -> !task.status.contains("COMPLETED") && !task.status.contains("SUBMITTED") && !task.status.contains("VERIFIED") }
                    val completed = liveWork.size - active.size
                    tvCountAssigned.text = active.count { (_, task) -> task.status.contains("ASSIGNED") || task.status.contains("REQUESTED") }.toString()
                    tvCountInProgress.text = active.count { (_, task) -> !task.status.contains("ASSIGNED") && !task.status.contains("REQUESTED") }.toString()
                    tvCountCompleted.text = completed.toString()
                    // Keep all Vet-owned work visible. Submitted postmortems remain
                    // accessible as evidence of the Vet's completed report, while the
                    // metrics above keep them out of the active/in-progress count.
                    bindLiveWork(liveWork)
                }
                is Resource.Error -> {
                    tvCountAssigned.text = "0"; tvCountInProgress.text = "0"; tvCountCompleted.text = "0"
                    bindLiveWork(emptyList())
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun displayWorkTitle(requestPurpose: String?, caseType: String, taskType: String): String {
        // SERVICE_VISIT is an internal task name, never the farmer-facing reason.
        // New requests contain the selected purpose; legacy generic requests stay
        // accurately labelled as a service request rather than a misleading visit.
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

    private fun bindLiveWork(liveWork: List<Triple<com.example.cattleinsurance.model.WorkflowCaseDto, com.example.cattleinsurance.model.WorkflowTaskDto, VeterinarianWorkModel>>) {
        workAdapter = VeterinarianWorkAdapter(this, liveWork.map { it.third }) { selectedWork ->
            val selected = liveWork.firstOrNull { it.first.id == selectedWork.workId }
            if (selected?.second?.taskType == "POSTMORTEM" || selected?.first?.caseType == "CLAIM") {
                val intent = Intent(this, PostmortemDetailsActivity::class.java).apply {
                    putExtra("WORK_ID", selectedWork.workId)
                    putExtra("FARMER_NAME", selectedWork.farmerName)
                    putExtra("CATTLE_TAG", selectedWork.cattleTag)
                }
                startActivity(intent)
            } else {
                val intent = Intent(this, VeterinaryVisitDetailsActivity::class.java).apply {
                    putExtra("WORK_ID", selectedWork.workId)
                    putExtra("TITLE", selectedWork.title)
                    putExtra("FARMER_NAME", selectedWork.farmerName)
                    putExtra("CATTLE_TAG", selectedWork.cattleTag)
                    putExtra("STATUS", selected?.second?.status
                        ?.replace('_', ' ')
                        ?.lowercase()
                        ?.replaceFirstChar { it.uppercase() }
                        ?: "Assigned")
                }
                startActivity(intent)
            }
        }

        rvAssignedWork.layoutManager = LinearLayoutManager(this)
        rvAssignedWork.adapter = workAdapter
    }

    private fun setupClickListeners() {
        findViewById<View>(R.id.layoutHeader).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
        tvViewAllAssignedWork.setOnClickListener {
            openTasks()
        }

        cardMetricsAssigned.setOnClickListener {
            openTasks("All")
        }

        cardMetricsInProgress.setOnClickListener {
            openTasks("All")
        }

        cardMetricsCompleted.setOnClickListener {
            openTasks("Done")
        }
    }

    private fun openTasks(filter: String = "All") {
        startActivity(Intent(this, VeterinarianTasksActivity::class.java).putExtra("TASK_FILTER", filter))
    }
}
