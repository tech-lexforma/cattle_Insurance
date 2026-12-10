package com.example.cattleinsurance.ui.assigner

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Button
import android.widget.LinearLayout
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
import com.example.cattleinsurance.model.AssignerRequestItemDto
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.ui.DateFilterDialog
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.AssignerViewModel
import kotlinx.coroutines.launch

class AssignerNewRequestsActivity : AppCompatActivity() {

    private lateinit var rvAssignerRequests: RecyclerView
    private lateinit var ivCalendarHistory: ImageView
    private lateinit var layoutEmptyRequests: LinearLayout
    private lateinit var btnViewAssignedWork: Button
    private lateinit var requestsAdapter: AssignerRequestsAdapter

    private val viewModel: AssignerViewModel by viewModels()
    private var currentStatusFilter: String? = null

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assigner_new_requests)

        NavigationUtils.applyWindowInsets(this)

        currentStatusFilter = intent.getStringExtra("STATUS_FILTER") ?: "open"

        initializeViews()
        setupRequestsList()
        observeRequestsState()

        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadRequests(currentStatusFilter)
    }

    private fun initializeViews() {
        rvAssignerRequests = findViewById(R.id.rvAssignerRequests)
        ivCalendarHistory = findViewById(R.id.ivCalendarHistory)
        layoutEmptyRequests = findViewById(R.id.layoutEmptyRequests)
        btnViewAssignedWork = findViewById(R.id.btnViewAssignedWork)

        ivCalendarHistory.setOnClickListener {
            DateFilterDialog(this) { _, _, _, _ ->
                Toast.makeText(this, "Filter applied for selected date range", Toast.LENGTH_SHORT).show()
            }.show()
        }
        btnViewAssignedWork.setOnClickListener {
            startActivity(Intent(this, AssignerWorksActivity::class.java).apply {
                putExtra("INITIAL_TAB", "Assigned")
            })
        }
    }

    private fun setupRequestsList() {
        requestsAdapter = AssignerRequestsAdapter(emptyList()) { selectedRequest ->
            // Always show the request context before assignment.  Canonical
            // workflow cases contain the Farmer's live reason and evidence.
            val intent = Intent(this, AssignerRequestDetailActivity::class.java).apply {
                putExtra("REQUEST_ID", selectedRequest.id)
                putExtra("TITLE", selectedRequest.requestType ?: "Farmer Request")
                putExtra("FARMER_NAME", selectedRequest.farmerName ?: "-")
                putExtra("CATTLE_TAG", selectedRequest.animalId ?: "-")
                putExtra("DATE", selectedRequest.submittedDate ?: "-")
                putExtra("DESCRIPTION", selectedRequest.description ?: "")
                putExtra("STATUS", selectedRequest.status ?: "open")
            }
            startActivity(intent)
        }

        rvAssignerRequests.layoutManager = LinearLayoutManager(this)
        rvAssignerRequests.adapter = requestsAdapter
    }

    private fun observeRequestsState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.requestsState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            // Loading state
                        }
                        is Resource.Success -> {
                            val list = resource.data.data ?: emptyList()
                            requestsAdapter.updateData(list)
                            layoutEmptyRequests.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                            rvAssignerRequests.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
                        }
                        is Resource.Error -> {
                            Toast.makeText(this@AssignerNewRequestsActivity, resource.message, Toast.LENGTH_SHORT).show()
                            layoutEmptyRequests.visibility = View.GONE
                            rvAssignerRequests.visibility = View.VISIBLE
                        }
                    }
                }
            }
        }
    }
}
