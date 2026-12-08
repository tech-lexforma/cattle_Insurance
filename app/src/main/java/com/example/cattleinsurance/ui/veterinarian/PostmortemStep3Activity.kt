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
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils

class PostmortemStep3Activity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvFarmerName: TextView
    private lateinit var tvWorkId: TextView
    private lateinit var btnSaveForLater: View
    private lateinit var btnContinueStep4: Button

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_step3)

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
        btnContinueStep4 = findViewById(R.id.btnContinueStep4)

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
            if (draft.externalExamNotes.isNotBlank()) {
                findViewById<TextView>(R.id.etCarcassCondition)?.text = draft.externalExamNotes
            }
            if (draft.visibleInjuries.isNotBlank()) {
                findViewById<TextView>(R.id.etExternalInjuries)?.text = draft.visibleInjuries
            }
        }
        bindLivePostmortemHeader(workId)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        findViewById<View>(R.id.pm3ProgressVerify).setOnClickListener { navigateToStep(1, PostmortemStep1Activity::class.java) }
        findViewById<View>(R.id.pm3ProgressHistory).setOnClickListener { navigateToStep(2, PostmortemStep2Activity::class.java) }
        findViewById<View>(R.id.pm3ProgressFindings).setOnClickListener { }
        findViewById<View>(R.id.pm3ProgressEvidence).setOnClickListener { navigateToStep(4, PostmortemStep4Activity::class.java) }
        findViewById<View>(R.id.pm3ProgressAssess).setOnClickListener { navigateToStep(5, PostmortemStep5Activity::class.java) }
        findViewById<View>(R.id.pm3ProgressReview).setOnClickListener { navigateToStep(6, PostmortemStep6Activity::class.java) }

        btnSaveForLater.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val carcass = findViewById<TextView>(R.id.etCarcassCondition)?.text?.toString() ?: ""
            val injuries = findViewById<TextView>(R.id.etExternalInjuries)?.text?.toString() ?: ""

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 3
            draft.farmerName = farmerName
            draft.externalExamNotes = carcass
            draft.visibleInjuries = injuries
            draft.save(this)

            Toast.makeText(this, "Postmortem draft saved for $workId (Step 3) ✓", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnContinueStep4.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val carcass = findViewById<TextView>(R.id.etCarcassCondition)?.text?.toString() ?: ""
            val injuries = findViewById<TextView>(R.id.etExternalInjuries)?.text?.toString() ?: ""

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 4
            draft.farmerName = farmerName
            draft.externalExamNotes = carcass
            draft.visibleInjuries = injuries
            draft.save(this)

            val intent = Intent(this, PostmortemStep4Activity::class.java).apply {
                putExtra("WORK_ID", workId)
                putExtra("FARMER_NAME", farmerName)
            }
            startActivity(intent)
        }
    }

    private fun navigateToStep(step: Int, target: Class<out AppCompatActivity>) {
        val workId = tvWorkId.text.toString()
        val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = tvFarmerName.text.toString())
        draft.currentStep = step
        draft.save(this)
        startActivity(Intent(this, target).apply { putExtra("WORK_ID", workId); putExtra("FARMER_NAME", tvFarmerName.text.toString()) })
    }
}
