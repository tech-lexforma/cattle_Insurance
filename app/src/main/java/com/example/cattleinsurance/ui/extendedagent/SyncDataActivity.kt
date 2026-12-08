package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.NetworkStatus
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.viewmodel.SyncDataViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator

class SyncDataActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvNetworkStatus: TextView
    private lateinit var tvOfflineSavedCount: TextView

    private lateinit var tvSyncProgressRatio: TextView
    private lateinit var tvSyncPercentage: TextView
    private lateinit var progressIndicatorSync: LinearProgressIndicator

    private lateinit var tvPendingCount: TextView
    private lateinit var tvUploadedCount: TextView

    private lateinit var tvItem1Sub: TextView
    private lateinit var tvItem1Status: TextView
    private lateinit var tvItem2Sub: TextView
    private lateinit var tvItem2Status: TextView
    private lateinit var tvItem3Sub: TextView
    private lateinit var tvItem3Status: TextView
    private lateinit var tvItem4Sub: TextView
    private lateinit var tvItem4Status: TextView

    private lateinit var btnCancelSync: MaterialButton
    private lateinit var btnContinueInBackground: MaterialButton

    private val viewModel: SyncDataViewModel by viewModels()
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sync_data)

        sessionManager = SessionManager(this)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        initializeViews()
        observeViewModel()
        setupListeners()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvNetworkStatus = findViewById(R.id.tvNetworkStatus)
        tvOfflineSavedCount = findViewById(R.id.tvOfflineSavedCount)

        tvSyncProgressRatio = findViewById(R.id.tvSyncProgressRatio)
        tvSyncPercentage = findViewById(R.id.tvSyncPercentage)
        progressIndicatorSync = findViewById(R.id.progressIndicatorSync)

        tvPendingCount = findViewById(R.id.tvPendingCount)
        tvUploadedCount = findViewById(R.id.tvUploadedCount)

        tvItem1Sub = findViewById(R.id.tvItem1Sub)
        tvItem1Status = findViewById(R.id.tvItem1Status)
        tvItem2Sub = findViewById(R.id.tvItem2Sub)
        tvItem2Status = findViewById(R.id.tvItem2Status)
        tvItem3Sub = findViewById(R.id.tvItem3Sub)
        tvItem3Status = findViewById(R.id.tvItem3Status)
        tvItem4Sub = findViewById(R.id.tvItem4Sub)
        tvItem4Status = findViewById(R.id.tvItem4Status)

        btnCancelSync = findViewById(R.id.btnCancelSync)
        btnContinueInBackground = findViewById(R.id.btnContinueInBackground)
    }

    private fun observeViewModel() {
        viewModel.uiState.observe(this) { state ->
            tvNetworkStatus.text = when (state.networkStatus) {
                NetworkStatus.ONLINE -> "Connected • Online"
                NetworkStatus.WEAK_CONNECTION -> "Mobile data • Weak connection"
                NetworkStatus.OFFLINE -> "Offline • No connection"
            }

            tvOfflineSavedCount.text = "${state.pendingCount} saved offline"
            tvSyncProgressRatio.text = "${state.uploadedCount} of ${state.totalCount} items uploaded"
            tvSyncPercentage.text = "${state.progressPercentage}%"
            progressIndicatorSync.progress = state.progressPercentage

            tvPendingCount.text = state.pendingCount.toString()
            tvUploadedCount.text = state.uploadedCount.toString()

            tvItem1Sub.text = state.farmerRecordsUploaded
            tvItem1Status.text = state.farmerRecordsStatus

            tvItem2Sub.text = state.kycDetailsUploaded
            tvItem2Status.text = state.kycDetailsStatus

            tvItem3Sub.text = state.inspectionPhotosUploaded
            tvItem3Status.text = state.inspectionPhotosStatus

            tvItem4Sub.text = state.documentsUploaded
            tvItem4Status.text = state.documentsStatus
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnCancelSync.setOnClickListener {
            viewModel.cancelSync()
            Toast.makeText(this, "Sync paused. Unsynced local records preserved safely.", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnContinueInBackground.setOnClickListener {
            viewModel.continueInBackground()
            Toast.makeText(this, "Sync continuing in background...", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, ExtendedAgentDashboardActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }
    }
}
