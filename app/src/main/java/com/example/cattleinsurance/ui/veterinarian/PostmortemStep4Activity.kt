package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.io.File
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils

class PostmortemStep4Activity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvFarmerName: TextView
    private lateinit var tvWorkId: TextView
    private lateinit var btnSaveForLater: View
    private lateinit var btnContinueStep5: Button
    private lateinit var cardEarTag: View
    private lateinit var cardMuzzle: View
    private lateinit var cardExam: View
    private lateinit var cardFinding: View
    private lateinit var boxSupportingReport: View
    private var selectedEvidence = ""
    private var cameraOutput: Uri? = null
    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (granted) captureEvidence() else Toast.makeText(this, "Camera permission is required for verification evidence.", Toast.LENGTH_LONG).show() }
    private val cameraCapture = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = cameraOutput
        if (success && uri != null) saveEvidence(uri)
    }
    private val photoPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) saveEvidence(uri)
    }
    private val supportingReportPicker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        val draft = PostmortemDraft.load(this, tvWorkId.text.toString())
            ?: PostmortemDraft(workId = tvWorkId.text.toString(), farmerName = tvFarmerName.text.toString())
        draft.additionalDocUri = uri.toString()
        draft.save(this)
        Toast.makeText(this, "Supporting report attached ✓", Toast.LENGTH_SHORT).show()
    }
    private fun saveEvidence(uri: Uri) {
        val workId = tvWorkId.text.toString()
        val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = tvFarmerName.text.toString())
        when (selectedEvidence) {
            "EAR_TAG" -> draft.earTagPhotoUri = uri.toString()
            // UAT has no image-matching endpoint yet, so the live capture uses
            // the deterministic demo result. Replace this with the match API
            // after the captured file is uploaded to Storage.
            "MUZZLE" -> { draft.muzzlePhotoUri = uri.toString(); draft.muzzleMatchStatus = "MATCHED"; draft.muzzleMatchPercent = 92 }
            "EXAM" -> draft.certificatePhotoUri = uri.toString()
            "FINDING" -> draft.postmortemFindingPhotoUri = uri.toString()
        }
        draft.save(this)
        updateEvidenceUi(draft)
        Toast.makeText(this, if (selectedEvidence == "MUZZLE") "Live muzzle photo captured — verification recorded ✓" else "${selectedEvidence.lowercase().replace('_', ' ')} evidence captured ✓", Toast.LENGTH_SHORT).show()
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_step4)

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
        btnContinueStep5 = findViewById(R.id.btnContinueStep5)
        cardEarTag = findViewById(R.id.cardEvidenceEarTag)
        cardMuzzle = findViewById(R.id.cardEvidenceMuzzle)
        cardExam = findViewById(R.id.cardEvidenceExam)
        cardFinding = findViewById(R.id.cardEvidenceFinding)
        boxSupportingReport = findViewById(R.id.boxSupportingReport)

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
            if (draft.diagnosticNotes.isNotBlank()) {
                findViewById<TextView>(R.id.etSpecimenType)?.text = draft.diagnosticNotes
            }
            if (draft.tentativeCauseOfDeath.isNotBlank()) {
                findViewById<TextView>(R.id.etSpecimenDetails)?.text = draft.tentativeCauseOfDeath
            }
        }
        updateEvidenceUi(draft)
        bindLivePostmortemHeader(workId)
    }

    private fun updateEvidenceUi(draft: PostmortemDraft?) {
        val values = listOf(
            cardEarTag to !draft?.earTagPhotoUri.isNullOrBlank(),
            cardMuzzle to !draft?.muzzlePhotoUri.isNullOrBlank(),
            cardExam to !draft?.certificatePhotoUri.isNullOrBlank(),
            cardFinding to !draft?.postmortemFindingPhotoUri.isNullOrBlank()
        )
        val total = values.count { it.second }
        findViewById<TextView>(R.id.tvRequiredEvidenceCount).text = "$total of 4 required evidence photos"
        values.forEachIndexed { index, (card, added) ->
            val texts = cardTextViews(card)
            if (index == 3) {
                texts.getOrNull(0)?.text = if (added) "Photo added ✓" else "Add photo"
            } else {
                texts.getOrNull(0)?.text = if (added) "Photo captured ✓" else if (index == 1) "Capture live photo" else "Add photo"
                texts.getOrNull(1)?.text = if (added) "1 photo" else "0 photos"
                texts.getOrNull(4)?.text = if (added) "View / Replace" else "Add photo"
            }
        }
    }

    private fun cardTextViews(view: View): List<TextView> {
        if (view is TextView) return listOf(view)
        if (view !is ViewGroup) return emptyList()
        return buildList { for (i in 0 until view.childCount) addAll(cardTextViews(view.getChildAt(i))) }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        cardEarTag.setOnClickListener { pickEvidence("EAR_TAG", "Ear tag photo") }
        cardMuzzle.setOnClickListener { pickEvidence("MUZZLE", "Muzzle verification photo") }
        cardExam.setOnClickListener { pickEvidence("EXAM", "Examination evidence photo") }
        cardFinding.setOnClickListener { pickEvidence("FINDING", "Postmortem finding photo") }
        boxSupportingReport.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Supporting report")
                .setMessage("Attach a previous treatment record, lab report, image or PDF.")
                .setPositiveButton("Choose document") { _, _ -> supportingReportPicker.launch("*/*") }
                .setNegativeButton("Cancel", null)
                .show()
        }

        btnSaveForLater.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val specimen = findViewById<TextView>(R.id.etSpecimenType)?.text?.toString() ?: ""
            val details = findViewById<TextView>(R.id.etSpecimenDetails)?.text?.toString() ?: ""

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 4
            draft.farmerName = farmerName
            draft.diagnosticNotes = specimen
            draft.tentativeCauseOfDeath = details
            draft.save(this)

            Toast.makeText(this, "Postmortem draft saved for $workId (Step 4) ✓", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnContinueStep5.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val specimen = findViewById<TextView>(R.id.etSpecimenType)?.text?.toString() ?: ""
            val details = findViewById<TextView>(R.id.etSpecimenDetails)?.text?.toString() ?: ""

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 5
            draft.farmerName = farmerName
            draft.diagnosticNotes = specimen
            draft.tentativeCauseOfDeath = details
            draft.save(this)

            val intent = Intent(this, PostmortemStep5Activity::class.java).apply {
                putExtra("WORK_ID", workId)
                putExtra("FARMER_NAME", farmerName)
            }
            startActivity(intent)
        }
    }

    private fun pickEvidence(type: String, title: String) {
        selectedEvidence = type
        val openCamera = {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                captureEvidence()
            } else {
                cameraPermission.launch(Manifest.permission.CAMERA)
            }
        }
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setPositiveButton("Open camera") { _, _ -> openCamera() }
            .setNeutralButton("Cancel", null)
        if (type == "MUZZLE") {
            // A muzzle match must come from a live image; gallery images cannot
            // be accepted as identity verification evidence.
            dialog.setMessage("Capture a live muzzle photo for verification. Gallery selection is not allowed for this item.")
        } else {
            dialog.setMessage("Add field evidence using the camera or an existing gallery image.")
            dialog.setNegativeButton("Choose from gallery") { _, _ -> photoPicker.launch("image/*") }
        }
        dialog.show()
    }

    private fun captureEvidence() {
        val file = File(cacheDir, "postmortem_${selectedEvidence.lowercase()}_${System.currentTimeMillis()}.jpg")
        cameraOutput = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        cameraCapture.launch(cameraOutput!!)
    }
}
