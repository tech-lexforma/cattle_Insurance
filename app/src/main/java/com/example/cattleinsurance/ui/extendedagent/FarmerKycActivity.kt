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

class FarmerKycActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var etFullName: EditText
    private lateinit var etFarmerId: EditText
    private lateinit var etMobile: EditText
    private lateinit var etAltMobile: EditText
    private lateinit var etLandmark: EditText
    private lateinit var etVillageTaluk: EditText
    private lateinit var etDistrict: EditText
    private lateinit var etState: EditText
    private lateinit var etPinCode: EditText

    private lateinit var btnSaveProgress: MaterialButton
    private lateinit var btnContinueToAadhaar: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_farmer_kyc)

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

        etFullName = findViewById(R.id.etFullName)
        etFarmerId = findViewById(R.id.etFarmerId)
        etMobile = findViewById(R.id.etMobile)
        etAltMobile = findViewById(R.id.etAltMobile)
        etLandmark = findViewById(R.id.etLandmark)
        etVillageTaluk = findViewById(R.id.etVillageTaluk)
        etDistrict = findViewById(R.id.etDistrict)
        etState = findViewById(R.id.etState)
        etPinCode = findViewById(R.id.etPinCode)

        btnSaveProgress = findViewById(R.id.btnSaveProgress)
        btnContinueToAadhaar = findViewById(R.id.btnContinueToAadhaar)
    }

    private fun setupStepperUi() {
        val stepperView = findViewById<View>(R.id.layoutStepper) ?: return
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(stepperView, 1, "Farmer KYC")
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        tvFarmerSubCode.text = "${draft.farmerId} • ${draft.farmerCategory}"
        tvTaskId.text = draft.taskId

        etFullName.setText(draft.farmerName)
        etFarmerId.setText(draft.farmerId)
        etMobile.setText(draft.mobileNumber)
        etAltMobile.setText(draft.alternateMobileNumber)
        etLandmark.setText(draft.landmark)
        etVillageTaluk.setText(draft.villageAndTaluk)
        etDistrict.setText(draft.district)
        etState.setText(draft.state)
        etPinCode.setText(draft.pinCode)
    }

    private fun saveDraftFromInputs() {
        draft.farmerName = etFullName.text.toString().trim()
        draft.farmerId = etFarmerId.text.toString().trim()
        draft.mobileNumber = etMobile.text.toString().trim()
        draft.alternateMobileNumber = etAltMobile.text.toString().trim()
        draft.landmark = etLandmark.text.toString().trim()
        draft.villageAndTaluk = etVillageTaluk.text.toString().trim()
        draft.district = etDistrict.text.toString().trim()
        draft.state = etState.text.toString().trim()
        draft.pinCode = etPinCode.text.toString().trim()

        sessionManager.saveEnrollmentDraft(draft.taskId, Gson().toJson(draft))
    }

    private fun validateInputs(): Boolean {
        if (etFullName.text.toString().trim().isEmpty()) {
            etFullName.error = "Full Name is required"
            return false
        }
        if (etMobile.text.toString().trim().length < 10) {
            etMobile.error = "Valid mobile number is required"
            return false
        }
        // Address is prefilled from the farmer profile when available. Village,
        // district, state, and PIN are reference fields: the field worker may
        // improve them, but an existing profile must not be blocked merely
        // because it was registered with one unstructured address string.
        return true
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnSaveProgress.setOnClickListener {
            saveDraftFromInputs()
            Toast.makeText(this, "Farmer KYC progress saved locally!", Toast.LENGTH_SHORT).show()
        }

        btnContinueToAadhaar.setOnClickListener {
            if (!validateInputs()) return@setOnClickListener

            saveDraftFromInputs()
            draft.isKycValidated = true
            sessionManager.saveEnrollmentDraft(draft.taskId, Gson().toJson(draft))
            lifecycleScope.launch {
                val result = EnrollmentWorkflowSync.complete(draft.taskId, "KYC", JsonObject().apply {
                    addProperty("farmer_name", draft.farmerName)
                    addProperty("farmer_id", draft.farmerId)
                    addProperty("mobile", draft.mobileNumber)
                    addProperty("address", draft.landmark)
                    addProperty("village", draft.villageAndTaluk)
                    addProperty("district", draft.district)
                    addProperty("state", draft.state)
                    addProperty("pin_code", draft.pinCode)
                })
                if (result is com.example.cattleinsurance.model.Resource.Success) {
                    startActivity(Intent(this@FarmerKycActivity, AadhaarVerificationActivity::class.java).apply { putExtra("TASK_ID", draft.taskId) })
                } else Toast.makeText(this@FarmerKycActivity, "Could not save KYC. Please retry.", Toast.LENGTH_LONG).show()
            }
        }
    }
}
