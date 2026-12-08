package com.example.cattleinsurance.ui.campincharge

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.R
import com.example.cattleinsurance.ui.assigner.AssignerWorksActivity
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.repository.SessionRepository
import com.bumptech.glide.Glide
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

class CampInchargeDashboardActivity : AppCompatActivity() {

    private lateinit var tvAvatarInitials: TextView
    private lateinit var ivInchargeAvatar: ImageView
    private lateinit var tvInchargeName: TextView
    private lateinit var tvTodayDate: TextView

    private lateinit var cardMetricsToReview: MaterialCardView
    private lateinit var cardMetricsApproved: MaterialCardView
    private lateinit var cardMetricsDeclined: MaterialCardView

    private lateinit var tvCountToReview: TextView
    private lateinit var tvCountApproved: TextView
    private lateinit var tvCountDeclined: TextView
    private lateinit var tvDecisionNotice: TextView

    private lateinit var tvViewAllRequests: TextView

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camp_incharge_dashboard)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupUserInfo()
        refreshProfilePicture()
        setupClickListeners()
        loadLiveMetrics()

        NavigationUtils.setupBottomNavigation(this, BottomTab.HOME)
    }

    override fun onResume() {
        super.onResume()
        loadLiveMetrics()
    }

    private fun loadLiveMetrics() {
        lifecycleScope.launch {
            // Use the exact repository and mapping used by "View all requests".
            // This prevents a headline count that cannot be reproduced in the list.
            when (val result = ServiceLocator.getCampInchargeRepository().getRequests("All")) {
                is UiState.Success -> {
                    val awaitingReview = result.data.count { it.status.name == "PENDING" }
                    val approved = result.data.count { it.status.name == "APPROVED" }
                    val declined = result.data.count { it.status.name == "DECLINED" }
                    tvCountToReview.text = awaitingReview.toString()
                    tvDecisionNotice.text = when (awaitingReview) {
                        0 -> "No requests awaiting your decision"
                        1 -> "1 request awaiting your decision"
                        else -> "$awaitingReview requests awaiting your decision"
                    }
                    tvCountApproved.text = approved.toString()
                    tvCountDeclined.text = declined.toString()
                }
                is UiState.Error -> android.widget.Toast.makeText(this@CampInchargeDashboardActivity, result.message, android.widget.Toast.LENGTH_LONG).show()
                UiState.Loading, UiState.Empty -> {
                    tvCountToReview.text = "0"
                    tvDecisionNotice.text = "No requests awaiting your decision"
                    tvCountApproved.text = "0"
                    tvCountDeclined.text = "0"
                }
            }
        }
    }

    private fun initializeViews() {
        tvAvatarInitials = findViewById(R.id.tvAvatarInitials)
        ivInchargeAvatar = findViewById(R.id.ivInchargeAvatar)
        tvInchargeName = findViewById(R.id.tvInchargeName)
        tvTodayDate = findViewById(R.id.tvTodayDate)

        cardMetricsToReview = findViewById(R.id.cardMetricsToReview)
        cardMetricsApproved = findViewById(R.id.cardMetricsApproved)
        cardMetricsDeclined = findViewById(R.id.cardMetricsDeclined)

        tvCountToReview = findViewById(R.id.tvCountToReview)
        tvCountApproved = findViewById(R.id.tvCountApproved)
        tvCountDeclined = findViewById(R.id.tvCountDeclined)
        tvDecisionNotice = findViewById(R.id.tvDecisionNotice)

        tvViewAllRequests = findViewById(R.id.tvViewAllRequests)
    }

    private fun setupUserInfo() {
        val sessionManager = SessionManager(this)
        val name = sessionManager.getFullName()?.ifEmpty { "Ganesh" } ?: "Ganesh"
        tvInchargeName.text = name

        val initials = name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .joinToString("")

        tvAvatarInitials.text = if (initials.isNotBlank()) initials else "G"

        SessionManager(this).getProfilePicture()?.takeIf { it.isNotBlank() }?.let(::showProfilePicture)

        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.ENGLISH)
        tvTodayDate.text = sdf.format(Date())
    }

    private fun refreshProfilePicture() {
        lifecycleScope.launch {
            when (val result = SessionRepository().bootstrap()) {
                is Resource.Success -> {
                    SessionManager(this@CampInchargeDashboardActivity).saveBootstrap(result.data)
                    SessionManager(this@CampInchargeDashboardActivity).getProfilePicture()
                        ?.takeIf { it.isNotBlank() }
                        ?.let(::showProfilePicture)
                }
                else -> Unit // retain the persisted signed URL while offline
            }
        }
    }

    private fun showProfilePicture(url: String) {
        tvAvatarInitials.visibility = android.view.View.GONE
        ivInchargeAvatar.visibility = android.view.View.VISIBLE
        Glide.with(this).load(url).centerCrop().into(ivInchargeAvatar)
    }

    private fun setupClickListeners() {
        val openRequests = {
            val intent = Intent(this, CampInchargeRequestsActivity::class.java)
            startActivity(intent)
        }

        tvViewAllRequests.setOnClickListener { openRequests() }
        cardMetricsToReview.setOnClickListener { openRequests() }

        cardMetricsApproved.setOnClickListener {
            val intent = Intent(this, CampInchargeRequestsActivity::class.java).apply {
                putExtra("FILTER", "Approved")
            }
            startActivity(intent)
        }

        cardMetricsDeclined.setOnClickListener {
            val intent = Intent(this, CampInchargeRequestsActivity::class.java).apply {
                putExtra("FILTER", "Declined")
            }
            startActivity(intent)
        }
    }
}
