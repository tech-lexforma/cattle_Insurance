package com.example.cattleinsurance.ui

import android.Manifest
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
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
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.MpcsModel
import com.example.cattleinsurance.model.RegisterRequest
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.StaffRegisterRequest
import com.example.cattleinsurance.model.VillageModel
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.RoleConstants
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.viewmodel.SignUpViewModel
import com.google.android.material.card.MaterialCardView

class SignUpActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var ivAvatar: ImageView
    private lateinit var btnCameraBadge: MaterialCardView

    private lateinit var cardVillage: MaterialCardView
    private lateinit var cardCooperative: MaterialCardView
    private lateinit var tvCooperativeLabel: TextView

    private lateinit var tvCreateAccountTitle: TextView
    private lateinit var tvRegisterSubtitle: TextView
    private lateinit var etFullName: EditText
    private lateinit var etMobileNumber: EditText
    private lateinit var etCooperative: EditText
    private lateinit var etVillage: EditText
    private lateinit var etAddress: EditText
    private lateinit var etPin: EditText
    private lateinit var ivPinVisibility: ImageView
    private lateinit var cardTerms: MaterialCardView
    private lateinit var ivCheckbox: ImageView
    private lateinit var btnCreateAccount: Button
    private lateinit var tvFooter: TextView

    private lateinit var layoutRoleExtraId: LinearLayout
    private lateinit var tvExtraIdLabel: TextView
    private lateinit var etRoleExtraId: EditText

    private var isPinVisible: Boolean = false
    private var isTermsAgreed: Boolean = false

    private val signUpViewModel: SignUpViewModel by viewModels()

    private var selectedVillage: VillageModel? = null
    private var selectedMpcs: MpcsModel? = null

    private var villagesList = listOf<VillageModel>()
    private var mpcsList = listOf<MpcsModel>()

    private var selectedBitmap: Bitmap? = null
    private var selectedUri: Uri? = null

    private val pickGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
            selectedBitmap = null
            ivAvatar.setImageURI(uri)
            ivAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        if (bitmap != null) {
            selectedBitmap = bitmap
            selectedUri = null
            ivAvatar.setImageBitmap(bitmap)
            ivAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            takePictureLauncher.launch(null)
        } else {
            Toast.makeText(this, "Camera permission is required to capture photo", Toast.LENGTH_SHORT).show()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_up)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val navBarInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val params = v.layoutParams as ViewGroup.MarginLayoutParams
            params.bottomMargin = navBarInsets.bottom
            v.layoutParams = params
            insets
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToLogin()
            }
        })

        initializeViews()
        setupRoleUi()
        observeViewModel()
        setupFooterText()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        btnBack.setOnClickListener { navigateToLogin() }

        ivAvatar = findViewById(R.id.ivAvatar)
        btnCameraBadge = findViewById(R.id.btnCameraBadge)

        tvCreateAccountTitle = findViewById(R.id.tvCreateAccountTitle)
        tvRegisterSubtitle = findViewById(R.id.tvRegisterSubtitle)
        etFullName = findViewById(R.id.etFullName)
        etMobileNumber = findViewById(R.id.etMobileNumber)
        tvCooperativeLabel = findViewById(R.id.tvCooperativeLabel)
        cardCooperative = findViewById(R.id.cardCooperative)
        etCooperative = findViewById(R.id.etCooperative)
        cardVillage = findViewById(R.id.cardVillage)
        etVillage = findViewById(R.id.etVillage)
        etAddress = findViewById(R.id.etAddress)
        etPin = findViewById(R.id.etPin)
        ivPinVisibility = findViewById(R.id.ivPinVisibility)
        cardTerms = findViewById(R.id.cardTerms)
        ivCheckbox = findViewById(R.id.ivCheckbox)
        btnCreateAccount = findViewById(R.id.btnCreateAccount)
        tvFooter = findViewById(R.id.tvFooter)

        layoutRoleExtraId = findViewById(R.id.layoutRoleExtraId)
        tvExtraIdLabel = findViewById(R.id.tvExtraIdLabel)
        etRoleExtraId = findViewById(R.id.etRoleExtraId)

        val openImageSourceListener = View.OnClickListener { showImageSourceDialog() }
        ivAvatar.setOnClickListener(openImageSourceListener)
        btnCameraBadge.setOnClickListener(openImageSourceListener)

        val openVillagePickerListener = View.OnClickListener { showVillagePickerDialog() }
        cardVillage.setOnClickListener(openVillagePickerListener)
        etVillage.setOnClickListener(openVillagePickerListener)

        val openCooperativePickerListener = View.OnClickListener { showCooperativePickerDialog() }
        cardCooperative.setOnClickListener(openCooperativePickerListener)
        etCooperative.setOnClickListener(openCooperativePickerListener)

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

        val toggleCheckbox = View.OnClickListener {
            isTermsAgreed = !isTermsAgreed
            ivCheckbox.setImageResource(if (isTermsAgreed) R.drawable.ic_checkbox_checked else R.drawable.ic_checkbox_unchecked)
        }
        cardTerms.setOnClickListener(toggleCheckbox)
        ivCheckbox.setOnClickListener(toggleCheckbox)

        btnCreateAccount.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val mobileNumber = etMobileNumber.text.toString().trim()
            val villageName = etVillage.text.toString().trim()
            val mpcsName = etCooperative.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val pin = etPin.text.toString().trim()
            val roleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
            val vetType = intent.getStringExtra("VET_TYPE") ?: "CONTRACT"

            if (fullName.isEmpty() || fullName.length < 2 || fullName.length > 150) {
                etFullName.error = "Please enter valid full name (2-150 characters)"
                etFullName.requestFocus()
                return@setOnClickListener
            }
            if (mobileNumber.length != 10 || !mobileNumber.matches(Regex("^[6-9]\\d{9}$"))) {
                etMobileNumber.error = "Please enter valid 10-digit mobile number beginning with 6, 7, 8 or 9"
                etMobileNumber.requestFocus()
                return@setOnClickListener
            }
            if (villageName.isEmpty()) {
                Toast.makeText(this, "Please select village", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isSeniorOfficer = RoleConstants.isSeniorOfficer(roleStr)

            if (!isSeniorOfficer && cardCooperative.visibility == View.VISIBLE && mpcsName.isEmpty()) {
                Toast.makeText(this, "Please select MPCS", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (address.isEmpty() || address.length > 1000) {
                etAddress.error = "Please enter valid address (up to 1000 characters)"
                etAddress.requestFocus()
                return@setOnClickListener
            }
            if (pin.isEmpty() || pin.length < 4 || pin.length > 6 || !pin.all { it.isDigit() }) {
                etPin.error = "Please enter 4-6 digit numeric PIN"
                etPin.requestFocus()
                return@setOnClickListener
            }
            if (!isTermsAgreed) {
                Toast.makeText(this, "Please agree to terms and conditions", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val village = selectedVillage
                ?: villagesList.find { it.name.equals(villageName, ignoreCase = true) }
                ?: villagesList.firstOrNull()

            val mpcs = selectedMpcs
                ?: mpcsList.find { it.name.equals(mpcsName, ignoreCase = true) && (village == null || it.village_id == village.id) }
                ?: mpcsList.find { it.village_id == village?.id }

            val vId = village?.id ?: 2L
            val mId: Long? = if (isSeniorOfficer) null else mpcs?.id
            if (!isSeniorOfficer && (mpcs == null || mpcs.village_id != vId)) {
                selectedMpcs = null
                etCooperative.setText("")
                Toast.makeText(this, "Select an MPCS that belongs to the selected village", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val isStaffRole = RoleConstants.isVeterinarian(roleStr) ||
                    RoleConstants.isExtendedAgent(roleStr) ||
                    RoleConstants.isCampIncharge(roleStr) ||
                    RoleConstants.isSeniorOfficer(roleStr) ||
                    RoleConstants.isOfficeAttender(roleStr)

            if (isStaffRole) {
                val formattedVetType = if (RoleConstants.isVeterinarian(roleStr)) vetType.lowercase() else null
                val staffRoleId = when {
                    RoleConstants.isVeterinarian(roleStr) -> 3L
                    RoleConstants.isExtendedAgent(roleStr) -> 4L
                    RoleConstants.isCampIncharge(roleStr) -> 5L
                    RoleConstants.isSeniorOfficer(roleStr) -> 6L
                    RoleConstants.isOfficeAttender(roleStr) -> 7L
                    else -> error("Unsupported staff role: $roleStr")
                }

                val staffReq = StaffRegisterRequest(
                    role_id = staffRoleId,
                    full_name = fullName,
                    phone = mobileNumber,
                    pin = pin,
                    village_id = vId,
                    mpcs_id = mId,
                    address = address,
                    consent_given = isTermsAgreed,
                    lang_code = "en",
                    veterinarian_type = formattedVetType
                )

                signUpViewModel.registerStaff(
                    context = this,
                    request = staffReq,
                    roleStr = roleStr,
                    bitmap = selectedBitmap,
                    uri = selectedUri
                )
            } else {
                val roleId = when (roleStr) {
                    "OFFICE_ASSISTANT", "ASSIGNER" -> 2L
                    else -> 1L // FARMER
                }

                val roleNameForReq = if (roleStr == "OFFICE_ASSISTANT" || roleStr == "ASSIGNER") "OFFICE_ASSISTANT" else "FARMER"

                val registerReq = RegisterRequest(
                    full_name = fullName,
                    phone = mobileNumber,
                    pin = pin,
                    role_id = roleId,
                    role = roleNameForReq,
                    role_name = roleNameForReq,
                    village_id = vId,
                    mpcs_id = mId,
                    address = address,
                    consent_given = isTermsAgreed,
                    lang_code = "en"
                )

                signUpViewModel.registerWithImage(
                    context = this,
                    request = registerReq,
                    bitmap = selectedBitmap,
                    uri = selectedUri,
                    roleStr = roleStr
                )
            }
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Choose from Gallery", "Capture Photo")
        AlertDialog.Builder(this)
            .setTitle("Select Profile Photo")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> pickGalleryLauncher.launch("image/*")
                    1 -> openCamera()
                }
            }
            .show()
    }

    private fun observeViewModel() {
        signUpViewModel.villages.observe(this) { list ->
            villagesList = list
        }

        signUpViewModel.mpcsList.observe(this) { list ->
            mpcsList = list
        }

        signUpViewModel.staffRegisterResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    btnCreateAccount.isEnabled = false
                }
                is Resource.Success -> {
                    btnCreateAccount.isEnabled = true
                    val fullName = etFullName.text.toString().trim()
                    val mobileNumber = etMobileNumber.text.toString().trim()
                    val villageName = etVillage.text.toString().trim()
                    val mpcsName = etCooperative.text.toString().trim()
                    val roleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
                    val vetType = intent.getStringExtra("VET_TYPE") ?: "CONTRACT"

                    val responseObj = resource.data
                    val resUser = responseObj.user
                    val userCode = resUser?.userCode ?: resUser?.id ?: "BLC-004-SYS-000000"
                    val isActive = resUser?.isActive ?: false

                    val intent = Intent(this, SignUpSuccessActivity::class.java).apply {
                        putExtra("FULL_NAME", resUser?.fullName ?: fullName)
                        putExtra("MOBILE_NUMBER", resUser?.phone ?: mobileNumber)
                        putExtra("VILLAGE", resUser?.village?.name ?: villageName)
                        putExtra("MPCS", resUser?.mpcs?.name ?: mpcsName)
                        putExtra("FARMER_ID", userCode)
                        putExtra("SELECTED_ROLE", roleStr)
                        putExtra("VET_TYPE", resUser?.veterinarianType ?: vetType)
                        putExtra("IS_ACTIVE", isActive)
                    }
                    startActivity(intent)
                    finishAffinity()
                }
                is Resource.Error -> {
                    btnCreateAccount.isEnabled = true
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show()
                }
            }
        }

        signUpViewModel.registerResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    btnCreateAccount.isEnabled = false
                }
                is Resource.Success -> {
                    btnCreateAccount.isEnabled = true
                    val fullName = etFullName.text.toString().trim()
                    val mobileNumber = etMobileNumber.text.toString().trim()
                    val villageName = etVillage.text.toString().trim()
                    val mpcsName = etCooperative.text.toString().trim()
                    val roleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"

                    val responseObj = resource.data
                    val resUser = responseObj.user
                    val userUuid = resUser?.id
                    val userCode = resUser?.userCode ?: "ANK-007-FRM-K8P4X2"
                    val token = responseObj.getValidAccessToken()

                    SessionManager(this).setLoggedIn(
                        isLoggedIn = true,
                        phone = mobileNumber,
                        role = roleStr,
                        userId = userUuid,
                        farmerId = userCode,
                        fullName = fullName,
                        accessToken = token
                    )

                    val intent = Intent(this, SignUpSuccessActivity::class.java).apply {
                        putExtra("FULL_NAME", fullName)
                        putExtra("MOBILE_NUMBER", mobileNumber)
                        putExtra("VILLAGE", villageName)
                        putExtra("MPCS", mpcsName)
                        putExtra("FARMER_ID", userCode)
                        putExtra("SELECTED_ROLE", roleStr)
                        putExtra("IS_ACTIVE", true)
                    }
                    startActivity(intent)
                    finishAffinity()
                }
                is Resource.Error -> {
                    btnCreateAccount.isEnabled = true
                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupRoleUi() {
        val selectedRoleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
        layoutRoleExtraId.visibility = View.GONE
        tvCooperativeLabel.visibility = View.VISIBLE
        cardCooperative.visibility = View.VISIBLE

        if (RoleConstants.isSeniorOfficer(selectedRoleStr)) {
            tvCreateAccountTitle.text = "Create Senior Officer Account"
            tvRegisterSubtitle.text = "Register as Senior Officer"
            etFullName.hint = "Enter Senior Officer Full Name"
            etAddress.hint = "Enter Office / Zone Address"
            tvCooperativeLabel.visibility = View.GONE
            cardCooperative.visibility = View.GONE
        } else if (RoleConstants.isVeterinarian(selectedRoleStr)) {
            val vetType = intent.getStringExtra("VET_TYPE") ?: "CONTRACT"
            if (vetType.equals("PERMANENT", true)) {
                tvCreateAccountTitle.text = "Create Permanent Veterinarian Account"
                tvRegisterSubtitle.text = "Register to manage animal health & treatment records as Permanent Veterinarian"
                etFullName.hint = "Enter Permanent Veterinarian Full Name"
                etAddress.hint = "Enter Clinic / Home Address"
            } else {
                tvCreateAccountTitle.text = "Create Contract Veterinarian Account"
                tvRegisterSubtitle.text = "Register to manage animal health & treatment records as Contract Veterinarian"
                etFullName.hint = "Enter Contract Veterinarian Full Name"
                etAddress.hint = "Enter Clinic / Home Address"
            }
        } else if (RoleConstants.isExtendedAgent(selectedRoleStr)) {
            tvCreateAccountTitle.setText(R.string.createExtensionAgentAccount)
            tvRegisterSubtitle.setText(R.string.registerExtensionAgent)
            etFullName.setHint(R.string.enterExtensionAgentFullName)
            etAddress.setHint(R.string.enterExtensionAgentAddress)
        } else if (RoleConstants.isCampIncharge(selectedRoleStr)) {
            tvCreateAccountTitle.text = "Create Camp Incharge Account"
            tvRegisterSubtitle.text = "Register as Camp Incharge"
            etFullName.hint = "Enter Camp Incharge Full Name"
            etAddress.hint = "Enter Camp Office Address"
        } else if (RoleConstants.isAssigner(selectedRoleStr)) {
            tvCreateAccountTitle.setText(R.string.createAssignerAccount)
            tvRegisterSubtitle.setText(R.string.registerAssigner)
            etFullName.setHint(R.string.enterAssignerFullName)
            etAddress.setHint(R.string.enterAssignerOfficeAddress)
        } else if (RoleConstants.isOfficeAttender(selectedRoleStr)) {
            tvCreateAccountTitle.text = "Create Office Attender Account"
            tvRegisterSubtitle.text = "Register to create service requests for farmers"
            etFullName.hint = "Enter Office Attender Full Name"
            etAddress.hint = "Enter Office Address"
        } else {
            // FARMER
            tvCreateAccountTitle.setText(R.string.createFarmerAccount)
            tvRegisterSubtitle.setText(R.string.registerFarmCattle)
            etFullName.setHint(R.string.enterFarmerFullName)
            etAddress.setHint(R.string.enterFarmHomeAddress)
        }
    }

    private fun showCustomDropdownDialog(options: Array<String>, onOptionSelected: (Int) -> Unit) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val dialogView = layoutInflater.inflate(R.layout.dialog_custom_dropdown, null)
        val optionsContainer = dialogView.findViewById<LinearLayout>(R.id.layoutOptionsContainer)

        options.forEachIndexed { index, option ->
            val itemView = layoutInflater.inflate(R.layout.item_dropdown_option, optionsContainer, false) as TextView
            itemView.text = option
            itemView.setOnClickListener {
                onOptionSelected(index)
                dialog.dismiss()
            }
            optionsContainer.addView(itemView)
        }

        dialog.setContentView(dialogView)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        dialog.show()
    }

    private fun showVillagePickerDialog() {
        if (villagesList.isEmpty()) {
            Toast.makeText(this, "Loading villages...", Toast.LENGTH_SHORT).show()
            return
        }
        val villageNames = villagesList.map { it.name }.toTypedArray()

        showCustomDropdownDialog(villageNames) { index ->
            val village = villagesList[index]
            val previousVillageId = selectedVillage?.id
            selectedVillage = village
            etVillage.setText(village.name)

            if (previousVillageId != village.id) {
                selectedMpcs = null
                etCooperative.setText("")
            }
        }
    }

    private fun showCooperativePickerDialog() {
        val roleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
        if (RoleConstants.isSeniorOfficer(roleStr)) {
            return
        }

        if (selectedVillage == null) {
            Toast.makeText(this, "Please select village first", Toast.LENGTH_SHORT).show()
            return
        }

        // An account must belong to the exact village/MPCS pair.  Do not
        // display a fallback MPCS from a different village: Supabase
        // rightfully rejects that combination during registration.
        val displayMpcsList = mpcsList.filter { it.village_id == selectedVillage?.id }

        if (displayMpcsList.isEmpty()) {
            Toast.makeText(this, "No MPCS available for selected village", Toast.LENGTH_SHORT).show()
            return
        }

        val mpcsNames = displayMpcsList.map { it.name }.toTypedArray()

        showCustomDropdownDialog(mpcsNames) { index ->
            val mpcs = displayMpcsList[index]
            selectedMpcs = mpcs
            etCooperative.setText(mpcs.name)
        }
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            takePictureLauncher.launch(null)
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun setupFooterText() {
        val fullText = getString(R.string.alreadyHaveAccountLogin)
        val clickablePart = getString(R.string.login)
        val spannable = SpannableString(fullText)
        val startIndex = fullText.indexOf(clickablePart)

        if (startIndex != -1) {
            val endIndex = startIndex + clickablePart.length
            val blueColor = ContextCompat.getColor(this, R.color.blue)

            val clickableSpan = object : ClickableSpan() {
                override fun onClick(widget: View) {
                    navigateToLogin()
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

    private fun navigateToLogin() {
        val selectedRoleStr = intent.getStringExtra("SELECTED_ROLE") ?: "FARMER"
        val vetType = intent.getStringExtra("VET_TYPE") ?: "CONTRACT"
        val intent = Intent(this, LoginActivity::class.java).apply {
            putExtra("SELECTED_ROLE", selectedRoleStr)
            putExtra("VET_TYPE", vetType)
        }
        startActivity(intent)
        finish()
    }
}
