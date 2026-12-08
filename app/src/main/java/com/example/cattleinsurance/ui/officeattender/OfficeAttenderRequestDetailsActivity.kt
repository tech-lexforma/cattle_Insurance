package com.example.cattleinsurance.ui.officeattender

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ActivityOfficeAttenderRequestDetailsBinding
import com.example.cattleinsurance.model.AttenderRequestItem
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.ui.officeattender.adapter.AttenderAttachmentsAdapter
import com.example.cattleinsurance.ui.officeattender.adapter.AttenderTimelineAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.OfficeAttenderViewModel

class OfficeAttenderRequestDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOfficeAttenderRequestDetailsBinding
    private val viewModel: OfficeAttenderViewModel by viewModels()
    private lateinit var attachmentsAdapter: AttenderAttachmentsAdapter
    private lateinit var timelineAdapter: AttenderTimelineAdapter
    private var requestId: String = "REQ-2026-000066"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityOfficeAttenderRequestDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        intent.getStringExtra("REQUEST_ID")?.let { requestId = it }

        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()

        showLoading(true)
        viewModel.loadRequestDetails(requestId)
    }

    private fun setupRecyclerViews() {
        attachmentsAdapter = AttenderAttachmentsAdapter(isEditable = false)
        binding.rvAttachments.layoutManager = LinearLayoutManager(this)
        binding.rvAttachments.adapter = attachmentsAdapter

        timelineAdapter = AttenderTimelineAdapter()
        binding.rvTimeline.layoutManager = LinearLayoutManager(this)
        binding.rvTimeline.adapter = timelineAdapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }
    }

    private fun observeViewModel() {
        viewModel.requestDetailsState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    showLoading(false)
                    val req = state.data
                    bindRequestDetails(req)
                }
                is UiState.Error -> {
                    showLoading(false)
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.layoutLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        // The XML contains design-time text, but it is never visible until a
        // real server response has been bound to every field.
        binding.requestContent.visibility = if (isLoading) View.INVISIBLE else View.VISIBLE
    }

    private fun bindRequestDetails(req: AttenderRequestItem) {
        binding.tvRequestId.text = req.requestId
        binding.tvTypeName.text = req.typeName
        binding.tvSubject.text = req.subject
        binding.tvDescription.text = req.description

        binding.tvFarmerName.text = req.farmerName
        binding.tvFarmerId.text = req.farmerId
        binding.tvFarmerMobile.text = "Mobile: ${req.farmerMobile}"
        binding.tvFarmerLocation.text = "${req.farmerVillage} • ${req.farmerSociety}"

        when (req.status.lowercase()) {
            "open" -> {
                binding.tvStatusBadge.text = "Open"
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_orange)
                binding.tvStatusBadge.setTextColor(Color.parseColor("#C65D3A"))
            }
            "in_progress" -> {
                binding.tvStatusBadge.text = "In Progress"
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                binding.tvStatusBadge.setTextColor(Color.parseColor("#0072BC"))
            }
            "resolved" -> {
                binding.tvStatusBadge.text = "Resolved"
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_green)
                binding.tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
            }
            else -> {
                binding.tvStatusBadge.text = req.statusDisplay
                binding.tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_orange)
                binding.tvStatusBadge.setTextColor(Color.parseColor("#C65D3A"))
            }
        }

        // Animal details
        val animal = req.animalInfo
        if (animal != null) {
            binding.layoutAnimalInfo.visibility = View.VISIBLE
            binding.tvEarTagNumber.text = "Ear Tag: ${animal.earTagNumber}"
            binding.tvAnimalDetails.text = "${animal.animalName} • ${animal.species} • ${animal.breed} • ${animal.age}"
            binding.tvAnimalInsurance.text = "Insurance: ${animal.insuranceStatus} (${animal.policyNumber ?: "N/A"})"
        } else if (!req.earTagNumber.isNullOrBlank()) {
            binding.layoutAnimalInfo.visibility = View.VISIBLE
            binding.tvEarTagNumber.text = "Ear Tag: ${req.earTagNumber}"
            binding.tvAnimalDetails.text = "Linked animal record"
            binding.tvAnimalInsurance.text = "Insurance status pending"
        } else {
            binding.layoutAnimalInfo.visibility = View.GONE
        }

        // Receiving farmer details for animal transfer
        if (!req.receivingFarmerName.isNullOrBlank() || !req.receivingFarmerId.isNullOrBlank()) {
            binding.layoutReceivingFarmer.visibility = View.VISIBLE
            binding.tvReceivingFarmerName.text = req.receivingFarmerName ?: "Not specified"
            binding.tvReceivingFarmerId.text = "ID / Mobile: ${req.receivingFarmerId ?: "N/A"}"
        } else {
            binding.layoutReceivingFarmer.visibility = View.GONE
        }

        binding.tvCreatedBy.text = "Created by: ${req.createdBy}"
        binding.tvCreatedDate.text = "Created Date: ${req.createdDate}"
        binding.tvLastUpdated.text = "Last Updated: ${req.lastUpdatedDate}"

        if (req.attachments.isNotEmpty()) {
            binding.layoutAttachments.visibility = View.VISIBLE
            attachmentsAdapter.updateData(req.attachments)
        } else {
            binding.layoutAttachments.visibility = View.GONE
        }

        if (req.timeline.isNotEmpty()) {
            timelineAdapter.updateData(req.timeline)
        }
    }
}
