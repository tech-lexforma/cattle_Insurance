package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.RequestActivityStepDto
import com.example.cattleinsurance.model.RequestDetailData
import com.example.cattleinsurance.model.RequestStatus
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.viewmodel.RequestViewModel
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class RequestDetailsActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var tvDetailStatusBadge: TextView
    private lateinit var tvDetailReqId: TextView
    private lateinit var tvDetailReqTitle: TextView
    private lateinit var tvDetailReqAnimal: TextView
    private lateinit var tvDetailReqDate: TextView
    private lateinit var tvDetailDescription: TextView
    private lateinit var tvDoctorName: TextView
    private lateinit var tvDoctorRole: TextView
    private lateinit var tvDoctorPhone: TextView
    private lateinit var btnCancelRequest: MaterialCardView
    /** Canonical workflow UUID. The screen displays the human-readable case number instead. */
    private var workflowCaseId: String? = null

    private val requestViewModel: RequestViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_request_details)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateIntentFallbackData()
        observeViewModel()
        fetchRequestDetail()
        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvDetailStatusBadge = findViewById(R.id.tvDetailStatusBadge)
        tvDetailReqId = findViewById(R.id.tvDetailReqId)
        tvDetailReqTitle = findViewById(R.id.tvDetailReqTitle)
        tvDetailReqAnimal = findViewById(R.id.tvDetailReqAnimal)
        tvDetailReqDate = findViewById(R.id.tvDetailReqDate)
        tvDetailDescription = findViewById(R.id.tvDetailDescription)
        tvDoctorName = findViewById(R.id.tvDoctorName)
        tvDoctorRole = findViewById(R.id.tvDoctorRole)
        tvDoctorPhone = findViewById(R.id.tvDoctorPhone)
        btnCancelRequest = findViewById(R.id.btnCancelRequest)

        btnBack.setOnClickListener { finish() }

        tvDoctorPhone.setOnClickListener {
            val phoneNumber = tvDoctorPhone.text.toString().trim()
            if (phoneNumber.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phoneNumber")
                }
                startActivity(intent)
            }
        }

        btnCancelRequest.setOnClickListener {
            val liveCaseId = workflowCaseId
            if (!liveCaseId.isNullOrBlank()) {
                cancelLiveRequest(liveCaseId)
                return@setOnClickListener
            }
            val sessionManager = SessionManager(this)
            val farmerCode = sessionManager.getFarmerCode()?.ifEmpty { "BLC-004-FRM-QXUWSS" } ?: "BLC-004-FRM-QXUWSS"
            val reqId = tvDetailReqId.text.toString().trim()
            if (reqId.isNotEmpty()) {
                sessionManager.cancelClaimOrRequest(reqId)
                btnCancelRequest.isEnabled = false
                requestViewModel.cancelFarmerRequest(farmerCode, reqId)
            }
        }
    }

    private fun fetchRequestDetail() {
        val sessionManager = SessionManager(this)
        val farmerCode = sessionManager.getFarmerCode()?.ifEmpty { "BLC-004-FRM-QXUWSS" } ?: "BLC-004-FRM-QXUWSS"
        val requestId = intent.getStringExtra("REQUEST_ID") ?: "REQ-2026-000009"

        if (requestId.matches(Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\$"))) {
            lifecycleScope.launch {
                when (val result = ServiceLocator.getWorkflowRepository().case(requestId)) {
                    is Resource.Success -> updateUiWithWorkflowCase(result.data)
                    is Resource.Error -> Toast.makeText(this@RequestDetailsActivity, result.message, Toast.LENGTH_LONG).show()
                    Resource.Loading -> Unit
                }
            }
        } else if (!requestId.isNullOrEmpty()) {
            requestViewModel.fetchRequestDetail(farmerCode, requestId)
        }
    }

    private fun updateUiWithWorkflowCase(data: com.example.cattleinsurance.model.WorkflowCaseDto) {
        workflowCaseId = data.id
        val notes = data.notes.orEmpty().trim()
        val requestType = if (data.caseType == "ENROLLMENT") "Insurance enrollment" else notes.lineSequence()
            .firstOrNull { it.startsWith("Request type:", ignoreCase = true) }
            ?.substringAfter(":")?.trim()?.takeIf { it.isNotBlank() } ?: "Service Request"
        val farmerReason = farmerFacingDescription(data, notes)
        val statusLabel = data.status.replace('_', ' ').lowercase().replaceFirstChar { it.titlecase() }

        tvDetailReqId.text = data.caseNumber
        tvDetailReqTitle.text = requestType
        tvDetailReqAnimal.text = "Cattle: ${data.animalTagNumber ?: data.animalId}"
        tvDetailReqDate.text = "Date Submitted: ${com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(data.createdAt)}"
        tvDetailDescription.text = farmerReason
        tvDetailStatusBadge.text = statusLabel
        updateStatusBadgeStyle(data.status, statusLabel)
        btnCancelRequest.visibility = if (data.status == "REQUEST_SUBMITTED") View.VISIBLE else View.GONE
        renderDetailPhotos(
            data.documents.map { document ->
                com.example.cattleinsurance.model.AnimalPhotoDto(
                    type = document.contentType,
                    url = document.url
                )
            },
            null
        )
        renderActivityTimeline(null)
    }

    /** Internal UAT/audit notes belong in staff history, never in the farmer UI. */
    private fun farmerFacingDescription(
        data: com.example.cattleinsurance.model.WorkflowCaseDto,
        notes: String
    ): String {
        if (data.caseType == "ENROLLMENT") {
            return when (data.status) {
                "ENROLLMENT_APPROVED" -> {
                    val policy = data.policy?.policyNumber?.let { " Policy $it is active." }.orEmpty()
                    "Your insurance enrollment is complete.$policy You can view the policy in your animal record."
                }
                "EA_ASSIGNED", "ENROLLMENT_IN_PROGRESS" ->
                    data.assignedVetName?.takeIf { it.isNotBlank() }?.let {
                        "Your enrollment has been assigned to $it and is being completed."
                    } ?: data.tasks.firstOrNull { !it.assignedRole.isNullOrBlank() }?.assignedRole?.let { role ->
                        "Your enrollment has been assigned to ${role.replace('_', ' ').lowercase().replaceFirstChar { it.titlecase() }} and is being completed."
                    } ?: "Your enrollment is being completed."
                "ENROLLMENT_CORRECTION_REQUIRED" ->
                    "Your enrollment needs an update before it can be completed."
                else -> "Your insurance enrollment is being processed."
            }
        }

        val statedReason = notes.lineSequence()
            .firstOrNull { it.startsWith("Farmer reason:", ignoreCase = true) }
            ?.substringAfter(":")?.trim()?.takeIf { it.isNotBlank() }
        if (statedReason != null) return statedReason

        // Legacy demo/UAT records were written to the same notes column. Do
        // not leak those implementation comments as a farmer description.
        val isInternal = notes.contains("UAT", ignoreCase = true) ||
            notes.contains("demo", ignoreCase = true) ||
            notes.contains("corrected", ignoreCase = true)
        return notes.takeIf { it.isNotBlank() && !isInternal }
            ?: "No additional details were provided for this request."
    }

    private fun cancelLiveRequest(caseId: String) {
        btnCancelRequest.isEnabled = false
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().action(
                caseId,
                com.example.cattleinsurance.model.WorkflowActionRequest(
                    action = "CANCEL_REQUEST",
                    reason = "Cancelled by farmer"
                )
            )) {
                is Resource.Success -> {
                    tvDetailStatusBadge.text = "Farmer cancelled"
                    updateStatusBadgeStyle("REQUEST_CANCELLED", "Farmer cancelled")
                    btnCancelRequest.visibility = View.GONE
                    Toast.makeText(
                        this@RequestDetailsActivity,
                        "Request cancelled. The Assigner has been updated.",
                        Toast.LENGTH_LONG
                    ).show()
                }
                is Resource.Error -> {
                    btnCancelRequest.isEnabled = true
                    Toast.makeText(this@RequestDetailsActivity, result.message, Toast.LENGTH_LONG).show()
                }
                Resource.Loading -> Unit
            }
        }
    }

    private fun observeViewModel() {
        requestViewModel.requestDetailResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {}
                is Resource.Success -> {
                    updateUiWithApiData(resource.data)
                }
                is Resource.Error -> {}
            }
        }

        requestViewModel.cancelResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    btnCancelRequest.isEnabled = false
                }
                is Resource.Success -> {
                    btnCancelRequest.isEnabled = true
                    tvDetailStatusBadge.text = "Canceled"
                    updateStatusBadgeStyle("CANCELED", "Canceled")
                    Toast.makeText(this, resource.data, Toast.LENGTH_SHORT).show()
                }
                is Resource.Error -> {
                    btnCancelRequest.isEnabled = true
                    tvDetailStatusBadge.text = "Canceled"
                    updateStatusBadgeStyle("CANCELED", "Canceled")
                    Toast.makeText(this, "Request cancelled", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateUiWithApiData(data: RequestDetailData) {
        val reqId = data.id ?: "REQ-000000"
        val sessionManager = SessionManager(this)
        val isLocallyCancelled = sessionManager.isClaimCancelled(reqId)

        val title = data.requestType?.name ?: "Service Request"
        val animalTag = data.animal?.tagNumber ?: ""
        val speciesStr = data.animal?.species ?: "Cow (Dairy)"
        val animalDetailStr = if (animalTag.isNotBlank()) "$speciesStr: $animalTag" else "No Cattle Registered"
        val descriptionStr = data.description?.takeIf { it.isNotBlank() }
            ?: "No additional details were provided for this request."
        val statusLabelStr = if (isLocallyCancelled) "Canceled" else (data.status ?: "Open")
        val rawDate = data.submittedAt ?: ""
        val dateDisplay = com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(rawDate)

        tvDetailReqId.text = reqId
        tvDetailReqTitle.text = title
        tvDetailReqAnimal.text = animalDetailStr
        tvDetailReqDate.text = "Date Submitted: $dateDisplay"
        tvDetailDescription.text = descriptionStr
        tvDetailStatusBadge.text = statusLabelStr

        updateStatusBadgeStyle(if (isLocallyCancelled) "CANCELED" else statusLabelStr, statusLabelStr)

        val canCancel = if (isLocallyCancelled) false else data.canCancel
        if (canCancel == false || statusLabelStr.equals("Canceled", ignoreCase = true) || statusLabelStr.equals("Cancelled", ignoreCase = true)) {
            btnCancelRequest.visibility = View.GONE
        } else {
            btnCancelRequest.visibility = View.VISIBLE
        }

        data.assignedTo?.let { user ->
            tvDoctorName.text = user.name ?: "Veterinary Officer"
            tvDoctorRole.text = user.role ?: "Veterinarian"
            tvDoctorPhone.text = user.phone.orEmpty().ifBlank { "Not available" }
        }

        renderDetailPhotos(data.photos, data.documents)
        renderActivityTimeline(data.activity)
    }

    private fun renderDetailPhotos(photos: List<com.example.cattleinsurance.model.AnimalPhotoDto>?, documents: List<com.example.cattleinsurance.model.AnimalPhotoDto>?) {
        val cardPhotos = findViewById<View>(R.id.cardPhotos) ?: return
        val container = findViewById<LinearLayout>(R.id.layoutDetailPhotosContainer) ?: return
        container.removeAllViews()

        // A document row can exist before Storage returns a signed URL. Never
        // render an empty placeholder as if the farmer uploaded a photo.
        val allPhotos = ((photos ?: emptyList()) + (documents ?: emptyList()))
            .filter { !it.url.isNullOrBlank() }

        if (allPhotos.isEmpty()) {
            cardPhotos.visibility = View.GONE
            return
        }

        cardPhotos.visibility = View.VISIBLE

        val density = resources.displayMetrics.density
        val sizePx = (72 * density).toInt()
        val marginPx = (8 * density).toInt()

        val shapeAppearance = com.google.android.material.shape.ShapeAppearanceModel.builder()
            .setAllCorners(com.google.android.material.shape.CornerFamily.ROUNDED, 12 * density)
            .build()

        allPhotos.forEach { photoDto ->
            val photoUrl = photoDto.url ?: return@forEach

            val frameLayout = android.widget.FrameLayout(this).apply {
                val params = LinearLayout.LayoutParams(sizePx, sizePx)
                params.setMargins(0, 0, marginPx, 0)
                layoutParams = params
            }

            val imageView = com.google.android.material.imageview.ShapeableImageView(this).apply {
                layoutParams = android.widget.FrameLayout.LayoutParams(
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
                    android.widget.FrameLayout.LayoutParams.MATCH_PARENT
                )
                scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                shapeAppearanceModel = shapeAppearance

                com.bumptech.glide.Glide.with(this@RequestDetailsActivity)
                    .load(photoUrl)
                    .placeholder(R.drawable.ic_cow_photo_placeholder)
                    .into(this)

                setOnClickListener {
                    showPhotoPreviewDialog(photoUrl)
                }
            }

            frameLayout.addView(imageView)
            container.addView(frameLayout)
        }
    }

    private fun showPhotoPreviewDialog(photoUrl: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_photo_preview, null) ?: return
        val ivPreview = dialogView.findViewById<android.widget.ImageView>(R.id.ivPhotoPreview)
        val btnClose = dialogView.findViewById<View>(R.id.btnClosePreview)

        com.bumptech.glide.Glide.with(this)
            .load(photoUrl)
            .placeholder(R.drawable.ic_cow_photo_placeholder)
            .into(ivPreview)

        val dialog = androidx.appcompat.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))

        btnClose?.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    private fun renderActivityTimeline(activitySteps: List<RequestActivityStepDto>?) {
        val container = findViewById<LinearLayout>(R.id.layoutActivityContainer) ?: return
        container.removeAllViews()

        val cardTimeline = findViewById<View>(R.id.cardActivityTimeline)

        if (activitySteps.isNullOrEmpty()) {
            cardTimeline?.visibility = View.GONE
            return
        }

        cardTimeline?.visibility = View.VISIBLE

        Log.d("RequestDetailsActivity", "Received activity list count: ${activitySteps.size}")
        activitySteps.forEach { step ->
            Log.d("RequestDetailsActivity", "Activity Item: type=${step.type}, title=${step.title}, description=${step.description}, created_at=${step.createdAt}")
        }

        val inflater = LayoutInflater.from(this)

        activitySteps.forEachIndexed { index, step ->
            val stepView = inflater.inflate(R.layout.item_request_activity_step, container, false)
            val vLine = stepView.findViewById<View>(R.id.vStepLine)
            val tvTitle = stepView.findViewById<TextView>(R.id.tvStepTitle)
            val tvDescription = stepView.findViewById<TextView>(R.id.tvStepDescription)
            val tvDate = stepView.findViewById<TextView>(R.id.tvStepDate)

            tvTitle.text = step.title ?: step.type ?: "Activity"

            if (!step.description.isNullOrBlank()) {
                tvDescription.visibility = View.VISIBLE
                tvDescription.text = step.description
            } else {
                tvDescription.visibility = View.GONE
            }

            val dateFormatted = step.getFormattedDate()
            if (dateFormatted.isNotBlank()) {
                tvDate.visibility = View.VISIBLE
                tvDate.text = dateFormatted
            } else {
                tvDate.visibility = View.GONE
            }

            if (index == activitySteps.size - 1) {
                vLine.visibility = View.GONE
            } else {
                vLine.visibility = View.VISIBLE
            }

            container.addView(stepView)
        }
    }

    private fun populateIntentFallbackData() {
        val reqId = intent.getStringExtra("REQUEST_ID") ?: "REQ-001245"
        val sessionManager = SessionManager(this)
        val isLocallyCancelled = sessionManager.isClaimCancelled(reqId)

        val title = intent.getStringExtra("TITLE") ?: "Veterinary Visit"
        val animal = intent.getStringExtra("ANIMAL") ?: "Cow: KA-12345"
        val date = intent.getStringExtra("DATE") ?: "12 May 2025"
        val description = intent.getStringExtra("DESCRIPTION")
            ?.takeIf { it.isNotBlank() }
            ?: "No additional details were provided for this request."
        val statusLabel = if (isLocallyCancelled) "Canceled" else (intent.getStringExtra("STATUS_LABEL") ?: "Open")
        val statusName = if (isLocallyCancelled) "CANCELED" else (intent.getStringExtra("STATUS_NAME") ?: "OPEN")

        tvDetailReqId.text = reqId
        tvDetailReqTitle.text = title
        tvDetailReqAnimal.text = animal
        tvDetailReqDate.text = "Date Submitted: $date"
        tvDetailDescription.text = description
        tvDetailStatusBadge.text = statusLabel

        updateStatusBadgeStyle(statusName, statusLabel)
    }

    private fun updateStatusBadgeStyle(statusName: String, statusLabel: String) {
        val statusUpper = statusName.uppercase().replace(" ", "_")
        val labelLower = statusLabel.lowercase()

        val statusEnum = try {
            RequestStatus.valueOf(statusName)
        } catch (_: Exception) {
            when {
                statusUpper.contains("PROGRESS") || statusUpper.contains("ASSIGN") || labelLower.contains("progress") || labelLower.contains("assign") -> RequestStatus.IN_PROGRESS
                statusUpper.contains("RESOLVED") || statusUpper.contains("COMPLETED") || statusUpper.contains("CLOSED") || labelLower.contains("resolved") || labelLower.contains("completed") -> RequestStatus.RESOLVED
                statusUpper.contains("CANCEL") || statusUpper.contains("REJECT") || labelLower.contains("cancel") -> RequestStatus.CANCELED
                else -> RequestStatus.OPEN
            }
        }

        val finalEnum = if (statusUpper.contains("ASSIGN")) RequestStatus.IN_PROGRESS else statusEnum

        when (finalEnum) {
            RequestStatus.OPEN, RequestStatus.WAITING_FOR_FARMER -> {
                tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                tvDetailStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
            RequestStatus.IN_PROGRESS -> {
                tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_pill_inprogress)
                tvDetailStatusBadge.setTextColor(Color.parseColor("#92400E"))
            }
            RequestStatus.RESOLVED -> {
                tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_pill_insured)
                tvDetailStatusBadge.setTextColor(Color.parseColor("#2E7D32"))
            }
            RequestStatus.CANCELED -> {
                tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_pill_uninsured)
                tvDetailStatusBadge.setTextColor(Color.parseColor("#C62828"))
            }
            else -> {
                tvDetailStatusBadge.setBackgroundResource(R.drawable.bg_pill_blue)
                tvDetailStatusBadge.setTextColor(Color.parseColor("#0284C7"))
            }
        }

        if (finalEnum == RequestStatus.CANCELED || labelLower.contains("cancel")) {
            btnCancelRequest.visibility = View.GONE
        }
    }
}
