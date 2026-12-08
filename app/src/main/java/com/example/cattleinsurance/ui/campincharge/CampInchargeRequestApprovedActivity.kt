package com.example.cattleinsurance.ui.campincharge

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils

class CampInchargeRequestApprovedActivity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvApprovedPill: TextView
    private lateinit var tvApprovedMessage: TextView
    private lateinit var tvWorkId: TextView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvCattleTag: TextView
    private lateinit var btnBackToRequests: Button

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camp_incharge_request_approved)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateData()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvApprovedPill = findViewById(R.id.tvApprovedPill)
        tvApprovedMessage = findViewById(R.id.tvApprovedMessage)
        tvWorkId = findViewById(R.id.tvWorkId)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvCattleTag = findViewById(R.id.tvCattleTag)
        btnBackToRequests = findViewById(R.id.btnBackToRequests)
    }

    private fun populateData() {
        val workCode = intent.getStringExtra("WORK_CODE")
        if (workCode.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work Code missing. Please select a valid task."
            )
            return
        }
        val farmerName = intent.getStringExtra("FARMER_NAME") ?: "Farmer"
        val cattleTag = intent.getStringExtra("CATTLE_TAG") ?: "Not recorded"
        val requestedBy = intent.getStringExtra("REQUESTED_BY") ?: "Assigned veterinarian"
        val reqId = intent.getStringExtra("REQUEST_ID") ?: workCode
        val title = intent.getStringExtra("RESULT_TITLE") ?: "Postmortem report approved"

        tvApprovedPill.text = "✓ $title"
        tvApprovedMessage.text = if (title.contains("edit", true)) "$requestedBy can now update the approved sections and resubmit the report." else "The report has moved to the next approval stage."
        tvWorkId.text = workCode
        tvFarmerName.text = farmerName
        tvCattleTag.text = cattleTag
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        btnBackToRequests.setOnClickListener {
            val intent = Intent(this, CampInchargeRequestsActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}
