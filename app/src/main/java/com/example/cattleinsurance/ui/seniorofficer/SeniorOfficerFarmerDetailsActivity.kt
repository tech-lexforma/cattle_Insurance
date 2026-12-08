package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerFarmerDetailsBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.ui.seniorofficer.adapter.FarmerCaseHistoryAdapter
import com.example.cattleinsurance.ui.seniorofficer.adapter.FarmerLivestockAdapter
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel

class SeniorOfficerFarmerDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerFarmerDetailsBinding
    private val viewModel: SeniorOfficerViewModel by viewModels()
    private lateinit var livestockAdapter: FarmerLivestockAdapter
    private lateinit var caseHistoryAdapter: FarmerCaseHistoryAdapter
    private var farmerId: String = "FRM-000148"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerFarmerDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)

        intent.getStringExtra("FARMER_ID")?.let { farmerId = it }

        setupRecyclerViews()
        setupClickListeners()
        observeViewModel()

        viewModel.loadFarmerDetails(farmerId)
    }

    private fun setupRecyclerViews() {
        livestockAdapter = FarmerLivestockAdapter { livestockItem ->
            val intent = Intent(this, com.example.cattleinsurance.ui.farmer.AnimalDetailsActivity::class.java).apply {
                putExtra("FARMER_ID", farmerId)
                putExtra("EAR_TAG_ID", livestockItem.tagNumber)
                putExtra("TAG_NUMBER", livestockItem.tagNumber)
                putExtra("BREED", livestockItem.breed)
                putExtra("SPECIES_AGE", livestockItem.age)
                putExtra("FARMER_NAME", binding.tvFarmerName.text.toString())
            }
            startActivity(intent)
        }
        binding.rvLivestock.layoutManager = LinearLayoutManager(this)
        binding.rvLivestock.adapter = livestockAdapter

        caseHistoryAdapter = FarmerCaseHistoryAdapter { caseSummary ->
            val intent = Intent(this, SeniorOfficerCaseReviewActivity::class.java).apply {
                putExtra("CASE_ID", caseSummary.caseId)
            }
            startActivity(intent)
        }
        binding.rvFarmerCaseHistory.layoutManager = LinearLayoutManager(this)
        binding.rvFarmerCaseHistory.adapter = caseHistoryAdapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnViewLocation.setOnClickListener {
            Toast.makeText(this, "Opening map location...", Toast.LENGTH_SHORT).show()
        }

        binding.btnOtherCattle.setOnClickListener {
            Toast.makeText(this, "Viewing other registered cattle...", Toast.LENGTH_SHORT).show()
        }

        binding.btnEditFarmerContact.setOnClickListener {
            val intent = Intent(this, SeniorOfficerEditCaseActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.farmerDetailsState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    val farmer = state.data
                    binding.tvFarmerName.text = farmer.name
                    binding.tvFarmerRegInfo.text = "${farmer.farmerId} • Registered ${farmer.registeredDate}"
                    binding.tvSocietyCampPill.text = "${farmer.societyName} · ${farmer.campName}"

                    binding.tvMobile.text = farmer.mobile
                    binding.tvVillage.text = farmer.village
                    binding.tvTalukDistrict.text = farmer.talukDistrict
                    binding.tvAddress.text = farmer.address
                    binding.tvLocationCoords.text = farmer.locationCoords

                    binding.tvCaseHistorySummary.text = "${farmer.pendingCasesCount} pending • ${farmer.inProgressCasesCount} in progress • ${farmer.completedCasesCount} completed"

                    livestockAdapter.updateData(farmer.livestockList)
                    caseHistoryAdapter.updateData(farmer.caseHistoryList)
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
