package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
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
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

class InsuredAmountActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var tvAnimalBadge: TextView
    private lateinit var tvAnimalBreedGender: TextView
    private lateinit var tvAnimalAgeWeight: TextView
    private lateinit var tvMuzzleIdLink: TextView
    private lateinit var tvBcsSummary: TextView

    private lateinit var tvEstimatedAmountText: TextView
    private lateinit var tvEstimatedDisclaimer: TextView

    private lateinit var tvBaseAnimalValue: TextView
    private lateinit var tvBcsAdjustmentLabel: TextView
    private lateinit var tvBcsAdjustmentVal: TextView
    private lateinit var tvBreakdownFinal: TextView
    private lateinit var tvBreakdownFormulaNote: TextView

    private lateinit var etConfirmedInsuredAmount: android.widget.EditText
    private lateinit var btnSubmitAndReview: MaterialButton

    private lateinit var enrollmentData: EnrollmentData

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_insured_amount)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        enrollmentData = (intent.getSerializableExtra("ENROLLMENT_DATA") as? EnrollmentData) ?: EnrollmentData()
        val taskId = intent.getStringExtra("TASK_ID") ?: enrollmentData.taskId
        SessionManager(this).getEnrollmentDraft(taskId)?.let { json ->
            runCatching { com.google.gson.Gson().fromJson(json, FarmerEnrollmentDraft::class.java) }.getOrNull()?.let { draft ->
                enrollmentData.bodyScore = draft.bodyScore?.toFloat() ?: enrollmentData.bodyScore
                enrollmentData.muzzleId = draft.muzzleId ?: enrollmentData.muzzleId
                enrollmentData.earTagNumber = draft.earTagNumber.ifBlank { enrollmentData.earTagNumber }
                enrollmentData.finalInsuredAmount = draft.confirmedInsuredAmount?.toInt()
                    ?: enrollmentData.finalInsuredAmount
            }
        }

        initializeViews()
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(findViewById(R.id.layoutStepper), 8, "Insured amount")
        calculateValuation()
        populateData()
        setupListeners()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerSubCode = findViewById(R.id.tvFarmerSubCode)
        tvTaskId = findViewById(R.id.tvTaskId)

        tvAnimalBadge = findViewById(R.id.tvAnimalBadge)
        tvAnimalBreedGender = findViewById(R.id.tvAnimalBreedGender)
        tvAnimalAgeWeight = findViewById(R.id.tvAnimalAgeWeight)
        tvMuzzleIdLink = findViewById(R.id.tvMuzzleIdLink)
        tvBcsSummary = findViewById(R.id.tvBcsSummary)

        tvEstimatedAmountText = findViewById(R.id.tvEstimatedAmountText)
        tvEstimatedDisclaimer = findViewById(R.id.tvEstimatedDisclaimer)

        tvBaseAnimalValue = findViewById(R.id.tvBaseAnimalValue)
        tvBcsAdjustmentLabel = findViewById(R.id.tvBcsAdjustmentLabel)
        tvBcsAdjustmentVal = findViewById(R.id.tvBcsAdjustmentVal)
        tvBreakdownFinal = findViewById(R.id.tvBreakdownFinal)
        tvBreakdownFormulaNote = findViewById(R.id.tvBreakdownFormulaNote)

        etConfirmedInsuredAmount = findViewById(R.id.etConfirmedInsuredAmount)
        btnSubmitAndReview = findViewById(R.id.btnSubmitAndReview)
    }

    private fun calculateValuation() {
        // Base valuation: ₹80,000. Adjustment based on BCS (3.5 = -₹4,000 -> ₹76,000)
        val score = enrollmentData.bodyScore
        val baseVal = 80000
        val adjustment = when {
            score >= 4.5f -> 2000
            score >= 3.5f -> -4000
            score >= 2.5f -> -8000
            else -> -12000
        }
        val finalVal = baseVal + adjustment

        enrollmentData.baseAnimalValue = baseVal
        enrollmentData.bcsAdjustment = adjustment
        enrollmentData.finalInsuredAmount = finalVal
    }

    private fun populateData() {
        tvFarmerName.text = enrollmentData.farmerName
        tvFarmerSubCode.text = "${enrollmentData.farmerCode} • ${enrollmentData.farmerCategory}"
        tvTaskId.text = enrollmentData.taskId

        tvAnimalBadge.text = enrollmentData.animalName
        tvAnimalBreedGender.text = "${enrollmentData.breed} • ${enrollmentData.gender}"
        tvAnimalAgeWeight.text = enrollmentData.ageWeightInfo
        tvMuzzleIdLink.text = "Muzzle ID: ${enrollmentData.muzzleId}"

        tvBcsSummary.text = "${enrollmentData.bodyScore} / 5 • Good"

        val confirmedAmount = enrollmentData.finalInsuredAmount
        val formattedFinal = "₹%,d".format(confirmedAmount)
        val formattedBase = "₹%,d".format(enrollmentData.baseAnimalValue)
        val adjSign = if (enrollmentData.bcsAdjustment < 0) "– " else "+ "
        val formattedAdj = "$adjSign₹%,d".format(kotlin.math.abs(enrollmentData.bcsAdjustment))

        renderConfirmedAmount(confirmedAmount, showSuggestedBasis = true)
        tvBaseAnimalValue.text = formattedBase
        tvBcsAdjustmentLabel.text = "BCS reference at ${enrollmentData.bodyScore} / 5"
        tvBcsAdjustmentVal.text = formattedAdj
        etConfirmedInsuredAmount.setText(confirmedAmount.toString())
    }

    /** Shows the number the agent will actually submit, never an old sample total. */
    private fun renderConfirmedAmount(amount: Int, showSuggestedBasis: Boolean) {
        val formatted = "₹%,d".format(amount)
        val premium = amount * 3 / 100
        tvEstimatedAmountText.text = formatted
        tvBreakdownFinal.text = formatted
        tvEstimatedDisclaimer.text = if (showSuggestedBasis) {
            "Suggested from animal details and BCS. You may enter the final insured amount below."
        } else {
            "Confirmed manually by the Extension Agent. Estimated annual premium: ₹%,d.".format(premium)
        }
        tvBreakdownFormulaNote.text = if (showSuggestedBasis) {
            "Suggested amount before manual confirmation. Final premium is calculated from the amount entered below."
        } else {
            "Manual insured amount ₹%,d × 3%% annual premium = ₹%,d.".format(amount, premium)
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        etConfirmedInsuredAmount.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val inputVal = s?.toString()?.toIntOrNull() ?: 0
                if (inputVal in allowedMinimum()..allowedMaximum()) {
                    enrollmentData.finalInsuredAmount = inputVal
                    renderConfirmedAmount(inputVal, showSuggestedBasis = false)
                }
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        btnSubmitAndReview.setOnClickListener {
            val confirmedVal = etConfirmedInsuredAmount.text.toString().toIntOrNull() ?: enrollmentData.finalInsuredAmount
            if (confirmedVal !in allowedMinimum()..allowedMaximum()) {
                android.widget.Toast.makeText(this, "Allowed range for this BCS valuation: ₹${allowedMinimum()}–₹${allowedMaximum()}", android.widget.Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            enrollmentData.finalInsuredAmount = confirmedVal

            // This is only the valuation checkpoint. The parent enrollment remains
            // in progress until the Extension Agent records consent and submits it.
            val sessionMgr = SessionManager(this)

            val draftJson = sessionMgr.getEnrollmentDraft(enrollmentData.taskId)
            val draft = if (!draftJson.isNullOrBlank()) {
                com.google.gson.Gson().fromJson(draftJson, FarmerEnrollmentDraft::class.java)
            } else {
                FarmerEnrollmentDraft(taskId = enrollmentData.taskId)
            }
            draft.confirmedInsuredAmount = confirmedVal.toDouble()
            draft.estimatedPremium = confirmedVal.toDouble() * 0.03
            draft.insuredAmountStatus = "CONFIRMED"
            val json = com.google.gson.Gson().toJson(draft)
            sessionMgr.saveEnrollmentDraft(enrollmentData.taskId, json)
            if (draft.farmerId.isNotBlank() && draft.earTagNumber.isNotBlank()) {
                sessionMgr.saveAnimalEnrollment(draft.farmerId, draft.earTagNumber, json)
            }

            btnSubmitAndReview.isEnabled = false
            lifecycleScope.launch {
                val result = ServiceLocator.getWorkflowRepository().action(
                    enrollmentData.taskId,
                    WorkflowActionRequest(
                        action = "SAVE_ENROLLMENT_STEP",
                        stepKey = "INSURED_AMOUNT",
                        isComplete = true,
                        result = JsonObject().apply {
                            addProperty("confirmed_amount", confirmedVal)
                            addProperty("estimated_premium", confirmedVal * 0.03)
                            addProperty("bcs_score", enrollmentData.bodyScore)
                            addProperty("ear_tag_number", enrollmentData.earTagNumber)
                        }
                    )
                )
                if (result is Resource.Success) {
                    startActivity(Intent(this@InsuredAmountActivity, ReviewAndSubmitActivity::class.java).apply {
                        putExtra("TASK_ID", enrollmentData.taskId)
                        putExtra("ENROLLMENT_DATA", enrollmentData)
                    })
                } else {
                    btnSubmitAndReview.isEnabled = true
                    val message = (result as? Resource.Error)?.message ?: "Could not save insured amount. Please retry."
                    android.widget.Toast.makeText(this@InsuredAmountActivity, message, android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun allowedMinimum(): Int = maxOf(30_000, (enrollmentData.baseAnimalValue + enrollmentData.bcsAdjustment) * 90 / 100)
    private fun allowedMaximum(): Int = minOf(1_500_000, (enrollmentData.baseAnimalValue + enrollmentData.bcsAdjustment) * 110 / 100)
}
