package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.DashboardClaim
import com.example.cattleinsurance.model.DashboardClaimStep
import com.example.cattleinsurance.model.FarmerDashboardResponse
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.repository.SessionRepository
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.launch

data class TimelineStep(
    val title: String,
    val subtitle: String,
    val iconResId: Int,
    val titleColor: Int,
    val subtitleColor: Int
)

data class ClaimItem(
    val claimTitle: String,
    val steps: List<TimelineStep>
)

class HomeActivity : AppCompatActivity() {

    private lateinit var layoutHeader: View
    private lateinit var viewPagerClaims: ViewPager2
    private lateinit var layoutDotsContainer: LinearLayout

    private lateinit var layoutLoading: View

    private lateinit var ivFarmerProfile: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerRole: TextView

    private lateinit var tvTotalAnimalsCount: TextView
    private lateinit var tvInsuredAnimalsCount: TextView
    private lateinit var tvOpenRequestsCount: TextView
    private lateinit var tvOpenRequestsStatus: TextView
    private lateinit var tvSettledClaimsCount: TextView
    private lateinit var tvSettledAmount: TextView

    private val homeViewModel: HomeViewModel by viewModels()
    private val refreshHandler = Handler(Looper.getMainLooper())
    private val refreshIntervalMs = 30_000L
    private val refreshRunnable = object : Runnable {
        override fun run() {
            fetchDashboardData()
            refreshHandler.postDelayed(this, refreshIntervalMs)
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupClickListeners()
        observeViewModel()

        fetchDashboardData()

        NavigationUtils.setupBottomNavigation(this, BottomTab.HOME)
    }

    private fun initializeViews() {
        layoutHeader = findViewById(R.id.layoutHeader)
        layoutLoading = findViewById(R.id.layoutLoading)
        viewPagerClaims = findViewById(R.id.viewPagerClaims)
        layoutDotsContainer = findViewById(R.id.layoutDotsContainer)

        ivFarmerProfile = findViewById(R.id.ivFarmerProfile)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerRole = findViewById(R.id.tvFarmerRole)

        tvTotalAnimalsCount = findViewById(R.id.tvTotalAnimalsCount)
        tvInsuredAnimalsCount = findViewById(R.id.tvInsuredAnimalsCount)
        tvOpenRequestsCount = findViewById(R.id.tvOpenRequestsCount)
        tvOpenRequestsStatus = findViewById(R.id.tvOpenRequestsStatus)
        tvSettledClaimsCount = findViewById(R.id.tvSettledClaimsCount)
        tvSettledAmount = findViewById(R.id.tvSettledAmount)
        loadProfilePicture()
    }

    override fun onResume() {
        super.onResume()
        loadProfilePicture()
        refreshProfilePicture()
        // Request and claim states can change in another role's session. Always
        // reload the canonical dashboard when the Farmer returns here.
        fetchDashboardData()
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

    /** Reload the signed profile URL after login, upload, or returning to this screen. */
    private fun refreshProfilePicture() {
        lifecycleScope.launch {
            when (val result = SessionRepository().bootstrap()) {
                is Resource.Success -> {
                    SessionManager(this@HomeActivity).saveBootstrap(result.data)
                    loadProfilePicture()
                }
                else -> Unit // Keep the last successfully cached image while offline.
            }
        }
    }

    private fun loadProfilePicture() {
        if (!::ivFarmerProfile.isInitialized) return
        SessionManager(this).getProfilePicture()?.takeIf { it.isNotBlank() }?.let { url ->
            Glide.with(this).load(url).placeholder(R.drawable.ic_role_farmer).error(R.drawable.ic_role_farmer).centerCrop().into(ivFarmerProfile)
        }
    }

    private fun setupClickListeners() {
        findViewById<View>(R.id.cardMyAnimals)?.setOnClickListener {
            val intent = Intent(this, AnimalsActivity::class.java)
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        findViewById<View>(R.id.cardActiveClaim)?.setOnClickListener {
            val intent = Intent(this, ClaimsActivity::class.java).apply {
                putExtra("FILTER_STATUS", "ACTIVE")
            }
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        findViewById<View>(R.id.cardSettledClaims)?.setOnClickListener {
            val intent = Intent(this, ClaimsActivity::class.java).apply {
                putExtra("FILTER_STATUS", "PAID")
            }
            startActivity(intent)
            overridePendingTransition(0, 0)
        }

        findViewById<View>(R.id.cardRaiseNew)?.setOnClickListener {
            val intent = Intent(this, RaiseRequestStep1Activity::class.java)
            startActivity(intent)
        }
    }

    private fun fetchDashboardData() {
        val sessionManager = SessionManager(this)
        val farmerId = sessionManager.getFarmerId()
        if (!farmerId.isNullOrEmpty()) {
            homeViewModel.fetchFarmerDashboard(farmerId)
        }
    }

    private fun observeViewModel() {
        homeViewModel.dashboardResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    layoutLoading.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    layoutLoading.visibility = View.GONE
                    updateDashboardUi(resource.data)
                }
                is Resource.Error -> {
                    layoutLoading.visibility = View.GONE
                    tvTotalAnimalsCount.text = "0"
                    tvInsuredAnimalsCount.text = "0 insured"
                    tvOpenRequestsCount.text = "0"
                    tvSettledClaimsCount.text = "0"
                    tvSettledAmount.text = "₹0 received"
                    renderClaimsCarousel(emptyList())
                }
            }
        }
    }

    private fun updateDashboardUi(data: FarmerDashboardResponse) {
        val dashboardData = data.data ?: return
        val farmer = dashboardData.farmer
        if (farmer != null) {
            if (!farmer.name.isNullOrEmpty()) {
                tvFarmerName.text = farmer.name
            }
            val roleText = farmer.role ?: "Farmer"
            tvFarmerRole.text = roleText
        }

        val summary = dashboardData.summary
        if (summary != null) {
            summary.myAnimals?.let {
                tvTotalAnimalsCount.text = it.toString()
            }
            summary.insuredAnimals?.let {
                tvInsuredAnimalsCount.text = "$it insured"
            }
            (summary.totalRequests ?: summary.openRequests)?.let {
                tvOpenRequestsCount.text = it.toString()
            }
            val settledClaimsCount = summary.settledClaims ?: 0

            // Keep settlement totals truthful. Active claims are shown in the
            // claim-status timeline below rather than masquerading as settled.
            findViewById<TextView>(R.id.tvSettledClaimsTitle)?.text = getString(R.string.settledClaims)
            tvSettledClaimsCount.text = settledClaimsCount.toString()

            val amount = summary.getFormattedSettledAmount()
            val formattedAmount = String.format(Locale.getDefault(), "%,d", amount.toLong())
            tvSettledAmount.text = "₹$formattedAmount received"
        }

        renderClaimsCarousel(dashboardData.claimStatus)
    }

    private fun renderClaimsCarousel(claimStatusList: List<DashboardClaim>?) {
        val darkText = ContextCompat.getColor(this, R.color.darkText)
        val grayText = ContextCompat.getColor(this, R.color.grayText)
        val blueColor = Color.parseColor("#0072BC")
        val redColor = Color.parseColor("#D9534F")
        val mutedText = Color.parseColor("#999999")

        val cancelledIds = SessionManager(this).getCancelledClaimIds()
        val validClaims = claimStatusList?.filter { claim ->
            val id = (claim.claimId ?: claim.claimNumber ?: claim.id)?.toString()
            id == null || !cancelledIds.contains(id)
        }

        if (validClaims.isNullOrEmpty()) {
            val emptyClaim = ClaimItem(
                claimTitle = "Claim Status – No Active Claims",
                steps = listOf(
                    TimelineStep("No Claims Filed", "Submit a request to initiate a claim", R.drawable.ic_check_circle, darkText, grayText)
                )
            )
            renderDots(1, 0)
            viewPagerClaims.adapter = ClaimsPagerAdapter(listOf(emptyClaim))
            return
        }

        // Limit display to only the latest claims (up to 5 latest claims even if there are 100 claims)
        val latestClaims = validClaims.sortedWith(
            compareByDescending<DashboardClaim> { claim ->
                claim.steps?.mapNotNull { it.date }?.maxOrNull() ?: ""
            }.thenByDescending { claim ->
                (claim.claimId ?: claim.claimNumber ?: claim.id)?.toString() ?: ""
            }
        ).take(5)

        val claimItems = latestClaims.map { claim ->
            val claimIdDisplay = claim.claimId ?: claim.claimNumber ?: claim.id ?: "CLM"
            val title = "Claim Status – $claimIdDisplay"
            val steps = if (!claim.steps.isNullOrEmpty()) {
                claim.steps.map { step ->
                    val stepTitle = step.name ?: step.title ?: step.code ?: "Step"
                    val statusLower = (step.status ?: "").lowercase()
                    val isCompleted = step.completed == true || statusLower == "completed" || statusLower == "paid"
                    val isApproved = statusLower == "approved"
                    val isActive = step.active == true || statusLower == "in_progress" || statusLower == "active"
                    val isRejected = statusLower.contains("reject")

                    val icon = when {
                        isCompleted || isApproved -> R.drawable.ic_check_circle
                        isActive -> R.drawable.ic_blue_dot
                        isRejected -> R.drawable.ic_red_alert
                        else -> R.drawable.ic_gray_ring
                    }
                    val tColor = when {
                        isCompleted || isApproved -> darkText
                        isActive -> blueColor
                        isRejected -> redColor
                        else -> mutedText
                    }
                    val subColor = if (isCompleted || isApproved || isActive) grayText else mutedText
                    val subtitle = formatStepSubtitle(step, claim)

                    TimelineStep(
                        title = stepTitle,
                        subtitle = subtitle,
                        iconResId = icon,
                        titleColor = tColor,
                        subtitleColor = subColor
                    )
                }
            } else {
                listOf(
                    TimelineStep(claim.currentStatus ?: claim.status ?: "Active Claim", "In Progress", R.drawable.ic_blue_dot, blueColor, grayText)
                )
            }
            ClaimItem(title, steps)
        }

        renderDots(claimItems.size, 0)
        viewPagerClaims.adapter = ClaimsPagerAdapter(claimItems)
        viewPagerClaims.offscreenPageLimit = 3
        viewPagerClaims.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateDots(position)
            }
        })
    }

    private fun renderDots(count: Int, activePosition: Int = 0) {
        layoutDotsContainer.removeAllViews()
        if (count <= 1) return

        val density = resources.displayMetrics.density
        val activeWidth = (24 * density).toInt()
        val inactiveWidth = (8 * density).toInt()
        val height = (8 * density).toInt()
        val margin = (3 * density).toInt()

        for (i in 0 until count) {
            val dot = View(this)
            val params = LinearLayout.LayoutParams(
                if (i == activePosition) activeWidth else inactiveWidth,
                height
            )
            params.setMargins(margin, 0, margin, 0)
            dot.layoutParams = params
            dot.setBackgroundResource(
                if (i == activePosition) R.drawable.bg_dot_active else R.drawable.bg_dot_inactive
            )
            layoutDotsContainer.addView(dot)
        }
    }

    private fun updateDots(activePosition: Int) {
        val count = layoutDotsContainer.childCount
        if (count <= 1) return

        val density = resources.displayMetrics.density
        val activeWidth = (24 * density).toInt()
        val inactiveWidth = (8 * density).toInt()

        for (i in 0 until count) {
            val dot = layoutDotsContainer.getChildAt(i) ?: continue
            val params = dot.layoutParams as LinearLayout.LayoutParams
            if (i == activePosition) {
                params.width = activeWidth
                dot.setBackgroundResource(R.drawable.bg_dot_active)
            } else {
                params.width = inactiveWidth
                dot.setBackgroundResource(R.drawable.bg_dot_inactive)
            }
            dot.layoutParams = params
        }
    }

    /**
     * Payment must only be presented as paid when the API explicitly confirms it.
     * A Senior Officer decision records an approved amount; settlement is a later
     * operation, so a missing/zero amount must never appear to the farmer as a
     * zero-rupee payment.
     */
    private fun formatStepSubtitle(step: DashboardClaimStep, claim: DashboardClaim): String {
        val stepName = (step.name ?: step.title ?: step.code).orEmpty()
        val paymentStatus = step.paymentStatus.orEmpty().lowercase()
        val claimStatus = (claim.currentStatus ?: claim.status).orEmpty().uppercase()
        val paymentConfirmed = paymentStatus == "paid" || claimStatus == "CLAIM_PAID"
        val rawAmount = when (val value = step.approvedAmount) {
            is Number -> value.toDouble()
            is String -> value.toDoubleOrNull()
            else -> null
        }
        val isDecisionStep = stepName.contains("approval", ignoreCase = true) ||
            stepName.contains("payment", ignoreCase = true)

        if (isDecisionStep && !paymentConfirmed) {
            if (rawAmount != null && rawAmount > 0) {
                return "Approved ${String.format(Locale.ENGLISH, "₹%,.0f", rawAmount)} • settlement pending"
            }
            // Older records can carry a fabricated subtitle such as “INR 0 has been paid”.
            // The real API status is authoritative, so describe the actual state instead.
            return if (claimStatus == "CLAIM_APPROVED") {
                "Claim approved • settlement pending"
            } else {
                "Awaiting final decision"
            }
        }

        if (!step.reason.isNullOrBlank()) {
            val dateStr = formatApiDate(step.date)
            return if (dateStr.isNotBlank()) {
                "${step.reason} • $dateStr"
            } else {
                step.reason
            }
        }
        if (!step.subtitle.isNullOrBlank()) return step.subtitle
        if (!step.date.isNullOrBlank()) {
            val formattedDate = formatApiDate(step.date)
            return if (!step.time.isNullOrBlank()) {
                "$formattedDate, ${step.time}"
            } else {
                formattedDate
            }
        }
        val statusLower = (step.status ?: "").lowercase()
        return when {
            statusLower == "completed" -> "Completed"
            statusLower == "in_progress" || statusLower == "active" -> "In Progress"
            statusLower == "pending" -> "Pending"
            statusLower.contains("reject") -> "Rejected"
            else -> step.status ?: ""
        }
    }

    private fun formatApiDate(dateStr: String?): String {
        if (dateStr.isNullOrBlank()) return ""
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMM", Locale.getDefault())
            val date = inputFormat.parse(dateStr)
            if (date != null) outputFormat.format(date) else dateStr
        } catch (_: Exception) {
            dateStr
        }
    }

    private fun setupDefaultClaimsCarousel() {
        val darkText = ContextCompat.getColor(this, R.color.darkText)
        val grayText = ContextCompat.getColor(this, R.color.grayText)
        val blueColor = Color.parseColor("#0072BC")
        val mutedText = Color.parseColor("#999999")

        val claim1 = ClaimItem(
            claimTitle = "Claim Status – CLM-2024-0841",
            steps = listOf(
                TimelineStep(getString(R.string.deathReported), "18 Aug, 06:42", R.drawable.ic_check_circle, darkText, grayText),
                TimelineStep(getString(R.string.vetAssigned), "18 Aug, 09:15", R.drawable.ic_check_circle, darkText, grayText),
                TimelineStep(getString(R.string.pmCompleted), "19 Aug, 11:38", R.drawable.ic_check_circle, darkText, grayText),
                TimelineStep(getString(R.string.review), "20 Aug · In Progress", R.drawable.ic_blue_dot, blueColor, grayText),
                TimelineStep(getString(R.string.approvalPayment), getString(R.string.pendingPreviousSteps), R.drawable.ic_gray_ring, mutedText, mutedText)
            )
        )

        val claimsList = listOf(claim1)
        renderDots(1, 0)
        viewPagerClaims.adapter = ClaimsPagerAdapter(claimsList)
    }
}

class ClaimsPagerAdapter(private val claims: List<ClaimItem>) : RecyclerView.Adapter<ClaimsPagerAdapter.ClaimViewHolder>() {

    inner class ClaimViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvClaimTitle: TextView = itemView.findViewById(R.id.tvClaimTitle)
        val layoutTimelineContainer: LinearLayout = itemView.findViewById(R.id.layoutTimelineContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClaimViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_claim_carousel_card, parent, false)
        return ClaimViewHolder(view)
    }

    override fun onBindViewHolder(holder: ClaimViewHolder, position: Int) {
        val claim = claims[position]
        holder.tvClaimTitle.text = claim.claimTitle
        holder.layoutTimelineContainer.removeAllViews()

        val inflater = LayoutInflater.from(holder.itemView.context)
        claim.steps.forEach { step ->
            val stepView = inflater.inflate(R.layout.item_timeline_step, holder.layoutTimelineContainer, false)
            val ivIcon = stepView.findViewById<ImageView>(R.id.ivStepIcon)
            val tvTitle = stepView.findViewById<TextView>(R.id.tvStepTitle)
            val tvSubtitle = stepView.findViewById<TextView>(R.id.tvStepSubtitle)

            ivIcon.setImageResource(step.iconResId)
            tvTitle.text = step.title
            tvTitle.setTextColor(step.titleColor)
            tvSubtitle.text = step.subtitle
            tvSubtitle.setTextColor(step.subtitleColor)

            holder.layoutTimelineContainer.addView(stepView)
        }
    }

    override fun getItemCount(): Int = claims.size
}
