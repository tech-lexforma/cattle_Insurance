package com.example.cattleinsurance.ui.assigner

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.AssignerRequestItemDto
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.AssignerViewModel
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class AssignerRequestDetailActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var tvDetailReqId: TextView
    private lateinit var tvDetailReqType: TextView
    private lateinit var tvDetailSubmittedDate: TextView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerId: TextView
    private lateinit var tvVillage: TextView
    private lateinit var tvCooperative: TextView
    private lateinit var tvPhone: TextView
    private lateinit var tvCattleTag: TextView
    private lateinit var tvCattleBreed: TextView
    private lateinit var tvCattleAge: TextView
    private lateinit var tvDescription: TextView
    private lateinit var btnCancel: MaterialCardView
    private lateinit var btnAssignVet: Button

    private val viewModel: AssignerViewModel by viewModels()
    private var requestId: String = ""
    private var currentRequest: AssignerRequestItemDto? = null
    private var workflowCaseId: String? = null
    private var workflowStatus: String = ""
    private var workflowCaseType: String = ""

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assigner_request_detail)

        NavigationUtils.applyWindowInsets(this)

        requestId = intent.getStringExtra("REQUEST_ID") ?: ""

        initializeViews()
        populateIntentData()
        setupClickListeners()
        observeDetailState()

        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    override fun onResume() {
        super.onResume()
        if (isWorkflowCaseId(requestId)) {
            loadWorkflowCase(requestId)
        } else if (requestId.isNotBlank()) {
            viewModel.loadRequestDetail(requestId)
            viewModel.loadAssignmentDetails(requestId)
            viewModel.loadAssignmentHistory(requestId)
        }
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvDetailReqId = findViewById(R.id.tvDetailReqId)
        tvDetailReqType = findViewById(R.id.tvDetailReqType)
        tvDetailSubmittedDate = findViewById(R.id.tvDetailSubmittedDate)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvFarmerId = findViewById(R.id.tvFarmerId)
        tvVillage = findViewById(R.id.tvVillage)
        tvCooperative = findViewById(R.id.tvCooperative)
        tvPhone = findViewById(R.id.tvPhone)
        tvCattleTag = findViewById(R.id.tvCattleTag)
        tvCattleBreed = findViewById(R.id.tvCattleBreed)
        tvCattleAge = findViewById(R.id.tvCattleAge)
        tvDescription = findViewById(R.id.tvDescription)
        btnCancel = findViewById(R.id.btnCancel)
        btnAssignVet = findViewById(R.id.btnAssignVet)
    }

    private fun populateIntentData() {
        val reqId = intent.getStringExtra("REQUEST_ID") ?: "-"
        val title = intent.getStringExtra("TITLE") ?: "-"
        val farmer = intent.getStringExtra("FARMER_NAME") ?: "-"
        val tag = intent.getStringExtra("CATTLE_TAG") ?: "-"
        val date = intent.getStringExtra("DATE") ?: "-"
        val desc = intent.getStringExtra("DESCRIPTION")

        tvDetailReqId.text = reqId
        tvDetailReqType.text = title
        tvDetailSubmittedDate.text = date
        tvFarmerName.text = farmer
        tvCattleTag.text = tag
        if (!desc.isNullOrBlank()) {
            tvDescription.text = desc
        }
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        tvPhone.setOnClickListener {
            val phoneNum = tvPhone.text.toString().trim()
            if (phoneNum.isNotEmpty() && phoneNum != "-") {
                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phoneNum")
                }
                startActivity(intent)
            }
        }

        btnCancel.setOnClickListener {
            showActionOptionsDialog()
        }

        btnAssignVet.setOnClickListener {
            val liveCaseId = workflowCaseId
            if (!liveCaseId.isNullOrBlank()) {
                if (workflowStatus == "REQUEST_CANCELLED") {
                    Toast.makeText(this, "Farmer cancelled this request. Assignment is not allowed.", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                startActivity(Intent(this, AssignPersonnelActivity::class.java).apply {
                    putExtra("REQUEST_ID", liveCaseId)
                    putExtra("TITLE", tvDetailReqType.text.toString())
                    putExtra("FARMER_NAME", tvFarmerName.text.toString())
                    putExtra("CATTLE_TAG", tvCattleTag.text.toString())
                    putExtra("STATUS", workflowStatus)
                    putExtra("CASE_TYPE", workflowCaseType)
                })
                return@setOnClickListener
            }
            val reqId = tvDetailReqId.text.toString()
            val title = tvDetailReqType.text.toString()
            val farmer = tvFarmerName.text.toString()
            val tag = tvCattleTag.text.toString()

            // A detail response can still be loading when the user taps the
            // button. Its UUID is already canonical, so never send it through
            // the legacy AssigningActivity wizard (which has fake defaults and
            // an unnecessary Continue step).
            if (isWorkflowCaseId(reqId)) {
                startActivity(Intent(this, AssignPersonnelActivity::class.java).apply {
                    putExtra("REQUEST_ID", reqId)
                    putExtra("TITLE", title)
                    putExtra("FARMER_NAME", farmer)
                    putExtra("CATTLE_TAG", tag)
                    putExtra("STATUS", intent.getStringExtra("STATUS").orEmpty())
                    putExtra("CASE_TYPE", if (title.contains("postmortem", ignoreCase = true) || title.contains("death", ignoreCase = true)) "CLAIM" else "SERVICE_REQUEST")
                })
                return@setOnClickListener
            }

            val intent = Intent(this, AssigningActivity::class.java).apply {
                putExtra("REQUEST_ID", reqId)
                putExtra("TITLE", title)
                putExtra("FARMER_NAME", farmer)
                putExtra("CATTLE_TAG", tag)
            }
            startActivity(intent)
        }
    }

    private fun showActionOptionsDialog() {
        val options = arrayOf("Mark Emergency", "Resolve Request", "Complete Personnel Work")
        AlertDialog.Builder(this)
            .setTitle("Request Actions")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> confirmEmergency()
                    1 -> confirmResolveRequest()
                    2 -> confirmCompleteWork()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmEmergency() {
        AlertDialog.Builder(this)
            .setTitle("Mark Emergency")
            .setMessage("Are you sure you want to mark this request as an emergency?")
            .setPositiveButton("Yes, Emergency") { _, _ ->
                if (requestId.isNotBlank()) {
                    viewModel.markEmergency(requestId)
                }
            }
            .setNegativeButton("No", null)
            .show()
    }

    private fun confirmResolveRequest() {
        AlertDialog.Builder(this)
            .setTitle("Resolve Request")
            .setMessage("Are you sure you want to resolve this farmer request?")
            .setPositiveButton("Resolve") { _, _ ->
                if (requestId.isNotBlank()) {
                    viewModel.resolveRequest(requestId)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmCompleteWork() {
        val personnelId = currentRequest?.assignedPersonnel?.userId ?: "DEFAULT_PERSONNEL_UUID"
        AlertDialog.Builder(this)
            .setTitle("Complete Personnel Work")
            .setMessage("Are you sure you want to mark personnel work as completed?")
            .setPositiveButton("Complete Work") { _, _ ->
                if (requestId.isNotBlank()) {
                    viewModel.completePersonnelWork(requestId, personnelId)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun observeDetailState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.requestDetailState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {}
                            is Resource.Success -> {
                                val item = resource.data.data
                                if (item != null) {
                                    currentRequest = item
                                    tvDetailReqId.text = item.id
                                    tvDetailReqType.text = item.requestType ?: "-"
                                    tvDetailSubmittedDate.text = item.submittedDate ?: "-"
                                    tvFarmerName.text = item.farmerName ?: "-"
                                    tvFarmerId.text = item.farmerId ?: "-"
                                    tvVillage.text = item.farmerAddress ?: item.village ?: "-"
                                    tvCooperative.text = item.cooperative ?: "-"
                                    tvPhone.text = item.farmerPhone ?: "-"
                                    tvCattleTag.text = item.animalId ?: "-"
                                    tvCattleBreed.text = item.breed ?: "-"
                                    tvCattleAge.text = item.age ?: "-"
                                    tvDescription.text = item.description ?: "-"

                                    Log.d("RequestDetail", "Selected Request ID: $requestId")
                                    Log.d("RequestDetail", "hasFarmerName: ${!item.farmerName.isNullOrBlank()}")
                                    Log.d("RequestDetail", "hasFarmerId: ${!item.farmerId.isNullOrBlank()}")
                                    Log.d("RequestDetail", "hasVillage: ${!item.village.isNullOrBlank()}")
                                    Log.d("RequestDetail", "hasCooperative: ${!item.cooperative.isNullOrBlank()}")
                                    Log.d("RequestDetail", "hasPhone: ${!item.farmerPhone.isNullOrBlank()}")

                                    renderAttachments(item.photos, item.documents)

                                    if (item.assignedPersonnel != null || !item.assignedPersonnelName.isNullOrBlank()) {
                                        val pName = item.assignedPersonnel?.name ?: item.assignedPersonnelName
                                        btnAssignVet.text = "Assigned: $pName"
                                    } else {
                                        btnAssignVet.text = "Assign Vet"
                                    }
                                }
                            }
                            is Resource.Error -> {
                                Toast.makeText(this@AssignerRequestDetailActivity, resource.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                launch {
                    viewModel.actionState.collect { resource ->
                        when (resource) {
                            is Resource.Loading -> {
                                btnAssignVet.isEnabled = false
                                btnCancel.isEnabled = false
                            }
                            is Resource.Success -> {
                                btnAssignVet.isEnabled = true
                                btnCancel.isEnabled = true
                                val msg = resource.data
                                if (msg.isNotBlank()) {
                                    Toast.makeText(this@AssignerRequestDetailActivity, msg, Toast.LENGTH_SHORT).show()
                                    viewModel.resetActionState()
                                    if (requestId.isNotBlank()) {
                                        viewModel.loadRequestDetail(requestId)
                                    }
                                }
                            }
                            is Resource.Error -> {
                                btnAssignVet.isEnabled = true
                                btnCancel.isEnabled = true
                                Toast.makeText(this@AssignerRequestDetailActivity, resource.message, Toast.LENGTH_SHORT).show()
                                viewModel.resetActionState()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun loadWorkflowCase(caseId: String) {
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().case(caseId)) {
                is Resource.Success -> {
                    val data = result.data
                    workflowCaseId = data.id
                    workflowStatus = data.status
                    workflowCaseType = data.caseType
                    val notes = data.notes.orEmpty()
                    val requestType = data.requestPurpose?.takeIf { it.isNotBlank() }
                        ?: notes.lineSequence()
                        .firstOrNull { it.startsWith("Request type:", ignoreCase = true) }
                        ?.substringAfter(":")?.trim()?.takeIf { it.isNotBlank() } ?: "Service Request"
                    val displayRequestType = when (requestType.lowercase()) {
                        "death_postmortem_claim" -> "Death / Postmortem claim"
                        "insurance_renewal_or_new" -> "Insurance renewal or new insurance"
                        "animal_transfer" -> "Animal transfer request"
                        else -> requestType.replace('_', ' ').replaceFirstChar { it.uppercase() }
                    }
                    val farmerReason = notes.lineSequence()
                        .firstOrNull { it.startsWith("Farmer reason:", ignoreCase = true) }
                        ?.substringAfter(":")?.trim()?.takeIf { it.isNotBlank() }
                        ?: notes.ifBlank { "No additional details were provided for this request." }

                    tvDetailReqId.text = data.caseNumber
                    tvDetailReqType.text = displayRequestType
                    tvDetailSubmittedDate.text = com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(data.createdAt)
                    tvFarmerName.text = data.farmerName ?: "-"
                    tvFarmerId.text = data.farmerCode ?: "-"
                    tvVillage.text = data.farmerVillageName ?: "-"
                    tvCooperative.text = data.farmerMpcsName ?: "-"
                    tvPhone.text = data.farmerPhone ?: "-"
                    tvCattleTag.text = data.animalTagNumber ?: data.animalId
                    tvCattleBreed.text = data.animalBreed ?: "-"
                    tvCattleAge.text = data.animalAge ?: "-"
                    tvDescription.text = farmerReason
                    renderAttachments(
                        data.documents.map {
                            com.example.cattleinsurance.model.AnimalPhotoDto(it.contentType, it.url)
                        },
                        null
                    )
                    btnCancel.visibility = View.GONE
                    if (data.status == "REQUEST_CANCELLED") {
                        btnAssignVet.text = "Farmer cancelled request"
                        btnAssignVet.isEnabled = false
                        btnAssignVet.alpha = 0.55f
                    } else {
                        btnAssignVet.text = "Assign personnel"
                        btnAssignVet.isEnabled = true
                        btnAssignVet.alpha = 1f
                    }
                }
                is Resource.Error -> Toast.makeText(this@AssignerRequestDetailActivity, result.message, Toast.LENGTH_LONG).show()
                Resource.Loading -> Unit
            }
        }
    }

    private fun isWorkflowCaseId(value: String): Boolean =
        value.matches(Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"))

    private fun renderAttachments(photos: List<com.example.cattleinsurance.model.AnimalPhotoDto>?, documents: List<com.example.cattleinsurance.model.AnimalPhotoDto>?) {
        val cardAttachments = findViewById<View>(R.id.cardAttachments) ?: return
        val container = findViewById<LinearLayout>(R.id.layoutAttachmentPhotosContainer) ?: return
        container.removeAllViews()

        val allPhotos = (photos ?: emptyList()) + (documents ?: emptyList())

        if (allPhotos.isEmpty()) {
            cardAttachments.visibility = View.GONE
            return
        }

        cardAttachments.visibility = View.VISIBLE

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

                com.bumptech.glide.Glide.with(this@AssignerRequestDetailActivity)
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
        val dialogView = layoutInflater.inflate(R.layout.dialog_photo_preview, null) ?: return
        val ivPreview = dialogView.findViewById<android.widget.ImageView>(R.id.ivPhotoPreview)
        val btnClose = dialogView.findViewById<View>(R.id.btnClosePreview)

        com.bumptech.glide.Glide.with(this)
            .load(photoUrl)
            .placeholder(R.drawable.ic_cow_photo_placeholder)
            .into(ivPreview)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT))

        btnClose?.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }
}
