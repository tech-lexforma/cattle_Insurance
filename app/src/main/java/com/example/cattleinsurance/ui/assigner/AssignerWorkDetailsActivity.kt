package com.example.cattleinsurance.ui.assigner

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.AssignerViewModel
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class AssignerWorkDetailsActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var layoutLoading: LinearLayout
    private lateinit var scrollViewContent: View
    private lateinit var tvDetailWorkId: TextView
    private lateinit var tvDetailStatusBadge: TextView
    private lateinit var tvDetailWorkTitle: TextView
    private lateinit var tvDetailDescription: TextView
    private lateinit var cardAssignmentDetails: MaterialCardView
    private lateinit var tvAssignedVet: TextView
    private lateinit var tvFieldAgent: TextView
    private lateinit var tvAssignedDate: TextView
    private lateinit var tvVisitDue: TextView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerMobile: TextView
    private lateinit var tvVillage: TextView
    private lateinit var tvCattleTag: TextView
    private lateinit var btnReassign: MaterialCardView
    private lateinit var btnContactVet: Button

    private val viewModel: AssignerViewModel by viewModels()
    private var workId: String = ""

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assigner_work_details)

        NavigationUtils.applyWindowInsets(this)

        val rawWorkId = intent.getStringExtra("WORK_ID")
        if (rawWorkId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work ID missing. Please select a valid task."
            )
            return
        }
        workId = rawWorkId

        initializeViews()
        populateIntentData()
        setupClickListeners()
        observeWorkDetailState()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    override fun onResume() {
        super.onResume()
        if (workId.isNotBlank()) {
            viewModel.loadWorkDetail(workId)
        }
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        layoutLoading = findViewById(R.id.layoutLoading)
        scrollViewContent = findViewById(R.id.scrollViewContent)
        tvDetailWorkId = findViewById(R.id.tvDetailWorkId)
        tvDetailStatusBadge = findViewById(R.id.tvDetailStatusBadge)
        tvDetailWorkTitle = findViewById(R.id.tvDetailWorkTitle)
        tvDetailDescription = findViewById(R.id.tvDetailDescription)
        cardAssignmentDetails = findViewById(R.id.cardAssignmentDetails)
        tvAssignedVet = findViewById(R.id.tvAssignedVet)
        tvFieldAgent = findViewById(R.id.tvFieldAgent)
        tvAssignedDate = findViewById(R.id.tvAssignedDate)
        tvVisitDue = findViewById(R.id.tvVisitDue)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerMobile = findViewById(R.id.tvFarmerMobile)
        tvVillage = findViewById(R.id.tvVillage)
        tvCattleTag = findViewById(R.id.tvCattleTag)
        btnReassign = findViewById(R.id.btnReassign)
        btnContactVet = findViewById(R.id.btnContactVet)
    }

    private fun populateIntentData() {
        val title = intent.getStringExtra("TITLE").orEmpty().ifBlank { "Workflow task" }
        val status = intent.getStringExtra("STATUS").orEmpty().ifBlank { "Assigned" }
        val vet = intent.getStringExtra("ASSIGNED_VET")
        val agent = intent.getStringExtra("FIELD_AGENT")
        val farmer = intent.getStringExtra("FARMER_NAME").orEmpty().ifBlank { "Farmer details unavailable" }

        tvDetailWorkId.text = workId
        tvDetailWorkTitle.text = title
        tvDetailStatusBadge.text = status
        tvAssignedVet.text = vet ?: "-"
        tvFieldAgent.text = agent ?: "-"
        tvFarmerName.text = farmer

        updateAssignmentVisibility(vet, agent)
    }

    private fun updateAssignmentVisibility(vetName: String?, agentName: String?) {
        val invalidValues = setOf("", "unassigned", "none", "-", "null")
        val hasVet = !vetName.isNullOrBlank() && !invalidValues.contains(vetName.trim().lowercase())
        val hasAgent = !agentName.isNullOrBlank() && !invalidValues.contains(agentName.trim().lowercase())

        val isAnyAssigned = hasVet || hasAgent

        if (isAnyAssigned) {
            cardAssignmentDetails.visibility = View.VISIBLE
            btnContactVet.visibility = View.VISIBLE
            if (hasVet) {
                btnContactVet.text = "Contact Vet"
            } else {
                btnContactVet.text = "Contact Agent"
            }
        } else {
            cardAssignmentDetails.visibility = View.GONE
            btnContactVet.visibility = View.GONE
        }
    }

    private fun observeWorkDetailState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.workDetailState.collect { resource ->
                    when (resource) {
                        is Resource.Loading -> {
                            layoutLoading.visibility = View.VISIBLE
                        }
                        is Resource.Success -> {
                            layoutLoading.visibility = View.GONE
                            val detail = resource.data.data
                            if (detail != null) {
                                tvDetailWorkId.text = detail.workId
                                tvDetailWorkTitle.text = detail.title
                                tvDetailStatusBadge.text = detail.status
                                tvAssignedVet.text = detail.assignedVet ?: "-"
                                tvFieldAgent.text = detail.fieldAgent ?: "-"
                                if (!detail.farmerName.isNullOrEmpty()) tvFarmerName.text = detail.farmerName
                                if (!detail.farmerPhone.isNullOrEmpty()) tvFarmerMobile.text = detail.farmerPhone
                                if (detail.location.isNotBlank() && detail.location != "Farmer Address Pending") {
                                    tvVillage.text = detail.location
                                } else if (!detail.village.isNullOrEmpty()) {
                                    tvVillage.text = detail.village
                                }
                                if (!detail.cattleTag.isNullOrEmpty()) tvCattleTag.text = detail.cattleTag
                                if (!detail.description.isNullOrEmpty()) tvDetailDescription.text = detail.description
                                if (!detail.assignedDate.isNullOrEmpty()) tvAssignedDate.text = detail.assignedDate
                                if (!detail.dueDate.isNullOrEmpty()) {
                                    tvVisitDue.text = detail.dueDate
                                } else {
                                    tvVisitDue.text = "Not scheduled"
                                }

                                updateAssignmentVisibility(detail.assignedVet, detail.fieldAgent)
                            }
                        }
                        is Resource.Error -> {
                            layoutLoading.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        tvFarmerMobile.setOnClickListener {
            val phoneNum = tvFarmerMobile.text.toString().trim()
            if (phoneNum.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phoneNum")
                }
                startActivity(intent)
            }
        }

        btnReassign.setOnClickListener {
            val intent = Intent(this, AssigningActivity::class.java).apply {
                putExtra("REQUEST_ID", tvDetailWorkId.text.toString())
                putExtra("TITLE", tvDetailWorkTitle.text.toString())
                putExtra("FARMER_NAME", tvFarmerName.text.toString())
            }
            startActivity(intent)
        }

        btnContactVet.setOnClickListener {
            val phone = when {
                tvAssignedVet.text.toString().isNotBlank() && tvAssignedVet.text.toString() != "-" ->
                    intent.getStringExtra("ASSIGNED_VET_PHONE")
                else -> intent.getStringExtra("FIELD_AGENT_PHONE")
            }?.trim().orEmpty()
            if (phone.isBlank()) {
                Toast.makeText(this, "Assigned personnel contact is not recorded.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phone")
            }
            startActivity(intent)
        }
    }
}
