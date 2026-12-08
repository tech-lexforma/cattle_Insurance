package com.example.cattleinsurance.ui

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.ImageViewCompat
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.LocaleHelper
import com.google.android.material.card.MaterialCardView

class RoleSelectionActivity : AppCompatActivity() {

    private lateinit var cardTabLogin: MaterialCardView
    private lateinit var cardTabSignUp: MaterialCardView
    private lateinit var tvTabLogin: TextView
    private lateinit var tvTabSignUp: TextView

    private lateinit var cardFarmer: MaterialCardView
    private lateinit var cardOfficeAssistant: MaterialCardView
    private lateinit var cardOfficeAttender: MaterialCardView
    private lateinit var cardVeterinarian: MaterialCardView
    private lateinit var cardExtensionAgent: MaterialCardView
    private lateinit var cardSeniorOfficer: MaterialCardView
    private lateinit var cardCampIncharge: MaterialCardView

    private lateinit var ivRadioFarmer: ImageView
    private lateinit var ivRadioOfficeAssistant: ImageView
    private lateinit var ivRadioOfficeAttender: ImageView
    private lateinit var ivRadioVeterinarian: ImageView
    private lateinit var ivRadioExtensionAgent: ImageView
    private lateinit var ivRadioSeniorOfficer: ImageView
    private lateinit var ivRadioCampIncharge: ImageView

    private lateinit var layoutVetTypeSection: LinearLayout
    private lateinit var cardVetContract: MaterialCardView
    private lateinit var cardVetPermanent: MaterialCardView
    private lateinit var ivRadioContract: ImageView
    private lateinit var ivRadioPermanent: ImageView
    private lateinit var tvLabelContract: TextView
    private lateinit var tvLabelPermanent: TextView

    private lateinit var btnAction: Button
    private lateinit var tvFooter: TextView
    private lateinit var tvStaffAccess: TextView

    private enum class Role(val title: String, val roleKey: String) {
        FARMER("Farmer / ರೈತ", "FARMER"),
        // The persisted backend role is OFFICE_ASSISTANT (role_id 2), but its
        // operational UI is the Assigner queue and assignment workflow.
        OFFICE_ASSISTANT("Assigner", "OFFICE_ASSISTANT"),
        OFFICE_ATTENDER("Office Attender", "OFFICE_ATTENDER"),
        VETERINARIAN("Veterinarian", "VETERINARIAN"),
        EXTENSION_AGENT("Extension Agent", "EXTENSION_AGENT"),
        SENIOR_OFFICER("Senior Officer", "SENIOR_OFFICER"),
        CAMP_INCHARGE("Camp Incharge", "CAMP_INCHARGE")
    }

    private var selectedRole: Role = Role.FARMER
    private var isLoginTab: Boolean = true
    private var selectedVetType: String = "CONTRACT" // "CONTRACT" or "PERMANENT"
    private var staffRolesVisible = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val params = v.layoutParams as ViewGroup.MarginLayoutParams
            params.bottomMargin = navBarInsets.bottom
            v.layoutParams = params
            insets
        }

        initializeViews()
        selectTab(isLogin = true)
        selectRole(Role.FARMER)
        selectVetType("CONTRACT")
        setStaffRolesVisible(false)
        setupFooterText()
    }

    private fun initializeViews() {
        cardTabLogin = findViewById(R.id.cardTabLogin)
        cardTabSignUp = findViewById(R.id.cardTabSignUp)
        tvTabLogin = findViewById(R.id.tvTabLogin)
        tvTabSignUp = findViewById(R.id.tvTabSignUp)

        cardFarmer = findViewById(R.id.cardFarmer)
        cardOfficeAssistant = findViewById(R.id.cardOfficeAssistant)
        cardOfficeAttender = findViewById(R.id.cardOfficeAttender)
        cardVeterinarian = findViewById(R.id.cardVeterinarian)
        cardExtensionAgent = findViewById(R.id.cardExtensionAgent)
        cardSeniorOfficer = findViewById(R.id.cardSeniorOfficer)
        cardCampIncharge = findViewById(R.id.cardCampIncharge)

        ivRadioFarmer = findViewById(R.id.ivRadioFarmer)
        ivRadioOfficeAssistant = findViewById(R.id.ivRadioOfficeAssistant)
        ivRadioOfficeAttender = findViewById(R.id.ivRadioOfficeAttender)
        ivRadioVeterinarian = findViewById(R.id.ivRadioVeterinarian)
        ivRadioExtensionAgent = findViewById(R.id.ivRadioExtensionAgent)
        ivRadioSeniorOfficer = findViewById(R.id.ivRadioSeniorOfficer)
        ivRadioCampIncharge = findViewById(R.id.ivRadioCampIncharge)

        layoutVetTypeSection = findViewById(R.id.layoutVetTypeSection)
        cardVetContract = findViewById(R.id.cardVetContract)
        cardVetPermanent = findViewById(R.id.cardVetPermanent)
        ivRadioContract = findViewById(R.id.ivRadioContract)
        ivRadioPermanent = findViewById(R.id.ivRadioPermanent)
        tvLabelContract = findViewById(R.id.tvLabelContract)
        tvLabelPermanent = findViewById(R.id.tvLabelPermanent)

        btnAction = findViewById(R.id.btnAction)
        tvFooter = findViewById(R.id.tvFooter)
        tvStaffAccess = findViewById(R.id.tvStaffAccess)

        cardTabLogin.setOnClickListener { selectTab(isLogin = true) }
        cardTabSignUp.setOnClickListener { selectTab(isLogin = false) }

        cardFarmer.setOnClickListener { selectRole(Role.FARMER) }
        cardOfficeAssistant.setOnClickListener { selectRole(Role.OFFICE_ASSISTANT) }
        cardOfficeAttender.setOnClickListener { selectRole(Role.OFFICE_ATTENDER) }
        cardVeterinarian.setOnClickListener { selectRole(Role.VETERINARIAN) }
        cardExtensionAgent.setOnClickListener { selectRole(Role.EXTENSION_AGENT) }
        cardSeniorOfficer.setOnClickListener { selectRole(Role.SENIOR_OFFICER) }
        cardCampIncharge.setOnClickListener { selectRole(Role.CAMP_INCHARGE) }
        tvStaffAccess.setOnClickListener { setStaffRolesVisible(!staffRolesVisible) }

        cardVetContract.setOnClickListener { selectVetType("CONTRACT") }
        cardVetPermanent.setOnClickListener { selectVetType("PERMANENT") }

        btnAction.setOnClickListener {
            // A Farmer selecting Login expects the phone/PIN screen directly.
            // Sending an already-selected Farmer through a second language
            // screen made sign-in look as if Continue did nothing.  Keep that
            // optional language choice only for registration, where it affects
            // the onboarding form from the start.
            val useLanguagePicker = !isLoginTab &&
                (selectedRole == Role.FARMER || selectedRole == Role.OFFICE_ASSISTANT || selectedRole.roleKey == "ASSIGNER")
            if (useLanguagePicker) {
                val intent = Intent(this, LanguageActivity::class.java).apply {
                    putExtra("SELECTED_ROLE", selectedRole.roleKey)
                    putExtra("IS_LOGIN_TAB", isLoginTab)
                    if (selectedRole == Role.VETERINARIAN) {
                        putExtra("VET_TYPE", selectedVetType)
                    }
                }
                startActivity(intent)
            } else {
                LocaleHelper.setLanguage(this, "en")
                val targetClass = if (isLoginTab) LoginActivity::class.java else SignUpActivity::class.java
                val intent = Intent(this, targetClass).apply {
                    putExtra("SELECTED_ROLE", selectedRole.roleKey)
                    if (selectedRole == Role.VETERINARIAN) {
                        putExtra("VET_TYPE", selectedVetType)
                    }
                }
                startActivity(intent)
            }
        }
    }

    private fun setStaffRolesVisible(visible: Boolean) {
        staffRolesVisible = visible
        val visibility = if (visible) View.VISIBLE else View.GONE
        listOf(
            cardOfficeAssistant,
            cardOfficeAttender,
            cardVeterinarian,
            cardExtensionAgent,
            cardSeniorOfficer,
            cardCampIncharge
        ).forEach { it.visibility = visibility }

        if (!visible && selectedRole != Role.FARMER) {
            selectRole(Role.FARMER)
        }
        tvStaffAccess.text = if (visible) "Hide staff roles" else "Staff member? Use staff login"
    }

    private fun selectTab(isLogin: Boolean) {
        isLoginTab = isLogin
        val terracottaColor = ContextCompat.getColor(this, R.color.terracotta)
        val brownColor = Color.parseColor("#795548")
        val transparentColor = Color.TRANSPARENT

        if (isLoginTab) {
            cardTabLogin.setCardBackgroundColor(terracottaColor)
            tvTabLogin.setTextColor(Color.WHITE)
            cardTabSignUp.setCardBackgroundColor(transparentColor)
            tvTabSignUp.setTextColor(brownColor)
            btnAction.text = "Continue"
        } else {
            cardTabSignUp.setCardBackgroundColor(terracottaColor)
            tvTabSignUp.setTextColor(Color.WHITE)
            cardTabLogin.setCardBackgroundColor(transparentColor)
            tvTabLogin.setTextColor(brownColor)
            btnAction.text = "Continue"
        }

        setupFooterText()
    }

    private fun selectRole(role: Role) {
        selectedRole = role

        val terracottaColor = ContextCompat.getColor(this, R.color.terracotta)
        val inactiveBorder = Color.parseColor("#E8E0D5")
        val inactiveRadioColor = Color.parseColor("#BDBDBD")

        val strokeActivePx = (1.5 * resources.displayMetrics.density).toInt()
        val strokeInactivePx = (1 * resources.displayMetrics.density).toInt()

        val roleCardsMap = mapOf(
            Role.FARMER to Pair(cardFarmer, ivRadioFarmer),
            Role.OFFICE_ASSISTANT to Pair(cardOfficeAssistant, ivRadioOfficeAssistant),
            Role.OFFICE_ATTENDER to Pair(cardOfficeAttender, ivRadioOfficeAttender),
            Role.VETERINARIAN to Pair(cardVeterinarian, ivRadioVeterinarian),
            Role.EXTENSION_AGENT to Pair(cardExtensionAgent, ivRadioExtensionAgent),
            Role.SENIOR_OFFICER to Pair(cardSeniorOfficer, ivRadioSeniorOfficer),
            Role.CAMP_INCHARGE to Pair(cardCampIncharge, ivRadioCampIncharge)
        )

        roleCardsMap.forEach { (cardRole, pair) ->
            val cardView = pair.first
            val radioIcon = pair.second

            if (cardRole == role) {
                cardView.strokeColor = terracottaColor
                cardView.strokeWidth = strokeActivePx
                radioIcon.setImageResource(R.drawable.ic_radio_checked)
                ImageViewCompat.setImageTintList(radioIcon, ColorStateList.valueOf(terracottaColor))
            } else {
                cardView.strokeColor = inactiveBorder
                cardView.strokeWidth = strokeInactivePx
                radioIcon.setImageResource(R.drawable.ic_radio_unchecked)
                ImageViewCompat.setImageTintList(radioIcon, ColorStateList.valueOf(inactiveRadioColor))
            }
        }

        if (role == Role.VETERINARIAN) {
            layoutVetTypeSection.visibility = View.VISIBLE
        } else {
            layoutVetTypeSection.visibility = View.GONE
        }
    }

    private fun selectVetType(type: String) {
        selectedVetType = type
        val terracottaColor = ContextCompat.getColor(this, R.color.terracotta)
        val inactiveBorder = Color.parseColor("#E8E0D5")
        val brownColor = Color.parseColor("#795548")
        val inactiveRadioColor = Color.parseColor("#BDBDBD")

        val strokeActivePx = (1.5 * resources.displayMetrics.density).toInt()
        val strokeInactivePx = (1 * resources.displayMetrics.density).toInt()

        if (type == "CONTRACT") {
            cardVetContract.strokeColor = terracottaColor
            cardVetContract.strokeWidth = strokeActivePx
            ivRadioContract.setImageResource(R.drawable.ic_radio_checked)
            ImageViewCompat.setImageTintList(ivRadioContract, ColorStateList.valueOf(terracottaColor))
            tvLabelContract.setTextColor(terracottaColor)
            tvLabelContract.setTypeface(null, Typeface.BOLD)

            cardVetPermanent.strokeColor = inactiveBorder
            cardVetPermanent.strokeWidth = strokeInactivePx
            ivRadioPermanent.setImageResource(R.drawable.ic_radio_unchecked)
            ImageViewCompat.setImageTintList(ivRadioPermanent, ColorStateList.valueOf(inactiveRadioColor))
            tvLabelPermanent.setTextColor(brownColor)
            tvLabelPermanent.setTypeface(null, Typeface.NORMAL)
        } else {
            cardVetPermanent.strokeColor = terracottaColor
            cardVetPermanent.strokeWidth = strokeActivePx
            ivRadioPermanent.setImageResource(R.drawable.ic_radio_checked)
            ImageViewCompat.setImageTintList(ivRadioPermanent, ColorStateList.valueOf(terracottaColor))
            tvLabelPermanent.setTextColor(terracottaColor)
            tvLabelPermanent.setTypeface(null, Typeface.BOLD)

            cardVetContract.strokeColor = inactiveBorder
            cardVetContract.strokeWidth = strokeInactivePx
            ivRadioContract.setImageResource(R.drawable.ic_radio_unchecked)
            ImageViewCompat.setImageTintList(ivRadioContract, ColorStateList.valueOf(inactiveRadioColor))
            tvLabelContract.setTextColor(brownColor)
            tvLabelContract.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun setupFooterText() {
        val fullText = if (isLoginTab) "Don't have an account? Sign Up" else "Already have an account? Log in"
        val clickablePart = if (isLoginTab) "Sign Up" else "Log in"

        val spannable = SpannableString(fullText)
        val startIndex = fullText.indexOf(clickablePart)
        if (startIndex != -1) {
            val endIndex = startIndex + clickablePart.length
            val blueColor = ContextCompat.getColor(this, R.color.blue)

            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    selectTab(!isLoginTab)
                }

                override fun updateDrawState(ds: TextPaint) {
                    super.updateDrawState(ds)
                    ds.color = blueColor
                    ds.isUnderlineText = false
                }
            }

            spannable.setSpan(
                clickableSpan,
                startIndex,
                endIndex,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        tvFooter.text = spannable
        tvFooter.movementMethod = LinkMovementMethod.getInstance()
        tvFooter.highlightColor = Color.TRANSPARENT
    }
}
