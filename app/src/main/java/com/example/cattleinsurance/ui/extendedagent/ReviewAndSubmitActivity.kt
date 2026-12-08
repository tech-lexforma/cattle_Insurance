package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

class ReviewAndSubmitActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var btnEditFarmerLoan: TextView
    private lateinit var btnEditAnimalTag: TextView
    private lateinit var btnViewAllDocs: TextView

    private lateinit var tvReviewFarmerAadhaar: TextView
    private lateinit var tvReviewLoanRequested: TextView
    private lateinit var tvReviewBankName: TextView
    private lateinit var tvReviewBankSub: TextView

    private lateinit var tvReviewAnimalBreed: TextView
    private lateinit var tvReviewAnimalCoatHealth: TextView
    private lateinit var tvReviewEarTag: TextView

    private lateinit var btnEditMuzzleBcs: TextView
    private lateinit var tvReviewMuzzleId: TextView
    private lateinit var tvMuzzleVerifiedBadge: TextView
    private lateinit var tvReviewBcsScore: TextView
    private lateinit var tvBcsScannedBadge: TextView

    private lateinit var cbFarmerConsent: CheckBox
    private lateinit var tvConsentSubtext: TextView

    private lateinit var btnBackToDocs: MaterialButton
    private lateinit var btnSubmitApplication: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review_and_submit)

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

        btnEditFarmerLoan = findViewById(R.id.btnEditFarmerLoan)
        btnEditAnimalTag = findViewById(R.id.btnEditAnimalTag)
        btnViewAllDocs = findViewById(R.id.btnViewAllDocs)

        tvReviewFarmerAadhaar = findViewById(R.id.tvReviewFarmerAadhaar)
        tvReviewLoanRequested = findViewById(R.id.tvReviewLoanRequested)
        tvReviewBankName = findViewById(R.id.tvReviewBankName)
        tvReviewBankSub = findViewById(R.id.tvReviewBankSub)

        tvReviewAnimalBreed = findViewById(R.id.tvReviewAnimalBreed)
        tvReviewAnimalCoatHealth = findViewById(R.id.tvReviewAnimalCoatHealth)
        tvReviewEarTag = findViewById(R.id.tvReviewEarTag)

        btnEditMuzzleBcs = findViewById(R.id.btnEditMuzzleBcs)
        tvReviewMuzzleId = findViewById(R.id.tvReviewMuzzleId)
        tvMuzzleVerifiedBadge = findViewById(R.id.tvMuzzleVerifiedBadge)
        tvReviewBcsScore = findViewById(R.id.tvReviewBcsScore)
        tvBcsScannedBadge = findViewById(R.id.tvBcsScannedBadge)

        cbFarmerConsent = findViewById(R.id.cbFarmerConsent)
        tvConsentSubtext = findViewById(R.id.tvConsentSubtext)

        btnBackToDocs = findViewById(R.id.btnBackToDocs)
        btnSubmitApplication = findViewById(R.id.btnSubmitApplication)
    }

    private fun setupStepperUi() {
        val stepperView = findViewById<View>(R.id.layoutStepper) ?: return
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(stepperView, 9, "Review & consent")
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        tvFarmerSubCode.text = "${draft.farmerId} • ${draft.farmerCategory}"
        tvTaskId.text = draft.taskId

        tvReviewFarmerAadhaar.text = "${draft.farmerName} • Aadhaar ending ${draft.aadhaarLast4}"
        if (draft.confirmedInsuredAmount != null) {
            tvReviewLoanRequested.text = "Confirmed Insured Amount: ₹ %,d".format(java.util.Locale.getDefault(), draft.confirmedInsuredAmount!!.toLong())
        } else {
            tvReviewLoanRequested.text = "Insurance Valuation: Valuation pending."
        }
        btnEditFarmerLoan.visibility = View.GONE
        tvReviewBankName.text = draft.bankName
        tvReviewBankSub.text = "Account ending ${draft.accountLast4} • IFSC ${draft.ifscCode}"

        tvReviewAnimalBreed.text = "${draft.breed} • ${draft.sex} • ${draft.ageYears} years"
        tvReviewAnimalCoatHealth.text = "${draft.coatColor} • ${draft.healthStatus} condition"
        tvReviewEarTag.text = draft.earTagNumber

        val muzzleIdStr = draft.muzzleId ?: "MUZ-849201"
        tvReviewMuzzleId.text = "Muzzle ID: $muzzleIdStr"
        if (draft.isMuzzleCaptured || !draft.muzzleId.isNullOrBlank()) {
            tvMuzzleVerifiedBadge.text = "Validated"
            tvMuzzleVerifiedBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
            tvMuzzleVerifiedBadge.setTextColor(Color.parseColor("#16A34A"))
        } else {
            tvMuzzleVerifiedBadge.text = "Pending"
            tvMuzzleVerifiedBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FFF7ED"))
            tvMuzzleVerifiedBadge.setTextColor(Color.parseColor("#C85A32"))
        }

        val bcsScore = draft.bodyScore ?: 3.5
        tvReviewBcsScore.text = "Body Condition Score: $bcsScore / 5.0"
        if (draft.isBcsSaved || draft.bodyScore != null) {
            tvBcsScannedBadge.text = "Scanned"
            tvBcsScannedBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
            tvBcsScannedBadge.setTextColor(Color.parseColor("#16A34A"))
        } else {
            tvBcsScannedBadge.text = "Pending"
            tvBcsScannedBadge.backgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#FFF7ED"))
            tvBcsScannedBadge.setTextColor(Color.parseColor("#C85A32"))
        }
        tvReviewBankSub.text = "Account ending ${draft.accountLast4} • IFSC ${draft.ifscCode}"

        tvReviewAnimalBreed.text = "${draft.breed} • ${draft.sex} • ${draft.ageYears} years"
        tvReviewAnimalCoatHealth.text = "${draft.coatColor} • ${draft.healthStatus} condition"
        tvReviewEarTag.text = draft.earTagNumber

        tvConsentSubtext.text = "I confirm the information is accurate and ${draft.farmerName} has consented to share it for insurance enrollment."
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnBackToDocs.setOnClickListener { finish() }

        btnEditFarmerLoan.setOnClickListener {
            val intent = Intent(this, FarmerKycActivity::class.java).apply {
                putExtra("TASK_ID", draft.taskId)
            }
            startActivity(intent)
        }

        btnEditAnimalTag.setOnClickListener {
            val intent = Intent(this, CattleDetailsNewTaggingActivity::class.java).apply {
                putExtra("TASK_ID", draft.taskId)
            }
            startActivity(intent)
        }

        btnViewAllDocs.setOnClickListener {
            val intent = Intent(this, RequiredDocumentsActivity::class.java).apply {
                putExtra("TASK_ID", draft.taskId)
            }
            startActivity(intent)
        }

        btnEditMuzzleBcs.setOnClickListener {
            val intent = Intent(this, MuzzleEnrollmentActivity::class.java).apply {
                putExtra("TASK_ID", draft.taskId)
            }
            startActivity(intent)
        }

        cbFarmerConsent.setOnCheckedChangeListener { _, isChecked ->
            draft.isFarmerConsentConfirmed = isChecked
            val prerequisitesComplete = draft.isMuzzleCaptured && draft.isBcsSaved && draft.confirmedInsuredAmount != null && draft.insuredAmountStatus == "CONFIRMED"
            btnSubmitApplication.isEnabled = isChecked && prerequisitesComplete
            btnSubmitApplication.alpha = if (isChecked && prerequisitesComplete) 1.0f else 0.5f
        }

        btnSubmitApplication.setOnClickListener {
            if (!draft.isMuzzleCaptured || !draft.isBcsSaved || draft.confirmedInsuredAmount == null || draft.insuredAmountStatus != "CONFIRMED") {
                Toast.makeText(this, "Complete Muzzle Enrollment, BCS Scan, and Insured Amount before review.", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, draft.getFirstIncompleteStepClass()).apply { putExtra("TASK_ID", draft.taskId) })
                return@setOnClickListener
            }
            if (!cbFarmerConsent.isChecked) {
                Toast.makeText(this, "Farmer consent is required before submission.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Approve & Create Policy")
                .setMessage("Approve this enrollment and create an active insurance policy for ${draft.farmerName}?")
                .setPositiveButton("Approve & Create Policy") { _, _ ->
                    submitEnrollment()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun submitEnrollment() {
        btnSubmitApplication.isEnabled = false
        lifecycleScope.launch {
            val reviewResult = ServiceLocator.getWorkflowRepository().action(
                draft.taskId,
                WorkflowActionRequest(
                    action = "SAVE_ENROLLMENT_STEP",
                    stepKey = "REVIEW",
                    isComplete = true,
                    result = JsonObject().apply {
                        addProperty("farmer_consent", true)
                        addProperty("confirmed_amount", draft.confirmedInsuredAmount)
                        addProperty("ear_tag_number", draft.earTagNumber)
                    }
                )
            )
            if (reviewResult !is Resource.Success) {
                btnSubmitApplication.isEnabled = true
                Toast.makeText(this@ReviewAndSubmitActivity, (reviewResult as? Resource.Error)?.message ?: "Could not save consent. Please retry.", Toast.LENGTH_LONG).show()
                return@launch
            }
            when (val fieldResult = ServiceLocator.getWorkflowRepository().action(
                draft.taskId,
                WorkflowActionRequest(
                    action = "COMPLETE_TASK",
                    taskType = "FIELD_ENROLLMENT",
                    note = "Field enrollment, KYC and required documents completed."
                )
            )) {
                is Resource.Success -> submitCompletedEnrollment()
                is Resource.Error -> {
                    btnSubmitApplication.isEnabled = true
                    Toast.makeText(this@ReviewAndSubmitActivity, fieldResult.message, Toast.LENGTH_LONG).show()
                }
                Resource.Loading -> Unit
            }
        }
    }

    private suspend fun submitCompletedEnrollment() {
        when (val result = ServiceLocator.getWorkflowRepository().action(
            draft.taskId,
            WorkflowActionRequest(action = "SUBMIT_ENROLLMENT", note = "Enrollment application and verification completed by the assigned field officer.")
        )) {
            is Resource.Success -> {
                draft.isSubmitted = true
                draft.applicationStatus = "SUBMITTED"
                draft.syncStatus = "Synced"
                val json = Gson().toJson(draft)
                sessionManager.saveEnrollmentDraft(draft.taskId, json)
                if (draft.farmerId.isNotBlank() && draft.earTagNumber.isNotBlank()) {
                    sessionManager.saveAnimalEnrollment(draft.farmerId, draft.earTagNumber, json)
                }
                startActivity(Intent(this@ReviewAndSubmitActivity, EnrollmentSubmissionConfirmationActivity::class.java).apply {
                    putExtra("TASK_ID", draft.taskId)
                })
                finish()
            }
            is Resource.Error -> {
                btnSubmitApplication.isEnabled = true
                Toast.makeText(this@ReviewAndSubmitActivity, result.message, Toast.LENGTH_LONG).show()
            }
            Resource.Loading -> Unit
        }
    }
}
