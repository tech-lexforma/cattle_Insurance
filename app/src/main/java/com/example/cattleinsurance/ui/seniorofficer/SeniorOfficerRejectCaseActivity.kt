package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerRejectCaseBinding
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class SeniorOfficerRejectCaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerRejectCaseBinding
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerRejectCaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }

        setupSpinners()
        setupClickListeners()
    }

    private fun setupSpinners() {
        val reasons = listOf("Insufficient supporting evidence", "Policy expired", "Incomplete examination report", "Duplicate claim")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, reasons)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spRejectionReason.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnReturnToReview.setOnClickListener { finish() }

        binding.btnConfirmRejectNotify.setOnClickListener {
            val reason = binding.spRejectionReason.selectedItem?.toString() ?: "Insufficient supporting evidence"
            val remarks = binding.etFinalRemarks.text.toString().trim()

            if (remarks.isEmpty()) {
                Toast.makeText(this, "Please enter final remarks", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Confirm Rejection")
                .setMessage("Are you sure you want to reject this case? This action is irreversible.")
                .setPositiveButton("Confirm Reject") { _, _ ->
                    ServiceLocator.getCaseRepository(this).finalDecisionBySeniorOfficer(
                        caseId = caseId,
                        action = "REJECT",
                        reason = "$reason: $remarks"
                    )

                    lifecycleScope.launch {
                        try {
                            ServiceLocator.getWorkflowRepository().action(
                                caseId,
                                WorkflowActionRequest(action = "SENIOR_REJECT", reason = "$reason: $remarks")
                            )
                        } catch (_: Exception) {}

                        startActivity(Intent(this@SeniorOfficerRejectCaseActivity, SeniorOfficerCaseRejectedActivity::class.java).apply {
                            putExtra("CASE_ID", caseId)
                        })
                        finish()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

}
