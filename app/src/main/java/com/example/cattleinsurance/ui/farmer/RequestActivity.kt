package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.RequestModel
import com.example.cattleinsurance.model.RequestStatus
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowCaseDto
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class RequestActivity : AppCompatActivity() {

    private lateinit var cardRaiseNew: MaterialCardView
    private lateinit var chipAll: TextView
    private lateinit var chipOpen: TextView
    private lateinit var chipInProgress: TextView
    private lateinit var chipResolved: TextView
    private lateinit var chipCanceled: TextView
    private lateinit var rvRequests: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var progressBar: ProgressBar

    private val allRequestsList = mutableListOf<RequestModel>()
    private lateinit var adapter: RequestAdapter
    private var selectedStatusFilter: RequestStatus = RequestStatus.ALL


    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupRecyclerView()
        setupFilterChips()
        updateChipSelection(selectedStatusFilter)
        fetchFarmerRequests()
        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    override fun onResume() {
        super.onResume()
        fetchFarmerRequests()
    }

    private fun initializeViews() {
        cardRaiseNew = findViewById(R.id.cardRaiseNew)
        chipAll = findViewById(R.id.chipAll)
        chipOpen = findViewById(R.id.chipOpen)
        chipInProgress = findViewById(R.id.chipInProgress)
        chipResolved = findViewById(R.id.chipResolved)
        chipCanceled = findViewById(R.id.chipCanceled)
        rvRequests = findViewById(R.id.rvRequests)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        progressBar = findViewById(R.id.progressBar)

        cardRaiseNew.setOnClickListener {
            val intent = Intent(this, RaiseRequestStep1Activity::class.java)
            startActivity(intent)
        }
    }

    private fun fetchFarmerRequests() {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            // A farmer's Request tab is scoped to their own history. Use the
            // live `mine` queue rather than the broader staff queue.
            when (val result = com.example.cattleinsurance.di.ServiceLocator.getWorkflowRepository().mappedQueue("mine")) {
                is Resource.Success -> {
                    allRequestsList.clear()
                    // Farmer requests include both ordinary service work and
                    // insurance enrollment. Excluding enrollment here meant a
                    // completed policy could never appear in the Resolved tab.
                    allRequestsList.addAll(
                        result.data
                            .filter { it.caseType == "SERVICE_REQUEST" || it.caseType == "ENROLLMENT" }
                            .map { it.toRequestModel() }
                    )
                    progressBar.visibility = View.GONE
                    filterRequests()
                }
                is Resource.Error -> {
                    progressBar.visibility = View.GONE
                    allRequestsList.clear()
                    filterRequests()
                    Toast.makeText(this@RequestActivity, result.message, Toast.LENGTH_LONG).show()
                }
                Resource.Loading -> Unit
            }
        }
    }

   /* private fun setupSampleData() {
        allRequestsList.clear()
        allRequestsList.add(
            RequestModel(
                requestId = "REQ-001245",
                title = getString(R.string.veterinaryVisit),
                animalDetail = "Cow: KA-12345",
                updatedDate = "${getString(R.string.updated)}: 12 May 2025",
                status = RequestStatus.WAITING_FOR_FARMER,
                statusLabel = getString(R.string.open)
            )
        )
        allRequestsList.add(
            RequestModel(
                requestId = "REQ-001244",
                title = getString(R.string.animalDetailsCorrectionTitle),
                animalDetail = "Cow: KA-67890",
                updatedDate = "${getString(R.string.updated)}: 10 May 2025",
                status = RequestStatus.IN_PROGRESS,
                statusLabel = getString(R.string.inProgress)
            )
        )
        allRequestsList.add(
            RequestModel(
                requestId = "REQ-001243",
                title = getString(R.string.insuranceStatusQueryTitle),
                animalDetail = "Cow: KA-13579",
                updatedDate = "${getString(R.string.updated)}: 08 May 2025",
                status = RequestStatus.RESOLVED,
                statusLabel = getString(R.string.resolved)
            )
        )
        allRequestsList.add(
            RequestModel(
                requestId = "REQ-001242",
                title = getString(R.string.documentUpload),
                animalDetail = "Cow: KA-24680",
                updatedDate = "${getString(R.string.updated)}: 02 May 2025",
                status = RequestStatus.RESOLVED,
                statusLabel = getString(R.string.resolved)
            )
        )
        allRequestsList.add(
            RequestModel(
                requestId = "REQ-001241",
                title = getString(R.string.veterinaryVisit),
                animalDetail = "Cow: KA-99999",
                updatedDate = "${getString(R.string.updated)}: 01 May 2025",
                status = RequestStatus.CANCELED,
                statusLabel = getString(R.string.canceled)
            )
        )
    }*/

    private fun setupRecyclerView() {
        adapter = RequestAdapter(allRequestsList)
        rvRequests.layoutManager = LinearLayoutManager(this)
        rvRequests.adapter = adapter
    }

    private fun setupFilterChips() {
        chipAll.setOnClickListener { updateChipSelection(RequestStatus.ALL) }
        chipOpen.setOnClickListener { updateChipSelection(RequestStatus.OPEN) }
        chipInProgress.setOnClickListener { updateChipSelection(RequestStatus.IN_PROGRESS) }
        chipResolved.setOnClickListener { updateChipSelection(RequestStatus.RESOLVED) }
        chipCanceled.setOnClickListener { updateChipSelection(RequestStatus.CANCELED) }
    }

    private fun updateChipSelection(status: RequestStatus) {
        selectedStatusFilter = status

        val chips = listOf(chipAll, chipOpen, chipInProgress, chipResolved, chipCanceled)
        val statuses = listOf(RequestStatus.ALL, RequestStatus.OPEN, RequestStatus.IN_PROGRESS, RequestStatus.RESOLVED, RequestStatus.CANCELED)

        val paddingHorizontal = (16 * resources.displayMetrics.density).toInt()

        chips.forEachIndexed { index, chip ->
            if (statuses[index] == status) {
                chip.setBackgroundResource(R.drawable.bg_chip_active)
                chip.setTextColor(ContextCompat.getColor(this, R.color.white))
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_inactive)
                chip.setTextColor(ContextCompat.getColor(this, R.color.grayText))
            }
            chip.setTypeface(null, Typeface.BOLD)
            chip.setPadding(paddingHorizontal, 0, paddingHorizontal, 0)
        }

        filterRequests()
    }

    private fun filterRequests() {
        val cancelledIds = SessionManager(this).getCancelledClaimIds()
        val requests = allRequestsList.map { item ->
            // Server workflow status is authoritative. A stale local cancel
            // marker must never turn a policy that was successfully approved
            // into a cancelled request on the farmer's screen.
            if (cancelledIds.contains(item.requestId) && item.status != RequestStatus.RESOLVED) {
                item.copy(status = RequestStatus.CANCELED, statusLabel = "Canceled")
            } else {
                item
            }
        }

        val filtered = requests.filter { item ->
            when (selectedStatusFilter) {
                RequestStatus.ALL -> true
                RequestStatus.OPEN, RequestStatus.WAITING_FOR_FARMER -> item.status == RequestStatus.OPEN || item.status == RequestStatus.WAITING_FOR_FARMER
                RequestStatus.IN_PROGRESS -> item.status == RequestStatus.IN_PROGRESS
                RequestStatus.RESOLVED -> item.status == RequestStatus.RESOLVED
                RequestStatus.CANCELED -> item.status == RequestStatus.CANCELED || item.statusLabel.equals("canceled", ignoreCase = true) || item.statusLabel.equals("cancelled", ignoreCase = true)
            }
        }

        adapter.updateList(filtered)

        if (progressBar.visibility != View.VISIBLE) {
            if (filtered.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                rvRequests.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                rvRequests.visibility = View.VISIBLE
            }
        } else {
            tvEmptyState.visibility = View.GONE
        }
    }
}

private fun WorkflowCaseDto.toRequestModel(): RequestModel {
    val (mappedStatus, mappedLabel) = when (status) {
        "REQUEST_RESOLVED", "ENROLLMENT_APPROVED", "CLAIM_APPROVED", "CLAIM_PAID" -> RequestStatus.RESOLVED to "Resolved"
        "REQUEST_REJECTED" -> RequestStatus.CANCELED to "Closed / Rejected"
        // A submitted postmortem report is no longer field work. It is waiting
        // for an office decision, so never call it "In progress" to the farmer.
        "CLAIM_SUBMITTED" -> RequestStatus.OPEN to "Postmortem claim submitted"
        "VET_REPORT_SUBMITTED" -> RequestStatus.OPEN to "Postmortem report submitted — awaiting Camp review"
        "VET_EDIT_REQUESTED" -> RequestStatus.OPEN to "Veterinarian edit request awaiting Camp review"
        "CAMP_REVIEW_APPROVED" -> RequestStatus.OPEN to "Postmortem report approved — awaiting final decision"
        "VET_EDIT_APPROVED", "CLAIM_CORRECTION_REQUIRED", "REEXAMINATION_REQUESTED" ->
            RequestStatus.IN_PROGRESS to "Postmortem correction in progress"
        "REQUEST_AWAITING_REVIEW", "REQUEST_CORRECTION_REQUIRED",
        "ENROLLMENT_SUBMITTED", "EA_ASSIGNED", "ENROLLMENT_IN_PROGRESS",
        "ENROLLMENT_VET_REPORT_SUBMITTED", "ENROLLMENT_CORRECTION_REQUIRED" ->
            RequestStatus.IN_PROGRESS to status.replace('_', ' ')
        else -> RequestStatus.OPEN to status.replace('_', ' ')
    }
    return RequestModel(
        requestId = id,
        title = if (caseType == "ENROLLMENT") "Insurance enrollment" else notes?.lineSequence()
            ?.firstOrNull { it.startsWith("Request type:", ignoreCase = true) }
            ?.substringAfter(":")?.trim()?.takeIf { it.isNotBlank() }
            ?: "Service request • $caseNumber",
        animalDetail = "Cattle: ${animalTagNumber ?: animalId}",
        updatedDate = "Updated: ${com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(createdAt)}",
        status = mappedStatus,
        statusLabel = mappedLabel
    )
}
