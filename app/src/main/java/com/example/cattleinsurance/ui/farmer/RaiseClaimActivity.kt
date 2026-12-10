package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowCreateRequest
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RaiseClaimActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var tvCattleTag: TextView
    private lateinit var tvCattleBreed: TextView
    private lateinit var rgIncidentType: RadioGroup
    private lateinit var etIncidentDateTime: EditText
    private lateinit var etIncidentLocation: EditText
    private lateinit var etDescription: EditText
    private lateinit var btnAttachPhotos: Button
    private lateinit var tvAttachedCount: TextView
    private lateinit var btnSubmitClaim: Button

    private var selectedCattleTag: String = ""
    private var selectedCattleId: String = ""
    private var farmerName: String = ""
    private var farmerId: String = ""

    private var attachedPhotoCount = 0
    private val evidenceUris = mutableListOf<android.net.Uri>()
    private val evidencePicker = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        evidenceUris.clear()
        evidenceUris.addAll(uris.take(6))
        attachedPhotoCount = evidenceUris.size
        tvAttachedCount.text = "$attachedPhotoCount photo(s) attached"
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_raise_claim)

        NavigationUtils.applyWindowInsets(this)

        val sessionManager = SessionManager(this)
        farmerId = sessionManager.getFarmerId().orEmpty()
        farmerName = sessionManager.getFullName().orEmpty()

        selectedCattleTag = intent.getStringExtra("SELECTED_CATTLE_TAG").orEmpty()
        selectedCattleId = intent.getStringExtra("SELECTED_CATTLE_ID") ?: selectedCattleTag

        initializeViews()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvCattleTag = findViewById(R.id.tvCattleTag)
        tvCattleBreed = findViewById(R.id.tvCattleBreed)
        rgIncidentType = findViewById(R.id.rgIncidentType)
        etIncidentDateTime = findViewById(R.id.etIncidentDateTime)
        etIncidentLocation = findViewById(R.id.etIncidentLocation)
        etDescription = findViewById(R.id.etDescription)
        btnAttachPhotos = findViewById(R.id.btnAttachPhotos)
        tvAttachedCount = findViewById(R.id.tvAttachedCount)
        btnSubmitClaim = findViewById(R.id.btnSubmitClaim)

        tvCattleTag.text = "Ear Tag: $selectedCattleTag"
        tvCattleBreed.text = "Insured Cattle • $farmerName"

        etIncidentDateTime.setText(com.example.cattleinsurance.utils.DateTimeUtils.formatDateTimeIst())
        etIncidentLocation.setText("")
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        btnAttachPhotos.setOnClickListener {
            evidencePicker.launch("image/*")
        }

        btnSubmitClaim.setOnClickListener {
            submitClaim()
        }
    }

    private fun submitClaim() {
        val location = etIncidentLocation.text.toString().trim()
        val desc = etDescription.text.toString().trim()

        if (selectedCattleId.isBlank() || farmerId.isBlank()) {
            Toast.makeText(this, "Open this form from an insured animal before submitting a claim.", Toast.LENGTH_LONG).show()
            return
        }

        if (location.isBlank()) {
            etIncidentLocation.error = "Location is required"
            return
        }

        if (desc.isBlank()) {
            etDescription.error = "Description is required"
            return
        }

        val incidentTypeStr = when (rgIncidentType.checkedRadioButtonId) {
            R.id.rbDeath -> "Death / Postmortem"
            R.id.rbInjury -> "Injury / Illness"
            else -> "Other Event"
        }

        btnSubmitClaim.isEnabled = false
        lifecycleScope.launch {
            // These values form the canonical claim narrative consumed by the
            // Assigner, Veterinarian, Camp In-charge and Senior Officer.
            val notes = buildString {
                append("Claim type: Death / Postmortem. ")
                append("Incident type: ").append(incidentTypeStr).append(". ")
                append("Incident date & time: ").append(etIncidentDateTime.text.toString().trim()).append(". ")
                append("Incident location: ").append(location).append(". ")
                append("Farmer observations: ").append(desc)
            }
            when (val result = ServiceLocator.getWorkflowRepository().create(
                WorkflowCreateRequest(
                    caseType = "CLAIM",
                    farmerId = farmerId,
                    animalId = selectedCattleId,
                    requestPurpose = "death_postmortem_claim",
                    // The deployed workflow database only accepts its defined
                    // priority enum values; "urgent" is not one of them.
                    priority = "high",
                    notes = notes
                )
            )) {
                is Resource.Success -> {
                    val caseId = result.data.data?.takeIf { it.isJsonObject }?.asJsonObject?.get("id")?.asString.orEmpty()
                    val failed = uploadEvidence(caseId)
                    val message = if (failed == 0) "Claim submitted successfully." else "Claim submitted; $failed evidence photo(s) could not upload."
                    Toast.makeText(this@RaiseClaimActivity, message, Toast.LENGTH_LONG).show()
                    startActivity(Intent(this@RaiseClaimActivity, ClaimsActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                    })
                    finish()
                }
                is Resource.Error -> {
                    btnSubmitClaim.isEnabled = true
                    Toast.makeText(this@RaiseClaimActivity, result.message, Toast.LENGTH_LONG).show()
                }
                Resource.Loading -> Unit
            }
        }
    }

    private suspend fun uploadEvidence(caseId: String): Int {
        if (caseId.isBlank() || evidenceUris.isEmpty()) return 0
        var failures = 0
        evidenceUris.forEachIndexed { index, uri ->
            try {
                val file = File(cacheDir, "claim_${caseId}_$index.jpg")
                contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use(input::copyTo) }
                    ?: throw IllegalStateException("Evidence photo could not be read")
                val part = MultipartBody.Part.createFormData("evidence_file", file.name, file.asRequestBody("image/jpeg".toMediaTypeOrNull()))
                val response = ServiceLocator.getWorkflowRepository().uploadEvidence(caseId.toRequestBody("text/plain".toMediaTypeOrNull()), part)
                if (response !is Resource.Success) failures++
                file.delete()
            } catch (_: Exception) { failures++ }
        }
        return failures
    }
}
