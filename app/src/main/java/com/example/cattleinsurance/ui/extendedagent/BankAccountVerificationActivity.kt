package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

class BankAccountVerificationActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView
    private lateinit var tvAadhaarSuccessMsg: TextView

    private lateinit var etAccountHolderName: EditText
    private lateinit var etAccountNumber: EditText
    private lateinit var etConfirmAccountNumber: EditText
    private lateinit var etIfscCode: EditText
    private lateinit var btnFindIfsc: TextView

    private lateinit var btnSaveProgress: MaterialButton
    private lateinit var btnVerifyBankDetails: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bank_account_verification)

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
        tvAadhaarSuccessMsg = findViewById(R.id.tvAadhaarSuccessMsg)

        etAccountHolderName = findViewById(R.id.etAccountHolderName)
        etAccountNumber = findViewById(R.id.etAccountNumber)
        etConfirmAccountNumber = findViewById(R.id.etConfirmAccountNumber)
        etIfscCode = findViewById(R.id.etIfscCode)
        btnFindIfsc = findViewById(R.id.btnFindIfsc)

        btnSaveProgress = findViewById(R.id.btnSaveProgress)
        btnVerifyBankDetails = findViewById(R.id.btnVerifyBankDetails)
    }

    private fun setupStepperUi() {
        val stepperView = findViewById<View>(R.id.layoutStepper) ?: return
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(stepperView, 2, "Bank verification")
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        tvFarmerSubCode.text = "${draft.farmerId} • ${draft.farmerCategory}"
        tvTaskId.text = draft.taskId
        tvAadhaarSuccessMsg.text = "Identity confirmed for ${draft.farmerName}. You can continue to bank verification."

        etAccountHolderName.setText(if (draft.accountHolderName.isNotEmpty()) draft.accountHolderName else draft.farmerName)
        etAccountNumber.setText(draft.accountNumber)
        etConfirmAccountNumber.setText(draft.confirmAccountNumber)
        etIfscCode.setText(draft.ifscCode)
    }

    private fun saveDraftFromInputs() {
        draft.accountHolderName = etAccountHolderName.text.toString().trim()
        draft.accountNumber = etAccountNumber.text.toString().trim()
        // Keep the display-safe value in sync with the account actually entered.
        // Older drafts could retain a demo last-four value after the agent edited
        // the account number, which then appeared incorrectly in Cattle Details.
        draft.accountLast4 = draft.accountNumber.takeLast(4)
        draft.confirmAccountNumber = etConfirmAccountNumber.text.toString().trim()
        draft.ifscCode = etIfscCode.text.toString().trim()
        sessionManager.saveEnrollmentDraft(draft.taskId, Gson().toJson(draft))
    }

    private fun validateInputs(): Boolean {
        val holder = etAccountHolderName.text.toString().trim()
        val acc = etAccountNumber.text.toString().trim()
        val confirmAcc = etConfirmAccountNumber.text.toString().trim()
        val ifsc = etIfscCode.text.toString().trim().uppercase()

        if (holder.isEmpty()) {
            etAccountHolderName.error = "Account holder name is required"
            return false
        }
        if (acc.length < 8) {
            etAccountNumber.error = "Valid account number is required"
            return false
        }
        if (acc != confirmAcc) {
            etConfirmAccountNumber.error = "Account numbers do not match"
            return false
        }
        if (ifsc.length < 11) {
            etIfscCode.error = "Valid 11-character IFSC code is required (e.g. SBIN0001234)"
            return false
        }
        return true
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnFindIfsc.setOnClickListener {
            Toast.makeText(this, "IFSC Lookup: SBIN0001234 (State Bank of India - Mandya Main Branch)", Toast.LENGTH_LONG).show()
            etIfscCode.setText("SBIN0001234")
        }

        btnSaveProgress.setOnClickListener {
            saveDraftFromInputs()
            Toast.makeText(this, "Bank details draft saved locally!", Toast.LENGTH_SHORT).show()
        }

        btnVerifyBankDetails.setOnClickListener {
            if (!validateInputs()) return@setOnClickListener

            saveDraftFromInputs()
            draft.isBankVerified = true
            sessionManager.saveEnrollmentDraft(draft.taskId, Gson().toJson(draft))

            AlertDialog.Builder(this)
                .setTitle("Bank Verification (Demo)")
                .setMessage("Account Holder: ${draft.accountHolderName}\nIFSC: ${draft.ifscCode}\nStatus: Demo Verified ✓")
                .setPositiveButton("Continue to Cattle Details") { _, _ ->
                    // Proceed to Step 4: Tagging Type & Cattle Details
                    Toast.makeText(this, "Bank Verification Complete ✓", Toast.LENGTH_SHORT).show()

                    lifecycleScope.launch {
                        val result = EnrollmentWorkflowSync.complete(draft.taskId, "BANK", JsonObject().apply {
                            addProperty("bank_name", draft.bankName); addProperty("account_last4", draft.accountNumber.takeLast(4)); addProperty("ifsc", draft.ifscCode)
                        })
                        if (result is com.example.cattleinsurance.model.Resource.Success) {
                            startActivity(Intent(this@BankAccountVerificationActivity, TaggingTypeActivity::class.java).apply { putExtra("TASK_ID", draft.taskId) })
                        } else Toast.makeText(this@BankAccountVerificationActivity, "Could not save bank verification. Please retry.", Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton("Edit Details", null)
                .show()
        }
    }
}
