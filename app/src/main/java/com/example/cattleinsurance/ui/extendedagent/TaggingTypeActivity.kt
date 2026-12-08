package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

class TaggingTypeActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var cardOptionNewTagging: MaterialCardView
    private lateinit var cardOptionReentryTagging: MaterialCardView
    private lateinit var rbNewTagging: RadioButton
    private lateinit var rbReentryTagging: RadioButton

    private lateinit var btnContinueToCattleDetails: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tagging_type)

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
        setupStepperUi()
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
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerSubCode = findViewById(R.id.tvFarmerSubCode)
        tvTaskId = findViewById(R.id.tvTaskId)

        cardOptionNewTagging = findViewById(R.id.cardOptionNewTagging)
        cardOptionReentryTagging = findViewById(R.id.cardOptionReentryTagging)
        rbNewTagging = findViewById(R.id.rbNewTagging)
        rbReentryTagging = findViewById(R.id.rbReentryTagging)

        btnContinueToCattleDetails = findViewById(R.id.btnContinueToCattleDetails)
    }

    private fun setupStepperUi() {
        val stepperView = findViewById<View>(R.id.layoutStepper) ?: return
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(stepperView, 3, "Tagging type")
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        tvFarmerSubCode.text = "${draft.farmerId} • ${draft.farmerCategory}"
        tvTaskId.text = draft.taskId

        updateOptionSelection(draft.taggingType == "NEW_TAGGING")
    }

    private fun updateOptionSelection(isNewTagging: Boolean) {
        if (isNewTagging) {
            draft.taggingType = "NEW_TAGGING"
            rbNewTagging.isChecked = true
            rbReentryTagging.isChecked = false

            cardOptionNewTagging.setCardBackgroundColor(Color.parseColor("#EBF5FB"))
            cardOptionNewTagging.strokeColor = Color.parseColor("#0072BC")

            cardOptionReentryTagging.setCardBackgroundColor(Color.WHITE)
            cardOptionReentryTagging.strokeColor = Color.parseColor("#EFEBE4")
        } else {
            draft.taggingType = "REENTRY_TAGGING"
            rbNewTagging.isChecked = false
            rbReentryTagging.isChecked = true

            cardOptionNewTagging.setCardBackgroundColor(Color.WHITE)
            cardOptionNewTagging.strokeColor = Color.parseColor("#EFEBE4")

            cardOptionReentryTagging.setCardBackgroundColor(Color.parseColor("#EBF5FB"))
            cardOptionReentryTagging.strokeColor = Color.parseColor("#0072BC")
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        cardOptionNewTagging.setOnClickListener {
            updateOptionSelection(true)
        }

        cardOptionReentryTagging.setOnClickListener {
            updateOptionSelection(false)
        }

        btnContinueToCattleDetails.setOnClickListener {
            sessionManager.saveEnrollmentDraft(draft.taskId, Gson().toJson(draft))

            val targetClass = if (draft.taggingType == "NEW_TAGGING") {
                CattleDetailsNewTaggingActivity::class.java
            } else {
                CattleDetailsReentryTaggingActivity::class.java
            }

            lifecycleScope.launch {
                val result = EnrollmentWorkflowSync.complete(draft.taskId, "TAGGING", JsonObject().apply { addProperty("tagging_type", draft.taggingType) })
                if (result is com.example.cattleinsurance.model.Resource.Success) {
                    startActivity(Intent(this@TaggingTypeActivity, targetClass).apply { putExtra("TASK_ID", draft.taskId) })
                }
            }
        }
    }
}
