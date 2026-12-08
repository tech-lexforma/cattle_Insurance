package com.example.cattleinsurance.ui.farmer

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.google.android.material.card.MaterialCardView

class RequestSuccessActivity : AppCompatActivity() {

    private lateinit var ivSuccessCheckmark: ImageView
    private lateinit var tvSuccessRequestId: TextView
    private lateinit var btnViewRequests: Button
    private lateinit var cardGoToHome: MaterialCardView

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_success)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        animateCheckmark()
        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun initializeViews() {
        ivSuccessCheckmark = findViewById(R.id.ivSuccessCheckmark)
        tvSuccessRequestId = findViewById(R.id.tvSuccessRequestId)
        btnViewRequests = findViewById(R.id.btnViewRequests)
        cardGoToHome = findViewById(R.id.cardGoToHome)

        val reqId = intent.getStringExtra("REQUEST_ID") ?: "REQ-001245"
        tvSuccessRequestId.text = reqId

        btnViewRequests.setOnClickListener {
            val intent = Intent(this, RequestActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }

        cardGoToHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun animateCheckmark() {
        ivSuccessCheckmark.scaleX = 0f
        ivSuccessCheckmark.scaleY = 0f
        ivSuccessCheckmark.alpha = 0f
        ivSuccessCheckmark.rotation = -45f

        val scaleX = ObjectAnimator.ofFloat(ivSuccessCheckmark, View.SCALE_X, 0f, 1.25f, 1.0f)
        val scaleY = ObjectAnimator.ofFloat(ivSuccessCheckmark, View.SCALE_Y, 0f, 1.25f, 1.0f)
        val alpha = ObjectAnimator.ofFloat(ivSuccessCheckmark, View.ALPHA, 0f, 1.0f)
        val rotation = ObjectAnimator.ofFloat(ivSuccessCheckmark, View.ROTATION, -45f, 0f)

        val popAnim = AnimatorSet().apply {
            playTogether(scaleX, scaleY, alpha, rotation)
            duration = 650
            interpolator = OvershootInterpolator(2.2f)
        }

        val pulseX = ObjectAnimator.ofFloat(ivSuccessCheckmark, View.SCALE_X, 1.0f, 1.1f, 1.0f)
        val pulseY = ObjectAnimator.ofFloat(ivSuccessCheckmark, View.SCALE_Y, 1.0f, 1.1f, 1.0f)

        val pulseAnim = AnimatorSet().apply {
            playTogether(pulseX, pulseY)
            duration = 350
        }

        AnimatorSet().apply {
            playSequentially(popAnim, pulseAnim)
            start()
        }
    }
}
