package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.NewAnimalDraft
import com.example.cattleinsurance.model.WorkflowCreateRequest
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.ui.RoleSelectionActivity
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.ShapeAppearanceModel
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class RaiseRequestStep4Activity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var tvSummaryType: TextView
    private lateinit var layoutSummaryAnimalContainer: LinearLayout
    private lateinit var tvSummaryAnimal: TextView
    private lateinit var layoutSummaryTransferContainer: LinearLayout
    private lateinit var tvSummaryTransferDetails: TextView
    private lateinit var tvSummaryDescription: TextView
    private lateinit var layoutSummaryPhotoPreviewContainer: LinearLayout
    private lateinit var btnSubmitRequest: Button

    private var hasAnimals: Boolean = true

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_raise_request_step4)

        NavigationUtils.applyWindowInsets(this)

        hasAnimals = intent.getBooleanExtra("HAS_ANIMALS", true)

        initializeViews()
        setupStepperIndicator()
        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSummaryType = findViewById(R.id.tvSummaryType)
        layoutSummaryAnimalContainer = findViewById(R.id.layoutSummaryAnimalContainer)
        tvSummaryAnimal = findViewById(R.id.tvSummaryAnimal)
        layoutSummaryTransferContainer = findViewById(R.id.layoutSummaryTransferContainer)
        tvSummaryTransferDetails = findViewById(R.id.tvSummaryTransferDetails)
        tvSummaryDescription = findViewById(R.id.tvSummaryDescription)
        layoutSummaryPhotoPreviewContainer = findViewById(R.id.layoutSummaryPhotoPreviewContainer)
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest)

        val selectedType = intent.getStringExtra("SELECTED_TYPE") ?: getString(R.string.requestTypeInsuranceRenewal)
        val selectedTypeCode = intent.getStringExtra("SELECTED_TYPE_CODE") ?: "insurance_renewal_or_new"
        val selectedTypeId = intent.getStringExtra("SELECTED_TYPE_ID") ?: "2"
        val selectedCattleTag = intent.getStringExtra("SELECTED_CATTLE_TAG") ?: ""
        val selectedCattleSpecies = intent.getStringExtra("SELECTED_CATTLE_SPECIES") ?: ""
        val description = intent.getStringExtra("DESCRIPTION").orEmpty().trim()
        val transferName = intent.getStringExtra("TRANSFER_FARMER_NAME") ?: ""
        val transferCode = intent.getStringExtra("TRANSFER_FARMER_CODE") ?: ""
        val attachedUris = intent.getStringArrayListExtra("ATTACHED_URIS") ?: arrayListOf()

        tvSummaryType.text = selectedType
        tvSummaryDescription.text = description.ifBlank { "No additional details provided." }

        if (selectedCattleTag.isNotBlank() && selectedCattleTag != "N/A") {
            layoutSummaryAnimalContainer.visibility = View.VISIBLE
            tvSummaryAnimal.text = if (selectedCattleTag == RaiseRequestStep1Activity.NEW_CATTLE_TAG) {
                "Newly bought cattle — ear tag will be captured during enrollment"
            } else {
                val speciesPart = if (selectedCattleSpecies.isNotBlank()) " ($selectedCattleSpecies)" else ""
                "$selectedCattleTag$speciesPart"
            }
        } else {
            layoutSummaryAnimalContainer.visibility = View.GONE
        }

        if (selectedTypeCode == "animal_transfer") {
            layoutSummaryTransferContainer.visibility = View.VISIBLE
            val nameDisp = if (transferName.isNotBlank()) transferName else "Not Provided"
            val codeDisp = if (transferCode.isNotBlank()) transferCode else "Not Provided"
            tvSummaryTransferDetails.text = "Name: $nameDisp | ID: $codeDisp"
        } else {
            layoutSummaryTransferContainer.visibility = View.GONE
        }

        renderSummaryPhotoPreviews(attachedUris)

        btnBack.setOnClickListener { finish() }

        btnSubmitRequest.setOnClickListener {
            val descriptionText = description.ifBlank { "No additional details provided." }

            val sessionManager = SessionManager(this)
            // An activity can be restored from Android's task stack after its
            // authenticated session has expired or after an app update. Never
            // send a request without a token and leave the farmer on a stale
            // review page; take them through the normal sign-in entry point.
            if (sessionManager.getAccessToken().isNullOrBlank()) {
                Toast.makeText(this, "Please sign in to submit your request.", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, RoleSelectionActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                })
                finish()
                return@setOnClickListener
            }
            val isNewCattle = selectedCattleTag == RaiseRequestStep1Activity.NEW_CATTLE_TAG
            val animalId = selectedCattleTag.takeIf { it.isNotBlank() && it != "N/A" && !isNewCattle }
            if (animalId == null && !isNewCattle) {
                Toast.makeText(this, "Select an animal or choose newly bought cattle before submitting this request.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            btnSubmitRequest.isEnabled = false
            btnSubmitRequest.text = "Submitting..."
            lifecycleScope.launch {
                when (val result = ServiceLocator.getWorkflowRepository().create(
                    WorkflowCreateRequest(
                        caseType = "SERVICE_REQUEST",
                        farmerId = sessionManager.getFarmerId().orEmpty(),
                        animalId = animalId.orEmpty(),
                        requestPurpose = selectedTypeCode,
                        newAnimal = if (isNewCattle) NewAnimalDraft() else null,
                        notes = "Request type: $selectedType\nFarmer reason: $descriptionText"
                    )
                )) {
                    is Resource.Success -> {
                        val requestId = result.data.data?.takeIf { it.isJsonObject }?.asJsonObject?.get("id")?.asString.orEmpty()
                        val failedUploads = uploadEvidence(requestId, attachedUris)
                        val confirmation = if (failedUploads == 0) {
                            "Request submitted successfully"
                        } else {
                            "Request submitted. $failedUploads attachment(s) could not upload; retry from request details."
                        }
                        Toast.makeText(this@RaiseRequestStep4Activity, confirmation, Toast.LENGTH_LONG).show()
                        startActivity(Intent(this@RaiseRequestStep4Activity, RequestSuccessActivity::class.java).putExtra("REQUEST_ID", requestId))
                        finish()
                    }
                    is Resource.Error -> {
                        btnSubmitRequest.isEnabled = true
                        btnSubmitRequest.text = getString(R.string.submitRequest)
                        Toast.makeText(this@RaiseRequestStep4Activity, result.message, Toast.LENGTH_LONG).show()
                    }
                    Resource.Loading -> Unit
                }
            }
        }
    }

    /** Each attachment is stored against the newly-created canonical workflow case. */
    private suspend fun uploadEvidence(caseId: String, uriStrings: List<String>): Int {
        if (caseId.isBlank() || uriStrings.isEmpty()) return 0
        var failures = 0
        uriStrings.forEachIndexed { index, value ->
            try {
                val uri = Uri.parse(value)
                val suffix = if (contentResolver.getType(uri) == "application/pdf") "pdf" else "jpg"
                val file = File(cacheDir, "request_${caseId}_${index}.$suffix")
                contentResolver.openInputStream(uri)?.use { input -> file.outputStream().use(input::copyTo) }
                    ?: throw IllegalStateException("Attachment could not be read")
                val mime = contentResolver.getType(uri) ?: "image/jpeg"
                val body = file.asRequestBody(mime.toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("evidence_file", file.name, body)
                val result = ServiceLocator.getWorkflowRepository().uploadEvidence(
                    caseId.toRequestBody("text/plain".toMediaTypeOrNull()), part
                )
                if (result !is Resource.Success) failures++
                file.delete()
            } catch (_: Exception) {
                failures++
            }
        }
        return failures
    }

    private fun renderSummaryPhotoPreviews(uriStrings: List<String>) {
        layoutSummaryPhotoPreviewContainer.removeAllViews()

        val density = resources.displayMetrics.density
        val sizePx = (64 * density).toInt()
        val marginPx = (8 * density).toInt()

        if (uriStrings.isEmpty()) {
            val placeholderCard = MaterialCardView(this).apply {
                layoutParams = LinearLayout.LayoutParams(sizePx, sizePx)
                setCardBackgroundColor(Color.parseColor("#F8F3EC"))
                radius = 12 * density
                strokeColor = Color.parseColor("#E8E0D5")
                strokeWidth = (1 * density).toInt()

                val placeholderIcon = ImageView(this@RaiseRequestStep4Activity).apply {
                    layoutParams = FrameLayout.LayoutParams((32 * density).toInt(), (32 * density).toInt()).apply {
                        gravity = Gravity.CENTER
                    }
                    setImageResource(R.drawable.ic_cow_photo_placeholder)
                }
                addView(placeholderIcon)
            }
            layoutSummaryPhotoPreviewContainer.addView(placeholderCard)
            return
        }

        val shapeAppearance = ShapeAppearanceModel.builder()
            .setAllCorners(CornerFamily.ROUNDED, 12 * density)
            .build()

        uriStrings.forEach { uriStr ->
            val uri = Uri.parse(uriStr)
            val isPdf = isPdfUri(uri)

            val frameLayout = FrameLayout(this).apply {
                val params = LinearLayout.LayoutParams(sizePx, sizePx)
                params.setMargins(0, 0, marginPx, 0)
                layoutParams = params
            }

            if (isPdf) {
                val pdfCard = MaterialCardView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
                    setCardBackgroundColor(Color.parseColor("#FFEBEE"))
                    radius = 12 * density
                    strokeColor = Color.parseColor("#FFCDD2")
                    strokeWidth = (1 * density).toInt()

                    val pdfText = TextView(this@RaiseRequestStep4Activity).apply {
                        layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
                            gravity = Gravity.CENTER
                        }
                        text = "📄\nPDF"
                        textSize = 12f
                        gravity = Gravity.CENTER
                        setTextColor(Color.parseColor("#C62828"))
                        setTypeface(null, Typeface.BOLD)
                    }
                    addView(pdfText)
                }
                frameLayout.addView(pdfCard)
            } else {
                val imageView = ShapeableImageView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    shapeAppearanceModel = shapeAppearance
                    setImageURI(uri)
                }
                frameLayout.addView(imageView)
            }

            layoutSummaryPhotoPreviewContainer.addView(frameLayout)
        }
    }

    private fun isPdfUri(uri: Uri): Boolean {
        val type = contentResolver.getType(uri)
        if (type?.contains("pdf", ignoreCase = true) == true) return true
        val path = uri.path ?: uri.toString()
        return path.contains(".pdf", ignoreCase = true)
    }

    private fun setupStepperIndicator() {
        // Step 4 in 4-step flow OR Step 3 in 3-step flow
        val currentStep = if (hasAnimals) 4 else 3
        NavigationUtils.setupStepper(this, hasAnimals = hasAnimals, currentStep = currentStep)
    }
}
