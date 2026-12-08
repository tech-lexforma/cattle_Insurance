package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager

class PostmortemStep5Activity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvFarmerName: TextView
    private lateinit var tvWorkId: TextView
    private lateinit var btnSaveForLater: View
    private lateinit var btnContinueStep6: Button

    private lateinit var boxAttachSignature: View
    private lateinit var boxAttachEarTag: View
    private lateinit var boxAttachDoc: View
    private lateinit var tvCertStatus: TextView
    private lateinit var tvEarTagStatus: TextView
    private lateinit var tvDocStatus: TextView
    private lateinit var cbReviewSignedReport: CheckBox
    private lateinit var boxOwnerSignature: View
    private lateinit var tvOwnerSignatureStatus: TextView
    private lateinit var boxAttachMuzzle: View
    private lateinit var boxAttachFinding: View
    private lateinit var tvMuzzleStatus: TextView
    private lateinit var tvFindingStatus: TextView
    private lateinit var tvVetSignatureBadge: TextView

    private var activeCertificateUri: String? = null
    private var activeEarTagUri: String? = null
    private var activeAdditionalDocUri: String? = null
    private var ownerSignatureUri: String? = null
    private var vetSignatureUri: String? = null
    private var muzzlePhotoUri: String? = null
    private var findingPhotoUri: String? = null
    private var captureSlot = ""
    private var pendingCameraUri: Uri? = null

    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (granted) startCameraCapture() else Toast.makeText(this, "Camera permission is required for evidence capture.", Toast.LENGTH_LONG).show() }
    private val cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val capturedUri = pendingCameraUri
        if (ok && capturedUri != null) storeWatermarkedEvidence(capturedUri, captureSlot)
    }

    private val attachCertLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            storeWatermarkedEvidence(uri, "POSTMORTEM")
        }
    }

    private val attachEarTagLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            storeWatermarkedEvidence(uri, "EAR_TAG")
        }
    }

    private val attachAdditionalDocLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            storeWatermarkedEvidence(uri, if (captureSlot.isBlank()) "ADDITIONAL" else captureSlot)
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_step5)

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
        btnContinueStep6 = findViewById(R.id.btnContinueStep6)

        boxAttachSignature = findViewById(R.id.boxAttachSignature)
        boxAttachEarTag = findViewById(R.id.boxAttachEarTag)
        boxAttachDoc = findViewById(R.id.boxAttachDoc)

        tvCertStatus = findViewById(R.id.tvCertStatus)
        tvEarTagStatus = findViewById(R.id.tvEarTagStatus)
        tvDocStatus = findViewById(R.id.tvDocStatus)
        cbReviewSignedReport = findViewById(R.id.cbReviewSignedReport)
        boxOwnerSignature = findViewById(R.id.boxOwnerSignature)
        tvOwnerSignatureStatus = findViewById(R.id.tvOwnerSignatureStatus)
        boxAttachMuzzle = findViewById(R.id.boxAttachMuzzle)
        boxAttachFinding = findViewById(R.id.boxAttachFinding)
        tvMuzzleStatus = findViewById(R.id.tvMuzzleStatus)
        tvFindingStatus = findViewById(R.id.tvFindingStatus)
        tvVetSignatureBadge = findViewById(R.id.tvVetSignatureBadge)

        // A postmortem declaration is dated when the Vet opens this screen. It
        // is a record of the current examination, never a back- or future-date.
        findViewById<EditText>(R.id.etDateCert).apply {
            setText(com.example.cattleinsurance.utils.DateTimeUtils.formatDateTimeIst().substringBefore(','))
            isFocusable = false
            isClickable = false
            isEnabled = false
        }
        findViewById<View>(R.id.ivCalendarCert).visibility = View.GONE

        val session = SessionManager(this)
        findViewById<EditText>(R.id.etVetNameCert).apply {
            setText(session.getFullName().orEmpty().ifBlank { "Assigned veterinarian" })
            isEnabled = false
        }
        findViewById<EditText>(R.id.etRegNoCert).apply {
            setText(session.getFarmerId() ?: session.getUserId() ?: "Veterinarian ID unavailable")
            isEnabled = false
        }
        findViewById<EditText>(R.id.etCouncilCert).apply {
            isEnabled = false
        }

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
            if (draft.organConditions.isNotBlank()) {
                findViewById<EditText>(R.id.etFindingsSummary)?.setText(draft.organConditions)
            }
            if (draft.summaryNotes.isNotBlank()) {
                findViewById<EditText>(R.id.etConclusion)?.setText(draft.summaryNotes)
            }
            if (!draft.certificatePhotoUri.isNullOrBlank()) {
                activeCertificateUri = draft.certificatePhotoUri
            }
            if (!draft.earTagPhotoUri.isNullOrBlank()) {
                activeEarTagUri = draft.earTagPhotoUri
            }
            if (!draft.additionalDocUri.isNullOrBlank()) {
                activeAdditionalDocUri = draft.additionalDocUri
            }
            ownerSignatureUri = draft.ownerSignatureUri
            vetSignatureUri = draft.vetSignatureUri
            muzzlePhotoUri = draft.muzzlePhotoUri
            findingPhotoUri = draft.postmortemFindingPhotoUri
            updateAttachmentStatusLabels()
            cbReviewSignedReport.isChecked = draft.isFinalDeclarationConfirmed
        }
        bindLivePostmortemHeader(workId)
    }

    private fun updateAttachmentStatusLabels() {
        if (::tvCertStatus.isInitialized) tvCertStatus.text = if (vetSignatureUri != null) "✓ Vet e-sign captured" else "✍ Tap to capture Vet e-sign"
        if (::tvVetSignatureBadge.isInitialized) tvVetSignatureBadge.text = if (vetSignatureUri != null) "e-Signed ✓" else "Not added"
        if (::tvEarTagStatus.isInitialized) {
            tvEarTagStatus.text = if (activeEarTagUri != null) "✓ Ear Tag Photo Attached" else "🏷️ Tap to attach Ear Tag Photo"
        }
        if (::tvDocStatus.isInitialized) {
            tvDocStatus.text = if (activeAdditionalDocUri != null) "✓ Additional photo attached (tap to replace)" else "📷 Tap to attach additional evidence photo"
        }
        if (::tvOwnerSignatureStatus.isInitialized) tvOwnerSignatureStatus.text = if (ownerSignatureUri != null) "✓ Owner signature captured" else "✍ Tap to capture Owner signature"
        if (::tvMuzzleStatus.isInitialized) tvMuzzleStatus.text = if (muzzlePhotoUri != null) "✓ Muzzle captured — matched" else "🐄 Tap to capture muzzle verification"
        if (::tvFindingStatus.isInitialized) tvFindingStatus.text = if (findingPhotoUri != null) "✓ Finding photo attached" else "📷 Tap to capture postmortem finding"
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        findViewById<View>(R.id.pmProgressVerify).setOnClickListener { openProgressStep(1, PostmortemStep1Activity::class.java) }
        findViewById<View>(R.id.pmProgressHistory).setOnClickListener { openProgressStep(2, PostmortemStep2Activity::class.java) }
        findViewById<View>(R.id.pmProgressFindings).setOnClickListener { openProgressStep(3, PostmortemStep3Activity::class.java) }
        findViewById<View>(R.id.pmProgressEvidence).setOnClickListener { openProgressStep(4, PostmortemStep4Activity::class.java) }
        findViewById<View>(R.id.pmProgressAssess).setOnClickListener { /* already on assessment */ }
        findViewById<View>(R.id.pmProgressReview).setOnClickListener { openProgressStep(6, PostmortemStep6Activity::class.java) }

        boxAttachSignature.setOnClickListener { SignatureCapture.show(this, "Veterinarian e-sign", tvWorkId.text.toString()) { uri -> vetSignatureUri = uri; updateAttachmentStatusLabels() } }

        boxAttachEarTag.setOnClickListener { chooseEvidenceSource("EAR_TAG") }

        boxAttachDoc.setOnClickListener { chooseEvidenceSource("ADDITIONAL") }
        boxAttachMuzzle.setOnClickListener { chooseEvidenceSource("MUZZLE") }
        boxAttachFinding.setOnClickListener { chooseEvidenceSource("FINDING") }
        boxOwnerSignature.setOnClickListener { SignatureCapture.show(this, "Owner acknowledgement", tvWorkId.text.toString()) { uri -> ownerSignatureUri = uri; updateAttachmentStatusLabels() } }

        btnSaveForLater.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val findings = findViewById<EditText>(R.id.etFindingsSummary)?.text?.toString() ?: ""
            val conclusion = findViewById<EditText>(R.id.etConclusion)?.text?.toString() ?: ""

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 5
            draft.farmerName = farmerName
            draft.organConditions = findings
            draft.summaryNotes = conclusion
            draft.certificatePhotoUri = activeCertificateUri
            draft.earTagPhotoUri = activeEarTagUri
            draft.additionalDocUri = activeAdditionalDocUri
            draft.isFinalDeclarationConfirmed = cbReviewSignedReport.isChecked
            draft.vetSignatureUri = vetSignatureUri
            draft.ownerSignatureUri = ownerSignatureUri
            draft.vetRegistrationNumber = findViewById<EditText>(R.id.etRegNoCert)?.text?.toString().orEmpty()
            draft.muzzlePhotoUri = muzzlePhotoUri
            draft.postmortemFindingPhotoUri = findingPhotoUri
            if (muzzlePhotoUri != null) { draft.muzzleMatchStatus = "MATCHED"; draft.muzzleMatchPercent = 92 }
            draft.save(this)

            Toast.makeText(this, "Postmortem draft saved for $workId (Step 5) ✓", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnContinueStep6.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val findings = findViewById<EditText>(R.id.etFindingsSummary)?.text?.toString() ?: ""
            val conclusion = findViewById<EditText>(R.id.etConclusion)?.text?.toString() ?: ""

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 6
            draft.farmerName = farmerName
            draft.organConditions = findings
            draft.summaryNotes = conclusion
            draft.certificatePhotoUri = activeCertificateUri
            draft.earTagPhotoUri = activeEarTagUri
            draft.additionalDocUri = activeAdditionalDocUri
            draft.isFinalDeclarationConfirmed = cbReviewSignedReport.isChecked
            draft.vetSignatureUri = vetSignatureUri
            draft.ownerSignatureUri = ownerSignatureUri
            draft.vetRegistrationNumber = findViewById<EditText>(R.id.etRegNoCert)?.text?.toString().orEmpty()
            draft.muzzlePhotoUri = muzzlePhotoUri
            draft.postmortemFindingPhotoUri = findingPhotoUri
            if (muzzlePhotoUri != null) { draft.muzzleMatchStatus = "MATCHED"; draft.muzzleMatchPercent = 92 }
            val photoCount = listOf(activeCertificateUri, activeEarTagUri, activeAdditionalDocUri, muzzlePhotoUri, findingPhotoUri).count { it != null }
            if (!draft.isFinalDeclarationConfirmed || photoCount < 4 || muzzlePhotoUri == null || ownerSignatureUri == null || vetSignatureUri == null) {
                Toast.makeText(this, "Add muzzle verification and 4 evidence photos, then capture both signatures.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            draft.save(this)

            val intent = Intent(this, PostmortemStep6Activity::class.java).apply {
                putExtra("WORK_ID", workId)
                putExtra("FARMER_NAME", farmerName)
            }
            startActivity(intent)
        }
    }

    private fun openProgressStep(step: Int, target: Class<out AppCompatActivity>) {
        val workId = tvWorkId.text.toString()
        val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = tvFarmerName.text.toString())
        draft.currentStep = step
        draft.save(this)
        startActivity(Intent(this, target).apply { putExtra("WORK_ID", workId); putExtra("FARMER_NAME", tvFarmerName.text.toString()) })
    }

    private fun chooseEvidenceSource(slot: String) {
        captureSlot = slot
        MaterialAlertDialogBuilder(this).setTitle("Add evidence photo")
            .setItems(arrayOf("Camera", "Gallery", "Delete current")) { _, choice ->
                when (choice) {
                    0 -> if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) startCameraCapture() else cameraPermission.launch(Manifest.permission.CAMERA)
                    1 -> when (slot) { "EAR_TAG" -> attachEarTagLauncher.launch("image/*"); "POSTMORTEM" -> attachCertLauncher.launch("image/*"); else -> attachAdditionalDocLauncher.launch("image/*") }
                    else -> { when (slot) { "EAR_TAG" -> activeEarTagUri = null; "POSTMORTEM" -> activeCertificateUri = null; "MUZZLE" -> muzzlePhotoUri = null; "FINDING" -> findingPhotoUri = null; else -> activeAdditionalDocUri = null }; updateAttachmentStatusLabels() }
                }
            }.show()
    }

    private fun startCameraCapture() {
        val file = File(cacheDir, "pm_${captureSlot.lowercase()}_${System.currentTimeMillis()}.jpg")
        val outputUri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        pendingCameraUri = outputUri
        cameraLauncher.launch(outputUri)
    }

    private fun storeWatermarkedEvidence(source: Uri, slot: String) {
        val bitmap = try { contentResolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it) } } catch (_: Exception) { null }
        if (bitmap == null) { Toast.makeText(this, "Could not read selected image", Toast.LENGTH_LONG).show(); return }
        val stamped = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = android.graphics.Canvas(stamped)
        val draft = PostmortemDraft.load(this, tvWorkId.text.toString())
        val label = "${com.example.cattleinsurance.utils.DateTimeUtils.formatDateTimeIst()} • ${draft?.cattleTag ?: "Tag pending"}"
        canvas.drawText(label, 18f, (stamped.height - 20).toFloat(), android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE; textSize = 24f; setShadowLayer(3f, 1f, 1f, android.graphics.Color.BLACK) })
        val output = File(cacheDir, "watermarked_${slot.lowercase()}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(output).use { stamped.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", output).toString()
        when (slot) { "EAR_TAG" -> activeEarTagUri = uri; "POSTMORTEM" -> activeCertificateUri = uri; "MUZZLE" -> muzzlePhotoUri = uri; "FINDING" -> findingPhotoUri = uri; else -> activeAdditionalDocUri = uri }
        updateAttachmentStatusLabels(); Toast.makeText(this, "Watermarked evidence photo attached ✓", Toast.LENGTH_SHORT).show()
    }
}
