package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.ClaimModel
import com.example.cattleinsurance.model.ClaimStatus
import com.example.cattleinsurance.model.ClaimsSummaryDto
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.TimelineStepModel
import com.example.cattleinsurance.model.WorkflowCaseDto
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.DateTimeUtils
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class ClaimsActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var rvClaims: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var progressBar: ProgressBar

    private lateinit var cardReview: MaterialCardView
    private lateinit var cardRejected: MaterialCardView
    private lateinit var cardApproved: MaterialCardView
    private lateinit var cardPaid: MaterialCardView

    private lateinit var tvReviewCount: TextView
    private lateinit var tvRejectedCount: TextView
    private lateinit var tvApprovedCount: TextView
    private lateinit var tvPaidCount: TextView

    private val allClaimsList = mutableListOf<ClaimModel>()
    private lateinit var adapter: ClaimsAdapter
    private var activeFilterStatus: ClaimStatus? = null
    private val refreshHandler = Handler(Looper.getMainLooper())
    private val refreshIntervalMs = 30_000L
    private val refreshRunnable = object : Runnable {
        override fun run() {
            fetchFarmerClaims()
            refreshHandler.postDelayed(this, refreshIntervalMs)
        }
    }


    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_claims)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupRecyclerView()
        setupStatCardFilters()
        fetchFarmerClaims()
        NavigationUtils.setupBottomNavigation(this, BottomTab.CLAIMS)
    }

    override fun onResume() {
        super.onResume()
        fetchFarmerClaims()
    }

    override fun onStart() {
        super.onStart()
        refreshHandler.removeCallbacks(refreshRunnable)
        refreshHandler.postDelayed(refreshRunnable, refreshIntervalMs)
    }

    override fun onStop() {
        refreshHandler.removeCallbacks(refreshRunnable)
        super.onStop()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        rvClaims = findViewById(R.id.rvClaims)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        progressBar = findViewById(R.id.progressBar)

        cardReview = findViewById(R.id.cardReview)
        cardRejected = findViewById(R.id.cardRejected)
        cardApproved = findViewById(R.id.cardApproved)
        cardPaid = findViewById(R.id.cardPaid)

        tvReviewCount = findViewById(R.id.tvReviewCount)
        tvRejectedCount = findViewById(R.id.tvRejectedCount)
        tvApprovedCount = findViewById(R.id.tvApprovedCount)
        tvPaidCount = findViewById(R.id.tvPaidCount)

        findViewById<View>(R.id.btnEmptyStartClaim)?.setOnClickListener {
            val intent = Intent(this, RaiseClaimActivity::class.java)
            startActivity(intent)
        }

        val filterExt = intent.getStringExtra("FILTER_STATUS")
        if (filterExt == "ACTIVE") {
            activeFilterStatus = ClaimStatus.REVIEW
        } else if (filterExt == "PAID") {
            activeFilterStatus = ClaimStatus.PAID
        }

        btnBack.setOnClickListener { finish() }
    }

    private fun fetchFarmerClaims() {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            // Farmers only need their own case history. `mine` is the
            // supported live queue and avoids requesting an organisation-wide
            // queue from the workflow function.
            when (val result = com.example.cattleinsurance.di.ServiceLocator.getWorkflowRepository().mappedQueue("mine")) {
                is Resource.Success -> {
                    allClaimsList.clear()
                    allClaimsList.addAll(result.data.filter { it.caseType == "CLAIM" }.map { it.toClaimModel() })
                    progressBar.visibility = View.GONE
                    updateSummaryCounts(null)
                    filterClaims()
                }
                is Resource.Error -> {
                    progressBar.visibility = View.GONE
                    allClaimsList.clear()
                    updateSummaryCounts(null)
                    filterClaims()
                    Toast.makeText(this@ClaimsActivity, result.message, Toast.LENGTH_LONG).show()
                }
                Resource.Loading -> Unit
            }
        }
    }


    private fun updateSummaryCounts(summary: ClaimsSummaryDto?) {
        if (summary != null) {
            val reviewCount = summary.getReviewCount()
            val rejectedCount = summary.rejected ?: 0
            val approvedCount = summary.approved ?: 0
            val paidCount = summary.paid ?: 0

            tvReviewCount.text = reviewCount.toString()
            tvRejectedCount.text = rejectedCount.toString()
            tvApprovedCount.text = approvedCount.toString()
            tvPaidCount.text = paidCount.toString()
        } else {
            val reviewCount = allClaimsList.count {
                it.status == ClaimStatus.REVIEW || it.status == ClaimStatus.PM_PENDING ||
                        it.statusLabel.contains("review", ignoreCase = true) ||
                        it.statusLabel.contains("submitted", ignoreCase = true)
            }
            val rejectedCount = allClaimsList.count { it.status == ClaimStatus.REJECTED || it.statusLabel.contains("reject", ignoreCase = true) }
            // Only the Senior Officer's final CLAIM_APPROVED decision belongs
            // in the approved bucket. Camp/Vet edit permissions remain review.
            val approvedCount = allClaimsList.count { it.status == ClaimStatus.APPROVED }
            val paidCount = allClaimsList.count { it.status == ClaimStatus.PAID || it.statusLabel.contains("paid", ignoreCase = true) }

            tvReviewCount.text = reviewCount.toString()
            tvRejectedCount.text = rejectedCount.toString()
            tvApprovedCount.text = approvedCount.toString()
            tvPaidCount.text = paidCount.toString()
        }
    }

    private fun setupRecyclerView() {
        adapter = ClaimsAdapter(allClaimsList)
        rvClaims.layoutManager = LinearLayoutManager(this)
        rvClaims.adapter = adapter
    }

    private fun setupStatCardFilters() {
        cardReview.setOnClickListener { toggleFilter(ClaimStatus.REVIEW, cardReview) }
        cardRejected.setOnClickListener { toggleFilter(ClaimStatus.REJECTED, cardRejected) }
        cardApproved.setOnClickListener { toggleFilter(ClaimStatus.APPROVED, cardApproved) }
        cardPaid.setOnClickListener { toggleFilter(ClaimStatus.PAID, cardPaid) }
    }

    private fun toggleFilter(status: ClaimStatus, selectedCard: MaterialCardView) {
        val allCards = listOf(cardReview, cardRejected, cardApproved, cardPaid)

        if (activeFilterStatus == status) {
            activeFilterStatus = null
            allCards.forEach { card ->
                card.strokeColor = Color.parseColor("#E8E0D5")
                card.strokeWidth = (1 * resources.displayMetrics.density).toInt()
            }
        } else {
            activeFilterStatus = status
            allCards.forEach { card ->
                if (card == selectedCard) {
                    card.strokeColor = Color.parseColor("#0072BC")
                    card.strokeWidth = (2 * resources.displayMetrics.density).toInt()
                } else {
                    card.strokeColor = Color.parseColor("#E8E0D5")
                    card.strokeWidth = (1 * resources.displayMetrics.density).toInt()
                }
            }
        }

        filterClaims()
    }

    private fun filterClaims() {
        val cancelledIds = SessionManager(this).getCancelledClaimIds()
        val activeClaims = allClaimsList.filter { claim ->
            !cancelledIds.contains(claim.claimId)
        }

        val filtered = if (activeFilterStatus != null) {
            when (activeFilterStatus) {
                ClaimStatus.REVIEW -> activeClaims.filter {
                    it.status == ClaimStatus.REVIEW || it.status == ClaimStatus.PM_PENDING ||
                            it.statusLabel.contains("review", ignoreCase = true) ||
                            it.statusLabel.contains("under", ignoreCase = true) ||
                            it.statusLabel.contains("submitted", ignoreCase = true)
                }
                ClaimStatus.REJECTED -> activeClaims.filter {
                    it.status == ClaimStatus.REJECTED || it.statusLabel.contains("reject", ignoreCase = true)
                }
                ClaimStatus.APPROVED -> activeClaims.filter {
                    it.status == ClaimStatus.APPROVED
                }
                ClaimStatus.PAID -> activeClaims.filter {
                    it.status == ClaimStatus.PAID || it.statusLabel.contains("paid", ignoreCase = true)
                }
                else -> activeClaims
            }
        } else {
            activeClaims
        }

        adapter.updateList(filtered)

        if (progressBar.visibility != View.VISIBLE) {
            if (filtered.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                rvClaims.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                rvClaims.visibility = View.VISIBLE
            }
        } else {
            tvEmptyState.visibility = View.GONE
        }
    }
}

private fun WorkflowCaseDto.toClaimModel(): ClaimModel {
    val approvedAmount = approvedAmount ?: claimAmount
    // A Senior Officer decision is an approval. Do not label it "Paid" unless
    // the workflow explicitly supplies a paid settlement status.
    // The backend's payment status is authoritative for the state badge and
    // summary count. A missing amount is displayed separately as unrecorded;
    // it must never be fabricated as a ₹0 payment.
    val isPaymentConfirmed = paymentStatus.equals("PAID", ignoreCase = true)
    val mapped = when {
        status == "CLAIM_PAID" && isPaymentConfirmed -> ClaimStatus.PAID
        status == "CLAIM_REJECTED" -> ClaimStatus.REJECTED
        status == "CLAIM_APPROVED" || status == "CLAIM_PAID" -> ClaimStatus.APPROVED
        else -> ClaimStatus.REVIEW
    }
    val customerStatus = when (mapped) {
        ClaimStatus.PAID -> "Paid"
        ClaimStatus.REJECTED -> "Rejected"
        ClaimStatus.APPROVED -> "Approved"
        else -> "In review"
    }
    val decisionAt = approvedAt ?: finalDecisionAt ?: updatedAt ?: createdAt
    val decisionTitle = when (mapped) {
        ClaimStatus.PAID -> "Payment completed"
        ClaimStatus.APPROVED -> "Senior Officer approved"
        ClaimStatus.REJECTED -> "Claim declined"
        else -> customerStatus
    }
    val amountDisplay = when {
        approvedAmount != null && approvedAmount > 0 -> String.format(java.util.Locale.ENGLISH, "₹%,.0f", approvedAmount)
        mapped == ClaimStatus.APPROVED -> "Amount pending record"
        mapped == ClaimStatus.PAID -> "Paid amount not recorded"
        else -> "Amount pending decision"
    }
    return ClaimModel(
        claimId = id,
        farmerName = farmerName ?: farmerCode ?: "Not recorded",
        amount = amountDisplay,
        status = mapped,
        statusLabel = customerStatus,
        dateSubmitted = DateTimeUtils.formatToIst(createdAt),
        animalId = animalTagNumber ?: animalId,
        description = notes.orEmpty(),
        timelineSteps = listOf(TimelineStepModel(decisionTitle, DateTimeUtils.formatToIst(decisionAt)))
    )
}
