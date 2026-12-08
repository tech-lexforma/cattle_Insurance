package com.example.cattleinsurance.ui

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.HideReturnsTransformationMethod
import android.text.method.LinkMovementMethod
import android.text.method.PasswordTransformationMethod
import android.text.style.ClickableSpan
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.ui.assigner.AssignerDashboardActivity
import com.example.cattleinsurance.ui.extendedagent.ExtendedAgentDashboardActivity
import com.example.cattleinsurance.ui.farmer.HomeActivity
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.RoleConstants
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.viewmodel.LoginViewModel
import com.google.android.material.card.MaterialCardView

class LoginActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var tvSelectedRole: TextView
    private lateinit var tvChange: TextView
    private lateinit var etMobileNumber: EditText
    private lateinit var etPin: EditText
    private lateinit var ivPinVisibility: ImageView
    private lateinit var tvForgotPin: TextView
    private lateinit var btnLogin: Button
    private lateinit var tvFooter: TextView

    private val loginViewModel: LoginViewModel by viewModels()

    private var isPinVisible: Boolean = false

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val params = v.layoutParams as ViewGroup.MarginLayoutParams
            params.bottomMargin = navBarInsets.bottom
            v.layoutParams = params
            insets
        }

        initializeViews()
        setupSelectedRole()
        setupFooterText()
        observeLoginResult()

        val prefilledMobile = intent.getStringExtra("MOBILE_NUMBER")
        if (!prefilledMobile.isNullOrBlank()) {
            etMobileNumber.setText(prefilledMobile)
            etPin.requestFocus()
        }
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSelectedRole = findViewById(R.id.tvSelectedRole)
        tvChange = findViewById(R.id.tvChange)
        etMobileNumber = findViewById(R.id.etMobileNumber)
        etPin = findViewById(R.id.etPin)
        ivPinVisibility = findViewById(R.id.ivPinVisibility)
        tvForgotPin = findViewById(R.id.tvForgotPin)
        btnLogin = findViewById(R.id.btnLogin)
        tvFooter = findViewById(R.id.tvFooter)

        btnBack.setOnClickListener { finish() }
        tvChange.setOnClickListener {
            val intent = Intent(this, RoleSelectionActivity::class.java)
            startActivity(intent)
            finish()
        }

        ivPinVisibility.setOnClickListener {
            isPinVisible = !isPinVisible
            if (isPinVisible) {
                etPin.transformationMethod = HideReturnsTransformationMethod.getInstance()
                ivPinVisibility.setImageResource(R.drawable.ic_eye_invisible)
            } else {
                etPin.transformationMethod = PasswordTransformationMethod.getInstance()
                ivPinVisibility.setImageResource(R.drawable.ic_eye_visible)
            }
            etPin.setSelection(etPin.text.length)
        }

        btnLogin.setOnClickListener {
            val phone = etMobileNumber.text.toString().trim()
            val pin = etPin.text.toString().trim()
            val selectedRoleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"

            if (phone.length != 10 || !phone.matches(Regex("^[6-9]\\d{9}$"))) {
                etMobileNumber.error = "Please enter valid 10-digit mobile number beginning with 6, 7, 8 or 9"
                etMobileNumber.requestFocus()
                return@setOnClickListener
            }

            if (pin.isEmpty() || pin.length < 4 || pin.length > 6 || !pin.all { it.isDigit() }) {
                etPin.error = "Please enter 4-6 digit numeric PIN"
                etPin.requestFocus()
                return@setOnClickListener
            }

            val isStaffRole = RoleConstants.isVeterinarian(selectedRoleStr) ||
                    RoleConstants.isExtendedAgent(selectedRoleStr) ||
                    RoleConstants.isCampIncharge(selectedRoleStr) ||
                    RoleConstants.isSeniorOfficer(selectedRoleStr)

            if (isStaffRole) {
                loginViewModel.loginStaff(phone, pin, selectedRoleStr)
            } else {
                loginViewModel.login(phone, pin, selectedRoleStr)
            }
        }
    }

    private fun observeLoginResult() {
        loginViewModel.staffLoginResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    btnLogin.isEnabled = false
                }
                is Resource.Success -> {
                    btnLogin.isEnabled = true
                    val selectedRoleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
                    val response = resource.data

                    SessionManager(this).saveStaffSession(response, selectedRoleStr)

                    val intent = Intent(this, SplashScreen::class.java)
                    startActivity(intent)
                    finishAffinity()
                }
                is Resource.Error -> {
                    btnLogin.isEnabled = true
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        loginViewModel.loginResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    btnLogin.isEnabled = false
                }
                is Resource.Success -> {
                    btnLogin.isEnabled = true
                    val phone = etMobileNumber.text.toString().trim()
                    val selectedRoleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
                    val responseObj = resource.data
                    val user = responseObj.user ?: responseObj.data?.user
                    val userId = user?.id
                    val farmerCode = user?.code ?: user?.userCode ?: user?.farmerCode
                    val fullName = user?.fullName
                    val token = responseObj.getValidAccessToken()

                    SessionManager(this).setLoggedIn(
                        isLoggedIn = true,
                        phone = phone,
                        role = selectedRoleStr,
                        userId = userId,
                        farmerId = farmerCode,
                        fullName = fullName,
                        accessToken = token,
                        expiresAt = responseObj.expiresAt,
                        tokenType = responseObj.tokenType
                    )
                    val intent = Intent(this, SplashScreen::class.java)
                    startActivity(intent)
                    finishAffinity()
                }
                is Resource.Error -> {
                    btnLogin.isEnabled = true
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupSelectedRole() {
        val selectedRoleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
        val vetType = intent.getStringExtra("VET_TYPE") ?: "CONTRACT"
        if (RoleConstants.isVeterinarian(selectedRoleStr)) {
            val typeLabel = if (vetType.equals("PERMANENT", true)) "Permanent" else "Contract"
            tvSelectedRole.text = "Veterinarian ($typeLabel)"
        } else {
            val roleResId = when {
                RoleConstants.isAssigner(selectedRoleStr) -> R.string.assigner
                RoleConstants.isOfficeAttender(selectedRoleStr) -> R.string.officeAttender
                RoleConstants.isExtendedAgent(selectedRoleStr) -> R.string.extensionAgent
                RoleConstants.isSeniorOfficer(selectedRoleStr) -> R.string.seniorOfficer
                RoleConstants.isCampIncharge(selectedRoleStr) -> R.string.campIncharge
                else -> R.string.farmer
            }
            tvSelectedRole.setText(roleResId)
        }
    }

    private fun setupFooterText() {
        val fullText = getString(R.string.dontHaveAccountSignUp)
        val clickablePart = getString(R.string.signUp)
        val spannable = SpannableString(fullText)
        val startIndex = fullText.indexOf(clickablePart)

        if (startIndex != -1) {
            val endIndex = startIndex + clickablePart.length
            val blueColor = ContextCompat.getColor(this, R.color.blue)

            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    val selectedRoleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
                    val vetType = intent.getStringExtra("VET_TYPE") ?: "CONTRACT"
                    val intent = Intent(this@LoginActivity, SignUpActivity::class.java).apply {
                        putExtra("SELECTED_ROLE", selectedRoleStr)
                        putExtra("VET_TYPE", vetType)
                    }
                    startActivity(intent)
                    finish()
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
