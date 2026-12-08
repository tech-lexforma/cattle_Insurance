package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerFinalDecisionBinding
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class SeniorOfficerFinalDecisionActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerFinalDecisionBinding
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerFinalDecisionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }

        setupSpinners()
        setupClickListeners()
    }

    private fun setupSpinners() {
        val decisions = listOf("Approve claim", "Reject claim", "Request Re-examination")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, decisions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spFinalDecision.adapter = adapter

        binding.spFinalDecision.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                when (position) {
                    0 -> {
                        binding.btnApproveNotify.text = "Approve claim"
                        binding.btnRejectCaseInstead.text = "Reject claim instead"
                    }
                    1 -> {
                        binding.btnApproveNotify.text = "Proceed to Reject Claim"
                        binding.btnRejectCaseInstead.text = "Back to Decision"
                    }
                    2 -> {
                        binding.btnApproveNotify.text = "Proceed to Request Re-examination"
                        binding.btnRejectCaseInstead.text = "Back to Decision"
                    }
                }
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnApproveNotify.setOnClickListener {
            val selectedPosition = binding.spFinalDecision.selectedItemPosition
            when (selectedPosition) {
                1 -> {
                    val intent = Intent(this, SeniorOfficerRejectCaseActivity::class.java).apply {
                        putExtra("CASE_ID", caseId)
                    }
                    startActivity(intent)
                    return@setOnClickListener
                }
                2 -> {
                    val intent = Intent(this, SeniorOfficerRequestReexaminationActivity::class.java).apply {
                        putExtra("CASE_ID", caseId)
                    }
                    startActivity(intent)
                    return@setOnClickListener
                }
            }

            val remarks = binding.etFinalRemarks.text.toString().trim()
            if (remarks.isEmpty()) {
                Toast.makeText(this, "Please enter final remarks", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Confirm Approval")
                .setMessage("Are you sure you want to approve this claim? The Farmer app will receive the updated claim status on refresh.")
                .setPositiveButton("Approve Claim") { _, _ ->
                    lifecycleScope.launch {
                        when (val result = ServiceLocator.getWorkflowRepository().action(caseId, WorkflowActionRequest(action = "SENIOR_APPROVE", note = remarks))) {
                            is Resource.Success -> {
                                startActivity(Intent(this@SeniorOfficerFinalDecisionActivity, SeniorOfficerCaseApprovedActivity::class.java).apply {
                                    putExtra("CASE_ID", caseId)
                                })
                                finish()
                            }
                            is Resource.Error -> Toast.makeText(this@SeniorOfficerFinalDecisionActivity, result.message, Toast.LENGTH_LONG).show()
                            Resource.Loading -> Unit
                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.btnRejectCaseInstead.setOnClickListener {
            if (binding.spFinalDecision.selectedItemPosition != 0) {
                binding.spFinalDecision.setSelection(0)
            } else {
                val intent = Intent(this, SeniorOfficerRejectCaseActivity::class.java).apply {
                    putExtra("CASE_ID", caseId)
                }
                startActivity(intent)
            }
        }
    }

}
