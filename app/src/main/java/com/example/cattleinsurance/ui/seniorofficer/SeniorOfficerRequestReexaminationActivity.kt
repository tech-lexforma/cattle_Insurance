package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerRequestReexaminationBinding
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class SeniorOfficerRequestReexaminationActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerRequestReexaminationBinding
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerRequestReexaminationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }

        setupSpinners()
        setupClickListeners()
    }

    private fun setupSpinners() {
        val vets = listOf("Dr. Anitha", "Dr. Suresh P.", "Dr. Kumar V.")
        val vetAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, vets)
        vetAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spAssignVet.adapter = vetAdapter

        val reasons = listOf("Clarification on examination findings", "Missing supporting photos", "Date inconsistency")
        val reasonAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, reasons)
        reasonAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spReexamReason.adapter = reasonAdapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnCancel.setOnClickListener { finish() }

        binding.etReportDueDate.isFocusable = false
        binding.etReportDueDate.isClickable = true
        binding.etReportDueDate.setOnClickListener {
            val calendar = java.util.Calendar.getInstance()
            val year = calendar.get(java.util.Calendar.YEAR)
            val month = calendar.get(java.util.Calendar.MONTH)
            val day = calendar.get(java.util.Calendar.DAY_OF_MONTH)

            android.app.DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val formattedMonth = String.format(java.util.Locale.US, "%02d", selectedMonth + 1)
                val formattedDay = String.format(java.util.Locale.US, "%02d", selectedDay)
                binding.etReportDueDate.setText("$formattedDay/$formattedMonth/$selectedYear")
            }, year, month, day).show()
        }

        binding.btnSendReexamRequest.setOnClickListener {
            val vetName = binding.spAssignVet.selectedItem?.toString() ?: "Dr. Anitha"
            val reason = binding.spReexamReason.selectedItem?.toString() ?: "Clarification"
            val instructions = binding.etInstructions.text.toString().trim()
            val dueDate = binding.etReportDueDate.text.toString().trim()

            if (instructions.isEmpty()) {
                Toast.makeText(this, "Please enter instructions", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            ServiceLocator.getCaseRepository(this).finalDecisionBySeniorOfficer(
                caseId = caseId,
                action = "REEXAMINATION",
                reason = "$reason: $instructions"
            )

            lifecycleScope.launch {
                try {
                    ServiceLocator.getWorkflowRepository().action(
                        caseId,
                        WorkflowActionRequest(action = "REQUEST_REEXAMINATION", reason = "$reason: $instructions", note = "Requested vet: $vetName; due: $dueDate")
                    )
                } catch (_: Exception) {}

                startActivity(Intent(this@SeniorOfficerRequestReexaminationActivity, SeniorOfficerReexaminationRequestedActivity::class.java).apply {
                    putExtra("CASE_ID", caseId)
                })
                finish()
            }
        }
    }
}
