package com.example.cattleinsurance.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.cattleinsurance.R
import com.example.cattleinsurance.ui.assigner.AssignerDashboardActivity
import com.example.cattleinsurance.ui.farmer.HomeActivity
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.card.MaterialCardView

class ProfileLanguageActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var cardKannada: MaterialCardView
    private lateinit var cardEnglish: MaterialCardView
    private lateinit var tvKannadaTitle: TextView
    private lateinit var tvEnglishTitle: TextView
    private lateinit var ivKannadaRadio: ImageView
    private lateinit var ivEnglishRadio: ImageView

    private var selectedLanguageCode: String = "en"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile_language)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()

        selectedLanguageCode = LocaleHelper.getLanguage(this)
        updateLanguageUi(selectedLanguageCode)

        NavigationUtils.setupBottomNavigation(this, BottomTab.PROFILE)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        cardKannada = findViewById(R.id.cardKannada)
        cardEnglish = findViewById(R.id.cardEnglish)
        tvKannadaTitle = findViewById(R.id.tvKannadaTitle)
        tvEnglishTitle = findViewById(R.id.tvEnglishTitle)
        ivKannadaRadio = findViewById(R.id.ivKannadaRadio)
        ivEnglishRadio = findViewById(R.id.ivEnglishRadio)

        btnBack.setOnClickListener { finish() }

        cardEnglish.setOnClickListener {
            applyLanguage("en")
        }

        cardKannada.setOnClickListener {
            applyLanguage("kn")
        }
    }

    private fun updateLanguageUi(langCode: String) {
        selectedLanguageCode = langCode

        val isEnglish = langCode == "en"
        val isKannada = langCode == "kn"

        val activeStroke = ContextCompat.getColor(this, R.color.blue)
        val inactiveStroke = ContextCompat.getColor(this, R.color.lightGray)

        val strokeActivePx = (2 * resources.displayMetrics.density).toInt()
        val strokeInactivePx = (1 * resources.displayMetrics.density).toInt()

        // English
        cardEnglish.strokeColor = if (isEnglish) activeStroke else inactiveStroke
        cardEnglish.strokeWidth = if (isEnglish) strokeActivePx else strokeInactivePx
        ivEnglishRadio.setImageResource(if (isEnglish) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked)

        // Kannada
        cardKannada.strokeColor = if (isKannada) activeStroke else inactiveStroke
        cardKannada.strokeWidth = if (isKannada) strokeActivePx else strokeInactivePx
        ivKannadaRadio.setImageResource(if (isKannada) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked)
    }

    private fun applyLanguage(langCode: String) {
        if (selectedLanguageCode == langCode) return

        updateLanguageUi(langCode)
        LocaleHelper.setLanguage(this, langCode)

        val sessionManager = SessionManager(this)
        val role = sessionManager.getSelectedRole()
        val isAssigner = com.example.cattleinsurance.utils.RoleConstants.isAssigner(role)

        val targetClass = if (isAssigner) AssignerDashboardActivity::class.java else HomeActivity::class.java

        val intent = Intent(this, targetClass).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
