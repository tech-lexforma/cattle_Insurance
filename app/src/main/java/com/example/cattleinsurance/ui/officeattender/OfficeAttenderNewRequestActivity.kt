package com.example.cattleinsurance.ui.officeattender

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cattleinsurance.databinding.ActivityOfficeAttenderNewRequestBinding
import com.example.cattleinsurance.model.*
import com.example.cattleinsurance.ui.officeattender.adapter.AttenderAttachmentsAdapter
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.OfficeAttenderViewModel
import com.example.cattleinsurance.di.ServiceLocator
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class OfficeAttenderNewRequestActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOfficeAttenderNewRequestBinding
    private val viewModel: OfficeAttenderViewModel by viewModels()
    private lateinit var attachmentsAdapter: AttenderAttachmentsAdapter

    private var selectedAnimal: AttenderAnimalInfo? = null
    private var selectedFarmerId: String? = null
    private var selectedFarmerName: String? = null
    private var selectedFarmerMobile: String? = null

    private var availableTypes = listOf(
        RequestTypeOption("1", "retagging", "Retagging"),
        RequestTypeOption("2", "insurance_renewal_or_new", "Insurance Renewal or New Insurance"),
        RequestTypeOption("3", "animal_transfer", "Request for Animal Transfer"),
        RequestTypeOption("4", "other", "Other")
    )
    private var selectedTypeCode = "retagging"

    private val documentPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { handleSelectedFileUri(it) }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivityOfficeAttenderNewRequestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)

        setupRecyclerView()
        setupDropdown()
        setupClickListeners()
        observeViewModel()

        viewModel.loadRequestTypes()
    }

    private fun setupRecyclerView() {
        attachmentsAdapter = AttenderAttachmentsAdapter(isEditable = true) { item ->
            attachmentsAdapter.removeAttachment(item)
        }
        binding.rvAttachments.layoutManager = LinearLayoutManager(this)
        binding.rvAttachments.adapter = attachmentsAdapter
    }

    private fun setupDropdown() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            availableTypes.map { it.name }
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spRequestType.adapter = adapter

        binding.spRequestType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (position in availableTypes.indices) {
                    selectedTypeCode = availableTypes[position].code
                    updateFormVisibility()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun updateFormVisibility() {
        when (selectedTypeCode) {
            "retagging" -> {
                binding.layoutInsuranceOption.visibility = View.GONE
                binding.layoutReceivingFarmer.visibility = View.GONE
            }
            "insurance_renewal_or_new" -> {
                binding.layoutInsuranceOption.visibility = View.VISIBLE
                binding.layoutReceivingFarmer.visibility = View.GONE
            }
            "animal_transfer" -> {
                binding.layoutInsuranceOption.visibility = View.GONE
                binding.layoutReceivingFarmer.visibility = View.VISIBLE
            }
            "other" -> {
                binding.layoutInsuranceOption.visibility = View.GONE
                binding.layoutReceivingFarmer.visibility = View.GONE
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnCancel.setOnClickListener { finish() }

        binding.btnFindEarTag.setOnClickListener {
            val earTag = binding.etEarTag.text.toString().trim()
            if (earTag.isEmpty()) {
                Toast.makeText(this, "Please enter an ear tag number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.searchAnimalByEarTag(earTag)
        }

        binding.btnClearAnimal.setOnClickListener {
            selectedAnimal = null
            clearSelectedFarmer()
            binding.cardAnimalInfo.visibility = View.GONE
            viewModel.resetAnimalSearch()
        }

        binding.btnSearchFarmer.setOnClickListener {
            OfficeAttenderFarmerSearchDialog(this, viewModel) { farmer ->
                selectedFarmerId = farmer.farmerId
                selectedFarmerName = farmer.farmerName
                selectedFarmerMobile = farmer.mobile

                binding.tvSelectedFarmerName.text = "${farmer.farmerName} (${farmer.farmerId})"
                binding.tvSelectedFarmerSub.text = "${farmer.mobile} • ${farmer.village}"
                binding.cardFarmerInfo.visibility = View.VISIBLE
            }.show()
        }

        binding.rgInsuranceType.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == binding.rbNewInsurance.id) {
                Toast.makeText(this, "New Insurance mode selected: Ear tag is optional", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnAddAttachment.setOnClickListener {
            showAttachmentOptionsDialog()
        }

        binding.btnSubmitRequest.setOnClickListener {
            validateAndSubmit()
        }
    }

    private fun showAttachmentOptionsDialog() {
        // Requests must contain a real user-selected attachment; no placeholder
        // image may enter a live workflow or reach an Assigner.
        documentPickerLauncher.launch(arrayOf("application/pdf", "image/*"))
    }

    private fun clearSelectedFarmer() {
        selectedFarmerId = null
        selectedFarmerName = null
        selectedFarmerMobile = null
        binding.tvSelectedFarmerName.text = "No farmer selected"
        binding.tvSelectedFarmerSub.text = "Search and select a farmer to continue"
    }

    private fun handleSelectedFileUri(uri: Uri) {
        val fileName = "Doc_${System.currentTimeMillis() % 10000}.pdf"
        val attachment = AttenderAttachment(
            id = "ATT-${System.currentTimeMillis()}",
            name = fileName,
            displaySize = "1.4 MB",
            mimeType = "application/pdf",
            uriString = uri.toString()
        )
        attachmentsAdapter.addAttachment(attachment)
    }

    private fun validateAndSubmit() {
        val earTagInput = binding.etEarTag.text.toString().trim()
        val subject = binding.etSubject.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val receivingFarmerName = binding.etReceivingFarmerName.text.toString().trim().ifEmpty { null }
        val receivingFarmerId = binding.etReceivingFarmerId.text.toString().trim().ifEmpty { null }

        val isNewInsurance = selectedTypeCode == "insurance_renewal_or_new" && binding.rbNewInsurance.isChecked

        // 1. Validate Ear Tag if required
        val isAnimalRequired = selectedTypeCode == "retagging" ||
                selectedTypeCode == "animal_transfer" ||
                (selectedTypeCode == "insurance_renewal_or_new" && binding.rbInsuranceRenewal.isChecked)

        if (isAnimalRequired && selectedAnimal == null) {
            Toast.makeText(this, "Please search and select a valid ear tag for this request type.", Toast.LENGTH_LONG).show()
            return
        }

        // 2. Validate Identified Farmer
        val farmerId = selectedAnimal?.farmerId ?: selectedFarmerId
        val farmerName = selectedAnimal?.farmerName ?: selectedFarmerName
        val farmerMobile = selectedFarmerMobile ?: ""

        if (farmerId.isNullOrBlank() || farmerName.isNullOrBlank()) {
            Toast.makeText(this, "Please select an associated farmer for this request.", Toast.LENGTH_LONG).show()
            return
        }

        // 3. Validate Subject & Description
        if (subject.isEmpty()) {
            Toast.makeText(this, "Please enter a subject.", Toast.LENGTH_SHORT).show()
            return
        }

        if (description.isEmpty()) {
            Toast.makeText(this, "Please enter a description.", Toast.LENGTH_SHORT).show()
            return
        }

        val tagToSubmit = if (isNewInsurance && earTagInput.isEmpty()) null else if (selectedAnimal != null) selectedAnimal?.earTagNumber else earTagInput.ifEmpty { null }

        if (tagToSubmit.isNullOrBlank()) {
            Toast.makeText(this, "A registered ear tag is required for a live workflow request.", Toast.LENGTH_LONG).show()
            return
        }
        binding.btnSubmitRequest.isEnabled = false
        val selectedPurpose = availableTypes.firstOrNull { it.code == selectedTypeCode }?.name
            ?: "Farmer service request"
        lifecycleScope.launch {
            when (val result = ServiceLocator.getWorkflowRepository().create(
                WorkflowCreateRequest(
                    caseType = "SERVICE_REQUEST",
                    farmerId = farmerId,
                    animalId = tagToSubmit,
                    requestPurpose = selectedPurpose,
                    notes = "$subject: $description"
                )
            )) {
                is Resource.Success -> {
                    val requestId = result.data.data?.takeIf { it.isJsonObject }?.asJsonObject?.get("id")?.asString ?: ""
                    uploadAttachmentsAndShowSuccess(requestId)
                }
                is Resource.Error -> {
                    binding.btnSubmitRequest.isEnabled = true
                    Toast.makeText(this@OfficeAttenderNewRequestActivity, result.message, Toast.LENGTH_LONG).show()
                }
                Resource.Loading -> Unit
            }
        }
    }

    private suspend fun uploadAttachmentsAndShowSuccess(caseId: String) {
        val files = attachmentsAdapter.getAttachments().filter { !it.uriString.isNullOrBlank() }
        var uploaded = 0
        for (attachment in files) {
            val uri = Uri.parse(attachment.uriString)
            val bytes = try { contentResolver.openInputStream(uri)?.use { it.readBytes() } } catch (_: Exception) { null }
            if (bytes == null || bytes.isEmpty()) {
                Toast.makeText(this, "Could not read ${attachment.name}", Toast.LENGTH_LONG).show()
                continue
            }
            val fileBytes = bytes
            val part = MultipartBody.Part.createFormData(
                "evidence_file",
                attachment.name,
                fileBytes.toRequestBody(attachment.mimeType.toMediaTypeOrNull())
            )
            val idPart = caseId.toRequestBody("text/plain".toMediaType())
            when (val upload = ServiceLocator.getWorkflowRepository().uploadEvidence(idPart, part)) {
                is Resource.Success -> uploaded++
                is Resource.Error -> Toast.makeText(this, "${attachment.name}: ${upload.message}", Toast.LENGTH_LONG).show()
                Resource.Loading -> Unit
            }
        }
        if (files.isNotEmpty()) Toast.makeText(this, "$uploaded of ${files.size} evidence file(s) uploaded", Toast.LENGTH_LONG).show()
        OfficeAttenderRequestSuccessDialog(
            this,
            requestId = caseId,
            onViewRequestClicked = {
                startActivity(Intent(this, OfficeAttenderRequestDetailsActivity::class.java).putExtra("REQUEST_ID", caseId))
                finish()
            },
            onBackToHomeClicked = { finish() }
        ).show()
    }

    private fun observeViewModel() {
        viewModel.requestTypesState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    availableTypes = state.data
                    setupDropdown()
                }
                else -> {}
            }
        }

        viewModel.searchAnimalState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    val animal = state.data
                    selectedAnimal = animal
                    binding.tvFoundAnimalTag.text = "Ear Tag: ${animal.earTagNumber}"
                    binding.tvFoundAnimalDetails.text = "${animal.species} • ${animal.breed} • ${animal.age}"
                    binding.tvFoundFarmerInfo.text = "Farmer: ${animal.farmerName} (${animal.farmerId}) • ${animal.village}"
                    binding.tvFoundInsuranceInfo.text = "Insurance: ${animal.insuranceStatus}"
                    binding.cardAnimalInfo.visibility = View.VISIBLE

                    selectedFarmerId = animal.farmerId
                    selectedFarmerName = animal.farmerName
                    binding.tvSelectedFarmerName.text = "${animal.farmerName} (${animal.farmerId})"
                    binding.tvSelectedFarmerSub.text = "${animal.village} • ${animal.society}"
                    binding.cardFarmerInfo.visibility = View.VISIBLE
                }
                is UiState.Error -> {
                    selectedAnimal = null
                    binding.cardAnimalInfo.visibility = View.GONE
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

        viewModel.createRequestResult.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    val created = state.data
                    OfficeAttenderRequestSuccessDialog(
                        this,
                        requestId = created.requestId,
                        onViewRequestClicked = {
                            val intent = Intent(this, OfficeAttenderRequestDetailsActivity::class.java).apply {
                                putExtra("REQUEST_ID", created.requestId)
                            }
                            startActivity(intent)
                            finish()
                        },
                        onBackToHomeClicked = {
                            finish()
                        }
                    ).show()
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
