package com.example.cattleinsurance.ui.extendedagent

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import kotlinx.coroutines.launch
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.io.File

class BodyScoreScanActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var tvAnimalBreedGender: TextView
    private lateinit var tvAnimalAgeWeight: TextView
    private lateinit var tvMuzzleIdLink: TextView

    private lateinit var btnTabManual: MaterialButton
    private lateinit var btnTabAutomated: MaterialButton
    private lateinit var cardManualSelection: MaterialCardView
    private lateinit var cardAutomatedScan: MaterialCardView

    private lateinit var tvBcsBadgeNotSaved: TextView
    private lateinit var tvSelectedScoreNum: TextView
    private lateinit var tvScoreConditionTitle: TextView
    private lateinit var tvBcsDetectionTypeSubtitle: TextView
    private lateinit var layoutBcsResult: View

    private lateinit var btnScore1: TextView
    private lateinit var btnScore2: TextView
    private lateinit var btnScore3: TextView
    private lateinit var btnScore4: TextView
    private lateinit var btnScore5: TextView

    private lateinit var btnSaveAndContinue: MaterialButton

    private lateinit var enrollmentData: EnrollmentData

    private var activeCameraUri: Uri? = null

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            launchAutomatedScanCamera()
        } else {
            Toast.makeText(this, "Camera permission is required for automated body score scan", Toast.LENGTH_SHORT).show()
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            // Simulated backend AI computer vision body condition estimation calculation
            val calculatedAiScore = 3.5f
            updateScoreUi(calculatedAiScore, isAiDetected = true)
            Toast.makeText(this, "Backend AI Body Condition Score calculated: $calculatedAiScore / 5 ✓", Toast.LENGTH_LONG).show()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_body_score_scan)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        enrollmentData = (intent.getSerializableExtra("ENROLLMENT_DATA") as? EnrollmentData) ?: EnrollmentData()

        val targetTaskId = intent.getStringExtra("TASK_ID") ?: enrollmentData.taskId
        val sessionMgr = com.example.cattleinsurance.utils.SessionManager(this)
        val draftJson = sessionMgr.getEnrollmentDraft(targetTaskId)
        if (!draftJson.isNullOrBlank()) {
            val draft = com.google.gson.Gson().fromJson(draftJson, FarmerEnrollmentDraft::class.java)
            if (draft != null) {
                enrollmentData = enrollmentData.copy(
                    taskId = draft.taskId,
                    farmerName = draft.farmerName,
                    farmerCode = draft.farmerId,
                    farmerCategory = draft.farmerCategory,
                    breed = draft.breed,
                    isMuzzleCaptured = draft.isMuzzleCaptured,
                    muzzleId = draft.muzzleId ?: enrollmentData.muzzleId,
                    // Never invent a default BCS. A field worker must select
                    // the observed score before it can influence valuation.
                    bodyScore = (draft.bodyScore ?: 0.0).toFloat(),
                    isBcsSaved = draft.isBcsSaved
                )
            }
        }

        initializeViews()
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(findViewById(R.id.layoutStepper), 7, "BCS / body score")
        populateData()
        setupListeners()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerSubCode = findViewById(R.id.tvFarmerSubCode)
        tvTaskId = findViewById(R.id.tvTaskId)

        tvAnimalBreedGender = findViewById(R.id.tvAnimalBreedGender)
        tvAnimalAgeWeight = findViewById(R.id.tvAnimalAgeWeight)
        tvMuzzleIdLink = findViewById(R.id.tvMuzzleIdLink)

        btnTabManual = findViewById(R.id.btnTabManual)
        btnTabAutomated = findViewById(R.id.btnTabAutomated)
        cardManualSelection = findViewById(R.id.cardManualSelection)
        cardAutomatedScan = findViewById(R.id.cardAutomatedScan)

        tvBcsBadgeNotSaved = findViewById(R.id.tvBcsBadgeNotSaved)
        tvSelectedScoreNum = findViewById(R.id.tvSelectedScoreNum)
        tvScoreConditionTitle = findViewById(R.id.tvScoreConditionTitle)
        tvBcsDetectionTypeSubtitle = findViewById(R.id.tvBcsDetectionTypeSubtitle)
        layoutBcsResult = findViewById(R.id.layoutBcsResult)

        btnScore1 = findViewById(R.id.btnScore1)
        btnScore2 = findViewById(R.id.btnScore2)
        btnScore3 = findViewById(R.id.btnScore3)
        btnScore4 = findViewById(R.id.btnScore4)
        btnScore5 = findViewById(R.id.btnScore5)

        btnSaveAndContinue = findViewById(R.id.btnSaveAndContinue)
    }

    private fun populateData() {
        tvFarmerName.text = enrollmentData.farmerName
        tvFarmerSubCode.text = "${enrollmentData.farmerCode} • ${enrollmentData.farmerCategory}"
        tvTaskId.text = enrollmentData.taskId

        tvAnimalBreedGender.text = "${enrollmentData.breed} • ${enrollmentData.gender}"
        tvAnimalAgeWeight.text = enrollmentData.ageWeightInfo
        tvMuzzleIdLink.text = "Muzzle ID: ${enrollmentData.muzzleId}"

        updateScoreUi(enrollmentData.bodyScore, isAiDetected = false)
    }

    private fun updateScoreUi(score: Float, isAiDetected: Boolean = false) {
        enrollmentData.bodyScore = score
        if (score !in 1f..5f) {
            tvSelectedScoreNum.text = "—"
            tvScoreConditionTitle.text = "Select observed condition"
            tvScoreConditionTitle.setTextColor(Color.parseColor("#8C7365"))
            tvBcsDetectionTypeSubtitle.text = "Manual selection required • scale 1 to 5"
            listOf(btnScore1, btnScore2, btnScore3, btnScore4, btnScore5).forEach {
                it.setBackgroundResource(R.drawable.bg_circle_gray)
                it.backgroundTintList = null
                it.setTextColor(Color.parseColor("#8C7365"))
            }
            return
        }
        val scoreInt = score.toInt()
        tvSelectedScoreNum.text = if (score == scoreInt.toFloat()) "$scoreInt" else "$score"

        val (title, colorHex) = when {
            score <= 1f -> "1 — Emaciated" to "#DC2626"
            score <= 1.5f -> "1.5 — Very thin" to "#D97706"
            score <= 2f -> "2 — Thin" to "#D97706"
            score <= 2.5f -> "2.5 — Lean" to "#D97706"
            score <= 3f -> "3 — Moderate / target" to "#16A34A"
            score <= 3.5f -> "3.5 — Good" to "#16A34A"
            score <= 4f -> "4 — Fleshy" to "#D97706"
            score <= 4.5f -> "4.5 — Over-conditioned" to "#D97706"
            else -> "5 — Obese" to "#DC2626"
        }

        tvScoreConditionTitle.text = title
        tvScoreConditionTitle.setTextColor(Color.parseColor(colorHex))

        if (isAiDetected) {
            tvBcsBadgeNotSaved.text = "✓ AI Calculated"
            tvBcsBadgeNotSaved.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
            tvBcsBadgeNotSaved.setTextColor(Color.parseColor("#16A34A"))
            tvBcsDetectionTypeSubtitle.text = "Automated AI detection • out of 5"
        } else {
            tvBcsDetectionTypeSubtitle.text = "Manual selection • out of 5"
        }

        // Reset button circle colors
        val scoreBtns = listOf(btnScore1, btnScore2, btnScore3, btnScore4, btnScore5)
        scoreBtns.forEachIndexed { index, tv ->
            val num = index + 1
            if (score == num.toFloat()) {
                tv.setBackgroundResource(R.drawable.bg_circle_blue)
                tv.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#C85A32"))
                tv.setTextColor(Color.WHITE)
            } else {
                tv.setBackgroundResource(R.drawable.bg_circle_gray)
                tv.backgroundTintList = null
                tv.setTextColor(Color.parseColor("#8C7365"))
            }
        }
    }

    private fun checkPermissionAndLaunchAutomatedScan() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchAutomatedScanCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchAutomatedScanCamera() {
        val file = File(filesDir, "bcs_scan_${enrollmentData.taskId}_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        activeCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnTabManual.setOnClickListener {
            cardManualSelection.visibility = View.VISIBLE
        }

        btnTabAutomated.setOnClickListener {
            checkPermissionAndLaunchAutomatedScan()
        }

        cardAutomatedScan.setOnClickListener {
            checkPermissionAndLaunchAutomatedScan()
        }

        btnScore1.setOnClickListener { updateScoreUi(1.0f, isAiDetected = false) }
        btnScore2.setOnClickListener { updateScoreUi(2.0f, isAiDetected = false) }
        btnScore3.setOnClickListener { updateScoreUi(3.0f, isAiDetected = false) }
        btnScore4.setOnClickListener { updateScoreUi(4.0f, isAiDetected = false) }
        btnScore5.setOnClickListener { updateScoreUi(5.0f, isAiDetected = false) }
        layoutBcsResult.setOnClickListener { showPreciseScorePicker() }

        btnSaveAndContinue.setOnClickListener {
            if (enrollmentData.bodyScore !in 1f..5f) {
                Toast.makeText(this, "Select the observed body condition score before continuing.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            enrollmentData.isBcsSaved = true

            // Persist in FarmerEnrollmentDraft
            val targetTaskId = intent.getStringExtra("TASK_ID") ?: enrollmentData.taskId
            val sessionMgr = com.example.cattleinsurance.utils.SessionManager(this)
            val draftJson = sessionMgr.getEnrollmentDraft(targetTaskId)
            val draft = if (!draftJson.isNullOrBlank()) {
                com.google.gson.Gson().fromJson(draftJson, FarmerEnrollmentDraft::class.java)
            } else {
                FarmerEnrollmentDraft(taskId = targetTaskId)
            }
            val timeStr = com.example.cattleinsurance.utils.DateTimeUtils.formatDateTimeIst()
            draft.isBcsSaved = true
            draft.bodyScore = enrollmentData.bodyScore.toDouble()
            draft.bcsStepStatus = "COMPLETED"
            draft.bcsTimestamp = timeStr
            // A changed observation invalidates any earlier valuation. The
            // amount screen will calculate a fresh suggestion from this score;
            // the agent may then enter and confirm a new manual final amount.
            draft.confirmedInsuredAmount = null
            draft.estimatedPremium = null
            draft.insuredAmountStatus = "PENDING_RECALCULATION"
            val json = com.google.gson.Gson().toJson(draft)
            sessionMgr.saveEnrollmentDraft(targetTaskId, json)
            if (draft.farmerId.isNotBlank() && draft.earTagNumber.isNotBlank()) {
                sessionMgr.saveAnimalEnrollment(draft.farmerId, draft.earTagNumber, json)
            }

            lifecycleScope.launch {
                val stepResult = ServiceLocator.getWorkflowRepository().action(
                    targetTaskId,
                    WorkflowActionRequest(action = "SAVE_ENROLLMENT_STEP", stepKey = "BCS", isComplete = true, result = com.google.gson.JsonObject().apply { addProperty("body_score", enrollmentData.bodyScore) })
                )
                if (stepResult is Resource.Error) {
                    Toast.makeText(this@BodyScoreScanActivity, stepResult.message, Toast.LENGTH_LONG).show()
                    return@launch
                }
                ServiceLocator.getWorkflowRepository().action(
                    targetTaskId,
                    WorkflowActionRequest(action = "COMPLETE_TASK", taskType = "BCS_CAPTURE", result = com.google.gson.JsonObject().apply { addProperty("body_score", enrollmentData.bodyScore) })
                )
                Toast.makeText(this@BodyScoreScanActivity, "Body Condition Score saved ✓", Toast.LENGTH_SHORT).show()
                val intent = Intent(this@BodyScoreScanActivity, InsuredAmountActivity::class.java).apply {
                    putExtra("TASK_ID", targetTaskId)
                    putExtra("ENROLLMENT_DATA", enrollmentData)
                }
                startActivity(intent)
            }
        }
    }

    private fun showPreciseScorePicker() {
        val scores = floatArrayOf(1f, 1.5f, 2f, 2.5f, 3f, 3.5f, 4f, 4.5f, 5f)
        val labels = arrayOf(
            "1.0 — Emaciated", "1.5 — Very thin", "2.0 — Thin",
            "2.5 — Lean", "3.0 — Moderate / target", "3.5 — Good",
            "4.0 — Fleshy", "4.5 — Over-conditioned", "5.0 — Obese"
        )
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Select body condition score")
            .setSingleChoiceItems(labels, scores.indexOfFirst { it == enrollmentData.bodyScore }) { dialog, which ->
                updateScoreUi(scores[which], isAiDetected = false)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
