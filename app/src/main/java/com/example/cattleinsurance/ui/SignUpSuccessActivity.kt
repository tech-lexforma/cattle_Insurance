package com.example.cattleinsurance.ui

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.RoleConstants
import com.example.cattleinsurance.utils.SessionManager

class SignUpSuccessActivity : AppCompatActivity() {

    private lateinit var containerCheckmark: FrameLayout
    private lateinit var ivCheckmark: ImageView
    private lateinit var tvSuccessSubtitle: TextView
    private lateinit var tvLabelName: TextView
    private lateinit var tvLabelId: TextView
    private lateinit var tvSummaryName: TextView
    private lateinit var tvSummaryMobile: TextView
    private lateinit var tvSummaryVillage: TextView
    private lateinit var tvSummaryMpcs: TextView
    private lateinit var tvSummaryFarmerId: TextView
    private lateinit var btnContinueLogin: Button

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up_success)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val params = v.layoutParams as ViewGroup.MarginLayoutParams
            params.bottomMargin = navBarInsets.bottom
            v.layoutParams = params
            insets
        }

        initializeViews()
        populateData()
        animateCheckmark()
    }

    private fun initializeViews() {
        containerCheckmark = findViewById(R.id.containerCheckmark)
        ivCheckmark = findViewById(R.id.ivCheckmark)
        tvSuccessSubtitle = findViewById(R.id.tvSuccessSubtitle)
        tvLabelName = findViewById(R.id.tvLabelName)
        tvLabelId = findViewById(R.id.tvLabelId)
        tvSummaryName = findViewById(R.id.tvSummaryName)
        tvSummaryMobile = findViewById(R.id.tvSummaryMobile)
        tvSummaryVillage = findViewById(R.id.tvSummaryVillage)
        tvSummaryMpcs = findViewById(R.id.tvSummaryMpcs)
        tvSummaryFarmerId = findViewById(R.id.tvSummaryFarmerId)
        btnContinueLogin = findViewById(R.id.btnContinueLogin)

        btnContinueLogin.setOnClickListener {
            val roleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
            val vetType = intent.getStringExtra("VET_TYPE") ?: "CONTRACT"
            val mobile = intent.getStringExtra("MOBILE_NUMBER")
            val intent = Intent(this, LoginActivity::class.java).apply {
                if (!mobile.isNullOrEmpty()) {
                    putExtra("MOBILE_NUMBER", mobile)
                }
                putExtra("SELECTED_ROLE", roleStr)
                putExtra("VET_TYPE", vetType)
            }
            startActivity(intent)
            finishAffinity()
        }
    }

    private fun populateData() {
        val name = intent.getStringExtra("FULL_NAME") ?: ""
        val mobile = intent.getStringExtra("MOBILE_NUMBER") ?: ""
        val village = intent.getStringExtra("VILLAGE") ?: ""
        val mpcs = intent.getStringExtra("MPCS") ?: ""
        val userId = intent.getStringExtra("FARMER_ID") ?: ""
        val roleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
        val isActive = intent.getBooleanExtra("IS_ACTIVE", false)

        tvSummaryName.text = name
        tvSummaryMobile.text = if (mobile.startsWith("+91")) mobile else "+91 $mobile"
        tvSummaryVillage.text = village
        tvSummaryFarmerId.text = userId

        if (isActive) {
            tvSuccessSubtitle.text = "Registration successful. You can now log in."
        } else {
            tvSuccessSubtitle.text = "Registration successful. Your account is pending approval."
        }

        if (RoleConstants.isSeniorOfficer(roleStr)) {
            val mpcsRow = tvSummaryMpcs.parent as? View
            mpcsRow?.visibility = View.GONE
            tvLabelName.text = "Senior Officer Name"
            tvLabelId.text = "Senior Officer ID"
        } else {
            tvSummaryMpcs.text = mpcs
            when {
                RoleConstants.isVeterinarian(roleStr) -> {
                    val vetType = intent.getStringExtra("VET_TYPE") ?: "CONTRACT"
                    val labelType = if (vetType.equals("PERMANENT", true)) "Permanent" else "Contract"
                    tvLabelName.text = "Veterinarian Name ($labelType)"
                    tvLabelId.text = "Veterinarian ID"
                }
                RoleConstants.isExtendedAgent(roleStr) -> {
                    tvLabelName.text = "Extension Agent Name"
                    tvLabelId.text = "Extension Agent ID"
                }
                RoleConstants.isCampIncharge(roleStr) -> {
                    tvLabelName.text = "Camp Incharge Name"
                    tvLabelId.text = "Camp Incharge ID"
                }
                RoleConstants.isOfficeAttender(roleStr) -> {
                    tvLabelName.text = "Office Attender Name"
                    tvLabelId.text = "Office Attender ID"
                }
                RoleConstants.isAssigner(roleStr) -> {
                    tvLabelName.text = "Assistant Name"
                    tvLabelId.text = "Employee ID"
                }
                else -> {
                    tvLabelName.text = "Farmer Name"
                    tvLabelId.text = "Farmer ID"
                }
            }
        }

        if (userId.isNotEmpty()) {
            SessionManager(this).setFarmerId(userId)
        }
    }

    private fun animateCheckmark() {
        containerCheckmark.scaleX = 0f
        containerCheckmark.scaleY = 0f
        containerCheckmark.alpha = 0f

        ivCheckmark.rotation = -45f

        val scaleX = ObjectAnimator.ofFloat(containerCheckmark, View.SCALE_X, 0f, 1.15f, 1.0f).apply {
            duration = 650
            interpolator = OvershootInterpolator(1.8f)
        }
        val scaleY = ObjectAnimator.ofFloat(containerCheckmark, View.SCALE_Y, 0f, 1.15f, 1.0f).apply {
            duration = 650
            interpolator = OvershootInterpolator(1.8f)
        }
        val alpha = ObjectAnimator.ofFloat(containerCheckmark, View.ALPHA, 0f, 1.0f).apply {
            duration = 400
        }
        val rotateCheck = ObjectAnimator.ofFloat(ivCheckmark, View.ROTATION, -45f, 0f).apply {
            duration = 500
        }

        val animSet = AnimatorSet().apply {
            playTogether(scaleX, scaleY, alpha, rotateCheck)
            startDelay = 200
        }
        animSet.start()
    }
}
