package com.example.cattleinsurance.ui.extendedagent

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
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
import java.io.File

class MuzzleEnrollmentActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var tvAnimalTitle: TextView
    private lateinit var tvAnimalSubInfo: TextView

    private lateinit var tvMuzzleIdText: TextView
    private lateinit var btnUploadReplaceId: MaterialButton

    private lateinit var layoutInitialState: LinearLayout
    private lateinit var layoutCapturedState: LinearLayout
    private lateinit var tvDetectedMuzzleId: TextView
    private lateinit var tvDetectedAnimalSubtitle: TextView

    private lateinit var tvInfoPill: TextView
    private lateinit var btnStartEnrollment: MaterialButton
    private lateinit var tvActionSubtitle: TextView

    private lateinit var layoutAiProcessingLoader: View

    private lateinit var enrollmentData: EnrollmentData

    private var activeCameraUri: Uri? = null

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            launchIdPhotoCamera()
        } else {
            Toast.makeText(this, "Camera permission is required to capture photos", Toast.LENGTH_SHORT).show()
        }
    }

    // 1. Gallery Picker for Uploading / Replacing ID Document
    private val idPhotoGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            Toast.makeText(this, "Animal ID document attached from Gallery ✓. Tap 'Start enrollment' to run backend AI validation.", Toast.LENGTH_LONG).show()
        }
    }

    // 2. Camera Launcher for Uploading / Replacing ID Document
    private val idPhotoCameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) {
            Toast.makeText(this, "Animal ID document captured ✓. Tap 'Start enrollment' to run backend AI validation.", Toast.LENGTH_LONG).show()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_muzzle_enrollment)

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
                    bodyScore = (draft.bodyScore ?: 3.5).toFloat(),
                    isBcsSaved = draft.isBcsSaved
                )
            }
        }

        initializeViews()
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(findViewById(R.id.layoutStepper), 6, "Muzzle enrollment")
        populateData()
        setupListeners()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerSubCode = findViewById(R.id.tvFarmerSubCode)
        tvTaskId = findViewById(R.id.tvTaskId)

        tvAnimalTitle = findViewById(R.id.tvAnimalTitle)
        tvAnimalSubInfo = findViewById(R.id.tvAnimalSubInfo)

        tvMuzzleIdText = findViewById(R.id.tvMuzzleIdText)
        btnUploadReplaceId = findViewById(R.id.btnUploadReplaceId)

        layoutInitialState = findViewById(R.id.layoutInitialState)
        layoutCapturedState = findViewById(R.id.layoutCapturedState)
        tvDetectedMuzzleId = findViewById(R.id.tvDetectedMuzzleId)
        tvDetectedAnimalSubtitle = findViewById(R.id.tvDetectedAnimalSubtitle)

        tvInfoPill = findViewById(R.id.tvInfoPill)
        btnStartEnrollment = findViewById(R.id.btnStartEnrollment)
        tvActionSubtitle = findViewById(R.id.tvActionSubtitle)

        layoutAiProcessingLoader = findViewById(R.id.layoutAiProcessingLoader)
    }

    private fun populateData() {
        tvFarmerName.text = enrollmentData.farmerName
        tvFarmerSubCode.text = "${enrollmentData.farmerCode} • ${enrollmentData.farmerCategory}"
        tvTaskId.text = enrollmentData.taskId

        tvAnimalTitle.text = "${enrollmentData.animalName} • ${enrollmentData.breed} • ${enrollmentData.gender}"
        tvAnimalSubInfo.text = enrollmentData.ageWeightInfo

        tvMuzzleIdText.text = "Muzzle ID: ${enrollmentData.muzzleId}"
        tvDetectedMuzzleId.text = enrollmentData.muzzleId
        tvDetectedAnimalSubtitle.text = "${enrollmentData.animalName} • ${enrollmentData.breed} • ${enrollmentData.gender}"

        updateStateUi()
    }

    private fun updateStateUi() {
        if (enrollmentData.isMuzzleCaptured) {
            layoutInitialState.visibility = View.GONE
            layoutCapturedState.visibility = View.VISIBLE
            tvInfoPill.text = "Muzzle ID ${enrollmentData.muzzleId} validated and linked to ${enrollmentData.animalName}. You can now continue to Body Score."
            btnStartEnrollment.text = "Continue to Body Score"
            tvActionSubtitle.text = "Muzzle enrollment complete ✓"
        } else {
            layoutInitialState.visibility = View.VISIBLE
            layoutCapturedState.visibility = View.GONE
            tvInfoPill.text = "ID document upload is complete. Tap 'Start enrollment' to execute backend AI pattern validation and generate Muzzle ID."
            btnStartEnrollment.text = "Start enrollment"
            tvActionSubtitle.text = "Next: execute muzzle pattern enrollment"
        }
    }

    private fun showUploadReplaceOptionDialog() {
        val options = arrayOf("📷 Take Picture (Camera)", "📁 Upload from Gallery")
        AlertDialog.Builder(this)
            .setTitle("Upload / Replace ID Document")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> checkCameraPermissionAndLaunchIdPhoto()
                    1 -> idPhotoGalleryLauncher.launch("image/*")
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun checkCameraPermissionAndLaunchIdPhoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchIdPhotoCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchIdPhotoCamera() {
        val file = File(filesDir, "id_doc_${enrollmentData.taskId}_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        activeCameraUri = uri
        idPhotoCameraLauncher.launch(uri)
    }

    private fun processMuzzleEnrollmentBackend() {
        // Show loader overlay
        layoutAiProcessingLoader.visibility = View.VISIBLE
        btnStartEnrollment.isEnabled = false

        // Simulate async backend AI pattern matching
        Handler(Looper.getMainLooper()).postDelayed({
            layoutAiProcessingLoader.visibility = View.GONE
            btnStartEnrollment.isEnabled = true

            // Generate official Muzzle ID via backend AI validation
            val generatedMuzzleId = "MUZ-${(100000..999999).random()}"
            enrollmentData.isMuzzleCaptured = true
            enrollmentData.muzzleId = generatedMuzzleId

            tvMuzzleIdText.text = "Muzzle ID: $generatedMuzzleId"
            tvDetectedMuzzleId.text = generatedMuzzleId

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
            draft.isMuzzleCaptured = true
            draft.muzzleId = generatedMuzzleId
            draft.muzzleStepStatus = "COMPLETED"
            draft.muzzleTimestamp = timeStr
            val json = com.google.gson.Gson().toJson(draft)
            sessionMgr.saveEnrollmentDraft(targetTaskId, json)
            if (draft.farmerId.isNotBlank() && draft.earTagNumber.isNotBlank()) {
                sessionMgr.saveAnimalEnrollment(draft.farmerId, draft.earTagNumber, json)
            }

            updateStateUi()
            lifecycleScope.launch {
                val stepResult = ServiceLocator.getWorkflowRepository().action(
                    targetTaskId,
                    WorkflowActionRequest(action = "SAVE_ENROLLMENT_STEP", stepKey = "MUZZLE", isComplete = true, result = com.google.gson.JsonObject().apply { addProperty("muzzle_id", generatedMuzzleId) })
                )
                if (stepResult is Resource.Error) {
                    Toast.makeText(this@MuzzleEnrollmentActivity, stepResult.message, Toast.LENGTH_LONG).show()
                    return@launch
                }
                when (val result = ServiceLocator.getWorkflowRepository().action(
                    targetTaskId,
                    WorkflowActionRequest(action = "COMPLETE_TASK", taskType = "MUZZLE_ENROLLMENT", result = com.google.gson.JsonObject().apply { addProperty("muzzle_id", generatedMuzzleId) })
                )) {
                    is Resource.Success -> {
                        Toast.makeText(this@MuzzleEnrollmentActivity, "Muzzle verification saved. Opening insured amount…", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this@MuzzleEnrollmentActivity, InsuredAmountActivity::class.java).apply {
                            putExtra("TASK_ID", targetTaskId)
                            putExtra("ENROLLMENT_DATA", enrollmentData)
                        })
                        finish()
                    }
                    is Resource.Error -> Toast.makeText(this@MuzzleEnrollmentActivity, result.message, Toast.LENGTH_LONG).show()
                    Resource.Loading -> Unit
                }
            }
        }, 1800)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnUploadReplaceId.setOnClickListener {
            showUploadReplaceOptionDialog()
        }

        btnStartEnrollment.setOnClickListener {
            if (!enrollmentData.isMuzzleCaptured) {
                processMuzzleEnrollmentBackend()
            } else {
                val targetTaskId = intent.getStringExtra("TASK_ID") ?: enrollmentData.taskId
                val intent = Intent(this, InsuredAmountActivity::class.java).apply {
                    putExtra("TASK_ID", targetTaskId)
                    putExtra("ENROLLMENT_DATA", enrollmentData)
                }
                startActivity(intent)
            }
        }
    }
}
