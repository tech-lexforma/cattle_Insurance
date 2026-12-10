package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.bumptech.glide.Glide
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson

class TagActivatedActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvSyncBadge: TextView

    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var tvActivatedTimestamp: TextView
    private lateinit var tvActivatedDesc: TextView

    private lateinit var tvAnimalBreedGender: TextView
    private lateinit var tvAnimalAgeLactationWeight: TextView
    private lateinit var tvHealthBadge: TextView
    private lateinit var tvMilkYieldText: TextView
    private lateinit var ivAnimalThumb: ImageView

    private lateinit var tvConfirmedTagNumber: TextView
    private lateinit var tvActivationSavedPill: TextView

    private lateinit var btnViewRecord: MaterialButton
    private lateinit var btnContinueToDocuments: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tag_activated)

        sessionManager = SessionManager(this)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        val taskId = intent.getStringExtra("TASK_ID")
        if (taskId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Task ID missing. Please select a valid task from your queue."
            )
            return
        }
        loadDraft(taskId)

        initializeViews()
        populateData()
        setupListeners()
    }

    private fun loadDraft(taskId: String) {
        val json = sessionManager.getEnrollmentDraft(taskId)
        draft = if (!json.isNullOrEmpty()) {
            try {
                Gson().fromJson(json, FarmerEnrollmentDraft::class.java)
            } catch (e: Exception) {
                FarmerEnrollmentDraft(taskId = taskId)
            }
        } else {
            FarmerEnrollmentDraft(taskId = taskId)
        }
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSyncBadge = findViewById(R.id.tvSyncBadge)

        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerSubCode = findViewById(R.id.tvFarmerSubCode)
        tvTaskId = findViewById(R.id.tvTaskId)

        tvActivatedTimestamp = findViewById(R.id.tvActivatedTimestamp)
        tvActivatedDesc = findViewById(R.id.tvActivatedDesc)

        tvAnimalBreedGender = findViewById(R.id.tvAnimalBreedGender)
        tvAnimalAgeLactationWeight = findViewById(R.id.tvAnimalAgeLactationWeight)
        tvHealthBadge = findViewById(R.id.tvHealthBadge)
        tvMilkYieldText = findViewById(R.id.tvMilkYieldText)
        ivAnimalThumb = findViewById(R.id.ivAnimalThumb)

        tvConfirmedTagNumber = findViewById(R.id.tvConfirmedTagNumber)
        tvActivationSavedPill = findViewById(R.id.tvActivationSavedPill)

        btnViewRecord = findViewById(R.id.btnViewRecord)
        btnContinueToDocuments = findViewById(R.id.btnContinueToDocuments)
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        tvFarmerSubCode.text = "${draft.farmerId} • ${draft.farmerCategory}"
        tvTaskId.text = draft.taskId

        tvSyncBadge.text = "✓ ${draft.syncStatus}"
        tvActivatedTimestamp.text = "ACTIVATED • ${draft.activatedTimestamp}"
        tvActivatedDesc.text = "${draft.earTagNumber} is now linked to this ${draft.breed} and ready to use."

        tvAnimalBreedGender.text = "${draft.breed} • ${draft.sex}"
        tvAnimalAgeLactationWeight.text = "${draft.ageYears} yr ${draft.ageMonths} mo • ${draft.lactationStatus} • ${draft.weightKg} kg"
        tvHealthBadge.text = draft.healthStatus
        tvMilkYieldText.text = "${draft.dailyMilkYield} litres/day"
        if (!draft.photoCowFrontUri.isNullOrBlank()) {
            Glide.with(this).load(Uri.parse(draft.photoCowFrontUri)).into(ivAnimalThumb)
        }

        tvConfirmedTagNumber.text = draft.earTagNumber
        tvActivationSavedPill.text = "Activation saved to ${draft.farmerName}'s animal record."
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnViewRecord.setOnClickListener {
            val intent = Intent(this, ExtendedAgentTaskDetailActivity::class.java).apply {
                putExtra("TASK_ID", draft.taskId)
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
        }

        btnContinueToDocuments.setOnClickListener {
            val intent = Intent(this, draft.getFirstIncompleteStepClass()).apply {
                putExtra("TASK_ID", draft.taskId)
            }
            startActivity(intent)
        }
    }
}
