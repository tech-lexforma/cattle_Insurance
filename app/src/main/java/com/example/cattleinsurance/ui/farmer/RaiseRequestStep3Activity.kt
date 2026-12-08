package com.example.cattleinsurance.ui.farmer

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
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.RequestTypeItem
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.RequestViewModel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.CornerFamily
import com.google.android.material.shape.ShapeAppearanceModel
import java.io.File
import java.io.FileOutputStream

class RaiseRequestStep3Activity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var layoutTypeDropdownHeader: View
    private lateinit var tvSelectedTypeDropdown: TextView
    private lateinit var layoutReceivingFarmerContainer: LinearLayout
    private lateinit var etTransferFarmerName: EditText
    private lateinit var etTransferFarmerCode: EditText

    private lateinit var etDescription: EditText
    private lateinit var btnUploadDocs: Button
    private lateinit var btnNext: Button
    private lateinit var cardAddPhoto: MaterialCardView
    private lateinit var layoutPhotoPreviewContainer: LinearLayout

    private var hasAnimals: Boolean = true
    private var selectedType: String = ""
    private var selectedTypeCode: String = "insurance_renewal_or_new"
    private var selectedTypeId: String = "2"
    private var selectedCattleTag: String = ""
    private var selectedCattleSpecies: String = ""

    private val attachedMediaList = mutableListOf<Any>() // Contains Bitmaps or Uris

    private var pendingCameraUri: Uri? = null
    private var pendingCameraFile: File? = null

    private var requestTypesList = listOf<RequestTypeItem>()
    private val requestViewModel: RequestViewModel by viewModels()

    private lateinit var cameraPermissionLauncher: ActivityResultLauncher<String>
    private lateinit var cameraLauncher: ActivityResultLauncher<Uri>
    private lateinit var galleryLauncher: ActivityResultLauncher<String>

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        pendingCameraUri?.let { outState.putParcelable("PENDING_CAMERA_URI", it) }
        pendingCameraFile?.let { outState.putString("PENDING_CAMERA_FILE", it.absolutePath) }
        val uriList = ArrayList<String>()
        attachedMediaList.forEach { if (it is Uri) uriList.add(it.toString()) }
        outState.putStringArrayList("ATTACHED_MEDIA_URIS", uriList)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_raise_request_step3)

        NavigationUtils.applyWindowInsets(this)

        if (savedInstanceState != null) {
            pendingCameraUri = savedInstanceState.getParcelable("PENDING_CAMERA_URI")
            val filePath = savedInstanceState.getString("PENDING_CAMERA_FILE")
            if (!filePath.isNullOrBlank()) pendingCameraFile = File(filePath)
            val restoredUris = savedInstanceState.getStringArrayList("ATTACHED_MEDIA_URIS")
            if (!restoredUris.isNullOrEmpty()) {
                restoredUris.forEach { attachedMediaList.add(Uri.parse(it)) }
            }
        }

        hasAnimals = intent.getBooleanExtra("HAS_ANIMALS", true)
        selectedTypeCode = intent.getStringExtra("SELECTED_TYPE_CODE") ?: "insurance_renewal_or_new"
        selectedTypeId = intent.getStringExtra("SELECTED_TYPE_ID") ?: "2"
        selectedType = intent.getStringExtra("SELECTED_TYPE") ?: getString(R.string.requestTypeInsuranceRenewal)
        selectedCattleTag = intent.getStringExtra("SELECTED_CATTLE_TAG") ?: ""
        selectedCattleSpecies = intent.getStringExtra("SELECTED_CATTLE_SPECIES") ?: ""

        setupLaunchers()
        initializeViews()
        observeViewModel()
        requestViewModel.fetchRequestTypes()
        renderPhotoPreviews()
        setupStepperIndicator()
        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun setupLaunchers() {
        cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                launchCameraWithFile()
            } else {
                Toast.makeText(this, "Camera permission is required to capture photos", Toast.LENGTH_SHORT).show()
            }
        }

        cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { isSuccess: Boolean ->
            Log.d("FarmerRequest", "Capture callback result: $isSuccess")
            val file = pendingCameraFile
            val uri = pendingCameraUri
            if (isSuccess && file != null && file.exists() && file.length() > 0 && uri != null) {
                if (attachedMediaList.size >= 6) {
                    Toast.makeText(this, "Maximum 6 photos allowed", Toast.LENGTH_SHORT).show()
                } else {
                    attachedMediaList.add(uri)
                    renderPhotoPreviews()
                    Toast.makeText(this, "Photo captured successfully", Toast.LENGTH_SHORT).show()
                }
            } else {
                if (file != null && file.exists() && file.length() == 0L) {
                    file.delete()
                }
            }
        }

        galleryLauncher = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri>? ->
            if (!uris.isNullOrEmpty()) {
                val spaceLeft = 6 - attachedMediaList.size
                if (spaceLeft <= 0) {
                    Toast.makeText(this, "Maximum 6 photos allowed", Toast.LENGTH_SHORT).show()
                } else {
                    val toAdd = uris.take(spaceLeft)
                    attachedMediaList.addAll(toAdd)
                    renderPhotoPreviews()
                    Toast.makeText(this, "${toAdd.size} item(s) attached successfully", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun launchCameraWithFile() {
        try {
            val photoFile = File(cacheDir, "camera_photo_${System.currentTimeMillis()}.jpg")
            val photoUri = FileProvider.getUriForFile(this, "${applicationContext.packageName}.fileprovider", photoFile)
            pendingCameraFile = photoFile
            pendingCameraUri = photoUri
            cameraLauncher.launch(photoUri)
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to initialize camera: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCameraWithFile()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        layoutTypeDropdownHeader = findViewById(R.id.layoutTypeDropdownHeader)
        tvSelectedTypeDropdown = findViewById(R.id.tvSelectedTypeDropdown)
        layoutReceivingFarmerContainer = findViewById(R.id.layoutReceivingFarmerContainer)
        etTransferFarmerName = findViewById(R.id.etTransferFarmerName)
        etTransferFarmerCode = findViewById(R.id.etTransferFarmerCode)

        etDescription = findViewById(R.id.etDescription)
        btnUploadDocs = findViewById(R.id.btnUploadDocs)
        btnNext = findViewById(R.id.btnNext)
        cardAddPhoto = findViewById(R.id.cardAddPhoto)
        layoutPhotoPreviewContainer = findViewById(R.id.layoutPhotoPreviewContainer)

        tvSelectedTypeDropdown.text = selectedType

        updateReceivingFarmerSectionVisibility()

        btnBack.setOnClickListener { finish() }

        layoutTypeDropdownHeader.setOnClickListener {
            showTypeDropdownDialog()
        }

        val openMediaChooser = {
            val options = arrayOf("Take Photo with Camera", "Choose from Gallery / Files")
            AlertDialog.Builder(this)
                .setTitle("Attach Document or Photo")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> checkCameraPermissionAndLaunch()
                        1 -> galleryLauncher.launch("image/*")
                    }
                }
                .show()
        }

        cardAddPhoto.setOnClickListener { openMediaChooser() }
        btnUploadDocs.setOnClickListener { openMediaChooser() }

        btnNext.setOnClickListener {
            // Animal selection validation if retagging or animal_transfer
            if (selectedTypeCode == "retagging" || selectedTypeCode == "animal_transfer") {
                if (selectedCattleTag.isBlank() || selectedCattleTag == "N/A" || !hasAnimals) {
                    val message = if (selectedTypeCode == "retagging") {
                        "Please select an animal for retagging request."
                    } else {
                        "Please select an animal for animal transfer request."
                    }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
            }

            // The Assigner must have an actual Farmer-provided reason before
            // choosing an Extension Agent or Veterinarian. Never invent a
            // clinical observation on the Farmer's behalf.
            val description = etDescription.text.toString().trim()
            if (description.isBlank()) {
                etDescription.error = getString(R.string.requestReasonRequired)
                etDescription.requestFocus()
                Toast.makeText(this, getString(R.string.requestReasonRequired), Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val transferName = etTransferFarmerName.text.toString().trim()
            val transferCode = etTransferFarmerCode.text.toString().trim()

            val uriStrings = ArrayList<String>()
            attachedMediaList.forEach { item ->
                when (item) {
                    is Uri -> uriStrings.add(item.toString())
                    is Bitmap -> {
                        val path = saveBitmapToCache(item)
                        if (path != null) uriStrings.add(path)
                    }
                }
            }

            val intent = Intent(this, RaiseRequestStep4Activity::class.java).apply {
                putExtra("HAS_ANIMALS", hasAnimals)
                putExtra("SELECTED_TYPE", selectedType)
                putExtra("SELECTED_TYPE_CODE", selectedTypeCode)
                putExtra("SELECTED_TYPE_ID", selectedTypeId)
                putExtra("SELECTED_CATTLE_TAG", selectedCattleTag)
                putExtra("SELECTED_CATTLE_SPECIES", selectedCattleSpecies)
                putExtra("DESCRIPTION", description)
                putExtra("TRANSFER_FARMER_NAME", transferName)
                putExtra("TRANSFER_FARMER_CODE", transferCode)
                putStringArrayListExtra("ATTACHED_URIS", uriStrings)
            }
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        requestViewModel.requestTypesResult.observe(this) { resource ->
            if (resource is Resource.Success) {
                requestTypesList = resource.data
            }
        }
    }

    private fun updateReceivingFarmerSectionVisibility() {
        if (selectedTypeCode == "animal_transfer") {
            layoutReceivingFarmerContainer.visibility = View.VISIBLE
        } else {
            layoutReceivingFarmerContainer.visibility = View.GONE
            // Clear transfer-specific fields when switching to another request type
            etTransferFarmerName.setText("")
            etTransferFarmerCode.setText("")
        }
    }

    private fun showTypeDropdownDialog() {
        val currentLang = LocaleHelper.getLanguage(this)

        val optionsList = if (requestTypesList.isNotEmpty()) {
            requestTypesList
        } else {
            listOf(
                RequestTypeItem("1", "retagging", "Retagging"),
                RequestTypeItem("2", "insurance_renewal_or_new", "Insurance Renewal or New Insurance"),
                RequestTypeItem("3", "animal_transfer", "Request for Animal Transfer"),
                RequestTypeItem("4", "other", "Other")
            )
        }

        val displayTitles = optionsList.map { item ->
            val code = item.code ?: ""
            when (code) {
                "retagging" -> if (currentLang == "kn") getString(R.string.requestTypeRetagging) else item.name ?: getString(R.string.requestTypeRetagging)
                "insurance_renewal_or_new" -> if (currentLang == "kn") getString(R.string.requestTypeInsuranceRenewal) else item.name ?: getString(R.string.requestTypeInsuranceRenewal)
                "animal_transfer" -> if (currentLang == "kn") getString(R.string.requestTypeAnimalTransfer) else item.name ?: getString(R.string.requestTypeAnimalTransfer)
                "other" -> if (currentLang == "kn") getString(R.string.requestTypeOther) else item.name ?: getString(R.string.requestTypeOther)
                else -> item.name ?: "Request"
            }
        }.toTypedArray()

        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val dialogView = layoutInflater.inflate(R.layout.dialog_custom_dropdown, null)
        val optionsContainer = dialogView.findViewById<LinearLayout>(R.id.layoutOptionsContainer)

        displayTitles.forEachIndexed { index, title ->
            val itemView = layoutInflater.inflate(R.layout.item_dropdown_option, optionsContainer, false) as TextView
            itemView.text = title
            itemView.setOnClickListener {
                val selectedItem = optionsList[index]
                selectedTypeCode = selectedItem.code ?: "other"
                selectedTypeId = selectedItem.id ?: (index + 1).toString()
                selectedType = title

                tvSelectedTypeDropdown.text = selectedType
                updateReceivingFarmerSectionVisibility()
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

    private fun saveBitmapToCache(bitmap: Bitmap): String? {
        return try {
            val cacheFile = File(cacheDir, "temp_attachment_${System.currentTimeMillis()}.jpg")
            val stream = FileOutputStream(cacheFile)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, stream)
            stream.flush()
            stream.close()
            Uri.fromFile(cacheFile).toString()
        } catch (_: Exception) {
            null
        }
    }

    private fun isPdfItem(item: Any): Boolean {
        if (item is Uri) {
            val type = contentResolver.getType(item)
            if (type?.contains("pdf", ignoreCase = true) == true) return true
            val path = item.path ?: item.toString()
            return path.contains(".pdf", ignoreCase = true)
        }
        return false
    }

    private fun renderPhotoPreviews() {
        layoutPhotoPreviewContainer.removeAllViews()

        if (attachedMediaList.isEmpty()) {
            btnUploadDocs.text = getString(R.string.uploadDocuments)
            return
        }

        val count = attachedMediaList.size
        btnUploadDocs.text = "✓ $count Photo${if (count > 1) "s" else ""} Attached"

        val density = resources.displayMetrics.density
        val sizePx = (72 * density).toInt()
        val marginPx = (8 * density).toInt()

        val shapeAppearance = ShapeAppearanceModel.builder()
            .setAllCorners(CornerFamily.ROUNDED, 14 * density)
            .build()

        attachedMediaList.forEachIndexed { index, mediaItem ->
            val frameLayout = FrameLayout(this).apply {
                val params = LinearLayout.LayoutParams(sizePx, sizePx)
                params.setMargins(0, 0, marginPx, 0)
                layoutParams = params
            }

            if (isPdfItem(mediaItem)) {
                val pdfCard = MaterialCardView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
                    setCardBackgroundColor(Color.parseColor("#FFEBEE"))
                    radius = 14 * density
                    strokeColor = Color.parseColor("#FFCDD2")
                    strokeWidth = (1 * density).toInt()

                    val pdfText = TextView(this@RaiseRequestStep3Activity).apply {
                        layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT).apply {
                            gravity = Gravity.CENTER
                        }
                        text = "📄\nPDF"
                        textSize = 12f
                        gravity = Gravity.CENTER
                        setTextColor(Color.parseColor("#C62828"))
                        setTypeface(null, android.graphics.Typeface.BOLD)
                    }
                    addView(pdfText)
                }
                frameLayout.addView(pdfCard)
            } else {
                val imageView = ShapeableImageView(this).apply {
                    layoutParams = FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    shapeAppearanceModel = shapeAppearance

                    when (mediaItem) {
                        is Bitmap -> setImageBitmap(mediaItem)
                        is Uri -> setImageURI(mediaItem)
                    }
                }
                frameLayout.addView(imageView)
            }

            val deleteBadge = TextView(this).apply {
                val badgeSize = (22 * density).toInt()
                val badgeParams = FrameLayout.LayoutParams(badgeSize, badgeSize).apply {
                    gravity = Gravity.TOP or Gravity.END
                }
                layoutParams = badgeParams
                text = "✕"
                textSize = 12f
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_pill_expired)
                setTextColor(Color.parseColor("#C62828"))

                setOnClickListener {
                    attachedMediaList.removeAt(index)
                    renderPhotoPreviews()
                }
            }
            frameLayout.addView(deleteBadge)

            layoutPhotoPreviewContainer.addView(frameLayout)
        }
    }

    private fun setupStepperIndicator() {
        // Step 3 in 4-step flow OR Step 2 in 3-step flow
        val currentStep = if (hasAnimals) 3 else 2
        NavigationUtils.setupStepper(this, hasAnimals = hasAnimals, currentStep = currentStep)
    }
}
