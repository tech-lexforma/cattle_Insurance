package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson

class CattleDetailsReentryTaggingActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var btnTypeCow: MaterialButton
    private lateinit var btnTypeBuffalo: MaterialButton
    private lateinit var spBreed: AutoCompleteTextView
    private lateinit var etAgeYears: EditText
    private lateinit var etAgeMonths: EditText

    private lateinit var btnLactating: MaterialButton
    private lateinit var btnDry: MaterialButton
    private lateinit var btnNotCalved: MaterialButton
    private lateinit var etDailyMilkYield: EditText

    private lateinit var etReentryTagNumber: EditText
    private lateinit var btnScanTag: MaterialButton
    private lateinit var tvConfirmedTag: TextView
    private lateinit var tvTaggingDateTime: TextView
    private lateinit var tvTaggingLocation: TextView
    private lateinit var tvGpsCoords: TextView
    private lateinit var tvEditTaggingLocation: TextView

    private lateinit var btnSaveAndContinue: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cattle_details_reentry_tagging)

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

        btnTypeCow = findViewById(R.id.btnTypeCow)
        btnTypeBuffalo = findViewById(R.id.btnTypeBuffalo)
        spBreed = findViewById(R.id.spBreed)
        etAgeYears = findViewById(R.id.etAgeYears)
        etAgeMonths = findViewById(R.id.etAgeMonths)

        btnLactating = findViewById(R.id.btnLactating)
        btnDry = findViewById(R.id.btnDry)
        btnNotCalved = findViewById(R.id.btnNotCalved)
        etDailyMilkYield = findViewById(R.id.etDailyMilkYield)

        etReentryTagNumber = findViewById(R.id.etReentryTagNumber)
        btnScanTag = findViewById(R.id.btnScanTag)
        tvConfirmedTag = findViewById(R.id.tvConfirmedTag)
        tvTaggingDateTime = findViewById(R.id.tvTaggingDateTime)
        tvTaggingLocation = findViewById(R.id.tvTaggingLocation)
        tvGpsCoords = findViewById(R.id.tvGpsCoords)
        tvEditTaggingLocation = findViewById(R.id.tvEditTaggingLocation)

        btnSaveAndContinue = findViewById(R.id.btnSaveAndContinue)
    }

    private fun setupStepperUi() {
        val stepperView = findViewById<View>(R.id.layoutStepper) ?: return
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(stepperView, 4, "Cattle details")
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        tvFarmerSubCode.text = "${draft.farmerId} • ${draft.farmerCategory}"
        tvTaskId.text = draft.taskId

        spBreed.setText(draft.breed, false)
        etAgeYears.setText("${draft.ageYears} yr")
        etAgeMonths.setText("${draft.ageMonths} mo")
        etDailyMilkYield.setText("${draft.dailyMilkYield} litres/day")

        etReentryTagNumber.setText(draft.earTagNumber)
        tvConfirmedTag.text = draft.earTagNumber
        tvTaggingDateTime.text = "${draft.taggingDate} • ${draft.taggingTime}"
        tvTaggingLocation.text = draft.taggingLocation
        tvGpsCoords.text = if (draft.gpsCoordinates.isBlank()) "GPS unavailable" else "GPS: ${draft.gpsCoordinates} • ${draft.locationAccuracy}"

        updateAnimalTypeToggle(draft.animalType == "Cow")
        updateLactationToggle(draft.lactationStatus)
    }

    private fun updateAnimalTypeToggle(isCow: Boolean) {
        if (isCow) {
            draft.animalType = "Cow"
            btnTypeCow.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#EBF5FB"))
            btnTypeCow.setTextColor(Color.parseColor("#0072BC"))
            btnTypeCow.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#0072BC")))

            btnTypeBuffalo.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#EFEBE4"))
            btnTypeBuffalo.setTextColor(Color.parseColor("#8C7365"))
            btnTypeBuffalo.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#D1D5DB")))
        } else {
            draft.animalType = "Buffalo"
            btnTypeBuffalo.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#EBF5FB"))
            btnTypeBuffalo.setTextColor(Color.parseColor("#0072BC"))
            btnTypeBuffalo.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#0072BC")))

            btnTypeCow.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#EFEBE4"))
            btnTypeCow.setTextColor(Color.parseColor("#8C7365"))
            btnTypeCow.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#D1D5DB")))
        }
    }

    private fun updateLactationToggle(status: String) {
        draft.lactationStatus = status

        val btns = listOf(btnLactating to "Lactating", btnDry to "Dry", btnNotCalved to "Not calved")
        btns.forEach { (btn, name) ->
            if (name.equals(status, ignoreCase = true)) {
                btn.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#EBF5FB"))
                btn.setTextColor(Color.parseColor("#0072BC"))
                btn.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#0072BC")))
            } else {
                btn.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#EFEBE4"))
                btn.setTextColor(Color.parseColor("#8C7365"))
                btn.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#D1D5DB")))
            }
        }
    }

    private fun saveDraftFromInputs() {
        draft.breed = spBreed.text.toString()
        draft.earTagNumber = etReentryTagNumber.text.toString().trim()
        draft.dailyMilkYield = etDailyMilkYield.text.toString().replace(" litres/day", "").trim()
        draft.needsCattleDetailsReview = false

        sessionManager.saveEnrollmentDraft(draft.taskId, Gson().toJson(draft))
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }
        tvEditTaggingLocation.setOnClickListener {
            val input = EditText(this).apply { setText(draft.taggingLocation); setSelection(text.length) }
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Correct location")
                .setMessage("GPS coordinates remain recorded; update the readable address only if needed.")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    input.text.toString().trim().takeIf { it.isNotBlank() }?.let {
                        draft.taggingLocation = it
                        tvTaggingLocation.text = it
                        saveDraftFromInputs()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        btnTypeCow.setOnClickListener { updateAnimalTypeToggle(true) }
        btnTypeBuffalo.setOnClickListener { updateAnimalTypeToggle(false) }

        btnLactating.setOnClickListener { updateLactationToggle("Lactating") }
        btnDry.setOnClickListener { updateLactationToggle("Dry") }
        btnNotCalved.setOnClickListener { updateLactationToggle("Not calved") }

        btnScanTag.setOnClickListener {
            Toast.makeText(this, "Use the camera scanner from the task screen or enter the existing ear tag.", Toast.LENGTH_LONG).show()
        }

        btnSaveAndContinue.setOnClickListener {
            saveDraftFromInputs()
            val intent = Intent(this, ReviewAnimalTagActivity::class.java).apply {
                putExtra("TASK_ID", draft.taskId)
            }
            startActivity(intent)
        }
    }
}
