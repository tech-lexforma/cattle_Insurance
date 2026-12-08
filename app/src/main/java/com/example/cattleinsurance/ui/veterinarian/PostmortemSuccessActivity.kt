package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class PostmortemSuccessActivity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvReportRef: TextView
    private lateinit var tvSummaryWorkId: TextView
    private lateinit var tvSummaryFarmer: TextView
    private lateinit var btnViewReport: View
    private lateinit var btnReturnToMyWork: Button
    private lateinit var btnRequestEdit: View
    private var reportPath: String? = null

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_success)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvReportRef = findViewById(R.id.tvReportRef)
        tvSummaryWorkId = findViewById(R.id.tvSummaryWorkId)
        tvSummaryFarmer = findViewById(R.id.tvSummaryFarmer)
        btnViewReport = findViewById(R.id.btnViewReport)
        btnReturnToMyWork = findViewById(R.id.btnReturnToMyWork)
        btnRequestEdit = findViewById(R.id.btnRequestEdit)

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

        tvSummaryWorkId.text = workId
        tvSummaryFarmer.text = farmerName
        reportPath = intent.getStringExtra("POSTMORTEM_PDF_PATH")

    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        btnViewReport.setOnClickListener {
            val workId = tvSummaryWorkId.text.toString()
            val intent = Intent(this, com.example.cattleinsurance.ui.PdfViewerActivity::class.java).apply {
                putExtra("PDF_TITLE", "Postmortem_Report_$workId.pdf")
                putExtra("PDF_FILE_NAME", "postmortem_report.pdf")
                putExtra("PDF_PATH", reportPath)
            }
            startActivity(intent)
        }
        btnRequestEdit.setOnClickListener { requestEdit() }

        btnReturnToMyWork.setOnClickListener {
            val intent = Intent(this, VeterinarianTasksActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun requestEdit() {
        val labels = arrayOf("Animal identity", "Muzzle verification", "Evidence photos", "Clinical findings", "Owner acknowledgement", "Vet declaration")
        val selected = BooleanArray(labels.size)
        AlertDialog.Builder(this).setTitle("Request controlled edit").setMultiChoiceItems(labels, selected) { _, index, checked -> selected[index] = checked }
            .setPositiveButton("Continue") { _, _ ->
                val sectionIndexes = labels.indices.filter { selected[it] }
                if (sectionIndexes.isEmpty()) { Toast.makeText(this, "Select at least one section.", Toast.LENGTH_LONG).show(); return@setPositiveButton }
                val reason = EditText(this).apply { hint = "Mandatory reason"; minLines = 3 }
                AlertDialog.Builder(this).setTitle("Reason for edit request").setView(reason).setPositiveButton("Send to Camp") { _, _ ->
                    val text = reason.text.toString().trim()
                    if (text.isBlank()) { Toast.makeText(this, "A reason is required.", Toast.LENGTH_LONG).show(); return@setPositiveButton }
                    val values = JsonArray().apply { sectionIndexes.forEach { add(labels[it]) } }
                    lifecycleScope.launch {
                        when (val result = ServiceLocator.getWorkflowRepository().action(tvSummaryWorkId.text.toString(), WorkflowActionRequest("REQUEST_VET_EDIT", reason = text, result = JsonObject().apply { add("sections", values) }))) {
                            is Resource.Success -> Toast.makeText(this@PostmortemSuccessActivity, "Edit request sent to Camp In-charge.", Toast.LENGTH_LONG).show()
                            is Resource.Error -> Toast.makeText(this@PostmortemSuccessActivity, result.message, Toast.LENGTH_LONG).show()
                            Resource.Loading -> Unit
                        }
                    }
                }.setNegativeButton("Cancel", null).show()
            }.setNegativeButton("Cancel", null).show()
    }
}
