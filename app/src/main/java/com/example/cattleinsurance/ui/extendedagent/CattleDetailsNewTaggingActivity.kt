package com.example.cattleinsurance.ui.extendedagent

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.LocationHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CattleDetailsNewTaggingActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var spAnimalType: AutoCompleteTextView
    private lateinit var spSex: AutoCompleteTextView
    private lateinit var spBreed: AutoCompleteTextView
    private lateinit var etAgeYears: EditText
    private lateinit var etAgeMonths: EditText
    private lateinit var etCoatColor: EditText
    private lateinit var etIdentifyingMarks: EditText

    private lateinit var etEarTagNumber: EditText
    private lateinit var btnScanTag: MaterialButton
    private lateinit var tvConfirmedTag: TextView
    private lateinit var tvTagStatus: TextView

    private lateinit var etTaggingDate: EditText
    private lateinit var etTaggingTime: EditText
    private lateinit var etTaggingLocation: TextView
    private lateinit var etGpsCoordinates: TextView
    private lateinit var tvEditTaggingLocation: TextView
    private lateinit var tvBankAccountVerified: TextView
    private lateinit var tvBankAccountDetail: TextView

    private lateinit var cardPhotoFront: MaterialCardView
    private lateinit var cardPhotoRear: MaterialCardView
    private lateinit var cardPhotoLeft: MaterialCardView
    private lateinit var cardPhotoRight: MaterialCardView
    private lateinit var cardPhotoTag: MaterialCardView
    private lateinit var cardPhotoOwner: MaterialCardView

    private lateinit var tvPhotoFrontStatus: TextView
    private lateinit var tvPhotoRearStatus: TextView
    private lateinit var tvPhotoLeftStatus: TextView
    private lateinit var tvPhotoRightStatus: TextView
    private lateinit var tvPhotoTagStatus: TextView
    private lateinit var tvPhotoOwnerStatus: TextView

    // Preview views inside photo cards
    private lateinit var layoutPhotoFrontPlaceholder: View
    private lateinit var ivPhotoFrontPreview: ImageView
    private lateinit var ivPhotoFrontCheck: View
    private lateinit var tvPhotoFrontLabelOverlay: View

    private lateinit var layoutPhotoRearPlaceholder: View
    private lateinit var ivPhotoRearPreview: ImageView
    private lateinit var ivPhotoRearCheck: View
    private lateinit var tvPhotoRearLabelOverlay: View

    private lateinit var layoutPhotoLeftPlaceholder: View
    private lateinit var ivPhotoLeftPreview: ImageView
    private lateinit var ivPhotoLeftCheck: View
    private lateinit var tvPhotoLeftLabelOverlay: View

    private lateinit var layoutPhotoRightPlaceholder: View
    private lateinit var ivPhotoRightPreview: ImageView
    private lateinit var ivPhotoRightCheck: View
    private lateinit var tvPhotoRightLabelOverlay: View

    private lateinit var layoutPhotoTagPlaceholder: View
    private lateinit var ivPhotoTagPreview: ImageView
    private lateinit var ivPhotoTagCheck: View
    private lateinit var tvPhotoTagLabelOverlay: View

    private lateinit var layoutPhotoOwnerPlaceholder: View
    private lateinit var ivPhotoOwnerPreview: ImageView
    private lateinit var ivPhotoOwnerCheck: View
    private lateinit var tvPhotoOwnerLabelOverlay: View

    private lateinit var btnContinueToTag: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    private var activePhotoSlot: String = ""
    private var activeCameraUri: Uri? = null

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
            if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
            ) {
                detectGpsLocation()
            } else {
                showGpsUnavailable("Location permission is required — tap to retry")
            }
        }

    private val scanEarTagLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val scannedCode = result.data?.getStringExtra("SCANNED_VALUE")
            if (!scannedCode.isNullOrBlank()) {
                val cleanedTag = scannedCode.uppercase().trim()
                etEarTagNumber.setText(cleanedTag)
                updateTagCandidateUi(cleanedTag)
                draft.earTagNumber = cleanedTag
                saveDraftFromInputs()
                Toast.makeText(this, "Ear Tag Scanned: $cleanedTag ✓", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val captureCameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && activeCameraUri != null) {
            val uriString = activeCameraUri.toString()
            when (activePhotoSlot) {
                "FRONT" -> {
                    draft.photoCowFrontCaptured = true
                    draft.photoCowFrontUri = uriString
                    Toast.makeText(this, "Cow Front Photo Captured ✓", Toast.LENGTH_SHORT).show()
                }
                "REAR" -> {
                    draft.photoCowRearCaptured = true
                    draft.photoCowRearUri = uriString
                    Toast.makeText(this, "Cow Rear Photo Captured ✓", Toast.LENGTH_SHORT).show()
                }
                "LEFT" -> {
                    draft.photoCowLeftCaptured = true
                    draft.photoCowLeftUri = uriString
                    Toast.makeText(this, "Cow Left Photo Captured ✓", Toast.LENGTH_SHORT).show()
                }
                "RIGHT" -> {
                    draft.photoCowRightCaptured = true
                    draft.photoCowRightUri = uriString
                    Toast.makeText(this, "Cow Right Photo Captured ✓", Toast.LENGTH_SHORT).show()
                }
                "TAG" -> {
                    draft.photoTagCloseupCaptured = true
                    draft.photoTagCloseupUri = uriString
                    Toast.makeText(this, "Tag Close-up Photo Captured ✓", Toast.LENGTH_SHORT).show()
                }
                "OWNER" -> {
                    draft.photoWithOwnerCaptured = true
                    draft.photoWithOwnerUri = uriString
                    Toast.makeText(this, "With Owner Photo Captured ✓", Toast.LENGTH_SHORT).show()
                }
            }
            saveDraftFromInputs()
            updatePhotoStatusViews()
            uploadCapturedEnrollmentPhoto(activePhotoSlot, activeCameraUri!!)
        }
    }

    /** Stores evidence against the live workflow case so it is available to the
     * farmer, reviewers and a different device after sign-out. */
    private fun uploadCapturedEnrollmentPhoto(slot: String, uri: Uri) {
        if (draft.taskId.isBlank()) return
        lifecycleScope.launch {
            val uploaded = withContext(Dispatchers.IO) {
                runCatching {
                    val file = java.io.File(cacheDir, "enrollment_${slot.lowercase()}_${draft.taskId}_${System.currentTimeMillis()}.jpg")
                    contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use(input::copyTo)
                    } ?: return@runCatching false
                    val part = MultipartBody.Part.createFormData(
                        "evidence_file",
                        file.name,
                        file.asRequestBody("image/jpeg".toMediaTypeOrNull())
                    )
                    val result = ServiceLocator.getWorkflowRepository().uploadEvidence(
                        draft.taskId.toRequestBody("text/plain".toMediaTypeOrNull()),
                        part
                    )
                    file.delete()
                    result is Resource.Success
                }.getOrDefault(false)
            }
            if (!uploaded) {
                Toast.makeText(this@CattleDetailsNewTaggingActivity, "Photo was saved on this device, but could not be uploaded. Retake it when connected.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted && activePhotoSlot.isNotBlank()) {
            performCameraLaunch(activePhotoSlot)
        } else {
            Toast.makeText(this, "Camera permission is required to capture photos", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchCameraForSlot(slot: String) {
        activePhotoSlot = slot
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            performCameraLaunch(slot)
        } else {
            cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    private fun performCameraLaunch(slot: String) {
        val file = java.io.File(filesDir, "cow_${slot.lowercase()}_${draft.taskId}_${System.currentTimeMillis()}.jpg")
        val uri = androidx.core.content.FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        activeCameraUri = uri
        captureCameraLauncher.launch(uri)
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cattle_details_new_tagging)

        sessionManager = SessionManager(this)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)

        val taskId = intent.getStringExtra("TASK_ID")
        if (taskId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Task ID missing. Please select a valid task from your queue."
            )
            return
        }
        loadDraft(taskId)

        initializeViews()
        setupDropdowns()
        setupStepperUi()
        populateData()
        refreshLiveTaskContext()
        detectGpsLocation()
        setupListeners()
    }

    private fun loadDraft(taskId: String) {
        val json = sessionManager.getEnrollmentDraft(taskId)
        draft = if (!json.isNullOrEmpty()) {
            try {
                Gson().fromJson(json, FarmerEnrollmentDraft::class.java)
            } catch (e: Exception) {
                FarmerEnrollmentDraft(taskId = taskId)
            }
        } else {
            FarmerEnrollmentDraft(taskId = taskId)
        }
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerSubCode = findViewById(R.id.tvFarmerSubCode)
        tvTaskId = findViewById(R.id.tvTaskId)

        spAnimalType = findViewById(R.id.spAnimalType)
        spSex = findViewById(R.id.spSex)
        spBreed = findViewById(R.id.spBreed)
        etAgeYears = findViewById(R.id.etAgeYears)
        etAgeMonths = findViewById(R.id.etAgeMonths)
        etCoatColor = findViewById(R.id.etCoatColor)
        etIdentifyingMarks = findViewById(R.id.etIdentifyingMarks)

        etEarTagNumber = findViewById(R.id.etEarTagNumber)
        btnScanTag = findViewById(R.id.btnScanTag)
        tvConfirmedTag = findViewById(R.id.tvConfirmedTag)
        tvTagStatus = findViewById(R.id.tvTagStatus)

        etTaggingDate = findViewById(R.id.etTaggingDate)
        etTaggingTime = findViewById(R.id.etTaggingTime)
        etTaggingLocation = findViewById(R.id.etTaggingLocation)
        etGpsCoordinates = findViewById(R.id.etGpsCoordinates)
        tvEditTaggingLocation = findViewById(R.id.tvEditTaggingLocation)
        tvBankAccountVerified = findViewById(R.id.tvBankAccountVerified)
        tvBankAccountDetail = findViewById(R.id.tvBankAccountDetail)

        cardPhotoFront = findViewById(R.id.cardPhotoFront)
        cardPhotoRear = findViewById(R.id.cardPhotoRear)
        cardPhotoLeft = findViewById(R.id.cardPhotoLeft)
        cardPhotoRight = findViewById(R.id.cardPhotoRight)
        cardPhotoTag = findViewById(R.id.cardPhotoTag)
        cardPhotoOwner = findViewById(R.id.cardPhotoOwner)

        tvPhotoFrontStatus = findViewById(R.id.tvPhotoFrontStatus)
        tvPhotoRearStatus = findViewById(R.id.tvPhotoRearStatus)
        tvPhotoLeftStatus = findViewById(R.id.tvPhotoLeftStatus)
        tvPhotoRightStatus = findViewById(R.id.tvPhotoRightStatus)
        tvPhotoTagStatus = findViewById(R.id.tvPhotoTagStatus)
        tvPhotoOwnerStatus = findViewById(R.id.tvPhotoOwnerStatus)

        // Photo Preview Views
        layoutPhotoFrontPlaceholder = findViewById(R.id.layoutPhotoFrontPlaceholder)
        ivPhotoFrontPreview = findViewById(R.id.ivPhotoFrontPreview)
        ivPhotoFrontCheck = findViewById(R.id.ivPhotoFrontCheck)
        tvPhotoFrontLabelOverlay = findViewById(R.id.tvPhotoFrontLabelOverlay)

        layoutPhotoRearPlaceholder = findViewById(R.id.layoutPhotoRearPlaceholder)
        ivPhotoRearPreview = findViewById(R.id.ivPhotoRearPreview)
        ivPhotoRearCheck = findViewById(R.id.ivPhotoRearCheck)
        tvPhotoRearLabelOverlay = findViewById(R.id.tvPhotoRearLabelOverlay)

        layoutPhotoLeftPlaceholder = findViewById(R.id.layoutPhotoLeftPlaceholder)
        ivPhotoLeftPreview = findViewById(R.id.ivPhotoLeftPreview)
        ivPhotoLeftCheck = findViewById(R.id.ivPhotoLeftCheck)
        tvPhotoLeftLabelOverlay = findViewById(R.id.tvPhotoLeftLabelOverlay)

        layoutPhotoRightPlaceholder = findViewById(R.id.layoutPhotoRightPlaceholder)
        ivPhotoRightPreview = findViewById(R.id.ivPhotoRightPreview)
        ivPhotoRightCheck = findViewById(R.id.ivPhotoRightCheck)
        tvPhotoRightLabelOverlay = findViewById(R.id.tvPhotoRightLabelOverlay)

        layoutPhotoTagPlaceholder = findViewById(R.id.layoutPhotoTagPlaceholder)
        ivPhotoTagPreview = findViewById(R.id.ivPhotoTagPreview)
        ivPhotoTagCheck = findViewById(R.id.ivPhotoTagCheck)
        tvPhotoTagLabelOverlay = findViewById(R.id.tvPhotoTagLabelOverlay)

        layoutPhotoOwnerPlaceholder = findViewById(R.id.layoutPhotoOwnerPlaceholder)
        ivPhotoOwnerPreview = findViewById(R.id.ivPhotoOwnerPreview)
        ivPhotoOwnerCheck = findViewById(R.id.ivPhotoOwnerCheck)
        tvPhotoOwnerLabelOverlay = findViewById(R.id.tvPhotoOwnerLabelOverlay)

        btnContinueToTag = findViewById(R.id.btnContinueToTag)
    }

    private fun setupDropdowns() {
        val animalTypes = arrayOf("Cow", "Buffalo")
        spAnimalType.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, animalTypes))

        val sexTypes = arrayOf("Female", "Male")
        spSex.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, sexTypes))

        val breeds = arrayOf(
            "Gir cow", "Jersey Cross", "Holstein Friesian", "Hallikar",
            "Amrit Mahal", "Deoni", "Sahiwal", "Red Sindhi", "Khillari",
            "Buffalo - Murrah", "Buffalo - Surti", "Buffalo - Jaffrabadi"
        )
        spBreed.setAdapter(ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, breeds))
    }

    private fun setupStepperUi() {
        val stepperView = findViewById<View>(R.id.layoutStepper) ?: return
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(stepperView, 4, "Cattle details")
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        // The case UUID is an internal identifier, not useful field information.
        // Keep the task context visible without exposing it as a fake title.
        tvFarmerSubCode.text = "Enrollment request • ${if (draft.isSubmitted) "Completed" else "Assigned · In progress"}"
        tvTaskId.visibility = View.GONE

        spAnimalType.setText(draft.animalType, false)
        spSex.setText(draft.sex, false)
        spBreed.setText(draft.breed, false)
        etAgeYears.setText(draft.ageYears.toString())
        etAgeMonths.setText(draft.ageMonths.toString())
        etCoatColor.setText(draft.coatColor)
        etIdentifyingMarks.setText(draft.identifyingMarks)

        etEarTagNumber.setText(draft.earTagNumber)
        updateTagCandidateUi(draft.earTagNumber)

        // By default date & time are set to live current date & time
        val displayNow = com.example.cattleinsurance.utils.DateTimeUtils.formatDateTimeIst()
        val curDate = displayNow.substringBefore(',')
        val curTime = displayNow.substringAfter(", ")

        etTaggingDate.setText(curDate)
        etTaggingTime.setText(curTime)
        draft.taggingDate = curDate
        draft.taggingTime = curTime

        etTaggingLocation.text = draft.taggingLocation.takeIf { draft.locationStatus == "Captured" && it.isNotBlank() }
            ?: "Acquiring GPS location…"
        val last4 = draft.accountNumber.takeLast(4).ifBlank { draft.accountLast4 }
        tvBankAccountVerified.text = if (draft.isBankVerified && last4.isNotBlank()) "Bank account verified" else "Bank account pending"
        tvBankAccountDetail.text = if (last4.isNotBlank()) {
            val status = if (draft.isBankVerified) "is verified" else "is awaiting verification"
            "Account ending •••• $last4 $status for ${draft.accountHolderName.ifBlank { draft.farmerName }}."
        } else "Complete bank verification before submitting enrollment."

        detectGpsLocation()
        updatePhotoStatusViews()
    }

    /**
     * The workflow case is the source of truth for assignment state.  The
     * locally cached draft is used only while offline, never to invent a
     * request status.
     */
    private fun refreshLiveTaskContext() {
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().case(draft.taskId)) {
                is Resource.Success -> {
                    val liveCase = result.data
                    tvFarmerName.text = liveCase.farmerName?.takeIf { it.isNotBlank() } ?: draft.farmerName
                    val readableStatus = liveCase.status
                        .replace('_', ' ')
                        .lowercase(Locale.getDefault())
                        .replaceFirstChar { it.titlecase(Locale.getDefault()) }
                    tvFarmerSubCode.text = "Enrollment request • $readableStatus"
                    val serverTag = liveCase.animalTagNumber.orEmpty()
                    if (serverTag.isNotBlank() &&
                        !serverTag.contains("tag pending", ignoreCase = true) &&
                        !serverTag.contains("new cattle", ignoreCase = true) &&
                        draft.earTagNumber.isBlank()
                    ) {
                        etEarTagNumber.setText(serverTag)
                        updateTagCandidateUi(serverTag)
                    }
                }
                else -> Unit // The offline draft remains visible until the next sync.
            }
        }
    }

    private fun detectGpsLocation() {
        val hasFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) {
            etGpsCoordinates.text = "Location permission required — tap to allow"
            locationPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            return
        }
        etGpsCoordinates.text = "Detecting GPS location…"
        Toast.makeText(this, "Detecting GPS location...", Toast.LENGTH_SHORT).show()

        LocationHelper.captureCurrentLocation(
            this,
            onLocationCaptured = { lat, lng, acc ->
                val gpsStr = String.format(Locale.US, "%.4f, %.4f", lat, lng)
                val accStr = String.format(Locale.US, "±%.1fm", acc)
                val timestamp = com.example.cattleinsurance.utils.DateTimeUtils.formatDateTimeIst()
                etGpsCoordinates.text = "GPS: $gpsStr • $accStr"
                draft.gpsCoordinates = gpsStr
                draft.locationAccuracy = accStr
                draft.locationStatus = "Captured"
                draft.locationTimestamp = timestamp
                // Keep the displayed tagging location current with the actual
                // captured coordinates; never leave an old demo village value.
                val address = runCatching {
                    Geocoder(this, Locale.getDefault()).getFromLocation(lat, lng, 1)?.firstOrNull()?.getAddressLine(0)
                }.getOrNull()
                draft.taggingLocation = address ?: "Location unavailable — GPS captured"
                etTaggingLocation.text = draft.taggingLocation
                saveDraftFromInputs()
                Toast.makeText(this, "Location Captured ✓: $gpsStr ($accStr)", Toast.LENGTH_SHORT).show()
            },
            onError = { message ->
                showGpsUnavailable("$message — tap to retry")
                draft.gpsCoordinates = ""
                draft.locationAccuracy = ""
                draft.locationStatus = "Pending/Unavailable"
                saveDraftFromInputs()
            }
        )
    }

    private fun showGpsUnavailable(message: String) {
        etGpsCoordinates.text = message
        etTaggingLocation.text = draft.taggingLocation.takeIf { it.isNotBlank() }
            ?: "GPS location unavailable"
    }

    private fun updateTagCandidateUi(tag: String) {
        if (tag.isBlank()) {
            tvConfirmedTag.text = "No ear tag entered"
            tvTagStatus.text = "Pending"
        } else if (draft.isTagActivated) {
            tvConfirmedTag.text = tag
            tvTagStatus.text = "Activated"
        } else {
            tvConfirmedTag.text = tag
            tvTagStatus.text = "Confirm next"
        }
    }

    private fun updatePhotoStatusViews() {
        bindPhotoCard(draft.photoCowFrontCaptured, draft.photoCowFrontUri, layoutPhotoFrontPlaceholder, ivPhotoFrontPreview, ivPhotoFrontCheck, tvPhotoFrontLabelOverlay, tvPhotoFrontStatus)
        bindPhotoCard(draft.photoCowRearCaptured, draft.photoCowRearUri, layoutPhotoRearPlaceholder, ivPhotoRearPreview, ivPhotoRearCheck, tvPhotoRearLabelOverlay, tvPhotoRearStatus)
        bindPhotoCard(draft.photoCowLeftCaptured, draft.photoCowLeftUri, layoutPhotoLeftPlaceholder, ivPhotoLeftPreview, ivPhotoLeftCheck, tvPhotoLeftLabelOverlay, tvPhotoLeftStatus)
        bindPhotoCard(draft.photoCowRightCaptured, draft.photoCowRightUri, layoutPhotoRightPlaceholder, ivPhotoRightPreview, ivPhotoRightCheck, tvPhotoRightLabelOverlay, tvPhotoRightStatus)
        bindPhotoCard(draft.photoTagCloseupCaptured, draft.photoTagCloseupUri, layoutPhotoTagPlaceholder, ivPhotoTagPreview, ivPhotoTagCheck, tvPhotoTagLabelOverlay, tvPhotoTagStatus)
        bindPhotoCard(draft.photoWithOwnerCaptured, draft.photoWithOwnerUri, layoutPhotoOwnerPlaceholder, ivPhotoOwnerPreview, ivPhotoOwnerCheck, tvPhotoOwnerLabelOverlay, tvPhotoOwnerStatus)
    }

    private fun bindPhotoCard(
        isCaptured: Boolean,
        uriString: String?,
        placeholderLayout: View,
        previewIv: ImageView,
        checkIv: View,
        overlayTv: View,
        statusTv: TextView
    ) {
        if (isCaptured && !uriString.isNullOrBlank()) {
            placeholderLayout.visibility = View.GONE
            previewIv.visibility = View.VISIBLE
            checkIv.visibility = View.VISIBLE
            overlayTv.visibility = View.VISIBLE

            try {
                Glide.with(this).load(Uri.parse(uriString)).into(previewIv)
            } catch (e: Exception) {
                previewIv.setImageURI(Uri.parse(uriString))
            }
        } else {
            placeholderLayout.visibility = View.VISIBLE
            previewIv.visibility = View.GONE
            checkIv.visibility = View.GONE
            overlayTv.visibility = View.GONE
            statusTv.text = "Take photo"
        }
    }

    private fun saveDraftFromInputs() {
        val previouslyActivatedTag = draft.earTagNumber.trim()
        draft.animalType = spAnimalType.text.toString()
        draft.sex = spSex.text.toString()
        draft.breed = spBreed.text.toString()
        draft.ageYears = etAgeYears.text.toString().toIntOrNull() ?: 4
        draft.ageMonths = etAgeMonths.text.toString().toIntOrNull() ?: 2
        draft.coatColor = etCoatColor.text.toString().trim()
        draft.identifyingMarks = etIdentifyingMarks.text.toString().trim()
        draft.earTagNumber = etEarTagNumber.text.toString().trim()
        // A changed physical tag needs a new explicit confirmation.  Other
        // cattle fields remain editable without undoing the already-confirmed
        // tag, but changing this identifier must never silently preserve the
        // old activation.
        if (draft.isTagActivated && draft.earTagNumber != previouslyActivatedTag) {
            draft.isTagActivated = false
            draft.activatedTimestamp = ""
        }
        draft.taggingDate = etTaggingDate.text.toString().trim()
        draft.taggingTime = etTaggingTime.text.toString().trim()
        draft.taggingLocation = etTaggingLocation.text.toString().trim()
        draft.needsCattleDetailsReview = false

        val json = Gson().toJson(draft)
        sessionManager.saveEnrollmentDraft(draft.taskId, json)
        if (draft.farmerId.isNotBlank() && draft.earTagNumber.isNotBlank()) {
            sessionManager.saveAnimalEnrollment(draft.farmerId, draft.earTagNumber, json)
        }
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnScanTag.setOnClickListener {
            val intent = Intent(this, QrBarcodeScannerActivity::class.java).apply {
                putExtra("SCANNER_TITLE", "Align Ear Tag Barcode or QR within frame")
            }
            scanEarTagLauncher.launch(intent)
        }

        etGpsCoordinates.setOnClickListener {
            detectGpsLocation()
        }
        etEarTagNumber.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateTagCandidateUi(s?.toString()?.trim().orEmpty())
            }
            override fun afterTextChanged(s: android.text.Editable?) = Unit
        })
        tvEditTaggingLocation.setOnClickListener {
            val input = EditText(this).apply { setText(draft.taggingLocation); setSelection(text.length) }
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Correct location")
                .setMessage("GPS coordinates remain recorded; update the readable address only if needed.")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val corrected = input.text.toString().trim()
                    if (corrected.isNotBlank()) {
                        draft.taggingLocation = corrected
                        etTaggingLocation.text = corrected
                        saveDraftFromInputs()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        etTaggingDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, dayOfMonth ->
                cal.set(year, month, dayOfMonth)
                val format = SimpleDateFormat("dd/MM/yy", Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("Asia/Kolkata")
                }.format(cal.time)
                etTaggingDate.setText(format)
                draft.taggingDate = format
                saveDraftFromInputs()
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        etTaggingTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, hourOfDay, minute ->
                cal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                cal.set(Calendar.MINUTE, minute)
                val format = SimpleDateFormat("hh:mm a 'IST'", Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("Asia/Kolkata")
                }.format(cal.time)
                etTaggingTime.setText(format)
                draft.taggingTime = format
                saveDraftFromInputs()
            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
        }

        cardPhotoFront.setOnClickListener {
            launchCameraForSlot("FRONT")
        }

        cardPhotoRear.setOnClickListener {
            launchCameraForSlot("REAR")
        }

        cardPhotoLeft.setOnClickListener {
            launchCameraForSlot("LEFT")
        }

        cardPhotoRight.setOnClickListener {
            launchCameraForSlot("RIGHT")
        }

        cardPhotoTag.setOnClickListener {
            launchCameraForSlot("TAG")
        }

        cardPhotoOwner.setOnClickListener {
            launchCameraForSlot("OWNER")
        }

        btnContinueToTag.setOnClickListener {
            if (spBreed.text.toString().trim().isEmpty()) {
                spBreed.error = "Please select a breed"
                Toast.makeText(this, "Please select a breed to continue", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // An activated tag must always be traceable to the physical ear tag that was
            // scanned or entered on this screen.  Do not allow an incomplete draft to reach
            // the activation review where the confirmation alone would be misleading.
            if (etEarTagNumber.text.toString().trim().isEmpty()) {
                etEarTagNumber.error = "Scan or enter the ear tag number"
                etEarTagNumber.requestFocus()
                Toast.makeText(this, "Scan or enter the ear tag number to continue", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveDraftFromInputs()
            lifecycleScope.launch {
                val result = EnrollmentWorkflowSync.complete(draft.taskId, "TAGGING", JsonObject().apply {
                    addProperty("ear_tag_number", draft.earTagNumber)
                    addProperty("animal_type", draft.animalType)
                    addProperty("animal_name", draft.animalName)
                    addProperty("breed", draft.breed)
                    addProperty("age_years", draft.ageYears)
                    addProperty("age_months", draft.ageMonths)
                    addProperty("sex", draft.sex)
                    addProperty("coat_color", draft.coatColor)
                    addProperty("identifying_marks", draft.identifyingMarks)
                    addProperty("gps_coordinates", draft.gpsCoordinates); addProperty("tagging_location", draft.taggingLocation)
                    addProperty("location_accuracy", draft.locationAccuracy)
                })
                if (result is com.example.cattleinsurance.model.Resource.Success) {
                    startActivity(Intent(this@CattleDetailsNewTaggingActivity, ReviewAnimalTagActivity::class.java).apply { putExtra("TASK_ID", draft.taskId) })
                } else Toast.makeText(this@CattleDetailsNewTaggingActivity, "Could not save cattle details. Please retry.", Toast.LENGTH_LONG).show()
            }
        }
    }
}
