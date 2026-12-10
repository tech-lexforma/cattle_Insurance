package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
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
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class ExtendedAgentTaskDetailActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var etDetailSearch: EditText

    private lateinit var tvTaskAppId: TextView
    private lateinit var tvTaskBadge: TextView
    private lateinit var tvTaskTitle: TextView
    private lateinit var tvTaskSchedule: TextView
    private lateinit var tvTaskDistance: TextView

    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvFarmerMobile: TextView
    private lateinit var tvFarmerVillage: TextView
    private lateinit var tvFarmerLandmark: TextView
    private lateinit var tvFarmerCattleInfo: TextView
    private lateinit var layoutMobileClickable: View

    private lateinit var btnMuzzleScanner: MaterialButton
    private lateinit var btnEnrollment: MaterialButton

    private lateinit var currentTask: ExtendedAgentTaskModel
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_extended_agent_task_detail)

        sessionManager = SessionManager(this)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        val taskId = intent.getStringExtra("TASK_ID")
        if (taskId.isNullOrBlank()) {
            // A stale notification or re-used activity must not leave a field user
            // on a technical error page. The live queue is the correct recovery.
            startActivity(Intent(this, ExtendedAgentTasksActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            })
            finish()
            return
        }

        val liveTitle = intent.getStringExtra("TASK_TITLE").orEmpty().ifBlank { "Enrollment task" }
        val caseType = intent.getStringExtra("CASE_TYPE").orEmpty().ifBlank { "ENROLLMENT" }
        val farmerName = intent.getStringExtra("FARMER_NAME").orEmpty().ifBlank { "Farmer details unavailable" }
        val farmerCode = intent.getStringExtra("FARMER_CODE").orEmpty().ifBlank { "Farmer ID unavailable" }
        val farmerPhone = intent.getStringExtra("FARMER_PHONE").orEmpty()
        val cattleTag = intent.getStringExtra("CATTLE_TAG").orEmpty().ifBlank { "Tag unavailable" }
        val cattleBreed = intent.getStringExtra("CATTLE_BREED").orEmpty().ifBlank { "Breed unavailable" }
        val location = intent.getStringExtra("LOCATION").orEmpty().ifBlank { "Location unavailable" }
        val schedule = intent.getStringExtra("SCHEDULE").orEmpty().ifBlank { "Not scheduled" }
        val badgeText = intent.getStringExtra("TASK_BADGE").orEmpty().ifBlank { "In progress" }

        currentTask = ExtendedAgentTaskModel(
            id = taskId,
            caseType = caseType,
            title = liveTitle,
            farmerName = farmerName,
            farmerCode = farmerCode,
            farmerPhone = farmerPhone,
            cattleTag = cattleTag,
            cattleBreed = cattleBreed,
            location = location,
            scheduleTime = schedule,
            badgeText = badgeText,
            status = TaskStatus.IN_PROGRESS
        )

        // Seed an empty enrollment draft from the live farmer record.  Every
        // value remains editable; this only prevents the field worker from
        // retyping data the farmer already registered.
        if (caseType == "ENROLLMENT" && sessionManager.getEnrollmentDraft(taskId).isNullOrBlank()) {
            sessionManager.saveEnrollmentDraft(taskId, com.google.gson.Gson().toJson(FarmerEnrollmentDraft(
                taskId = taskId,
                farmerName = farmerName,
                farmerId = farmerCode,
                mobileNumber = farmerPhone,
                // The workflow response carries a single authoritative farmer
                // address. Keep it intact in the address field rather than
                // inventing village, district, or PIN values.
                landmark = location,
                // “New cattle — tag pending” is a workflow placeholder, never
                // an ear-tag. The field worker must scan or enter the real tag.
                earTagNumber = cattleTag.takeUnless {
                    it.contains("tag pending", ignoreCase = true) ||
                        it.contains("new cattle", ignoreCase = true)
                }.orEmpty(),
                breed = cattleBreed.takeUnless { it == "Breed unavailable" }.orEmpty(),
                needsCattleDetailsReview = true
            )))
        }

        initializeViews()
        populateData(currentTask)
        setupListeners()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // FLAG_ACTIVITY_SINGLE_TOP callers must replace stale extras instead of
        // displaying the task that happened to be open before navigation.
        setIntent(intent)
        recreate()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        etDetailSearch = findViewById(R.id.etDetailSearch)

        tvTaskAppId = findViewById(R.id.tvTaskAppId)
        tvTaskBadge = findViewById(R.id.tvTaskBadge)
        tvTaskTitle = findViewById(R.id.tvTaskTitle)
        tvTaskSchedule = findViewById(R.id.tvTaskSchedule)
        tvTaskDistance = findViewById(R.id.tvTaskDistance)

        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerSubCode = findViewById(R.id.tvFarmerSubCode)
        tvFarmerMobile = findViewById(R.id.tvFarmerMobile)
        tvFarmerVillage = findViewById(R.id.tvFarmerVillage)
        tvFarmerLandmark = findViewById(R.id.tvFarmerLandmark)
        tvFarmerCattleInfo = findViewById(R.id.tvFarmerCattleInfo)
        layoutMobileClickable = findViewById(R.id.layoutMobileClickable)

        btnMuzzleScanner = findViewById(R.id.btnMuzzleScanner)
        btnEnrollment = findViewById(R.id.btnEnrollment)
    }

    private fun populateData(task: ExtendedAgentTaskModel) {
        tvTaskAppId.text = task.id
        tvTaskBadge.text = task.badgeText
        tvTaskTitle.text = task.title
        tvTaskSchedule.text = task.scheduleTime
        tvTaskDistance.text = task.distanceText

        tvFarmerName.text = task.farmerName
        tvFarmerSubCode.text = "${task.farmerCode} • ${task.farmerCategory}"
        tvFarmerMobile.text = task.farmerPhone
        tvFarmerVillage.text = task.location
        tvFarmerLandmark.text = task.landmark
        tvFarmerCattleInfo.text = if (task.caseType == "ENROLLMENT") "Valuation Pending • Premium determined after configuration" else "Service request • field visit required"

        if (task.caseType != "ENROLLMENT") {
            findViewById<View>(R.id.cardChecklist)?.visibility = View.GONE
            btnMuzzleScanner.visibility = View.GONE
            btnEnrollment.text = "Complete Service Visit"
            tvTaskBadge.text = task.badgeText.replace('_', ' ')
            return
        }

        when (task.status) {
            TaskStatus.COMPLETED -> {
                tvTaskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
                tvTaskBadge.setTextColor(Color.parseColor("#16A34A"))
            }
            TaskStatus.IN_PROGRESS -> {
                tvTaskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FDE8E0"))
                tvTaskBadge.setTextColor(Color.parseColor("#C85A32"))
            }
            TaskStatus.ASSIGNED -> {
                tvTaskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FDE8E0"))
                tvTaskBadge.setTextColor(Color.parseColor("#C85A32"))
            }
            TaskStatus.ALL -> {
                tvTaskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
                tvTaskBadge.setTextColor(Color.parseColor("#16A34A"))
            }
        }

        updateEnrollmentAndScannerButtonsUi()
    }

    override fun onResume() {
        super.onResume()
        if (::currentTask.isInitialized) {
            updateEnrollmentAndScannerButtonsUi()
        }
    }

    private fun updateEnrollmentAndScannerButtonsUi() {
        if (!::currentTask.isInitialized) return
        if (currentTask.caseType != "ENROLLMENT") {
            findViewById<View>(R.id.cardChecklist)?.visibility = View.GONE
            btnMuzzleScanner.visibility = View.GONE
            btnEnrollment.text = "Complete Service Visit"
            btnEnrollment.isEnabled = true
            btnEnrollment.alpha = 1f
            btnEnrollment.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#C85A32"))
            btnEnrollment.setTextColor(Color.WHITE)
            return
        }
        val caseRepo = com.example.cattleinsurance.di.ServiceLocator.getCaseRepository().getCaseById(currentTask.id)
        val draftJson = sessionManager.getEnrollmentDraft(currentTask.id)
        val draft = if (!draftJson.isNullOrBlank()) {
            com.google.gson.Gson().fromJson(draftJson, FarmerEnrollmentDraft::class.java)
        } else {
            FarmerEnrollmentDraft(taskId = currentTask.id)
        }

        val isApproved = caseRepo?.currentStatus == com.example.cattleinsurance.model.CaseStatus.ENROLLMENT_APPROVED
        val isSupportNeeded = caseRepo?.currentStatus == com.example.cattleinsurance.model.CaseStatus.SUPPORT_IN_PROGRESS
        val isSupportCompleted = caseRepo?.childTasks?.any { it.taskType == com.example.cattleinsurance.model.TaskType.ENROLLMENT_SUPPORT && it.status == com.example.cattleinsurance.model.CaseStatus.SUPPORT_COMPLETED } == true
        val isAllCompleted = draft.isAllMandatoryStepsCompleted()

        // Update Checklist step UI texts
        val tvStepKycStatus = findViewById<TextView>(R.id.tvStepKycStatus)
        val tvStepBankStatus = findViewById<TextView>(R.id.tvStepBankStatus)
        val tvStepTaggingTypeStatus = findViewById<TextView>(R.id.tvStepTaggingTypeStatus)
        val tvStepCattleDetailsStatus = findViewById<TextView>(R.id.tvStepCattleDetailsStatus)
        val tvStepDocsStatus = findViewById<TextView>(R.id.tvStepDocsStatus)
        val tvStepMuzzleStatus = findViewById<TextView>(R.id.tvStepMuzzleStatus)
        findViewById<View>(R.id.stepBcsRow)?.visibility = View.GONE
        val tvStepInsuredAmountStatus = findViewById<TextView>(R.id.tvStepInsuredAmountStatus)
        val tvStepReviewStatus = findViewById<TextView>(R.id.tvStepReviewStatus)

        bindStepStatus(tvStepKycStatus, draft.isKycValidated && draft.isAadhaarVerified)
        bindStepStatus(tvStepBankStatus, draft.isBankVerified)
        bindStepStatus(tvStepTaggingTypeStatus, draft.taggingType.isNotBlank() && draft.taggingType != "Existing ear tag")
        if (draft.needsCattleDetailsReview || draft.taggingType == "Existing ear tag") {
            tvStepCattleDetailsStatus.text = "Pre-filled • Review"
            tvStepCattleDetailsStatus.setTextColor(Color.parseColor("#0284C7"))
        } else {
            bindStepStatus(tvStepCattleDetailsStatus, draft.earTagNumber.isNotBlank() && draft.breed.isNotBlank())
        }
        bindStepStatus(tvStepDocsStatus, draft.isIdentityProofUploaded || draft.isBankProofUploaded || draft.isAnimalPhotoUploaded || draft.photoTagCloseupCaptured)

        if (draft.isMuzzleCaptured) {
            tvStepMuzzleStatus?.text = "Completed ✓"
            tvStepMuzzleStatus?.setTextColor(Color.parseColor("#16A34A"))
        } else if (isSupportNeeded) {
            tvStepMuzzleStatus?.text = "Vet Support Needed"
            tvStepMuzzleStatus?.setTextColor(Color.parseColor("#E65100"))
        } else {
            tvStepMuzzleStatus?.text = "Not Started"
            tvStepMuzzleStatus?.setTextColor(Color.parseColor("#C85A32"))
        }

        if (draft.confirmedInsuredAmount != null) {
            val amt = draft.confirmedInsuredAmount!!.toInt()
            tvStepInsuredAmountStatus?.text = "Completed ✓ (₹ $amt)"
            tvStepInsuredAmountStatus?.setTextColor(Color.parseColor("#16A34A"))
        } else {
            tvStepInsuredAmountStatus?.text = "Not Started"
            tvStepInsuredAmountStatus?.setTextColor(Color.parseColor("#C85A32"))
        }

        bindStepStatus(tvStepReviewStatus, draft.isReviewCompleted())

        // Muzzle Scanner button setup
        btnMuzzleScanner.text = "Send to Vet for Support"
        btnMuzzleScanner.isEnabled = true
        btnMuzzleScanner.alpha = 1.0f
        btnMuzzleScanner.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FFF2EC"))
        btnMuzzleScanner.setStrokeColor(android.content.res.ColorStateList.valueOf(Color.parseColor("#C85A32")))
        btnMuzzleScanner.strokeWidth = 2
        btnMuzzleScanner.setTextColor(Color.parseColor("#C85A32"))

        when {
            isApproved -> {
                tvTaskBadge.text = "Approved"
                tvTaskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
                tvTaskBadge.setTextColor(Color.parseColor("#16A34A"))

                btnEnrollment.text = "Enrollment Approved ✓"
                btnEnrollment.isEnabled = false
                btnEnrollment.alpha = 0.9f
                btnEnrollment.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
                btnEnrollment.setTextColor(Color.parseColor("#16A34A"))
            }
            isSupportNeeded -> {
                tvTaskBadge.text = "Vet Support Needed"
                tvTaskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FFF3E0"))
                tvTaskBadge.setTextColor(Color.parseColor("#E65100"))

                btnEnrollment.text = "Awaiting Vet Support..."
                btnEnrollment.isEnabled = true
                btnEnrollment.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#F57C00"))
                btnEnrollment.setTextColor(Color.WHITE)
            }
            isAllCompleted -> {
                tvTaskBadge.text = if (isSupportCompleted) "Vet support completed — continue enrollment" else "Ready to Approve"
                tvTaskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E3F2FD"))
                tvTaskBadge.setTextColor(Color.parseColor("#0284C7"))

                btnEnrollment.text = "Approve New Insured Animal"
                btnEnrollment.isEnabled = true
                btnEnrollment.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#16A34A"))
                btnEnrollment.setTextColor(Color.WHITE)
            }
            else -> {
                tvTaskBadge.text = if (isSupportCompleted) "Vet support completed — continue enrollment" else "In Progress"
                tvTaskBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FDE8E0"))
                tvTaskBadge.setTextColor(Color.parseColor("#C85A32"))

                btnEnrollment.text = "Continue Enrollment"
                btnEnrollment.isEnabled = true
                btnEnrollment.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#C85A32"))
                btnEnrollment.setTextColor(Color.WHITE)
            }
        }
    }

    private fun bindStepStatus(tv: TextView?, isCompleted: Boolean) {
        if (tv == null) return
        if (isCompleted) {
            tv.text = "Completed ✓"
            tv.setTextColor(Color.parseColor("#16A34A"))
        } else {
            tv.text = "Not Started"
            tv.setTextColor(Color.parseColor("#C85A32"))
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            finish()
        }

        layoutMobileClickable.setOnClickListener {
            dialPhone(currentTask.farmerPhone)
        }

        tvFarmerMobile.setOnClickListener {
            dialPhone(currentTask.farmerPhone)
        }

        // Checklist Row Click Listeners
        // Checklist rows always resume the first incomplete mandatory step;
        // users cannot bypass Muzzle, BCS, or valuation to reach review.
        val continueStrictly = View.OnClickListener { launchFirstIncompleteEnrollmentStep() }
        findViewById<View>(R.id.stepKycRow)?.setOnClickListener(continueStrictly)
        findViewById<View>(R.id.stepBankRow)?.setOnClickListener(continueStrictly)
        findViewById<View>(R.id.stepTaggingTypeRow)?.setOnClickListener(continueStrictly)
        findViewById<View>(R.id.stepCattleDetailsRow)?.setOnClickListener(continueStrictly)
        findViewById<View>(R.id.stepDocsRow)?.setOnClickListener(continueStrictly)

        val launchMuzzle = View.OnClickListener {
            val enrollmentData = EnrollmentData(
                taskId = currentTask.id,
                farmerName = currentTask.farmerName,
                farmerCode = currentTask.farmerCode,
                farmerCategory = currentTask.farmerCategory,
                breed = currentTask.cattleBreed
            )
            val intent = Intent(this, MuzzleEnrollmentActivity::class.java).apply {
                putExtra("TASK_ID", currentTask.id)
                putExtra("ENROLLMENT_DATA", enrollmentData)
            }
            startActivity(intent)
        }

        val launchBcs = View.OnClickListener {
            val enrollmentData = EnrollmentData(
                taskId = currentTask.id,
                farmerName = currentTask.farmerName,
                farmerCode = currentTask.farmerCode,
                farmerCategory = currentTask.farmerCategory,
                breed = currentTask.cattleBreed
            )
            val intent = Intent(this, BodyScoreScanActivity::class.java).apply {
                putExtra("TASK_ID", currentTask.id)
                putExtra("ENROLLMENT_DATA", enrollmentData)
            }
            startActivity(intent)
        }

        val launchInsuredAmount = View.OnClickListener {
            val enrollmentData = EnrollmentData(
                taskId = currentTask.id,
                farmerName = currentTask.farmerName,
                farmerCode = currentTask.farmerCode,
                farmerCategory = currentTask.farmerCategory,
                breed = currentTask.cattleBreed
            )
            val intent = Intent(this, InsuredAmountActivity::class.java).apply {
                putExtra("TASK_ID", currentTask.id)
                putExtra("ENROLLMENT_DATA", enrollmentData)
            }
            startActivity(intent)
        }

        if (currentTask.caseType != "ENROLLMENT") {
            btnEnrollment.setOnClickListener {
                submitLive("COMPLETE_SERVICE_VISIT", "Service visit completed and sent to Camp In-charge for review.")
            }
            return
        }

        findViewById<View>(R.id.stepMuzzleRow)?.setOnClickListener(continueStrictly)
        findViewById<View>(R.id.stepBcsRow)?.setOnClickListener(continueStrictly)
        findViewById<View>(R.id.stepInsuredAmountRow)?.setOnClickListener(continueStrictly)

        findViewById<View>(R.id.stepReviewRow)?.setOnClickListener(continueStrictly)

        btnEnrollment.setOnClickListener {
            val draftJson = sessionManager.getEnrollmentDraft(currentTask.id)
            val draft = if (!draftJson.isNullOrBlank()) {
                com.google.gson.Gson().fromJson(draftJson, FarmerEnrollmentDraft::class.java)
            } else {
                FarmerEnrollmentDraft(taskId = currentTask.id)
            }

            if (!draft.isAllMandatoryStepsCompleted()) {
                launchFirstIncompleteEnrollmentStep()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Approve New Insured Animal")
                .setMessage("Approve enrollment for ${currentTask.farmerName} (${currentTask.cattleTag}) and activate policy?")
                .setPositiveButton("Approve & Activate Policy") { _, _ ->
                    submitLive("SUBMIT_ENROLLMENT", "Policy created and activated for the farmer.")
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        btnMuzzleScanner.setOnClickListener {
            val reasons = arrayOf("Muzzle pattern quality issue", "BCS / Cattle health query", "Ear tag / Animal identity issue", "Other verification issue")
            var selectedIndex = 0
            val etNotes = EditText(this).apply {
                hint = "Enter mandatory note for Veterinarian..."
                setPadding(32, 24, 32, 24)
            }
            val layout = android.widget.LinearLayout(this).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                setPadding(32, 16, 32, 16)
                addView(etNotes)
            }

            AlertDialog.Builder(this)
                .setTitle("Send to Vet for Support")
                .setSingleChoiceItems(reasons, 0) { _, which ->
                    selectedIndex = which
                }
                .setView(layout)
                .setPositiveButton("Send Request") { _, _ ->
                    val noteText = etNotes.text.toString().trim()
                    if (noteText.isEmpty()) {
                        Toast.makeText(this, "Mandatory note required for Vet support", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    val selectedReason = reasons[selectedIndex]
                    submitLive("REQUEST_VET_SUPPORT", "Support request sent to Veterinarian ✓", "$selectedReason: $noteText")
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        etDetailSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                // A task detail screen represents one live workflow case.  Do not
                // replace it with a mock task based on a free-text search.
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun launchFirstIncompleteEnrollmentStep() {
        val draft = sessionManager.getEnrollmentDraft(currentTask.id)?.let {
            runCatching { com.google.gson.Gson().fromJson(it, FarmerEnrollmentDraft::class.java) }.getOrNull()
        } ?: FarmerEnrollmentDraft(taskId = currentTask.id)
        lifecycleScope.launch {
            // A new-cattle request begins as SERVICE_REQUEST so the Assigner can
            // route it. This server action converts that same canonical record
            // into ENROLLMENT and creates its required enrollment tasks before
            // KYC is saved. It is safe to call again after a configuration change.
            when (val result = ServiceLocator.getWorkflowRepository().action(
                currentTask.id,
                com.example.cattleinsurance.model.WorkflowActionRequest(action = "START_ENROLLMENT_WORKFLOW")
            )) {
                is Resource.Success -> {
                    val intent = Intent(this@ExtendedAgentTaskDetailActivity, draft.getFirstIncompleteStepClass()).apply {
                        putExtra("TASK_ID", currentTask.id)
                        putExtra("ENROLLMENT_DATA", EnrollmentData(
                            taskId = currentTask.id, farmerName = currentTask.farmerName,
                            farmerCode = currentTask.farmerCode, farmerCategory = currentTask.farmerCategory,
                            breed = currentTask.cattleBreed
                        ))
                    }
                    startActivity(intent)
                }
                is Resource.Error -> Toast.makeText(
                    this@ExtendedAgentTaskDetailActivity,
                    result.message.ifBlank { "Could not start enrollment. Please retry." },
                    Toast.LENGTH_LONG
                ).show()
                Resource.Loading -> Unit
            }
        }
    }

    private fun dialPhone(phone: String) {
        val cleanPhone = phone.replace(" ", "")
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone"))
        startActivity(intent)
    }

    private fun submitLive(action: String, success: String, note: String? = null) {
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().action(currentTask.id, WorkflowActionRequest(action = action, note = note))) {
                is Resource.Success -> {
                    if (action == "COMPLETE_SERVICE_VISIT") {
                        AlertDialog.Builder(this@ExtendedAgentTaskDetailActivity)
                            .setTitle("Service visit submitted")
                            .setMessage("The visit is now with the Camp In-charge for review. You can track its status from the task history.")
                            .setPositiveButton("Back to My Tasks") { _, _ ->
                                startActivity(Intent(this@ExtendedAgentTaskDetailActivity, ExtendedAgentTasksActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                })
                                finish()
                            }
                            .setCancelable(false)
                            .show()
                    } else {
                        Toast.makeText(this@ExtendedAgentTaskDetailActivity, success, Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
                is Resource.Error -> Toast.makeText(this@ExtendedAgentTaskDetailActivity, result.message, Toast.LENGTH_LONG).show()
                Resource.Loading -> Unit
            }
        }
    }
}
