package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.ClaimStatus
import com.example.cattleinsurance.model.TimelineStepModel
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.DateTimeUtils
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ClaimDetailsActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var tvDetailClaimId: TextView
    private lateinit var tvDetailStatusBadge: TextView
    private lateinit var tvDetailFarmerName: TextView
    private lateinit var tvDetailAmount: TextView
    private lateinit var tvDetailDateSubmitted: TextView
    private lateinit var tvDetailAnimalId: TextView
    private lateinit var tvDetailDescription: TextView
    private lateinit var btnCancelClaim: MaterialCardView

    private var claimStatus: ClaimStatus = ClaimStatus.APPROVED

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_claim_details)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateData()
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvDetailClaimId = findViewById(R.id.tvDetailClaimId)
        tvDetailStatusBadge = findViewById(R.id.tvDetailStatusBadge)
        tvDetailFarmerName = findViewById(R.id.tvDetailFarmerName)
        tvDetailAmount = findViewById(R.id.tvDetailAmount)
        tvDetailDateSubmitted = findViewById(R.id.tvDetailDateSubmitted)
        tvDetailAnimalId = findViewById(R.id.tvDetailAnimalId)
        tvDetailDescription = findViewById(R.id.tvDetailDescription)
        btnCancelClaim = findViewById(R.id.btnCancelClaim)

        btnBack.setOnClickListener { finish() }

        btnCancelClaim.setOnClickListener {
            val sessionManager = SessionManager(this)
            val claimId = tvDetailClaimId.text.toString().trim()
            if (claimId.isNotEmpty()) {
                sessionManager.cancelClaimOrRequest(claimId)
            }
            Toast.makeText(this, "Request cancelled", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun populateData() {
        var claimId = intent.getStringExtra("CLAIM_ID")
        if (claimId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Claim ID missing. Please select a valid claim from your list."
            )
            return
        }
        var farmerName = intent.getStringExtra("FARMER_NAME") ?: "Farmer"
        var amount = intent.getStringExtra("AMOUNT") ?: "₹40,000"
        var dateSubmitted = intent.getStringExtra("DATE_SUBMITTED") ?: "12 Aug 2024"
        var animalId = intent.getStringExtra("ANIMAL_ID") ?: "KA-67890"
        var description = intent.getStringExtra("DESCRIPTION") ?: "Animal dead"
        var statusStr = intent.getStringExtra("CLAIM_STATUS") ?: "APPROVED"
        var statusLabel = intent.getStringExtra("STATUS_LABEL") ?: getString(R.string.approved)
        val timelineJson = intent.getStringExtra("TIMELINE_JSON")

        // Claims supplied by the workflow queue already contain the
        // authoritative farmer and cattle data. Never overwrite them with an
        // old local/demo repository record.
        val repoCase = if (intent.getBooleanExtra("IS_LIVE_WORKFLOW", false)) {
            null
        } else {
            com.example.cattleinsurance.di.ServiceLocator.getCaseRepository().getCaseById(claimId)
        }
        if (repoCase != null) {
            farmerName = repoCase.farmerName
            animalId = repoCase.cattleTag
            dateSubmitted = DateTimeUtils.formatToIst(repoCase.createdAt)
            description = repoCase.notes ?: description
            statusLabel = repoCase.currentStatus.label
            if (!repoCase.rejectionReason.isNullOrBlank()) {
                description += "\n\nRejection Reason: ${repoCase.rejectionReason}"
            }
            if (!repoCase.correctionReason.isNullOrBlank()) {
                description += "\n\nCorrection Required: ${repoCase.correctionReason}"
            }
            if (repoCase.paymentStatus != com.example.cattleinsurance.model.PaymentStatus.NONE) {
                description += "\nPayment Status: ${repoCase.paymentStatus.label}"
            }
        }

        claimStatus = try {
            ClaimStatus.valueOf(statusStr)
        } catch (e: Exception) {
            ClaimStatus.REVIEW
        }

        // Only final Senior Officer approval is an approved claim. Technical
        // edit permissions remain in review for the farmer.
        statusLabel = when (claimStatus) {
            ClaimStatus.PAID -> "Paid"
            ClaimStatus.REJECTED -> "Rejected"
            ClaimStatus.APPROVED -> "Approved"
            else -> "In review"
        }

        tvDetailClaimId.text = claimId
        tvDetailFarmerName.text = farmerName
        tvDetailAmount.text = amount
        tvDetailDateSubmitted.text = dateSubmitted
        tvDetailAnimalId.text = animalId
        tvDetailDescription.text = description
        tvDetailStatusBadge.text = statusLabel

        val labelLower = statusLabel.lowercase()
        val isRejected = claimStatus == ClaimStatus.REJECTED || labelLower.contains("reject")
        val isPaid = claimStatus == ClaimStatus.PAID || labelLower.contains("paid")
        val isApproved = claimStatus == ClaimStatus.APPROVED || labelLower.contains("approved")

        when {
            isRejected -> {
                tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_pill_expired)
                tvDetailStatusBadge.setTextColor(Color.parseColor("#C62828"))
            }
            isPaid -> {
                tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_pill_paid)
                tvDetailStatusBadge.setTextColor(Color.parseColor("#D84315"))
            }
            isApproved -> {
                tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                tvDetailStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
            }
            else -> {
                tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                tvDetailStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
        }

        btnCancelClaim.visibility = View.GONE

        if (repoCase != null && repoCase.timelineEvents.isNotEmpty()) {
            val steps = repoCase.timelineEvents.map {
                TimelineStepModel(title = it.note, date = DateTimeUtils.formatToIst(it.createdAt), isCompleted = true)
            }
            renderTimelineSteps(steps)
        } else if (!timelineJson.isNullOrEmpty()) {
            try {
                val type = object : TypeToken<List<TimelineStepModel>>() {}.type
                val steps: List<TimelineStepModel> = Gson().fromJson(timelineJson, type) ?: emptyList()
                renderTimelineSteps(steps)
            } catch (_: Exception) {
                renderDefaultTimeline(dateSubmitted)
            }
        } else {
            renderDefaultTimeline(dateSubmitted)
        }
    }

    private fun renderTimelineSteps(timelineSteps: List<TimelineStepModel>) {
        val container = findViewById<LinearLayout>(R.id.layoutTimelineContainer) ?: return
        container.removeAllViews()
        if (timelineSteps.isEmpty()) return

        val inflater = LayoutInflater.from(this)
        val greenColor = Color.parseColor("#2E7D32")
        val blueColor = Color.parseColor("#0284C7")
        val redColor = Color.parseColor("#C62828")
        val grayColor = Color.parseColor("#9E9E9E")

        timelineSteps.forEachIndexed { index, step ->
            val stepView = inflater.inflate(R.layout.item_claim_detail_timeline_step, container, false)
            val vDot = stepView.findViewById<View>(R.id.vStepDot)
            val vLine = stepView.findViewById<View>(R.id.vStepLine)
            val tvTitle = stepView.findViewById<TextView>(R.id.tvStepTitle)
            val tvDate = stepView.findViewById<TextView>(R.id.tvStepDate)

            tvTitle.text = step.title
            tvDate.text = step.date

            when (step.stepStatusType) {
                "in_progress" -> {
                    vDot.setBackgroundResource(R.drawable.bg_circle_blue)
                    vLine.setBackgroundColor(blueColor)
                    tvTitle.setTextColor(blueColor)
                    tvDate.setTextColor(blueColor)
                }
                "rejected" -> {
                    vDot.setBackgroundResource(R.drawable.bg_circle_gray)
                    vLine.setBackgroundColor(redColor)
                    tvTitle.setTextColor(redColor)
                    tvDate.setTextColor(grayColor)
                }
                "completed" -> {
                    vDot.setBackgroundResource(R.drawable.bg_circle_green)
                    vLine.setBackgroundColor(greenColor)
                    tvTitle.setTextColor(ContextCompat.getColor(this, R.color.darkText))
                    tvDate.setTextColor(ContextCompat.getColor(this, R.color.grayText))
                }
                else -> { // pending
                    vDot.setBackgroundResource(R.drawable.bg_circle_gray)
                    vLine.setBackgroundColor(grayColor)
                    tvTitle.setTextColor(ContextCompat.getColor(this, R.color.grayText))
                    tvDate.setTextColor(ContextCompat.getColor(this, R.color.grayText))
                }
            }

            if (index == timelineSteps.size - 1) {
                vLine.visibility = View.GONE
            } else {
                vLine.visibility = View.VISIBLE
            }

            container.addView(stepView)
        }
    }

    private fun renderDefaultTimeline(dateSubmitted: String) {
        val steps = listOf(
            TimelineStepModel(getString(R.string.submitted), dateSubmitted, true),
            TimelineStepModel(getString(R.string.pmReview), dateSubmitted, true),
            TimelineStepModel(getString(R.string.approved), dateSubmitted, claimStatus == ClaimStatus.APPROVED || claimStatus == ClaimStatus.PAID)
        )
        renderTimelineSteps(steps)
    }
}
