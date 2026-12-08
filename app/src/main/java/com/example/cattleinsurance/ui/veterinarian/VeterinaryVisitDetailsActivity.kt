package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import kotlinx.coroutines.launch

class VeterinaryVisitDetailsActivity : AppCompatActivity() {

    private lateinit var btnBack: View
    private lateinit var tvWorkId: TextView
    private lateinit var tvStatusBadge: TextView
    private lateinit var tvWorkTitle: TextView
    private lateinit var tvWorkDescription: TextView

    private lateinit var cardAssignment: View
    private lateinit var tvAssignedVet: TextView
    private lateinit var tvFieldAgent: TextView
    private lateinit var tvAssignedDate: TextView
    private lateinit var tvVisitDue: TextView
    private lateinit var tvScheduled: TextView

    private lateinit var cardFarmerAnimal: View
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerId: TextView
    private lateinit var tvFarmerMobile: TextView
    private lateinit var tvVillage: TextView
    private lateinit var tvCattleTag: TextView
    private lateinit var tvAnimalSpecies: TextView
    private lateinit var tvAnimalAge: TextView

    private lateinit var rowFarmerId: View
    private lateinit var rowMobile: View
    private lateinit var rowAnimalSpecies: View
    private lateinit var rowAnimalAge: View

    private lateinit var cardVisitSchedule: View
    private lateinit var tvScheduledDate: TextView
    private lateinit var tvScheduledTime: TextView

    private lateinit var cardNeedToCorrect: View
    private lateinit var tvNeedToCorrectDesc: TextView

    private lateinit var cardReferencePhotos: View
    private lateinit var tvTagHeader: TextView
    private lateinit var tvOwnerHeader: TextView

    private lateinit var cardAnimalInformation: View
    private lateinit var tvInfoOwner: TextView
    private lateinit var tvInfoSpecies: TextView
    private lateinit var tvInfoBreed: TextView
    private lateinit var tvInfoAge: TextView
    private lateinit var tvInfoGender: TextView
    private lateinit var tvInfoMarkings: TextView

    private lateinit var tvDisclaimerNote: View
    private lateinit var btnStartVisit: Button

    private var currentStatus: String = "Assigned"
    private var isEditRequested: Boolean = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_veterinary_visit_details)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateData()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvWorkId = findViewById(R.id.tvWorkId)
        tvStatusBadge = findViewById(R.id.tvStatusBadge)
        tvWorkTitle = findViewById(R.id.tvWorkTitle)
        tvWorkDescription = findViewById(R.id.tvWorkDescription)

        cardAssignment = findViewById(R.id.cardAssignment)
        tvAssignedVet = findViewById(R.id.tvAssignedVet)
        tvFieldAgent = findViewById(R.id.tvFieldAgent)
        tvAssignedDate = findViewById(R.id.tvAssignedDate)
        tvVisitDue = findViewById(R.id.tvVisitDue)
        tvScheduled = findViewById(R.id.tvScheduled)

        cardFarmerAnimal = findViewById(R.id.cardFarmerAnimal)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerId = findViewById(R.id.tvFarmerId)
        tvFarmerMobile = findViewById(R.id.tvFarmerMobile)
        tvVillage = findViewById(R.id.tvVillage)
        tvCattleTag = findViewById(R.id.tvCattleTag)
        tvAnimalSpecies = findViewById(R.id.tvAnimalSpecies)
        tvAnimalAge = findViewById(R.id.tvAnimalAge)

        rowFarmerId = findViewById(R.id.rowFarmerId)
        rowMobile = findViewById(R.id.rowMobile)
        rowAnimalSpecies = findViewById(R.id.rowAnimalSpecies)
        rowAnimalAge = findViewById(R.id.rowAnimalAge)

        cardVisitSchedule = findViewById(R.id.cardVisitSchedule)
        tvScheduledDate = findViewById(R.id.tvScheduledDate)
        tvScheduledTime = findViewById(R.id.tvScheduledTime)

        cardNeedToCorrect = findViewById(R.id.cardNeedToCorrect)
        tvNeedToCorrectDesc = findViewById(R.id.tvNeedToCorrectDesc)

        cardReferencePhotos = findViewById(R.id.cardReferencePhotos)
        tvTagHeader = findViewById(R.id.tvTagHeader)
        tvOwnerHeader = findViewById(R.id.tvOwnerHeader)

        cardAnimalInformation = findViewById(R.id.cardAnimalInformation)
        tvInfoOwner = findViewById(R.id.tvInfoOwner)
        tvInfoSpecies = findViewById(R.id.tvInfoSpecies)
        tvInfoBreed = findViewById(R.id.tvInfoBreed)
        tvInfoAge = findViewById(R.id.tvInfoAge)
        tvInfoGender = findViewById(R.id.tvInfoGender)
        tvInfoMarkings = findViewById(R.id.tvInfoMarkings)

        tvDisclaimerNote = findViewById(R.id.tvDisclaimerNote)
        btnStartVisit = findViewById(R.id.btnStartVisit)
    }

    private fun populateData() {
        val rawWorkId = intent.getStringExtra("WORK_ID") ?: intent.getStringExtra("TASK_ID")
        if (rawWorkId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work / Task ID missing. Please select a valid task from your queue."
            )
            return
        }
        val workId = rawWorkId
        val title = intent.getStringExtra("TITLE").orEmpty().ifBlank { "Veterinary task" }
        val farmerName = intent.getStringExtra("FARMER_NAME").orEmpty().ifBlank { "Farmer details unavailable" }
        val cattleTag = intent.getStringExtra("CATTLE_TAG").orEmpty().ifBlank { "Tag unavailable" }
        val status = intent.getStringExtra("STATUS").orEmpty().ifBlank { "Assigned" }

        currentStatus = status

        tvWorkId.text = workId
        tvWorkTitle.text = title
        tvFarmerName.text = farmerName
        tvCattleTag.text = cattleTag
        tvTagHeader.text = cattleTag
        tvOwnerHeader.text = farmerName
        tvInfoOwner.text = farmerName

        if (status.equals("Completed", ignoreCase = true)) {
            tvStatusBadge.text = "Completed"
            tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
            tvStatusBadge.setTextColor(Color.parseColor("#16A34A"))

            tvWorkDescription.visibility = View.GONE
            cardAssignment.visibility = View.GONE

            rowFarmerId.visibility = View.GONE
            rowMobile.visibility = View.GONE
            rowAnimalSpecies.visibility = View.GONE
            rowAnimalAge.visibility = View.GONE

            tvVillage.text = intent.getStringExtra("VILLAGE").orEmpty().ifBlank { "Location unavailable" }

            cardVisitSchedule.visibility = View.VISIBLE
            tvScheduledDate.text = intent.getStringExtra("SCHEDULE_DATE").orEmpty().ifBlank { "Not scheduled" }
            tvScheduledTime.text = intent.getStringExtra("SCHEDULE_TIME").orEmpty()

            cardNeedToCorrect.visibility = View.VISIBLE
            cardReferencePhotos.visibility = View.GONE
            cardAnimalInformation.visibility = View.GONE
            tvDisclaimerNote.visibility = View.GONE

            btnStartVisit.text = "Request to edit"
        } else if (status.equals("Declined", ignoreCase = true)) {
            tvStatusBadge.text = "Declined"
            tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_expired)
            tvStatusBadge.setTextColor(Color.parseColor("#C62828"))

            tvWorkDescription.visibility = View.VISIBLE
            cardAssignment.visibility = View.VISIBLE

            rowFarmerId.visibility = View.VISIBLE
            rowMobile.visibility = View.VISIBLE
            rowAnimalSpecies.visibility = View.VISIBLE
            rowAnimalAge.visibility = View.VISIBLE

            cardVisitSchedule.visibility = View.GONE
            cardNeedToCorrect.visibility = View.GONE

            cardReferencePhotos.visibility = View.GONE
            cardAnimalInformation.visibility = View.GONE
            tvDisclaimerNote.visibility = View.GONE

            btnStartVisit.text = "Review"
        } else {
            tvStatusBadge.text = if (status.isNotBlank()) status else "Assigned"
            tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
            tvStatusBadge.setTextColor(Color.parseColor("#0284C7"))

            tvWorkDescription.visibility = View.VISIBLE
            cardAssignment.visibility = View.VISIBLE

            rowFarmerId.visibility = View.VISIBLE
            rowMobile.visibility = View.VISIBLE
            rowAnimalSpecies.visibility = View.VISIBLE
            rowAnimalAge.visibility = View.VISIBLE

            cardVisitSchedule.visibility = View.GONE
            cardNeedToCorrect.visibility = View.GONE

            cardReferencePhotos.visibility = View.VISIBLE
            cardAnimalInformation.visibility = View.VISIBLE
            tvDisclaimerNote.visibility = View.VISIBLE

            btnStartVisit.text = "Start Visit"
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        btnStartVisit.setOnClickListener {
            if (currentStatus.equals("Completed", ignoreCase = true) || currentStatus.contains("Verified", ignoreCase = true) || currentStatus.contains("Submitted", ignoreCase = true)) {
                Toast.makeText(this, "Task completed. Only Camp In-charge or Senior Officer can return tasks for correction.", Toast.LENGTH_LONG).show()
            } else {
                val workId = tvWorkId.text.toString().trim()
                val title = tvWorkTitle.text.toString().trim()
                when {
                    title.contains("Enrollment", ignoreCase = true) || title.contains("Insurance", ignoreCase = true) -> {
                        startEnrollmentWorkflow(workId, title)
                    }
                    title.contains("Support", ignoreCase = true) -> {
                        val etFinding = android.widget.EditText(this).apply {
                            hint = "Enter support finding for Extension Agent..."
                            setPadding(32, 24, 32, 24)
                        }
                        AlertDialog.Builder(this)
                            .setTitle("Submit Support Finding")
                            .setMessage("Submit findings to Extension Agent for $workId?")
                            .setView(etFinding)
                            .setPositiveButton("Submit Finding") { _, _ ->
                                val notes = etFinding.text.toString().trim().ifEmpty { "Vet support finding completed and validated." }
                                submitLive(workId, WorkflowActionRequest(action = "VET_SUPPORT_COMPLETE", note = notes), "Support finding submitted. Ownership returned to Extension Agent ✓")
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }
                    title.contains("Muzzle", ignoreCase = true) -> {
                        submitLive(workId, WorkflowActionRequest(action = "COMPLETE_TASK", taskType = "MUZZLE_ENROLLMENT", note = "Muzzle print verified by Veterinarian."), "Muzzle Verification Complete ✓")
                    }
                    title.contains("Inspection", ignoreCase = true) -> {
                        submitLive(workId, WorkflowActionRequest(action = "SUBMIT_VET_REPORT", note = "Enrollment health inspection report submitted by Veterinarian."), "Enrollment Inspection Report Submitted ✓")
                    }
                    title.contains("Postmortem", ignoreCase = true) -> {
                        val intent = Intent(this, PostmortemDetailsActivity::class.java).apply {
                            putExtra("WORK_ID", workId)
                            putExtra("FARMER_NAME", tvFarmerName.text.toString())
                            putExtra("CATTLE_TAG", tvCattleTag.text.toString())
                        }
                        startActivity(intent)
                    }
                    else -> {
                        // A routed visit is an insurance workflow when the Vet
                        // starts it. The existing enrollment screens retain the
                        // original farmer/tag details and allow controlled edits.
                        startEnrollmentWorkflow(workId, title)
                    }
                }
            }
        }
    }

    private fun startEnrollmentWorkflow(workId: String, title: String) {
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().action(
                workId,
                WorkflowActionRequest(action = "START_ENROLLMENT_WORKFLOW", note = "Veterinarian started enrollment verification.")
            )) {
                is Resource.Success -> openPrefilledEnrollment(workId, title)
                is Resource.Error -> Toast.makeText(this@VeterinaryVisitDetailsActivity, result.message, Toast.LENGTH_LONG).show()
                Resource.Loading -> Unit
            }
        }
    }

    private fun openPrefilledEnrollment(workId: String, title: String) {
        lifecycleScope.launch {
            val detail = (ServiceLocator.getWorkflowRepository().case(workId) as? Resource.Success)?.data
            startActivity(Intent(this@VeterinaryVisitDetailsActivity, com.example.cattleinsurance.ui.extendedagent.ExtendedAgentTaskDetailActivity::class.java).apply {
                putExtra("TASK_ID", workId)
                putExtra("TASK_TITLE", title.ifBlank { "Veterinarian insurance enrollment" })
                putExtra("CASE_TYPE", "ENROLLMENT")
                putExtra("FARMER_NAME", detail?.farmerName ?: tvFarmerName.text.toString())
                putExtra("FARMER_CODE", detail?.farmerCode.orEmpty())
                putExtra("FARMER_PHONE", detail?.farmerPhone.orEmpty())
                putExtra("LOCATION", detail?.farmerVillageName.orEmpty())
                putExtra("CATTLE_TAG", detail?.animalTagNumber ?: tvCattleTag.text.toString())
                putExtra("CATTLE_BREED", detail?.animalBreed.orEmpty())
                putExtra("ACTOR_ROLE", "VETERINARIAN")
                putExtra("SEED_ENROLLMENT_DRAFT", true)
            })
        }
    }

    private fun submitLive(caseId: String, action: WorkflowActionRequest, success: String) {
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().action(caseId, action)) {
                is Resource.Success -> { Toast.makeText(this@VeterinaryVisitDetailsActivity, success, Toast.LENGTH_LONG).show(); finish() }
                is Resource.Error -> Toast.makeText(this@VeterinaryVisitDetailsActivity, result.message, Toast.LENGTH_LONG).show()
                Resource.Loading -> Unit
            }
        }
    }
}
