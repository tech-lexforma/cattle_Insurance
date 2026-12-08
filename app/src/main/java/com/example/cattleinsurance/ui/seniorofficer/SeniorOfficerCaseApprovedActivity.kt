package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerCaseApprovedBinding
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class SeniorOfficerCaseApprovedActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerCaseApprovedBinding
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerCaseApprovedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnTriggerPayoutDemo.setOnClickListener {
            lifecycleScope.launch {
                when (val result = ServiceLocator.getWorkflowRepository().action(
                    caseId,
                    WorkflowActionRequest(action = "PAYOUT_PAID", reference = "DEMO-${System.currentTimeMillis()}")
                )) {
                    is Resource.Success -> {
                        android.widget.Toast.makeText(this@SeniorOfficerCaseApprovedActivity, "Payout processed. Status set to PAID.", android.widget.Toast.LENGTH_LONG).show()
                        binding.btnTriggerPayoutDemo.isEnabled = false
                        binding.btnTriggerPayoutDemo.text = "Payout Completed ✓"
                    }
                    is Resource.Error -> android.widget.Toast.makeText(this@SeniorOfficerCaseApprovedActivity, result.message, android.widget.Toast.LENGTH_LONG).show()
                    Resource.Loading -> Unit
                }
            }
        }

        binding.btnViewCaseHistory.setOnClickListener {
            val intent = Intent(this, SeniorOfficerCaseHistoryActivity::class.java).apply {
                putExtra("CASE_ID", caseId)
            }
            startActivity(intent)
        }

        binding.btnBackToWork.setOnClickListener {
            val intent = Intent(this, SeniorOfficerTasksActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
