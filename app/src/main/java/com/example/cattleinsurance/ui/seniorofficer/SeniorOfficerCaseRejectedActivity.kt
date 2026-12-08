package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerCaseRejectedBinding
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils

class SeniorOfficerCaseRejectedActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerCaseRejectedBinding
    private var caseId: String = "CASE-24521"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerCaseRejectedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)

        intent.getStringExtra("CASE_ID")?.let { caseId = it }

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnViewDecisionHistory.setOnClickListener {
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
