package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.PdfHelper
import kotlinx.coroutines.launch

class PostmortemStep6Activity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvFarmerName: TextView
    private lateinit var tvWorkId: TextView
    private lateinit var btnBackToEdit: View
    private lateinit var btnSubmitReport: Button

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_step6)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvWorkId = findViewById(R.id.tvWorkId)
        btnBackToEdit = findViewById(R.id.btnBackToEdit)
        btnSubmitReport = findViewById(R.id.btnSubmitReport)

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
            findViewById<TextView>(R.id.tvReviewRequester).text = draft.farmerName.ifBlank { "Not recorded" }
            findViewById<TextView>(R.id.tvReviewVillage).text = draft.placeOfDeath.ifBlank { "Not recorded" }
            findViewById<TextView>(R.id.tvReviewTaluk).text = "GPS captured"
            findViewById<TextView>(R.id.tvReviewDistrict).text = "GPS verified"
            val gps = if (draft.examinationLatitude != null && draft.examinationLongitude != null) {
                "%.6f, %.6f • ±%d m".format(java.util.Locale.US, draft.examinationLatitude, draft.examinationLongitude, draft.examinationAccuracyMetres?.toInt() ?: 0)
            } else "GPS not captured"
            findViewById<TextView>(R.id.tvReviewLocation).text = gps
        }
        bindLivePostmortemHeader(workId)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        btnBackToEdit.setOnClickListener { finish() }

        btnSubmitReport.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()

            val draft = PostmortemDraft.load(this, workId)
            val missing = draft?.missingRequirements().orEmpty()
            if (draft == null || missing.isNotEmpty()) {
                android.widget.Toast.makeText(this, "Complete: ${missing.joinToString()}", android.widget.Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            btnSubmitReport.isEnabled = false
            lifecycleScope.launch {
                when (val result = ServiceLocator.getWorkflowRepository().action(
                    workId,
                    WorkflowActionRequest(action = "SUBMIT_VET_REPORT", note = "Postmortem submitted — pending Camp In-charge review.", result = JsonParser.parseString(Gson().toJson(draft)).asJsonObject)
                )) {
                    is Resource.Success -> {
                        // Generate the local review copy from the exact draft the Vet signed.
                        // It includes the owner and Vet signature PNGs, rather than opening
                        // the old generic sample report.
                        val reportPath = runCatching { PdfHelper.createPostmortemReport(this@PostmortemStep6Activity, draft).absolutePath }.getOrNull()
                        // Keep the signed local draft until the report reaches its
                        // final decision. If Camp authorizes a controlled edit, the
                        // Vet resumes the approved section with all prior evidence
                        // and findings intact; each re-submit is versioned server-side.
                        draft.save(this@PostmortemStep6Activity)
                        val intent = Intent(this@PostmortemStep6Activity, PostmortemSuccessActivity::class.java).apply {
                            putExtra("WORK_ID", workId)
                            putExtra("FARMER_NAME", farmerName)
                            putExtra("POSTMORTEM_PDF_PATH", reportPath)
                        }
                        startActivity(intent)
                        finish()
                    }
                    is Resource.Error -> {
                        btnSubmitReport.isEnabled = true
                        android.widget.Toast.makeText(this@PostmortemStep6Activity, result.message, android.widget.Toast.LENGTH_LONG).show()
                    }
                    Resource.Loading -> Unit
                }
            }
        }
    }
}
