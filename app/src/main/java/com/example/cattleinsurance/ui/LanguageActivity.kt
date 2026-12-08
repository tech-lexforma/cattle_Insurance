package com.example.cattleinsurance.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.LocaleHelper
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView

class LanguageActivity : AppCompatActivity() {

    private lateinit var tvHeaderSubtitle: TextView
    private lateinit var tvInstruction: TextView
    private lateinit var cardKannada: MaterialCardView
    private lateinit var cardEnglish: MaterialCardView
    private lateinit var tvKannadaTitle: TextView
    private lateinit var tvEnglishTitle: TextView
    private lateinit var ivKannadaRadio: ImageView
    private lateinit var ivEnglishRadio: ImageView
    private lateinit var btnContinue: MaterialButton
    private lateinit var tvFooterHint: TextView

    private var selectedLanguageCode: String = "en"

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language)

        setupWindowInsets()
        initializeViews()

        selectedLanguageCode = LocaleHelper.getLanguage(this)
        updateLanguageUi(selectedLanguageCode)
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())

            val layoutHeader = findViewById<View>(R.id.layoutHeader)
            layoutHeader?.setPadding(
                layoutHeader.paddingLeft,
                statusBarInsets.top + (24 * resources.displayMetrics.density).toInt(),
                layoutHeader.paddingRight,
                (24 * resources.displayMetrics.density).toInt()
            )

            val layoutContent = findViewById<View>(R.id.layoutContent)
            layoutContent?.setPadding(
                layoutContent.paddingLeft,
                (32 * resources.displayMetrics.density).toInt(),
                layoutContent.paddingRight,
                navBarInsets.bottom + (24 * resources.displayMetrics.density).toInt()
            )

            insets
        }
    }

    private fun initializeViews() {
        tvHeaderSubtitle = findViewById(R.id.tvHeaderSubtitle)
        tvInstruction = findViewById(R.id.tvInstruction)
        cardKannada = findViewById(R.id.cardKannada)
        cardEnglish = findViewById(R.id.cardEnglish)
        tvKannadaTitle = findViewById(R.id.tvKannadaTitle)
        tvEnglishTitle = findViewById(R.id.tvEnglishTitle)
        ivKannadaRadio = findViewById(R.id.ivKannadaRadio)
        ivEnglishRadio = findViewById(R.id.ivEnglishRadio)
        btnContinue = findViewById(R.id.btnContinue)
        tvFooterHint = findViewById(R.id.tvFooterHint)

        cardEnglish.setOnClickListener {
            updateLanguageUi("en")
        }

        cardKannada.setOnClickListener {
            updateLanguageUi("kn")
        }

        btnContinue.setOnClickListener {
            LocaleHelper.setLanguage(this, selectedLanguageCode)

            val selectedRole = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
            val vetType = intent.getStringExtra("VET_TYPE")
            val isLoginTab = intent.getBooleanExtra("IS_LOGIN_TAB", true)

            val targetClass = if (isLoginTab) LoginActivity::class.java else SignUpActivity::class.java
            val intent = Intent(this, targetClass).apply {
                putExtra("SELECTED_ROLE", selectedRole)
                if (!vetType.isNullOrEmpty()) {
                    putExtra("VET_TYPE", vetType)
                }
            }
            startActivity(intent)
            finish()
        }
    }

    private fun updateLanguageUi(langCode: String) {
        selectedLanguageCode = langCode

        // Save language and get localized context for dynamic text updating
        LocaleHelper.setLanguage(this, langCode)
        val localizedContext = LocaleHelper.applyLanguageContext(this)

        // Dynamically update text contents to the selected language
        tvHeaderSubtitle.text = localizedContext.getString(R.string.selectLanguageSub)
        tvInstruction.text = localizedContext.getString(R.string.languageSelection)
        btnContinue.text = localizedContext.getString(R.string.btnContinue)
        tvFooterHint.text = localizedContext.getString(R.string.changeLanguageSettings)

        val isEnglish = langCode == "en"
        val isKannada = langCode == "kn"

        val activeStroke = ContextCompat.getColor(this, R.color.blue)
        val inactiveStroke = Color.parseColor("#E8E0D5")
        val activeBg = Color.parseColor("#D9F0FA")
        val inactiveBg = Color.parseColor("#FFFFFF")

        val terracottaColor = ContextCompat.getColor(this, R.color.terracotta)
        val darkTextColor = ContextCompat.getColor(this, R.color.darkText)

        val strokeActivePx = (2 * resources.displayMetrics.density).toInt()
        val strokeInactivePx = (1 * resources.displayMetrics.density).toInt()

        // English Card styling
        cardEnglish.setCardBackgroundColor(if (isEnglish) activeBg else inactiveBg)
        cardEnglish.strokeColor = if (isEnglish) activeStroke else inactiveStroke
        cardEnglish.strokeWidth = if (isEnglish) strokeActivePx else strokeInactivePx
        tvEnglishTitle.setTextColor(if (isEnglish) terracottaColor else darkTextColor)
        ivEnglishRadio.setImageResource(if (isEnglish) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked)

        // Kannada Card styling
        cardKannada.setCardBackgroundColor(if (isKannada) activeBg else inactiveBg)
        cardKannada.strokeColor = if (isKannada) activeStroke else inactiveStroke
        cardKannada.strokeWidth = if (isKannada) strokeActivePx else strokeInactivePx
        tvKannadaTitle.setTextColor(if (isKannada) terracottaColor else darkTextColor)
        ivKannadaRadio.setImageResource(if (isKannada) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked)
    }
}
