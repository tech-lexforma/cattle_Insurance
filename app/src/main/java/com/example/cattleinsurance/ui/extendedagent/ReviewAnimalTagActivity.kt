package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReviewAnimalTagActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView
    private lateinit var tvCurrentStep: TextView

    private lateinit var tvAnimalSubRecordText: TextView
    private lateinit var tvAnimalBreedGender: TextView
    private lateinit var tvAnimalAgeLactationWeight: TextView
    private lateinit var tvHealthBadge: TextView
    private lateinit var tvMilkYieldText: TextView
    private lateinit var ivAnimalThumb: ImageView

    private lateinit var btnEditAnimalDetails: ImageView
    private lateinit var btnEditTagDetails: ImageView
    private lateinit var btnEditPhotos: ImageView

    private lateinit var tvConfirmedTagNumber: TextView
    private lateinit var tvTaggedDateTime: TextView
    private lateinit var tvTaggedLocation: TextView
    private lateinit var tvGpsCoords: TextView

    private lateinit var ivGridCowFront: ImageView
    private lateinit var ivGridCowRear: ImageView
    private lateinit var ivGridCowLeft: ImageView
    private lateinit var ivGridCowRight: ImageView
    private lateinit var ivGridTagCloseup: ImageView
    private lateinit var ivGridWithOwner: ImageView

    private lateinit var cbConfirmTag: CheckBox
    private lateinit var tvConfirmationSubtext: TextView

    private lateinit var btnBackToEdit: MaterialButton
    private lateinit var btnConfirmActivate: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_review_animal_tag)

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
        setupStepperUi()
        populateData()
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
        tvCurrentStep = findViewById(R.id.tvCurrentStep)

        tvAnimalSubRecordText = findViewById(R.id.tvAnimalSubRecordText)
        tvAnimalBreedGender = findViewById(R.id.tvAnimalBreedGender)
        tvAnimalAgeLactationWeight = findViewById(R.id.tvAnimalAgeLactationWeight)
        tvHealthBadge = findViewById(R.id.tvHealthBadge)
        tvMilkYieldText = findViewById(R.id.tvMilkYieldText)
        ivAnimalThumb = findViewById(R.id.ivAnimalThumb)

        btnEditAnimalDetails = findViewById(R.id.btnEditAnimalDetails)
        btnEditTagDetails = findViewById(R.id.btnEditTagDetails)
        btnEditPhotos = findViewById(R.id.btnEditPhotos)

        tvConfirmedTagNumber = findViewById(R.id.tvConfirmedTagNumber)
        tvTaggedDateTime = findViewById(R.id.tvTaggedDateTime)
        tvTaggedLocation = findViewById(R.id.tvTaggedLocation)
        tvGpsCoords = findViewById(R.id.tvGpsCoords)

        ivGridCowFront = findViewById(R.id.ivGridCowFront)
        ivGridCowRear = findViewById(R.id.ivGridCowRear)
        ivGridCowLeft = findViewById(R.id.ivGridCowLeft)
        ivGridCowRight = findViewById(R.id.ivGridCowRight)
        ivGridTagCloseup = findViewById(R.id.ivGridTagCloseup)
        ivGridWithOwner = findViewById(R.id.ivGridWithOwner)

        cbConfirmTag = findViewById(R.id.cbConfirmTag)
        tvConfirmationSubtext = findViewById(R.id.tvConfirmationSubtext)

        btnBackToEdit = findViewById(R.id.btnBackToEdit)
        btnConfirmActivate = findViewById(R.id.btnConfirmActivate)
    }

    private fun setupStepperUi() {
        val stepperView = findViewById<View>(R.id.layoutStepper) ?: return
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(stepperView, 4, "Cattle tag")
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        tvFarmerSubCode.text = listOfNotNull(
            draft.farmerId.takeIf { it.isNotBlank() }?.let { "Farmer ID: $it" },
            draft.farmerCategory.takeIf { it.isNotBlank() }
        ).joinToString(" • ").ifBlank { "Enrollment in progress" }
        // A workflow UUID is an internal key, not meaningful field-worker UI.
        tvTaskId.visibility = View.GONE
        tvCurrentStep.text = "Cattle details & tag • In progress"

        tvAnimalSubRecordText.text = "${draft.animalName} • Cattle record saved"
        tvAnimalBreedGender.text = "${draft.breed} • ${draft.sex}"
        tvAnimalAgeLactationWeight.text = "${draft.ageYears} yr ${draft.ageMonths} mo • ${draft.lactationStatus} • ${draft.weightKg} kg"
        tvHealthBadge.text = draft.healthStatus
        tvMilkYieldText.text = "${draft.dailyMilkYield} litres/day"
        bindGridPhoto(draft.photoCowFrontUri, ivAnimalThumb)

        tvConfirmedTagNumber.text = draft.earTagNumber
        tvTaggedDateTime.text = "${draft.taggingDate} • ${draft.taggingTime}"
        tvTaggedLocation.text = draft.taggingLocation
        tvGpsCoords.text = if (draft.gpsCoordinates.isBlank()) "GPS unavailable" else "GPS: ${draft.gpsCoordinates} • ${draft.locationAccuracy}"

        bindGridPhoto(draft.photoCowFrontUri, ivGridCowFront)
        bindGridPhoto(draft.photoCowRearUri, ivGridCowRear)
        bindGridPhoto(draft.photoCowLeftUri, ivGridCowLeft)
        bindGridPhoto(draft.photoCowRightUri, ivGridCowRight)
        bindGridPhoto(draft.photoTagCloseupUri, ivGridTagCloseup)
        bindGridPhoto(draft.photoWithOwnerUri, ivGridWithOwner)

        tvConfirmationSubtext.text = "Activation links this tag to ${draft.farmerName}'s animal record."

        updateActivateButtonState()
    }

    private fun bindGridPhoto(uriString: String?, imageView: ImageView) {
        if (!uriString.isNullOrBlank()) {
            try {
                Glide.with(this).load(Uri.parse(uriString)).into(imageView)
            } catch (e: Exception) {
                imageView.setImageURI(Uri.parse(uriString))
            }
        }
    }

    private fun validateActivationConditions(): Boolean {
        return cbConfirmTag.isChecked && confirmedTagNumber().isNotBlank()
    }

    private fun confirmedTagNumber(): String =
        draft.earTagNumber.trim().takeUnless { it.isBlank() }
            ?: tvConfirmedTagNumber.text?.toString()?.trim().orEmpty()

    private fun updateActivateButtonState() {
        if (draft.isTagActivated) {
            cbConfirmTag.isChecked = true
            cbConfirmTag.isEnabled = false
            btnConfirmActivate.text = "Continue enrollment"
            btnConfirmActivate.isEnabled = true
            btnConfirmActivate.alpha = 1.0f
            return
        }
        if (confirmedTagNumber().isBlank()) {
            cbConfirmTag.isChecked = false
            cbConfirmTag.isEnabled = false
            tvConfirmationSubtext.text = "Scan or enter the ear tag number in Cattle details before activation."
            btnConfirmActivate.isEnabled = false
            btnConfirmActivate.alpha = 0.5f
            return
        }
        val isValid = validateActivationConditions()
        btnConfirmActivate.isEnabled = isValid
        btnConfirmActivate.alpha = if (isValid) 1.0f else 0.5f
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { openTagEditor() }

        // Editing remains available until the enrollment itself is submitted.
        // Use an explicit destination so this works even if Review was opened
        // from a checklist/deep link rather than from the normal back stack.
        btnBackToEdit.setOnClickListener { openTagEditor() }

        val editClickListener = View.OnClickListener { openTagEditor() }

        btnEditAnimalDetails.setOnClickListener(editClickListener)
        btnEditTagDetails.setOnClickListener(editClickListener)
        btnEditPhotos.setOnClickListener(editClickListener)

        cbConfirmTag.setOnCheckedChangeListener { _, _ ->
            updateActivateButtonState()
        }

        btnConfirmActivate.setOnClickListener {
            if (draft.isTagActivated) {
                continueEnrollment()
                return@setOnClickListener
            }
            if (!validateActivationConditions()) {
                val message = if (confirmedTagNumber().isBlank()) {
                    "Scan or enter the ear tag number before activation."
                } else {
                    "Please accept the confirmation checkbox before activating."
                }
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Keep the draft and the request aligned even when this is an older draft whose
            // displayed tag was restored from the view state.
            draft.earTagNumber = confirmedTagNumber()

            lifecycleScope.launch {
                val result = EnrollmentWorkflowSync.complete(draft.taskId, "TAGGING", JsonObject().apply {
                    addProperty("ear_tag_number", draft.earTagNumber)
                    addProperty("tag_activated", true)
                    addProperty("gps_coordinates", draft.gpsCoordinates)
                    addProperty("tagging_location", draft.taggingLocation)
                    addProperty("location_accuracy", draft.locationAccuracy)
                })
                if (result is com.example.cattleinsurance.model.Resource.Success) {
                    draft.isTagActivated = true
                    draft.activatedTimestamp = com.example.cattleinsurance.utils.DateTimeUtils.formatDateTimeIst()
                    sessionManager.saveEnrollmentDraft(draft.taskId, Gson().toJson(draft))
                    Toast.makeText(this@ReviewAnimalTagActivity, "Animal Tag Activated Successfully!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this@ReviewAnimalTagActivity, TagActivatedActivity::class.java).apply { putExtra("TASK_ID", draft.taskId) })
                } else {
                    val message = (result as? com.example.cattleinsurance.model.Resource.Error)?.message
                        ?: "Could not save tag activation. Please retry."
                    Toast.makeText(this@ReviewAnimalTagActivity, message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun openTagEditor() {
        startActivity(Intent(this, CattleDetailsNewTaggingActivity::class.java).apply {
            putExtra("TASK_ID", draft.taskId)
        })
    }

    private fun continueEnrollment() {
        startActivity(Intent(this, draft.getFirstIncompleteStepClass()).apply {
            putExtra("TASK_ID", draft.taskId)
        })
    }
}
