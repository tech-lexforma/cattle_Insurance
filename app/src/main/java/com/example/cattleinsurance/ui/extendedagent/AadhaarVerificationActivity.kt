package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.core.content.FileProvider
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.imageview.ShapeableImageView
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import java.io.File

class AadhaarVerificationActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var btnScanAadhaarQr: MaterialButton
    private lateinit var etAadhaarNumber: EditText

    private lateinit var cardAadhaarFront: MaterialCardView
    private lateinit var ivAadhaarFrontPreview: ShapeableImageView
    private lateinit var tvAadhaarFrontStatus: TextView
    private lateinit var btnCaptureFrontCamera: MaterialButton
    private lateinit var btnRemoveFrontPhoto: TextView

    private lateinit var cardAadhaarBack: MaterialCardView
    private lateinit var ivAadhaarBackPreview: ShapeableImageView
    private lateinit var tvAadhaarBackStatus: TextView
    private lateinit var btnCaptureBackCamera: MaterialButton
    private lateinit var btnRemoveBackPhoto: TextView

    private lateinit var cbConsent: CheckBox

    private lateinit var btnSaveProgress: MaterialButton
    private lateinit var btnContinueToBankDetail: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    private var activeFrontImageFile: File? = null
    private var activeFrontImageUri: Uri? = null

    private var activeBackImageFile: File? = null
    private var activeBackImageUri: Uri? = null

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            Toast.makeText(this, "Camera permission granted. Tap Camera button to capture photo.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Camera permission is required to capture photos.", Toast.LENGTH_SHORT).show()
        }
    }

    private val captureFrontCameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && activeFrontImageUri != null) {
            draft.aadhaarFrontUri = activeFrontImageUri.toString()
            updateFrontPhotoUi(true)
            saveDraftFromInputs()
            Toast.makeText(this, "Aadhaar Front photo captured successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    private val captureBackCameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && activeBackImageUri != null) {
            draft.aadhaarBackUri = activeBackImageUri.toString()
            updateBackPhotoUi(true)
            saveDraftFromInputs()
            Toast.makeText(this, "Aadhaar Back photo captured successfully!", Toast.LENGTH_SHORT).show()
        }
    }

    private val scanQrLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val scannedData = result.data?.getStringExtra("SCANNED_VALUE")
            if (!scannedData.isNullOrBlank()) {
                val digits = scannedData.filter { it.isDigit() }
                if (digits.length >= 12) {
                    val formatted = digits.take(12).chunked(4).joinToString(" ")
                    etAadhaarNumber.setText(formatted)
                    Toast.makeText(this, "Aadhaar QR Code Scanned Successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    etAadhaarNumber.setText(scannedData.take(14))
                    Toast.makeText(this, "Scanned: $scannedData", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_aadhaar_verification)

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

        btnScanAadhaarQr = findViewById(R.id.btnScanAadhaarQr)
        etAadhaarNumber = findViewById(R.id.etAadhaarNumber)

        cardAadhaarFront = findViewById(R.id.cardAadhaarFront)
        ivAadhaarFrontPreview = findViewById(R.id.ivAadhaarFrontPreview)
        tvAadhaarFrontStatus = findViewById(R.id.tvAadhaarFrontStatus)
        btnCaptureFrontCamera = findViewById(R.id.btnCaptureFrontCamera)
        btnRemoveFrontPhoto = findViewById(R.id.btnRemoveFrontPhoto)

        cardAadhaarBack = findViewById(R.id.cardAadhaarBack)
        ivAadhaarBackPreview = findViewById(R.id.ivAadhaarBackPreview)
        tvAadhaarBackStatus = findViewById(R.id.tvAadhaarBackStatus)
        btnCaptureBackCamera = findViewById(R.id.btnCaptureBackCamera)
        btnRemoveBackPhoto = findViewById(R.id.btnRemoveBackPhoto)

        cbConsent = findViewById(R.id.cbConsent)

        btnSaveProgress = findViewById(R.id.btnSaveProgress)
        btnContinueToBankDetail = findViewById(R.id.btnContinueToBankDetail)
    }

    private fun setupStepperUi() {
        val stepperView = findViewById<View>(R.id.layoutStepper) ?: return
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(stepperView, 2, "Aadhaar")
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        tvFarmerSubCode.text = "${draft.farmerId} • ${draft.farmerCategory}"
        tvTaskId.text = draft.taskId

        etAadhaarNumber.setText(draft.aadhaarNumber)
        cbConsent.isChecked = draft.hasAadhaarConsent

        updateFrontPhotoUi(!draft.aadhaarFrontUri.isNullOrEmpty())
        updateBackPhotoUi(!draft.aadhaarBackUri.isNullOrEmpty())
        updateContinueButtonState()
    }

    private fun updateContinueButtonState() {
        val isChecked = cbConsent.isChecked
        btnContinueToBankDetail.isEnabled = isChecked
        btnContinueToBankDetail.alpha = if (isChecked) 1.0f else 0.5f
    }

    private fun updateFrontPhotoUi(isCaptured: Boolean) {
        if (isCaptured && !draft.aadhaarFrontUri.isNullOrEmpty()) {
            try {
                ivAadhaarFrontPreview.setImageURI(Uri.parse(draft.aadhaarFrontUri))
            } catch (e: Exception) {
                ivAadhaarFrontPreview.setImageResource(R.drawable.ic_check_circle)
            }
            tvAadhaarFrontStatus.text = "Front photo captured ✓"
            tvAadhaarFrontStatus.setTextColor(Color.parseColor("#16A34A"))
            btnCaptureFrontCamera.text = "📷 Retake"
            btnRemoveFrontPhoto.visibility = View.VISIBLE
        } else {
            ivAadhaarFrontPreview.setImageResource(R.drawable.ic_bank_proof)
            tvAadhaarFrontStatus.text = "Tap Camera button to capture"
            tvAadhaarFrontStatus.setTextColor(Color.parseColor("#8C7365"))
            btnCaptureFrontCamera.text = "📷 Camera"
            btnRemoveFrontPhoto.visibility = View.GONE
        }
    }

    private fun updateBackPhotoUi(isCaptured: Boolean) {
        if (isCaptured && !draft.aadhaarBackUri.isNullOrEmpty()) {
            try {
                ivAadhaarBackPreview.setImageURI(Uri.parse(draft.aadhaarBackUri))
            } catch (e: Exception) {
                ivAadhaarBackPreview.setImageResource(R.drawable.ic_check_circle)
            }
            tvAadhaarBackStatus.text = "Back photo captured ✓"
            tvAadhaarBackStatus.setTextColor(Color.parseColor("#16A34A"))
            btnCaptureBackCamera.text = "📷 Retake"
            btnRemoveBackPhoto.visibility = View.VISIBLE
        } else {
            ivAadhaarBackPreview.setImageResource(R.drawable.ic_bank_proof)
            tvAadhaarBackStatus.text = "Tap Camera button to capture"
            tvAadhaarBackStatus.setTextColor(Color.parseColor("#8C7365"))
            btnCaptureBackCamera.text = "📷 Camera"
            btnRemoveBackPhoto.visibility = View.GONE
        }
    }

    private fun createTempImageUri(prefix: String): Pair<File, Uri> {
        val file = File(filesDir, "${prefix}_${draft.taskId}_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        return Pair(file, uri)
    }

    private fun saveDraftFromInputs() {
        draft.aadhaarNumber = etAadhaarNumber.text.toString().trim()
        draft.hasAadhaarConsent = cbConsent.isChecked
        sessionManager.saveEnrollmentDraft(draft.taskId, Gson().toJson(draft))
    }

    private fun validateInputs(): Boolean {
        val aadhaarClean = etAadhaarNumber.text.toString().replace(" ", "").trim()
        if (aadhaarClean.length < 12) {
            etAadhaarNumber.error = "Please enter valid 12-digit Aadhaar number"
            return false
        }
        if (!cbConsent.isChecked) {
            Toast.makeText(this, "Consent is required to proceed", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnScanAadhaarQr.setOnClickListener {
            val intent = Intent(this, QrBarcodeScannerActivity::class.java).apply {
                putExtra("SCANNER_TITLE", "Align Aadhaar QR code within frame")
            }
            scanQrLauncher.launch(intent)
        }

        btnCaptureFrontCamera.setOnClickListener {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                val pair = createTempImageUri("aadhaar_front")
                activeFrontImageFile = pair.first
                activeFrontImageUri = pair.second
                captureFrontCameraLauncher.launch(pair.second)
            } else {
                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }

        btnRemoveFrontPhoto.setOnClickListener {
            draft.aadhaarFrontUri = null
            updateFrontPhotoUi(false)
            saveDraftFromInputs()
            Toast.makeText(this, "Aadhaar Front photo removed", Toast.LENGTH_SHORT).show()
        }

        btnCaptureBackCamera.setOnClickListener {
            if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                val pair = createTempImageUri("aadhaar_back")
                activeBackImageFile = pair.first
                activeBackImageUri = pair.second
                captureBackCameraLauncher.launch(pair.second)
            } else {
                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
            }
        }

        btnRemoveBackPhoto.setOnClickListener {
            draft.aadhaarBackUri = null
            updateBackPhotoUi(false)
            saveDraftFromInputs()
            Toast.makeText(this, "Aadhaar Back photo removed", Toast.LENGTH_SHORT).show()
        }

        cbConsent.setOnCheckedChangeListener { _, _ ->
            updateContinueButtonState()
        }

        btnSaveProgress.setOnClickListener {
            saveDraftFromInputs()
            Toast.makeText(this, "Aadhaar verification draft saved locally!", Toast.LENGTH_SHORT).show()
        }

        btnContinueToBankDetail.setOnClickListener {
            if (!validateInputs()) return@setOnClickListener

            saveDraftFromInputs()
            draft.isAadhaarVerified = true
            sessionManager.saveEnrollmentDraft(draft.taskId, Gson().toJson(draft))

            lifecycleScope.launch {
                val result = EnrollmentWorkflowSync.complete(draft.taskId, "AADHAAR", JsonObject().apply {
                    addProperty("aadhaar_last4", draft.aadhaarNumber.filter(Char::isDigit).takeLast(4)); addProperty("consent", draft.hasAadhaarConsent)
                })
                if (result is com.example.cattleinsurance.model.Resource.Success) {
                    startActivity(Intent(this@AadhaarVerificationActivity, BankAccountVerificationActivity::class.java).apply { putExtra("TASK_ID", draft.taskId) })
                } else Toast.makeText(this@AadhaarVerificationActivity, "Could not save Aadhaar verification. Please retry.", Toast.LENGTH_LONG).show()
            }
        }
    }
}
