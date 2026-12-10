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
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.DateTimeUtils
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import kotlinx.coroutines.launch
import java.util.Date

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
        loadLiveCase()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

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

    private fun loadLiveCase() = lifecycleScope.launch {
        // A settlement/payment is a separate insurer operation. Never present a
        // fake payout or delivery confirmation on an approval record.
        binding.btnTriggerPayoutDemo.visibility = android.view.View.GONE
        binding.cardFarmerNotification.visibility = android.view.View.GONE
        when (val result = ServiceLocator.getWorkflowRepository().case(caseId)) {
            is Resource.Success -> {
                val case = result.data
                val farmer = case.farmerName?.takeIf { it.isNotBlank() } ?: "Farmer"
                val tag = case.animalTagNumber?.takeIf { it.isNotBlank() } ?: "Not recorded"
                binding.tvNotificationSub.text = "$farmer can see the approved claim status in the Farmer app after refresh."
                binding.tvCaseTitle.text = "${case.caseNumber} · $farmer"
                binding.tvCaseSub.text = "${case.requestPurpose.toReadableClaimType()} • Ear tag $tag"
                binding.tvCampName.text = case.farmerVillageName ?: "Not recorded"
                binding.tvSocietyName.text = case.farmerMpcsName ?: "Not recorded"
                binding.tvDecisionOutcome.text = case.status.toReadableStatus()
                val approvedAmount = intent.getDoubleExtra("APPROVED_AMOUNT", Double.NaN)
                binding.tvApprovedAmount.text = if (approvedAmount.isFinite() && approvedAmount > 0) {
                    String.format(java.util.Locale.ENGLISH, "₹%,.0f", approvedAmount)
                } else {
                    "Recorded in claim"
                }
                val officer = SessionManager(this@SeniorOfficerCaseApprovedActivity).getFullName()
                    ?.takeIf { it.isNotBlank() } ?: "Senior Officer"
                binding.tvDecidedBy.text = "$officer • Senior Officer"
                val decisionAt = intent.getLongExtra("DECIDED_AT", 0L)
                binding.tvDateTime.text = if (decisionAt > 0L) {
                    DateTimeUtils.formatDateTimeIst(Date(decisionAt))
                } else "Recorded in live workflow"
                binding.tvNotifyDate.text = binding.tvDateTime.text
                binding.tvFinalRemarks.text = intent.getStringExtra("FINAL_REMARKS")
                    ?.takeIf { it.isNotBlank() }
                    ?: "Approved after review of the veterinary report and supporting evidence."
            }
            is Resource.Error -> android.widget.Toast.makeText(this@SeniorOfficerCaseApprovedActivity, result.message, android.widget.Toast.LENGTH_LONG).show()
            Resource.Loading -> Unit
        }
    }
}

private fun String?.toReadableClaimType(): String = when (this?.lowercase()) {
    "death_postmortem_claim" -> "Death / postmortem claim"
    else -> "Insurance claim"
}

private fun String.toReadableStatus(): String = when (uppercase()) {
    "CLAIM_APPROVED" -> "Approved"
    "CLAIM_PAID" -> "Paid"
    else -> replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
}
