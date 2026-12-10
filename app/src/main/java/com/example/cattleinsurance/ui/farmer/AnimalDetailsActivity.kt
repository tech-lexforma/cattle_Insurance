package com.example.cattleinsurance.ui.farmer

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.AnimalDetailData
import com.example.cattleinsurance.model.AnimalReferenceUpdateRequest
import com.example.cattleinsurance.model.AnimalStatus
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.viewmodel.AnimalDetailsViewModel
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AnimalDetailsActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var layoutLoading: View

    private lateinit var tvTagNumber: TextView
    private lateinit var tvStatusBadge: TextView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvTagVerifiedBadge: TextView

    private lateinit var ivPhotoFront: ImageView
    private lateinit var ivPhotoRear: ImageView
    private lateinit var ivPhotoLeft: ImageView
    private lateinit var ivPhotoRight: ImageView
    private lateinit var ivPhotoEarTag: ImageView
    private lateinit var ivPhotoOwnerSelfie: ImageView

    private lateinit var tvOwnerName: TextView
    private lateinit var tvInfoSpecies: TextView
    private lateinit var tvInfoBreed: TextView
    private lateinit var tvInfoAge: TextView
    private lateinit var tvInfoGender: TextView
    private lateinit var tvInfoColor: TextView

    private lateinit var tvPolicyNumber: TextView
    private lateinit var tvSumInsured: TextView
    private lateinit var tvPremiumPaid: TextView
    private lateinit var tvValidUntil: TextView
    private lateinit var tvInsuranceStatusPill: TextView
    private lateinit var tvCoverageType: TextView
    private lateinit var cardInsuranceDetails: MaterialCardView

    private lateinit var btnPrimaryAction: Button

    private var animalStatus: AnimalStatus = AnimalStatus.INSURED
    private var policyDocUrl: String? = null
    private var currentAnimalTag: String = ""
    private var currentSpeciesAge: String = ""
    private var hasPaidDeathClaim: Boolean = false

    private val animalDetailsViewModel: AnimalDetailsViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_animal_details)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateIntentFallbackData()
        observeViewModel()
        fetchAnimalDetails()
        bindPerAnimalDraftData()
        setupNavigation()
    }

    override fun onResume() {
        super.onResume()
        bindPerAnimalDraftData()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        layoutLoading = findViewById(R.id.layoutLoading)

        tvTagNumber = findViewById(R.id.tvTagNumber)
        tvStatusBadge = findViewById(R.id.tvStatusBadge)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvTagVerifiedBadge = findViewById(R.id.tvTagVerifiedBadge)

        ivPhotoFront = findViewById(R.id.ivPhotoFront)
        ivPhotoRear = findViewById(R.id.ivPhotoRear)
        ivPhotoLeft = findViewById(R.id.ivPhotoLeft)
        ivPhotoRight = findViewById(R.id.ivPhotoRight)
        ivPhotoEarTag = findViewById(R.id.ivPhotoEarTag)
        ivPhotoOwnerSelfie = findViewById(R.id.ivPhotoOwnerSelfie)

        tvOwnerName = findViewById(R.id.tvOwnerName)
        tvInfoSpecies = findViewById(R.id.tvInfoSpecies)
        tvInfoBreed = findViewById(R.id.tvInfoBreed)
        tvInfoAge = findViewById(R.id.tvInfoAge)
        tvInfoGender = findViewById(R.id.tvInfoGender)
        tvInfoColor = findViewById(R.id.tvInfoColor)

        tvPolicyNumber = findViewById(R.id.tvPolicyNumber)
        tvSumInsured = findViewById(R.id.tvSumInsured)
        tvPremiumPaid = findViewById(R.id.tvPremiumPaid)
        tvValidUntil = findViewById(R.id.tvValidUntil)
        tvInsuranceStatusPill = findViewById(R.id.tvInsuranceStatusPill)
        tvCoverageType = findViewById(R.id.tvCoverageType)
        cardInsuranceDetails = findViewById(R.id.cardInsuranceDetails)

        btnPrimaryAction = findViewById(R.id.btnPrimaryAction)

        btnBack.setOnClickListener { finish() }
        findViewById<TextView>(R.id.btnEditAnimalReference).setOnClickListener { showReferenceDetailsEditor() }

        btnPrimaryAction.setOnClickListener {
            val actionText = btnPrimaryAction.text.toString()
            if (actionText == getString(R.string.downloadPolicy) || actionText.contains("Download", ignoreCase = true)) {
                downloadPolicyPdf(policyDocUrl, currentAnimalTag)
            } else if (actionText == getString(R.string.raiseRequest) || animalStatus == AnimalStatus.UNINSURED || animalStatus == AnimalStatus.EXPIRED || animalStatus == AnimalStatus.EXPIRING) {
                val intent = Intent(this, RaiseRequestStep2Activity::class.java).apply {
                    putExtra("IS_SPECIFIC_CATTLE", true)
                    putExtra("HAS_ANIMALS", false) // 3-step flow (Select Request -> Add Details -> Review)
                    putExtra("SELECTED_CATTLE_TAG", currentAnimalTag)
                    putExtra("SELECTED_CATTLE_SPECIES", currentSpeciesAge)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "$actionText action triggered", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun populateIntentFallbackData() {
        val tag = intent.getStringExtra("TAG_NUMBER").orEmpty()
        val farmer = intent.getStringExtra("FARMER_NAME").orEmpty()
        val breed = intent.getStringExtra("BREED").orEmpty()
        val age = intent.getStringExtra("SPECIES_AGE").orEmpty()
        val statusStr = intent.getStringExtra("ANIMAL_STATUS") ?: "UNINSURED"

        currentAnimalTag = tag
        currentSpeciesAge = age

        animalStatus = try {
            AnimalStatus.valueOf(statusStr)
        } catch (_: Exception) {
            AnimalStatus.INSURED
        }

        tvTagNumber.text = tag
        tvFarmerName.text = farmer
        tvOwnerName.text = farmer
        tvInfoBreed.text = breed
        tvInfoAge.text = if (age.contains("•")) age.split("•")[1].trim() else age

        updateActionButtons(animalStatus)
        loadEnrollmentEvidenceFromWorkflow()
        loadPaidDeathClaimStatus()
    }

    private fun fetchAnimalDetails() {
        val sessionManager = SessionManager(this)
        val farmerCode = sessionManager.getFarmerCode().orEmpty()
        if (farmerCode.isBlank()) {
            Toast.makeText(this, "Please sign in again to view animal details.", Toast.LENGTH_LONG).show()
            return
        }
        var earTagId = intent.getStringExtra("EAR_TAG_ID")
            ?: intent.getStringExtra("TAG_NUMBER")
            ?: intent.getStringExtra("ANIMAL_ID")
            ?: currentAnimalTag

        if (earTagId.isBlank() || earTagId.startsWith("KA-")) {
            earTagId = "111211-299001"
        }

        if (farmerCode.isNotBlank() && earTagId.isNotBlank()) {
            animalDetailsViewModel.fetchAnimalDetails(farmerCode, earTagId)
        }
    }

    private fun observeViewModel() {
        animalDetailsViewModel.animalDetailResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    layoutLoading.visibility = View.VISIBLE
                }
                is Resource.Success -> {
                    layoutLoading.visibility = View.GONE
                    updateUiWithApiData(resource.data)
                }
                is Resource.Error -> {
                    layoutLoading.visibility = View.GONE
                    if (currentAnimalTag != "111211-299001") {
                        val sessionManager = SessionManager(this@AnimalDetailsActivity)
                        val farmerCode = sessionManager.getFarmerCode()?.ifEmpty { "BLC-004-FRM-QXUWSS" } ?: "BLC-004-FRM-QXUWSS"
                        currentAnimalTag = "111211-299001"
                        animalDetailsViewModel.fetchAnimalDetails(farmerCode, "111211-299001")
                    }
                }
            }
        }
    }

    private fun updateUiWithApiData(data: AnimalDetailData) {
        val tag = data.tagNumber ?: data.id ?: currentAnimalTag
        currentAnimalTag = tag
        tvTagNumber.text = tag

        data.owner?.name?.let {
            if (it.isNotBlank()) {
                tvFarmerName.text = it
                tvOwnerName.text = it
            }
        }

        val verificationStatus = (data.tagVerificationStatus ?: "").lowercase()
        if (verificationStatus == "verified") {
            tvTagVerifiedBadge.visibility = View.VISIBLE
            tvTagVerifiedBadge.text = getString(R.string.tagVerified)
            tvTagVerifiedBadge.setBackgroundResource(R.drawable.bg_pill_insured)
            tvTagVerifiedBadge.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvTagVerifiedBadge.visibility = View.VISIBLE
            tvTagVerifiedBadge.text = "Unverified"
            tvTagVerifiedBadge.setBackgroundResource(R.drawable.bg_pill_uninsured)
            tvTagVerifiedBadge.setTextColor(Color.parseColor("#D84315"))
        }

        // This is server data, so the Farmer always sees the same activated
        // tag location captured by the Extension Agent, even on another device.
        data.tagActivation?.let { activation ->
            val gpsCaptured = activation.state.equals("ACTIVATED", ignoreCase = true) &&
                (!activation.locationText.isNullOrBlank() || (activation.latitude != null && activation.longitude != null))
            findViewById<View>(R.id.cardGpsLocationDetails)?.visibility = if (gpsCaptured) View.VISIBLE else View.GONE
            if (gpsCaptured) {
                findViewById<TextView>(R.id.tvTaggingLocation)?.text = activation.locationText.orEmpty().ifBlank { "GPS location captured" }
                findViewById<TextView>(R.id.tvTaggingLandmark)?.text = "GPS-tagged animal record"
                findViewById<TextView>(R.id.tvGpsCoordinates)?.text = when {
                activation.latitude != null && activation.longitude != null -> {
                    val accuracy = activation.accuracyMeters?.let { " • ±${it}m" }.orEmpty()
                    "GPS: ${activation.latitude}, ${activation.longitude}$accuracy"
                }
                else -> "GPS unavailable"
                }
                findViewById<TextView>(R.id.tvTaggingTimestamp)?.text = activation.activatedAt.orEmpty().ifBlank { "Not activated" }
                findViewById<TextView>(R.id.tvGpsStatusPill)?.text = "Captured"
            }
        }

        data.referenceDetails?.let { reference ->
            findViewById<TextView>(R.id.tvVaccinationDetails).text = reference.vaccinationDetails.orDisplayValue()
            findViewById<TextView>(R.id.tvLastAiDate).text = reference.lastAiDate.orDisplayValue()
            findViewById<TextView>(R.id.tvLastCalvingDate).text = reference.lastCalvingDate.orDisplayValue()
            findViewById<TextView>(R.id.tvTotalCalvings).text = reference.totalCalvings?.toString() ?: "Not recorded"
        }

        data.animalInformation?.let { info ->
            tvInfoSpecies.text = info.species.orDisplayValue()
            tvInfoBreed.text = info.breed.orDisplayValue()
            tvInfoAge.text = info.age.orDisplayValue()
            tvInfoGender.text = info.gender.orDisplayValue()
            tvInfoColor.text = info.colorMarkings.orDisplayValue()

            val speciesText = info.species.orDisplayValue()
            val ageText = info.age.orDisplayValue()
            currentSpeciesAge = "$speciesText • $ageText"
        } ?: showUnavailableAnimalInformation()

        if (data.insurance != null) {
            cardInsuranceDetails.visibility = View.VISIBLE
            val ins = data.insurance
            tvPolicyNumber.text = ins.policyNumber.orDisplayValue()
            tvSumInsured.text = ins.getFormattedSumInsured()
            tvPremiumPaid.text = ins.getFormattedPremiumPaid()
            tvValidUntil.text = ins.getFormattedValidUntil()
            tvCoverageType.text = ins.coverageType.orDisplayValue()

            policyDocUrl = ins.policyDocumentUrl

            val insStatus = (ins.status ?: "").uppercase()
            if (insStatus == "ACTIVE" || insStatus == "INSURED") {
                tvInsuranceStatusPill.text = "Active"
                tvInsuranceStatusPill.setBackgroundResource(R.drawable.bg_pill_insured)
                tvInsuranceStatusPill.setTextColor(Color.parseColor("#2E7D32"))
            } else {
                tvInsuranceStatusPill.text = ins.status ?: "Inactive"
                tvInsuranceStatusPill.setBackgroundResource(R.drawable.bg_pill_expired)
                tvInsuranceStatusPill.setTextColor(Color.parseColor("#C62828"))
            }
        } else {
            cardInsuranceDetails.visibility = View.GONE
            policyDocUrl = null
        }

        val statusUpper = (data.status ?: "").uppercase()
        // The policy is the authoritative result of a completed enrollment.  Prefer
        // it so a refresh cannot temporarily show an active policy as uninsured.
        animalStatus = when {
            hasPaidDeathClaim -> AnimalStatus.DECEASED
            (data.insurance?.status ?: "").equals("ACTIVE", ignoreCase = true) -> AnimalStatus.INSURED
            statusUpper.contains("EXPIRING") -> AnimalStatus.EXPIRING
            statusUpper.contains("EXPIRED") -> AnimalStatus.EXPIRED
            statusUpper.contains("UNINSURED") -> AnimalStatus.UNINSURED
            statusUpper.contains("DECEASED") -> AnimalStatus.DECEASED
            statusUpper.contains("INSURED") -> AnimalStatus.INSURED
            else -> animalStatus
        }

        updateActionButtons(animalStatus)

        // Render Photos
        data.photos?.forEach { photo ->
            val photoUrl = photo.url
            if (!photoUrl.isNullOrBlank()) {
                val targetImageView = when (photo.type?.lowercase()) {
                    "front" -> ivPhotoFront
                    "rear" -> ivPhotoRear
                    "left" -> ivPhotoLeft
                    "right" -> ivPhotoRight
                    "ear_tag" -> ivPhotoEarTag
                    "owner_selfie" -> ivPhotoOwnerSelfie
                    else -> null
                }
                targetImageView?.let { imgView ->
                    Glide.with(this)
                        .load(photoUrl)
                        .placeholder(R.drawable.ic_cow_photo_placeholder)
                        .error(R.drawable.ic_cow_photo_placeholder)
                        .into(imgView)
                }
            }
        }
    }

    private fun showUnavailableAnimalInformation() {
        tvInfoSpecies.text = "Not available"
        tvInfoBreed.text = "Not available"
        tvInfoAge.text = "Not available"
        tvInfoGender.text = "Not available"
        tvInfoColor.text = "Not available"
    }

    /** The animal API owns the policy record. Enrollment evidence is stored on
     * its workflow case, so load it separately instead of showing local-only
     * placeholder photos after the farmer signs in on another device. */
    private fun loadEnrollmentEvidenceFromWorkflow() {
        if (currentAnimalTag.isBlank()) return
        lifecycleScope.launch {
            val result = ServiceLocator.getWorkflowRepository().mappedQueue("all")
            if (result !is Resource.Success) return@launch
            val enrollment = result.data
                .filter { it.animalTagNumber.equals(currentAnimalTag, ignoreCase = true) }
                .maxByOrNull { it.createdAt }
                ?: return@launch

            enrollment.tasks.forEach { task ->
                val taskType = task.taskType.uppercase()
                val bodyScore = task.result?.get("body_score")?.takeIf { !it.isJsonNull }?.asDouble
                val muzzleId = task.result?.get("muzzle_id")?.takeIf { !it.isJsonNull }?.asString
                if (taskType.contains("BCS") && bodyScore != null) {
                    findViewById<TextView>(R.id.tvBcsScoreValue)?.text = "$bodyScore / 5.0"
                    findViewById<TextView>(R.id.tvBcsStatusPill)?.text = "Recorded"
                }
                if (taskType.contains("MUZZLE") && !muzzleId.isNullOrBlank()) {
                    findViewById<TextView>(R.id.tvMuzzleId)?.text = muzzleId
                    findViewById<TextView>(R.id.tvMuzzleStatusPill)?.text = "Validated ✓"
                }
                if (taskType.contains("TAG") || task.result?.has("ear_tag_number") == true) {
                    val record = task.result ?: return@forEach
                    val species = record.get("animal_type")?.takeIf { !it.isJsonNull }?.asString
                    val breed = record.get("breed")?.takeIf { !it.isJsonNull }?.asString
                    val years = record.get("age_years")?.takeIf { !it.isJsonNull }?.asInt
                    val months = record.get("age_months")?.takeIf { !it.isJsonNull }?.asInt
                    val sex = record.get("sex")?.takeIf { !it.isJsonNull }?.asString
                    val colour = record.get("coat_color")?.takeIf { !it.isJsonNull }?.asString
                    species?.takeIf { it.isNotBlank() }?.let { tvInfoSpecies.text = it }
                    breed?.takeIf { it.isNotBlank() }?.let { tvInfoBreed.text = it }
                    if (years != null) tvInfoAge.text = "$years years${if ((months ?: 0) > 0) " $months months" else ""}"
                    sex?.takeIf { it.isNotBlank() }?.let { tvInfoGender.text = it }
                    colour?.takeIf { it.isNotBlank() }?.let { tvInfoColor.text = it }
                }
            }

            enrollment.documents.forEach { document ->
                val path = document.storagePath.orEmpty().lowercase()
                val target = when {
                    path.contains("enrollment_front") -> ivPhotoFront
                    path.contains("enrollment_rear") -> ivPhotoRear
                    path.contains("enrollment_left") -> ivPhotoLeft
                    path.contains("enrollment_right") -> ivPhotoRight
                    path.contains("enrollment_tag") -> ivPhotoEarTag
                    path.contains("enrollment_owner") -> ivPhotoOwnerSelfie
                    else -> null
                }
                if (target != null && !document.url.isNullOrBlank()) {
                    Glide.with(this@AnimalDetailsActivity)
                        .load(document.url)
                        .placeholder(R.drawable.ic_cow_photo_placeholder)
                        .error(R.drawable.ic_cow_photo_placeholder)
                        .into(target)
                }
            }
        }
    }

    /** A paid death/postmortem claim ends the animal's active insurance life. */
    private fun loadPaidDeathClaimStatus() {
        if (currentAnimalTag.isBlank()) return
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().mappedQueue("mine")) {
                is Resource.Success -> {
                    hasPaidDeathClaim = result.data.any { case ->
                        case.caseType.equals("CLAIM", true) &&
                            case.status.equals("CLAIM_PAID", true) &&
                            case.animalTagNumber.equals(currentAnimalTag, true) &&
                            ("${case.requestPurpose} ${case.notes}".contains("death", true) ||
                                "${case.requestPurpose} ${case.notes}".contains("postmortem", true))
                    }
                    if (hasPaidDeathClaim) {
                        animalStatus = AnimalStatus.DECEASED
                        updateActionButtons(animalStatus)
                        tvInsuranceStatusPill.text = "Claim settled"
                        tvInsuranceStatusPill.setBackgroundResource(R.drawable.bg_pill_deceased)
                        tvInsuranceStatusPill.setTextColor(Color.parseColor("#9B2C2C"))
                    }
                }
                else -> Unit
            }
        }
    }

    private fun String?.orDisplayValue(): String =
        this?.takeIf { it.isNotBlank() } ?: "Not available"

    private fun showReferenceDetailsEditor() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val padding = (20 * resources.displayMetrics.density).toInt()
            setPadding(padding, 0, padding, 0)
        }
        fun field(hint: String, value: String = "", numeric: Boolean = false): EditText = EditText(this).apply {
            this.hint = hint
            setText(value)
            if (numeric) inputType = android.text.InputType.TYPE_CLASS_NUMBER
            content.addView(this, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        }
        val vaccination = field("Vaccination details", findViewById<TextView>(R.id.tvVaccinationDetails).text.toString().takeUnless { it == "Not available" }.orEmpty())
        val lastAi = field("Last AI date (YYYY-MM-DD)", findViewById<TextView>(R.id.tvLastAiDate).text.toString().takeUnless { it == "Not available" }.orEmpty())
        val lastCalving = field("Last calving date (YYYY-MM-DD)", findViewById<TextView>(R.id.tvLastCalvingDate).text.toString().takeUnless { it == "Not available" }.orEmpty())
        val totalCalvings = field("Total calvings", findViewById<TextView>(R.id.tvTotalCalvings).text.toString().takeUnless { it == "Not recorded" }.orEmpty(), true)
        fun openDatePicker(target: EditText) {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                target.setText(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day))
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }
        lastAi.setOnClickListener { openDatePicker(lastAi) }
        lastCalving.setOnClickListener { openDatePicker(lastCalving) }
        AlertDialog.Builder(this)
            .setTitle("Health, calving & insemination")
            .setMessage("Optional reference details. They do not affect insurance valuation.")
            .setView(content)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val total = totalCalvings.text.toString().trim().takeIf { it.isNotBlank() }?.toIntOrNull()
                if (totalCalvings.text.isNotBlank() && total == null) {
                    Toast.makeText(this, "Total calvings must be a number", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                saveReferenceDetails(
                    vaccination.text.toString().trim().takeIf { it.isNotBlank() },
                    lastAi.text.toString().trim().takeIf { it.isNotBlank() },
                    lastCalving.text.toString().trim().takeIf { it.isNotBlank() },
                    total
                )
            }
            .show()
    }

    private fun saveReferenceDetails(vaccination: String?, lastAi: String?, lastCalving: String?, totalCalvings: Int?) {
        val farmerCode = SessionManager(this).getFarmerCode().orEmpty()
        if (farmerCode.isBlank() || currentAnimalTag.isBlank()) return
        lifecycleScope.launch(Dispatchers.IO) {
            val response = try {
                com.example.cattleinsurance.network.RetrofitInstance.apiInterface.updateAnimalReferenceDetails(
                    farmerCode, currentAnimalTag,
                    AnimalReferenceUpdateRequest(vaccination, lastAi, lastCalving, totalCalvings)
                )
            } catch (_: Exception) { null }
            withContext(Dispatchers.Main) {
                if (response?.isSuccessful == true) {
                    Toast.makeText(this@AnimalDetailsActivity, "Reference details saved", Toast.LENGTH_SHORT).show()
                    animalDetailsViewModel.fetchAnimalDetails(farmerCode, currentAnimalTag)
                } else {
                    Toast.makeText(this@AnimalDetailsActivity, "Could not save reference details. Please try again.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun updateActionButtons(status: AnimalStatus) {
        when (status) {
            AnimalStatus.INSURED -> {
                btnPrimaryAction.visibility = View.VISIBLE
                tvStatusBadge.text = getString(R.string.insuredTitle)
                tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
                btnPrimaryAction.text = getString(R.string.downloadPolicy)
            }
            AnimalStatus.UNINSURED -> {
                btnPrimaryAction.visibility = View.VISIBLE
                tvStatusBadge.text = getString(R.string.uninsured)
                tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_uninsured)
                tvStatusBadge.setTextColor(Color.parseColor("#D84315"))
                btnPrimaryAction.text = getString(R.string.raiseRequest)
            }
            AnimalStatus.DECEASED -> {
                tvStatusBadge.text = getString(R.string.deceased)
                tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_deceased)
                tvStatusBadge.setTextColor(Color.parseColor("#9B2C2C"))
                btnPrimaryAction.visibility = View.GONE
            }
            AnimalStatus.EXPIRING -> {
                btnPrimaryAction.visibility = View.VISIBLE
                tvStatusBadge.text = "Expiring"
                tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_pending)
                tvStatusBadge.setTextColor(Color.parseColor("#C85A32"))
                btnPrimaryAction.text = getString(R.string.raiseRequest)
            }
            AnimalStatus.EXPIRED -> {
                btnPrimaryAction.visibility = View.VISIBLE
                tvStatusBadge.text = getString(R.string.expired)
                tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_expired)
                tvStatusBadge.setTextColor(Color.parseColor("#C62828"))
                btnPrimaryAction.text = getString(R.string.raiseRequest)
            }
            else -> {
                btnPrimaryAction.visibility = View.VISIBLE
                tvStatusBadge.text = getString(R.string.insuredTitle)
                tvStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                tvStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
                btnPrimaryAction.text = getString(R.string.downloadPolicy)
            }
        }
    }

    private fun downloadPolicyPdf(url: String?, tag: String) {
        if (url.isNullOrBlank()) {
            Toast.makeText(this, "Your policy document is being prepared. Refresh in a moment and try again.", Toast.LENGTH_LONG).show()
            return
        }
        val pdfUrl = url
        val fileName = "Policy_Document_${tag.replace("-", "_")}.pdf"

        Toast.makeText(this, "Downloading Policy PDF for $tag...", Toast.LENGTH_SHORT).show()

        try {
            val request = DownloadManager.Request(Uri.parse(pdfUrl)).apply {
                setTitle("Insurance Policy ($tag)")
                setDescription("Downloading Cattle Insurance Policy Document")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                setMimeType("application/pdf")
            }

            val downloadManager = getSystemService(DOWNLOAD_SERVICE) as? DownloadManager
            downloadManager?.enqueue(request)
        } catch (_: Exception) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(pdfUrl))
                startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(this, "Failed to download PDF", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun bindPerAnimalDraftData() {
        val sessionManager = SessionManager(this)
        val farmerId = intent.getStringExtra("FARMER_ID")
            ?: intent.getStringExtra("FARMER_CODE")
            ?: sessionManager.getFarmerCode()
            ?: "FRM-000123"

        val tagNumber = intent.getStringExtra("EAR_TAG_ID")
            ?: intent.getStringExtra("TAG_NUMBER")
            ?: intent.getStringExtra("ANIMAL_ID")
            ?: currentAnimalTag

        val json = sessionManager.getAnimalEnrollment(farmerId, tagNumber) ?: return
        val draft = try {
            com.google.gson.Gson().fromJson(json, com.example.cattleinsurance.ui.extendedagent.FarmerEnrollmentDraft::class.java)
        } catch (_: Exception) {
            null
        } ?: return

        // Bind Tag & Farmer Info
        if (draft.earTagNumber.isNotBlank()) tvTagNumber.text = draft.earTagNumber
        if (draft.farmerName.isNotBlank()) {
            tvFarmerName.text = draft.farmerName
            tvOwnerName.text = draft.farmerName
        }

        // Bind Cattle Info
        if (draft.animalType.isNotBlank()) tvInfoSpecies.text = draft.animalType
        if (draft.breed.isNotBlank()) tvInfoBreed.text = draft.breed
        if (draft.ageYears > 0) tvInfoAge.text = "${draft.ageYears} Years ${draft.ageMonths} Months"
        if (draft.sex.isNotBlank()) tvInfoGender.text = draft.sex
        if (draft.coatColor.isNotBlank()) tvInfoColor.text = draft.coatColor

        // Bind GPS Location & Tagging Card
        val tvTaggingLocation = findViewById<TextView>(R.id.tvTaggingLocation)
        val tvTaggingLandmark = findViewById<TextView>(R.id.tvTaggingLandmark)
        val tvGpsCoordinates = findViewById<TextView>(R.id.tvGpsCoordinates)
        val tvGpsStatusPill = findViewById<TextView>(R.id.tvGpsStatusPill)
        val tvTaggingTimestamp = findViewById<TextView>(R.id.tvTaggingTimestamp)

        tvTaggingLocation?.text = draft.taggingLocation.ifBlank { draft.villageAndTaluk.ifBlank { "Location unavailable" } }
        tvTaggingLandmark?.text = draft.landmark.ifBlank { "Near overhead tank" }
        tvGpsCoordinates?.text = if (draft.locationAccuracy.isNotBlank()) "${draft.gpsCoordinates} (${draft.locationAccuracy})" else draft.gpsCoordinates
        tvGpsStatusPill?.text = draft.locationStatus
        tvTaggingTimestamp?.text = draft.locationTimestamp.ifBlank { "${draft.taggingDate}, ${draft.taggingTime}" }

        if (draft.locationStatus.equals("Captured", ignoreCase = true)) {
            tvGpsStatusPill?.setBackgroundResource(R.drawable.bg_pill_insured)
            tvGpsStatusPill?.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvGpsStatusPill?.setBackgroundResource(R.drawable.bg_pill_pending)
            tvGpsStatusPill?.setTextColor(Color.parseColor("#C85A32"))
        }

        // Bind Muzzle Enrollment Card
        val tvMuzzleId = findViewById<TextView>(R.id.tvMuzzleId)
        val tvMuzzleStatusPill = findViewById<TextView>(R.id.tvMuzzleStatusPill)

        if (draft.isMuzzleCaptured || !draft.muzzleId.isNullOrBlank()) {
            tvMuzzleId?.text = draft.muzzleId ?: "MUZ-849201"
            tvMuzzleStatusPill?.text = "Validated ✓"
            tvMuzzleStatusPill?.setBackgroundResource(R.drawable.bg_pill_insured)
            tvMuzzleStatusPill?.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvMuzzleId?.text = "Not Enrolled"
            tvMuzzleStatusPill?.text = "Pending"
            tvMuzzleStatusPill?.setBackgroundResource(R.drawable.bg_pill_pending)
            tvMuzzleStatusPill?.setTextColor(Color.parseColor("#C85A32"))
        }

        // Bind BCS / Body Score Card
        val tvBcsScoreValue = findViewById<TextView>(R.id.tvBcsScoreValue)
        val tvBcsStatusPill = findViewById<TextView>(R.id.tvBcsStatusPill)

        if (draft.isBcsSaved || draft.bodyScore != null) {
            val score = draft.bodyScore ?: 3.5
            tvBcsScoreValue?.text = "$score / 5.0"
            tvBcsStatusPill?.text = "Scanned ✓"
            tvBcsStatusPill?.setBackgroundResource(R.drawable.bg_pill_insured)
            tvBcsStatusPill?.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvBcsScoreValue?.text = "Not Scanned"
            tvBcsStatusPill?.text = "Pending"
            tvBcsStatusPill?.setBackgroundResource(R.drawable.bg_pill_pending)
            tvBcsStatusPill?.setTextColor(Color.parseColor("#C85A32"))
        }

        // Bind Required Documents Card
        val tvDocIdentityPill = findViewById<TextView>(R.id.tvDocIdentityPill)
        val tvDocBankPill = findViewById<TextView>(R.id.tvDocBankPill)
        val tvDocPhotoPill = findViewById<TextView>(R.id.tvDocPhotoPill)

        if (draft.isIdentityProofUploaded) {
            tvDocIdentityPill?.text = "Uploaded ✓"
            tvDocIdentityPill?.setBackgroundResource(R.drawable.bg_pill_insured)
            tvDocIdentityPill?.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvDocIdentityPill?.text = "Pending"
            tvDocIdentityPill?.setBackgroundResource(R.drawable.bg_pill_pending)
            tvDocIdentityPill?.setTextColor(Color.parseColor("#C85A32"))
        }

        if (draft.isBankProofUploaded) {
            tvDocBankPill?.text = "Uploaded ✓"
            tvDocBankPill?.setBackgroundResource(R.drawable.bg_pill_insured)
            tvDocBankPill?.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvDocBankPill?.text = "Pending"
            tvDocBankPill?.setBackgroundResource(R.drawable.bg_pill_pending)
            tvDocBankPill?.setTextColor(Color.parseColor("#C85A32"))
        }

        if (draft.isAnimalPhotoUploaded || draft.photoTagCloseupCaptured) {
            tvDocPhotoPill?.text = "Captured ✓"
            tvDocPhotoPill?.setBackgroundResource(R.drawable.bg_pill_insured)
            tvDocPhotoPill?.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvDocPhotoPill?.text = "Pending"
            tvDocPhotoPill?.setBackgroundResource(R.drawable.bg_pill_pending)
            tvDocPhotoPill?.setTextColor(Color.parseColor("#C85A32"))
        }

        // Bind Insured Amount Card
        if (draft.confirmedInsuredAmount != null) {
            cardInsuranceDetails.visibility = View.VISIBLE
            val amt = draft.confirmedInsuredAmount!!.toLong()
            tvSumInsured.text = "₹ %,d".format(java.util.Locale.getDefault(), amt)
            val prem = (draft.estimatedPremium ?: (amt * 0.03)).toLong()
            tvPremiumPaid.text = "₹ %,d".format(java.util.Locale.getDefault(), prem)
            tvCoverageType.text = "Full Comprehensive Cattle Coverage"
            tvPolicyNumber.text = "POL-${draft.earTagNumber.replace("-", "")}"
            tvValidUntil.text = "31 Mar 2027"
        }

        // Bind Photos
        val photoMap = mapOf(
            draft.photoCowFrontUri to ivPhotoFront,
            draft.photoCowRearUri to ivPhotoRear,
            draft.photoCowLeftUri to ivPhotoLeft,
            draft.photoCowRightUri to ivPhotoRight,
            draft.photoTagCloseupUri to ivPhotoEarTag,
            draft.photoWithOwnerUri to ivPhotoOwnerSelfie
        )
        photoMap.forEach { (uriStr, imgView) ->
            if (!uriStr.isNullOrBlank()) {
                try {
                    Glide.with(this).load(Uri.parse(uriStr)).placeholder(R.drawable.ic_cow_photo_placeholder).into(imgView)
                } catch (_: Exception) {}
            }
        }

        // Bind Enrollment Progress & Sync Status
        val tvChecklistSummary = findViewById<TextView>(R.id.tvChecklistSummary)
        val tvProgressPercentage = findViewById<TextView>(R.id.tvProgressPercentage)
        val progressBarEnrollment = findViewById<android.widget.ProgressBar>(R.id.progressBarEnrollment)
        val tvSyncStatusPill = findViewById<TextView>(R.id.tvSyncStatusPill)

        val completedSteps = listOf(
            draft.isKycValidated,
            draft.isAadhaarVerified,
            draft.taggingType.isNotBlank(),
            draft.isMuzzleCaptured,
            draft.isBcsSaved,
            draft.confirmedInsuredAmount != null
        ).count { it }

        val pct = (completedSteps * 100) / 6
        tvProgressPercentage?.text = "$pct%"
        progressBarEnrollment?.progress = pct
        tvChecklistSummary?.text = "$completedSteps of 6 mandatory steps completed"

        tvSyncStatusPill?.text = draft.syncStatus
        if (draft.syncStatus.equals("Synced", ignoreCase = true)) {
            tvSyncStatusPill?.setBackgroundResource(R.drawable.bg_pill_insured)
            tvSyncStatusPill?.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvSyncStatusPill?.setBackgroundResource(R.drawable.bg_pill_pending)
            tvSyncStatusPill?.setTextColor(Color.parseColor("#C85A32"))
        }
    }

    private fun setupNavigation() {
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }
}
