package com.example.cattleinsurance.ui

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.repository.SessionRepository
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.ui.assigner.AssignerDashboardActivity
import com.example.cattleinsurance.ui.extendedagent.ExtendedAgentDashboardActivity
import com.example.cattleinsurance.ui.farmer.HomeActivity
import kotlinx.coroutines.launch

class SplashScreen : AppCompatActivity() {

    private lateinit var mainLayout: View
    private lateinit var viewExpandingCircle: View
    private lateinit var tvTopSubtitle: TextView
    private lateinit var tvLogo: TextView
    private lateinit var ivBottomCurve: ImageView
    private lateinit var layoutFooter: LinearLayout

    private val handler = Handler(Looper.getMainLooper())
    private var isNavigated = false

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        mainLayout = findViewById(R.id.main)
        viewExpandingCircle = findViewById(R.id.viewExpandingCircle)
        tvTopSubtitle = findViewById(R.id.tvTopSubtitle)
        tvLogo = findViewById(R.id.tvLogo)
        ivBottomCurve = findViewById(R.id.ivBottomCurve)
        layoutFooter = findViewById(R.id.layoutFooter)

        ViewCompat.setOnApplyWindowInsetsListener(mainLayout) { _, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())

            tvTopSubtitle.setPadding(
                tvTopSubtitle.paddingLeft,
                statusBarInsets.top + (8 * resources.displayMetrics.density).toInt(),
                tvTopSubtitle.paddingRight,
                tvTopSubtitle.paddingBottom
            )

            val footerParams = layoutFooter.layoutParams as ViewGroup.MarginLayoutParams
            footerParams.bottomMargin = navBarInsets.bottom + (24 * resources.displayMetrics.density).toInt()
            layoutFooter.layoutParams = footerParams

            insets
        }

        mainLayout.setOnClickListener {
            navigateToNextScreen()
        }

        startSplashAnimation()
    }

    private fun startSplashAnimation() {
        tvLogo.bringToFront()

        handler.postDelayed({
            if (isFinishing || isDestroyed || isNavigated) return@postDelayed

            viewExpandingCircle.visibility = View.VISIBLE
            val screenHeight = resources.displayMetrics.heightPixels.toFloat()
            viewExpandingCircle.translationY = -screenHeight

            // Step 1: Circle drops from top with bounce back effect (OvershootInterpolator)
            val dropAnimator = ObjectAnimator.ofFloat(viewExpandingCircle, View.TRANSLATION_Y, -screenHeight, 0f).apply {
                duration = 600
                interpolator = OvershootInterpolator(1.4f)
            }

            dropAnimator.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (isFinishing || isDestroyed || isNavigated) return

                    // Step 2: Circle expands radially to fill screen & UNIC text fills in
                    val scaleXAnimator = ObjectAnimator.ofFloat(viewExpandingCircle, View.SCALE_X, 1.0f, 35f)
                    val scaleYAnimator = ObjectAnimator.ofFloat(viewExpandingCircle, View.SCALE_Y, 1.0f, 35f)

                    tvLogo.scaleX = 0.85f
                    tvLogo.scaleY = 0.85f
                    val fadeInText = ObjectAnimator.ofFloat(tvLogo, View.ALPHA, 0f, 1f).apply { duration = 400 }
                    val scaleXText = ObjectAnimator.ofFloat(tvLogo, View.SCALE_X, 0.85f, 1.0f).apply { duration = 400 }
                    val scaleYText = ObjectAnimator.ofFloat(tvLogo, View.SCALE_Y, 0.85f, 1.0f).apply { duration = 400 }

                    val circleExpandSet = AnimatorSet().apply {
                        playTogether(scaleXAnimator, scaleYAnimator, fadeInText, scaleXText, scaleYText)
                        duration = 750
                        interpolator = AccelerateDecelerateInterpolator()
                    }

                    circleExpandSet.addListener(object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            if (isFinishing || isDestroyed || isNavigated) return

                            // Screen background matches #FFFAED
                            val creamColor = ContextCompat.getColor(this@SplashScreen, R.color.background)
                            mainLayout.setBackgroundColor(creamColor)
                            viewExpandingCircle.visibility = View.GONE

                            // Step 3: Reveal top subtitle & bottom curved section
                            revealFinalElements()
                        }
                    })

                    circleExpandSet.start()
                }
            })

            dropAnimator.start()
        }, 200)
    }

    private fun revealFinalElements() {
        ivBottomCurve.translationY = 80f
        layoutFooter.translationY = 80f

        val fadeTopSubtitle = ObjectAnimator.ofFloat(tvTopSubtitle, View.ALPHA, 0f, 1f).apply {
            duration = 450
        }

        val fadeBottomCurve = ObjectAnimator.ofFloat(ivBottomCurve, View.ALPHA, 0f, 1f).apply {
            duration = 500
        }
        val slideBottomCurve = ObjectAnimator.ofFloat(ivBottomCurve, View.TRANSLATION_Y, 80f, 0f).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
        }

        val fadeFooter = ObjectAnimator.ofFloat(layoutFooter, View.ALPHA, 0f, 1f).apply {
            duration = 500
        }
        val slideFooter = ObjectAnimator.ofFloat(layoutFooter, View.TRANSLATION_Y, 80f, 0f).apply {
            duration = 500
            interpolator = DecelerateInterpolator()
        }

        val revealSet = AnimatorSet().apply {
            playTogether(
                fadeTopSubtitle,
                fadeBottomCurve,
                slideBottomCurve,
                fadeFooter,
                slideFooter
            )
        }

        revealSet.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                if (isFinishing || isDestroyed || isNavigated) return

                handler.postDelayed({
                    navigateToNextScreen()
                }, 1000)
            }
        })

        revealSet.start()
    }

    private fun navigateToNextScreen() {
        if (isNavigated) return
        isNavigated = true
        handler.removeCallbacksAndMessages(null)

        val sessionManager = SessionManager(this)
        if (!sessionManager.isSessionValid()) {
            openTarget(RoleSelectionActivity::class.java)
            return
        }

        lifecycleScope.launch {
            when (val bootstrap = SessionRepository().bootstrap()) {
                is Resource.Success -> {
                    sessionManager.saveBootstrap(bootstrap.data)
                    if (!sessionManager.isAccountActive()) {
                        sessionManager.logout()
                        openTarget(RoleSelectionActivity::class.java)
                    } else {
                        openDashboardForRole(sessionManager.getRoleCode() ?: sessionManager.getSelectedRole())
                    }
                }
                is Resource.Error -> {
                    if (bootstrap.message.contains("expired", ignoreCase = true)) {
                        sessionManager.logout()
                        openTarget(RoleSelectionActivity::class.java)
                    } else {
                        showBootstrapError(bootstrap.message)
                    }
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun showBootstrapError(message: String) {
        if (isFinishing || isDestroyed) return
        AlertDialog.Builder(this)
            .setTitle("Could not restore session")
            .setMessage(message)
            .setPositiveButton("Retry") { _, _ ->
                isNavigated = false
                navigateToNextScreen()
            }
            .setNegativeButton("Sign in") { _, _ ->
                SessionManager(this).logout()
                openTarget(RoleSelectionActivity::class.java)
            }
            .setCancelable(false)
            .show()
    }

    private fun openDashboardForRole(role: String) {
        val targetClass = when {
            com.example.cattleinsurance.utils.RoleConstants.isVeterinarian(role) ->
                com.example.cattleinsurance.ui.veterinarian.VeterinarianDashboardActivity::class.java
            com.example.cattleinsurance.utils.RoleConstants.isExtendedAgent(role) ->
                ExtendedAgentDashboardActivity::class.java
            com.example.cattleinsurance.utils.RoleConstants.isCampIncharge(role) ->
                com.example.cattleinsurance.ui.campincharge.CampInchargeDashboardActivity::class.java
            com.example.cattleinsurance.utils.RoleConstants.isSeniorOfficer(role) ->
                com.example.cattleinsurance.ui.seniorofficer.SeniorOfficerDashboardActivity::class.java
            com.example.cattleinsurance.utils.RoleConstants.isOfficeAttender(role) ->
                com.example.cattleinsurance.ui.officeattender.OfficeAttenderDashboardActivity::class.java
            com.example.cattleinsurance.utils.RoleConstants.isAssigner(role) ->
                AssignerDashboardActivity::class.java
            else -> HomeActivity::class.java
        }
        openTarget(targetClass)
    }

    private fun openTarget(targetClass: Class<*>) {
        val intent = Intent(this, targetClass)
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}
