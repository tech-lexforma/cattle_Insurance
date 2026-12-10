package com.example.cattleinsurance.ui.assigner

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.repository.SessionRepository
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.viewmodel.AssignerViewModel
import com.google.android.material.card.MaterialCardView
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch

class AssignerDashboardActivity : AppCompatActivity() {

    private lateinit var tvAssignerName: TextView
    private lateinit var tvAssignerRole: TextView
    private lateinit var ivAssignerAvatar: ImageView

    private lateinit var layoutLoading: LinearLayout
    private lateinit var layoutError: LinearLayout
    private lateinit var tvErrorMessage: TextView
    private lateinit var btnRetry: Button
    private lateinit var scrollViewContent: View

    private lateinit var tvTotalRequestsCount: TextView
    private lateinit var tvPendingRequestsCount: TextView
    private lateinit var tvAssignedRequestsCount: TextView
    private lateinit var tvCompletedRequestsCount: TextView

    private lateinit var cardTotalRequests: MaterialCardView
    private lateinit var cardPendingRequests: MaterialCardView
    private lateinit var cardAssignedRequests: MaterialCardView
    private lateinit var cardCompletedRequests: MaterialCardView

    private lateinit var tvViewAllRequests: TextView
    private lateinit var rvRecentRequests: RecyclerView
    private lateinit var tvEmptyRecentRequests: TextView
    private lateinit var rvPersonnelList: RecyclerView

    private lateinit var recentRequestsAdapter: AssignerRequestsAdapter
    private lateinit var personnelAdapter: PersonnelAdapter

    private val viewModel: AssignerViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assigner_dashboard)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupRecyclerViews()
        setupClickListeners()
        observeDashboardData()

        NavigationUtils.setupBottomNavigation(this, BottomTab.HOME)
    }

    override fun onResume() {
        super.onResume()
        loadAllData()
    }

    private fun loadAllData() {
        val sessionManager = SessionManager(this)
        val savedName = sessionManager.getFullName()
        if (!savedName.isNullOrBlank()) {
            tvAssignerName.text = savedName
        }
        tvAssignerRole.text = "Assigner"
        loadProfilePicture()
        refreshProfilePicture()
        viewModel.loadDashboard()
        viewModel.loadPersonnel("all")
    }

    private fun initializeViews() {
        tvAssignerName = findViewById(R.id.tvAssignerName)
        tvAssignerRole = findViewById(R.id.tvAssignerRole)
        ivAssignerAvatar = findViewById(R.id.ivAssignerAvatar)

        layoutLoading = findViewById(R.id.layoutLoading)
        layoutError = findViewById(R.id.layoutError)
        tvErrorMessage = findViewById(R.id.tvErrorMessage)
        btnRetry = findViewById(R.id.btnRetry)
        scrollViewContent = findViewById(R.id.scrollViewContent)

        tvTotalRequestsCount = findViewById(R.id.tvTotalRequestsCount)
        tvPendingRequestsCount = findViewById(R.id.tvPendingRequestsCount)
        tvAssignedRequestsCount = findViewById(R.id.tvAssignedRequestsCount)
        tvCompletedRequestsCount = findViewById(R.id.tvCompletedRequestsCount)

        cardTotalRequests = findViewById(R.id.cardTotalRequests)
        cardPendingRequests = findViewById(R.id.cardPendingRequests)
        cardAssignedRequests = findViewById(R.id.cardAssignedRequests)
        cardCompletedRequests = findViewById(R.id.cardCompletedRequests)

        tvViewAllRequests = findViewById(R.id.tvViewAllRequests)
        rvRecentRequests = findViewById(R.id.rvRecentRequests)
        tvEmptyRecentRequests = findViewById(R.id.tvEmptyRecentRequests)
        rvPersonnelList = findViewById(R.id.rvPersonnelList)
    }

    private fun loadProfilePicture() {
        SessionManager(this).getProfilePicture()?.takeIf { it.isNotBlank() }?.let { url ->
            Glide.with(this)
                .load(url)
                .placeholder(R.drawable.ic_avatar_placeholder)
                .error(R.drawable.ic_avatar_placeholder)
                .centerCrop()
                .into(ivAssignerAvatar)
        }
    }

    private fun refreshProfilePicture() {
        lifecycleScope.launch {
            when (val result = SessionRepository().bootstrap()) {
                is Resource.Success -> {
                    SessionManager(this@AssignerDashboardActivity).saveBootstrap(result.data)
                    loadProfilePicture()
                }
                else -> Unit
            }
        }
    }

    private fun setupRecyclerViews() {
        recentRequestsAdapter = AssignerRequestsAdapter(emptyList()) { selectedRequest ->
            val intent = Intent(this, AssignerRequestDetailActivity::class.java).apply {
                putExtra("REQUEST_ID", selectedRequest.id)
                putExtra("TITLE", selectedRequest.requestType ?: "Farmer Request")
                putExtra("FARMER_NAME", selectedRequest.farmerName ?: "-")
                putExtra("CATTLE_TAG", selectedRequest.animalId ?: "-")
                putExtra("DATE", selectedRequest.submittedDate ?: "-")
                putExtra("STATUS", selectedRequest.status ?: "open")
            }
            startActivity(intent)
        }
        rvRecentRequests.layoutManager = LinearLayoutManager(this)
        rvRecentRequests.adapter = recentRequestsAdapter

        personnelAdapter = PersonnelAdapter(emptyList()) { selectedPersonnel ->
            val intent = Intent(this, AssignerWorksActivity::class.java).apply {
                putExtra("INITIAL_TAB", "assigned")
                putExtra("PERSONNEL_ID", selectedPersonnel.userId)
                putExtra("PERSONNEL_NAME", selectedPersonnel.name)
            }
            startActivity(intent)
        }
        rvPersonnelList.layoutManager = LinearLayoutManager(this)
        rvPersonnelList.adapter = personnelAdapter
    }

    private fun setupClickListeners() {
        btnRetry.setOnClickListener {
            val msg = tvErrorMessage.text.toString()
            if (msg.contains("Invalid", ignoreCase = true) ||
                msg.contains("expired", ignoreCase = true) ||
                msg.contains("token", ignoreCase = true) ||
                msg.contains("401", ignoreCase = true)) {
                val intent = Intent(this, com.example.cattleinsurance.ui.LoginActivity::class.java).apply {
                    putExtra("SELECTED_ROLE", "OFFICE_ASSISTANT")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            } else {
                loadAllData()
            }
        }

        tvViewAllRequests.setOnClickListener {
            val intent = Intent(this, AssignerNewRequestsActivity::class.java)
            startActivity(intent)
        }

        cardTotalRequests.setOnClickListener {
            val intent = Intent(this, AssignerWorksActivity::class.java).apply {
                putExtra("INITIAL_TAB", "all")
            }
            startActivity(intent)
        }

        cardPendingRequests.setOnClickListener {
            val intent = Intent(this, AssignerWorksActivity::class.java).apply {
                putExtra("INITIAL_TAB", "pending")
            }
            startActivity(intent)
        }

        cardAssignedRequests.setOnClickListener {
            val intent = Intent(this, AssignerWorksActivity::class.java).apply {
                putExtra("INITIAL_TAB", "assigned")
            }
            startActivity(intent)
        }

        cardCompletedRequests.setOnClickListener {
            val intent = Intent(this, AssignerWorksActivity::class.java).apply {
                putExtra("INITIAL_TAB", "completed")
            }
            startActivity(intent)
        }
    }

    private fun observeDashboardData() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.dashboardState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                layoutLoading.visibility = View.VISIBLE
                                layoutError.visibility = View.GONE
                                scrollViewContent.visibility = View.GONE
                            }
                            is Resource.Success -> {
                                layoutLoading.visibility = View.GONE
                                layoutError.visibility = View.GONE
                                scrollViewContent.visibility = View.VISIBLE

                                val data = resource.data.data
                                if (data != null) {
                                    val summary = data.summary
                                    if (summary != null) {
                                        tvTotalRequestsCount.text = summary.totalRequests.toString()
                                        tvPendingRequestsCount.text = summary.pendingRequests.toString()
                                        // A case is still assigned while it is in progress.
                                        // The API's assigned count already represents that
                                        // unique active assignment, so adding in-progress here
                                        // counted the same case twice.
                                        tvAssignedRequestsCount.text = summary.assignedRequests.toString()
                                        tvCompletedRequestsCount.text = summary.resolvedRequests.toString()
                                    }

                                    val assigner = data.assigner
                                    if (assigner != null) {
                                        if (!assigner.name.isNullOrBlank()) {
                                            tvAssignerName.text = assigner.name
                                        }
                                        tvAssignerRole.text = "Assigner"
                                    }

                                    val recentList = data.recentRequests ?: emptyList()
                                    if (recentList.isNotEmpty()) {
                                        tvEmptyRecentRequests.visibility = View.GONE
                                        rvRecentRequests.visibility = View.VISIBLE
                                        recentRequestsAdapter.updateData(recentList)
                                    } else {
                                        tvEmptyRecentRequests.visibility = View.VISIBLE
                                        rvRecentRequests.visibility = View.GONE
                                    }
                                }
                            }
                            is Resource.Error -> {
                                layoutLoading.visibility = View.GONE
                                layoutError.visibility = View.VISIBLE
                                scrollViewContent.visibility = View.GONE
                                tvErrorMessage.text = resource.message

                                if (resource.message.contains("Invalid or expired access token", ignoreCase = true) ||
                                    resource.message.contains("Session expired", ignoreCase = true) ||
                                    resource.message.contains("401", ignoreCase = true)) {
                                    btnRetry.text = "Log In Again"
                                    btnRetry.setOnClickListener {
                                        val intent = Intent(this@AssignerDashboardActivity, com.example.cattleinsurance.ui.LoginActivity::class.java).apply {
                                            putExtra("SELECTED_ROLE", "OFFICE_ASSISTANT")
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                        }
                                        startActivity(intent)
                                        finish()
                                    }
                                } else {
                                    btnRetry.text = "Retry"
                                    btnRetry.setOnClickListener { loadAllData() }
                                }
                            }
                        }
                    }
                }

                launch {
                    viewModel.personnelState.collect { resource ->
                        if (resource is Resource.Success) {
                            val list = resource.data.data ?: emptyList()
                            if (list.isNotEmpty()) {
                                personnelAdapter.updateData(list)
                            }
                        }
                    }
                }
            }
        }
    }
}
