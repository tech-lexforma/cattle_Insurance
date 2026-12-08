package com.example.cattleinsurance.ui.campincharge

import android.content.Context
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowCaseDto
import kotlinx.coroutines.launch
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.bumptech.glide.Glide
import com.google.gson.JsonObject

class PostmortemSummaryActivity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvWorkId: TextView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvCattleTag: TextView
    private lateinit var tvBreedGender: TextView
    private lateinit var tvExaminingVet: TextView
    private lateinit var tvCauseOfDeath: TextView
    private lateinit var tvAutopsyNotes: TextView
    private lateinit var tvOwnerSignatureStatus: TextView
    private lateinit var tvVetSignatureStatus: TextView
    private lateinit var layoutSignaturePreviews: LinearLayout
    private lateinit var layoutEvidencePreviews: LinearLayout
    private lateinit var btnCloseSummary: Button

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_summary)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateData()
        setupClickListeners()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvWorkId = findViewById(R.id.tvWorkId)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvCattleTag = findViewById(R.id.tvCattleTag)
        tvBreedGender = findViewById(R.id.tvBreedGender)
        tvExaminingVet = findViewById(R.id.tvExaminingVet)
        tvCauseOfDeath = findViewById(R.id.tvCauseOfDeath)
        tvAutopsyNotes = findViewById(R.id.tvAutopsyNotes)
        tvOwnerSignatureStatus = findViewById(R.id.tvOwnerSignatureStatus)
        tvVetSignatureStatus = findViewById(R.id.tvVetSignatureStatus)
        layoutSignaturePreviews = findViewById(R.id.layoutSignaturePreviews)
        layoutEvidencePreviews = findViewById(R.id.layoutEvidencePreviews)
        btnCloseSummary = findViewById(R.id.btnCloseSummary)
    }

    private fun populateData() {
        val workId = intent.getStringExtra("WORK_ID")
        if (workId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work ID missing. Please select a valid item."
            )
            return
        }
        tvWorkId.text = workId
        tvFarmerName.text = "Loading…"
        tvCattleTag.text = "Loading…"
        lifecycleScope.launch {
            when (val response = ServiceLocator.getWorkflowRepository().case(workId)) {
                is Resource.Success -> bindCase(response.data)
                is Resource.Error -> {
                    tvFarmerName.text = "Not recorded"
                    tvCattleTag.text = "Not recorded"
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun bindCase(c: WorkflowCaseDto) {
        tvWorkId.text = c.caseNumber
        tvFarmerName.text = c.farmerName?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvCattleTag.text = c.animalTagNumber?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvBreedGender.text = listOfNotNull(c.animalSpecies?.takeIf { it.isNotBlank() }, c.animalBreed?.takeIf { it.isNotBlank() }).joinToString(" • ").ifBlank { "Not recorded" }
        tvExaminingVet.text = c.assignedVetName?.takeIf { it.isNotBlank() } ?: "Not recorded"
        val report = c.tasks.firstOrNull { it.taskType.contains("POSTMORTEM", true) }?.result
        tvCauseOfDeath.text = report?.stringValue("tentativeCauseOfDeath")?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvAutopsyNotes.text = listOfNotNull(
            report?.stringValue("externalExamNotes")?.takeIf { it.isNotBlank() },
            report?.stringValue("internalExamNotes")?.takeIf { it.isNotBlank() },
            report?.stringValue("diagnosticNotes")?.takeIf { it.isNotBlank() }
        ).joinToString("\n").ifBlank { "Not recorded" }
        bindSignedEvidence(report, c)
    }

    /**
     * This page is the complete signed record. It renders only media included
     * in the submitted workflow result/documents; there are no sample previews
     * or fabricated certificate files on a review decision.
     */
    private fun bindSignedEvidence(report: JsonObject?, case: WorkflowCaseDto) {
        val ownerSignature = report?.stringValue("ownerSignatureUri")
        val vetSignature = report?.stringValue("vetSignatureUri")
        tvOwnerSignatureStatus.text = if (ownerSignature.isNullOrBlank()) "Not recorded" else "Captured ✓"
        tvVetSignatureStatus.text = if (vetSignature.isNullOrBlank()) "Not recorded" else "Captured ✓"

        layoutSignaturePreviews.removeAllViews()
        layoutEvidencePreviews.removeAllViews()
        listOf("Owner acknowledgement" to ownerSignature, "Veterinarian e-signature" to vetSignature)
            .filter { !it.second.isNullOrBlank() }
            .forEach { (label, uri) -> addImagePreview(layoutSignaturePreviews, label, uri!!) }

        val evidence = buildList {
            listOf(
                "Ear tag" to report?.stringValue("earTagPhotoUri"),
                "Muzzle verification" to report?.stringValue("muzzlePhotoUri"),
                "Examination evidence" to report?.stringValue("certificatePhotoUri"),
                "Postmortem finding" to report?.stringValue("postmortemFindingPhotoUri"),
                "Supporting document" to report?.stringValue("additionalDocUri")
            ).forEach { if (!it.second.isNullOrBlank()) add(it) }
            case.documents.mapNotNull { document ->
                document.url?.takeIf { it.isNotBlank() }?.let { "Submitted evidence" to it }
            }.forEach(::add)
        }.distinctBy { it.second }
        evidence.forEach { (label, uri) -> addImagePreview(layoutEvidencePreviews, label, uri!!) }
        if (layoutSignaturePreviews.childCount == 0) addEmptyState(layoutSignaturePreviews, "No signature image was stored with this report.")
        if (layoutEvidencePreviews.childCount == 0) addEmptyState(layoutEvidencePreviews, "No evidence image was stored with this report.")
    }

    private fun addImagePreview(container: LinearLayout, label: String, uri: String) {
        val density = resources.displayMetrics.density
        val labelView = TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#002A54"))
            setPadding(0, (8 * density).toInt(), 0, (4 * density).toInt())
        }
        val image = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (160 * density).toInt())
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = label
            setBackgroundColor(android.graphics.Color.parseColor("#EEF6FC"))
        }
        container.addView(labelView)
        container.addView(image)
        Glide.with(this).load(uri).placeholder(R.drawable.ic_cow_photo_placeholder).error(R.drawable.ic_cow_photo_placeholder).into(image)
    }

    private fun addEmptyState(container: LinearLayout, message: String) {
        container.addView(TextView(this).apply {
            text = message
            textSize = 13f
            setTextColor(android.graphics.Color.parseColor("#795548"))
        })
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        btnCloseSummary.setOnClickListener { finish() }

    }
}

private fun com.google.gson.JsonObject.stringValue(key: String): String? = get(key)?.takeUnless { it.isJsonNull }?.asString
