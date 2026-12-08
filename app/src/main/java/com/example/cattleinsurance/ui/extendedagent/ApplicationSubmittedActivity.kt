package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton

class ApplicationSubmittedActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvSubmittedSubtitle: TextView
    private lateinit var tvSubmittedAppId: TextView

    private lateinit var tvSummaryFarmer: TextView
    private lateinit var tvSummaryBreed: TextView
    private lateinit var tvSummaryEarTag: TextView
    private lateinit var btnDone: MaterialButton

    private lateinit var enrollmentData: EnrollmentData

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_application_submitted)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        enrollmentData = (intent.getSerializableExtra("ENROLLMENT_DATA") as? EnrollmentData) ?: EnrollmentData()

        initializeViews()
        populateData()
        setupListeners()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSubmittedSubtitle = findViewById(R.id.tvSubmittedSubtitle)
        tvSubmittedAppId = findViewById(R.id.tvSubmittedAppId)

        tvSummaryFarmer = findViewById(R.id.tvSummaryFarmer)
        tvSummaryBreed = findViewById(R.id.tvSummaryBreed)
        tvSummaryEarTag = findViewById(R.id.tvSummaryEarTag)
        btnDone = findViewById(R.id.btnDone)
    }

    private fun populateData() {
        tvSubmittedSubtitle.text = "${enrollmentData.farmerName}’s enrollment has been Insured Successfully"
        tvSubmittedAppId.text = enrollmentData.taskId

        tvSummaryFarmer.text = enrollmentData.farmerName
        tvSummaryBreed.text = "${enrollmentData.breed} • ${enrollmentData.gender}"
        tvSummaryEarTag.text = "Ear tag ${enrollmentData.earTagNumber}"
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { navigateToDashboard() }

        btnDone.setOnClickListener {
            SessionManager(this).setTaskEnrollmentCompleted(enrollmentData.taskId, enrollmentData.earTagNumber, true)
            navigateToDashboard()
        }
    }

    private fun navigateToDashboard() {
        val intent = Intent(this, ExtendedAgentDashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        startActivity(intent)
        finish()
    }
}
