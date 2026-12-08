package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerReexaminationRequestedBinding
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils

class SeniorOfficerReexaminationRequestedActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerReexaminationRequestedBinding

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerReexaminationRequestedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnViewRequestStatus.setOnClickListener {
            val intent = Intent(this, SeniorOfficerRequestsActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.btnBackToRequests.setOnClickListener {
            val intent = Intent(this, SeniorOfficerRequestsActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
