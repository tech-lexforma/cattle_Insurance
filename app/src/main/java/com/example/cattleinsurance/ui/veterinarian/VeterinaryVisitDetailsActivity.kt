package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.DateTimeUtils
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
    private lateinit var tvReferencePhotoSource: TextView
    private lateinit var ivReferenceFront: ImageView
    private lateinit var ivReferenceRear: ImageView
    private lateinit var ivReferenceLeft: ImageView
    private lateinit var ivReferenceRight: ImageView
    private lateinit var ivReferenceTag: ImageView
    private lateinit var ivReferenceOwner: ImageView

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
        tvReferencePhotoSource = findViewById(R.id.tvReferencePhotoSource)
        ivReferenceFront = findViewById(R.id.ivReferenceFront)
        ivReferenceRear = findViewById(R.id.ivReferenceRear)
        ivReferenceLeft = findViewById(R.id.ivReferenceLeft)
        ivReferenceRight = findViewById(R.id.ivReferenceRight)
        ivReferenceTag = findViewById(R.id.ivReferenceTag)
        ivReferenceOwner = findViewById(R.id.ivReferenceOwner)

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
        routePostmortemCaseIfNeeded(workId, farmerName, cattleTag)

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
            loadReferencePhotos(workId)
        }
    }

    /** Defensive live routing for cards opened from stale task lists, links or
     * notifications. A claim/postmortem must never render as an enrollment
     * visit merely because an older client passed generic screen extras. */
    private fun routePostmortemCaseIfNeeded(workId: String, farmerName: String, cattleTag: String) {
        lifecycleScope.launch {
            val result = ServiceLocator.getWorkflowRepository().case(workId)
            val case = (result as? Resource.Success)?.data ?: return@launch
            val purpose = case.requestPurpose.orEmpty()
            val isPostmortem = case.caseType.equals("CLAIM", ignoreCase = true) ||
                purpose.contains("postmortem", ignoreCase = true) ||
                purpose.contains("death", ignoreCase = true) ||
                case.tasks.any { it.taskType.equals("POSTMORTEM", ignoreCase = true) }
            if (isPostmortem) {
                startActivity(Intent(this@VeterinaryVisitDetailsActivity, PostmortemDetailsActivity::class.java).apply {
                    putExtra("WORK_ID", workId)
                    putExtra("FARMER_NAME", case.farmerName ?: farmerName)
                    putExtra("CATTLE_TAG", case.animalTagNumber ?: cattleTag)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                })
                finish()
            } else {
                bindLiveCaseDetails(case)
            }
        }
    }

    private fun bindLiveCaseDetails(case: com.example.cattleinsurance.model.WorkflowCaseDto) {
        tvWorkId.text = case.caseNumber
        tvWorkTitle.text = case.requestPurpose?.takeIf { it.isNotBlank() }
            ?: case.caseType.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }
        tvWorkDescription.text = case.notes?.takeIf { it.isNotBlank() } ?: "No additional details recorded."
        tvStatusBadge.text = case.status.replace('_', ' ').lowercase().replaceFirstChar { it.uppercase() }

        tvFarmerName.text = case.farmerName?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvFarmerId.text = case.farmerCode?.takeIf { it.isNotBlank() } ?: case.farmerId.ifBlank { "Not recorded" }
        tvFarmerMobile.text = case.farmerPhone?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvVillage.text = case.farmerVillageName?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvCattleTag.text = case.animalTagNumber?.takeIf { it.isNotBlank() } ?: case.animalId.ifBlank { "Not recorded" }
        tvTagHeader.text = tvCattleTag.text
        tvOwnerHeader.text = tvFarmerName.text
        tvInfoOwner.text = tvFarmerName.text

        tvAssignedVet.text = case.assignedVetName?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvFieldAgent.text = "Not recorded"
        tvAssignedDate.text = "Not recorded"
        val scheduled = case.dueAt?.takeIf { it.isNotBlank() }?.let(DateTimeUtils::formatToIst) ?: "Not scheduled"
        tvVisitDue.text = scheduled
        tvScheduled.text = scheduled
        tvScheduledDate.text = scheduled
        tvScheduledTime.text = ""

        tvAnimalSpecies.text = case.animalSpecies?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvInfoSpecies.text = tvAnimalSpecies.text
        tvInfoBreed.text = case.animalBreed?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvAnimalAge.text = case.animalAge?.takeIf { it.isNotBlank() } ?: "Not recorded"
        tvInfoAge.text = tvAnimalAge.text

        case.tasks.forEach { task ->
            val details = task.result ?: return@forEach
            details.get("animal_type")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }?.let {
                tvAnimalSpecies.text = it
                tvInfoSpecies.text = it
            }
            details.get("breed")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }?.let { tvInfoBreed.text = it }
            val years = details.get("age_years")?.takeIf { !it.isJsonNull }?.asInt
            val months = details.get("age_months")?.takeIf { !it.isJsonNull }?.asInt
            if (years != null) {
                val age = "$years years${if ((months ?: 0) > 0) " $months months" else ""}"
                tvAnimalAge.text = age
                tvInfoAge.text = age
            }
            details.get("sex")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }?.let { tvInfoGender.text = it }
            details.get("coat_color")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }?.let { tvInfoMarkings.text = it }
        }
    }

    /** Shows the exact enrollment evidence captured by the field worker, never
     * fabricated preview images. */
    private fun loadReferencePhotos(workId: String) {
        lifecycleScope.launch {
            val result = ServiceLocator.getWorkflowRepository().case(workId)
            if (result !is Resource.Success) {
                tvReferencePhotoSource.text = "Reference photos unavailable"
                return@launch
            }
            var count = 0
            result.data.documents.forEach { document ->
                val path = document.storagePath.orEmpty().lowercase()
                val target = when {
                    path.contains("enrollment_front") -> ivReferenceFront
                    path.contains("enrollment_rear") -> ivReferenceRear
                    path.contains("enrollment_left") -> ivReferenceLeft
                    path.contains("enrollment_right") -> ivReferenceRight
                    path.contains("enrollment_tag") -> ivReferenceTag
                    path.contains("enrollment_owner") -> ivReferenceOwner
                    else -> null
                }
                if (target != null && !document.url.isNullOrBlank()) {
                    Glide.with(this@VeterinaryVisitDetailsActivity)
                        .load(document.url)
                        .placeholder(R.drawable.ic_cow_photo_placeholder)
                        .error(R.drawable.ic_cow_photo_placeholder)
                        .into(target)
                    count++
                }
            }
            tvReferencePhotoSource.text = if (count > 0) "$count captured reference photo${if (count == 1) "" else "s"}" else "No uploaded reference photos"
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
