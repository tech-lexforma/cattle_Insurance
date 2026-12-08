package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerEditCaseBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel

class SeniorOfficerEditCaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerEditCaseBinding
    private val viewModel: SeniorOfficerViewModel by viewModels()
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerEditCaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }

        setupSpinners()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupSpinners() {
        val categories = listOf("Postmortem claim", "Treatment claim", "Enrollment")
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spCaseCategory.adapter = categoryAdapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnCancel.setOnClickListener { finish() }

        binding.btnSaveChanges.setOnClickListener {
            val mobile = binding.etMobileNumber.text.toString().trim()
            val village = binding.etVillageAddress.text.toString().trim()
            val category = binding.spCaseCategory.selectedItem?.toString() ?: "Postmortem claim"
            val notes = binding.etOfficerNotes.text.toString().trim()
            val reason = binding.etReasonForEdit.text.toString().trim()

            if (reason.isEmpty()) {
                Toast.makeText(this, "Please enter a reason for edit", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.updateCaseInformation(caseId, mobile, village, category, notes, reason)
        }
    }

    private fun observeViewModel() {
        viewModel.editCaseResult.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    Toast.makeText(this, "Case information updated successfully", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
