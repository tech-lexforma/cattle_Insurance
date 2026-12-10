package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.DateTimeUtils
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class PostmortemStep2Activity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvFarmerName: TextView
    private lateinit var tvWorkId: TextView
    private lateinit var btnSaveForLater: View
    private lateinit var btnContinueStep3: Button

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_step2)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvWorkId = findViewById(R.id.tvWorkId)
        btnSaveForLater = findViewById(R.id.btnSaveForLater)
        btnContinueStep3 = findViewById(R.id.btnContinueStep3)

        val workId = intent.getStringExtra("WORK_ID")
        if (workId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work ID missing. Please select a valid task from your queue."
            )
            return
        }

        val farmerName = intent.getStringExtra("FARMER_NAME").orEmpty().ifBlank { "Farmer details unavailable" }

        tvWorkId.text = workId
        tvFarmerName.text = farmerName

        val draft = PostmortemDraft.load(this, workId)
        if (draft != null) {
            tvFarmerName.text = draft.farmerName.ifBlank { farmerName }
            if (draft.incidentDate.isNotBlank()) {
                findViewById<TextView>(R.id.etReportedDeathDateTime)?.text = draft.incidentDate
            }
            if (draft.symptomsObserved.isNotBlank()) {
                findViewById<TextView>(R.id.etLastSeenAlive)?.text = draft.symptomsObserved
            }
        }
        loadReportedDeathHistory(workId)
        bindLivePostmortemHeader(workId)
    }

    /** Populate immutable claim facts from the live record, never XML sample text. */
    private fun loadReportedDeathHistory(workId: String) {
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().case(workId)) {
                is Resource.Success -> {
                    val claim = result.data
                    tvFarmerName.text = claim.farmerName.orEmpty().ifBlank { tvFarmerName.text.toString() }
                    val reporter = claim.farmerName.orEmpty().ifBlank { "Owner" }
                    findViewById<android.widget.EditText>(R.id.etReportedDeathDateTime).apply {
                        setText(DateTimeUtils.formatToIst(claim.createdAt))
                        isEnabled = false
                    }
                    findViewById<android.widget.EditText>(R.id.etReportedBy).apply {
                        setText("$reporter (Owner)")
                        isEnabled = false
                    }
                    // This view belongs to the activity, not the EditText above.
                    // Looking it up inside EditText.apply() searches only that child
                    // view and caused a null-pointer crash while opening step 2.
                    findViewById<TextView>(R.id.tvHistorySource)?.text =
                        "History recorded from $reporter and distinguished from my examination findings."
                    // The claim contract does not yet provide a separate
                    // last-seen-alive timestamp. Do not invent one for a demo.
                    val lastSeen = findViewById<android.widget.EditText>(R.id.etLastSeenAlive)
                    if (lastSeen.text.toString().startsWith("17 Sep 2026")) {
                        lastSeen.setText("Not recorded")
                    }
                }
                else -> Unit // saved draft remains usable if offline
            }
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        btnSaveForLater.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val reportedDate = findViewById<TextView>(R.id.etReportedDeathDateTime)?.text?.toString() ?: ""
            val lastSeen = findViewById<TextView>(R.id.etLastSeenAlive)?.text?.toString() ?: ""

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 2
            draft.farmerName = farmerName
            draft.incidentDate = reportedDate
            draft.symptomsObserved = lastSeen.takeUnless { it == "Not recorded" }.orEmpty()
            draft.save(this)

            Toast.makeText(this, "Postmortem draft saved for $workId (Step 2) ✓", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnContinueStep3.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val reportedDate = findViewById<TextView>(R.id.etReportedDeathDateTime)?.text?.toString() ?: ""
            val lastSeen = findViewById<TextView>(R.id.etLastSeenAlive)?.text?.toString() ?: ""

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 3
            draft.farmerName = farmerName
            draft.incidentDate = reportedDate
            draft.symptomsObserved = lastSeen.takeUnless { it == "Not recorded" }.orEmpty()
            draft.save(this)

            val intent = Intent(this, PostmortemStep3Activity::class.java).apply {
                putExtra("WORK_ID", workId)
                putExtra("FARMER_NAME", farmerName)
            }
            startActivity(intent)
        }
    }
}
