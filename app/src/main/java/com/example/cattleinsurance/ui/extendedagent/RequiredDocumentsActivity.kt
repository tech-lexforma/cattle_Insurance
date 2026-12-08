package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.launch

class RequiredDocumentsActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var tvFarmerName: TextView
    private lateinit var tvFarmerSubCode: TextView
    private lateinit var tvTaskId: TextView

    private lateinit var tvDoc1Subtitle: TextView
    private lateinit var btnDoc1Action: TextView

    private lateinit var tvDoc2Subtitle: TextView
    private lateinit var btnDoc2Action: MaterialButton

    private lateinit var tvDoc3Subtitle: TextView
    private lateinit var btnDoc3Action: MaterialButton

    private lateinit var tvEncryptedPillText: TextView

    private lateinit var btnAssignToVet: MaterialButton
    private lateinit var btnContinueToReview: MaterialButton

    private lateinit var draft: FarmerEnrollmentDraft
    private lateinit var sessionManager: SessionManager

    private var activeDocumentSlot: String = ""

    private val documentPickerLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val uriString = uri.toString()
            val fileName = uri.lastPathSegment ?: "document"
            when (activeDocumentSlot) {
                "IDENTITY" -> {
                    draft.isIdentityProofUploaded = true
                    draft.docIdentityProofName = "Farmer_ID_Proof.pdf"
                    draft.docIdentityProofUri = uriString
                    tvDoc1Subtitle.text = "Farmer_ID_Proof.pdf • Attached ✓"
                    btnDoc1Action.text = "Uploaded ✓"
                    Toast.makeText(this, "Identity Proof document added!", Toast.LENGTH_SHORT).show()
                }
                "BANK" -> {
                    draft.isBankProofUploaded = true
                    draft.docBankProofName = "Bank_Passbook_Proof.jpg"
                    draft.docBankProofUri = uriString
                    tvDoc2Subtitle.text = "Bank_Passbook_Proof.jpg • Attached ✓"
                    btnDoc2Action.text = "Uploaded ✓"
                    btnDoc2Action.setTextColor(Color.parseColor("#16A34A"))
                    Toast.makeText(this, "Bank Account Proof document added!", Toast.LENGTH_SHORT).show()
                }
                "ANIMAL" -> {
                    draft.isAnimalPhotoUploaded = true
                    draft.docAnimalPhotoName = "Animal_Tag_Photo.jpg"
                    draft.docAnimalPhotoUri = uriString
                    tvDoc3Subtitle.text = "Animal_Tag_Photo.jpg • Attached ✓"
                    btnDoc3Action.text = "Captured ✓"
                    btnDoc3Action.setTextColor(Color.parseColor("#16A34A"))
                    Toast.makeText(this, "Animal Photo with Tag added!", Toast.LENGTH_SHORT).show()
                }
            }
            saveDraftToPerAnimalStore()
        }
    }

    private fun saveDraftToPerAnimalStore() {
        val json = Gson().toJson(draft)
        sessionManager.saveEnrollmentDraft(draft.taskId, json)
        if (draft.farmerId.isNotBlank() && draft.earTagNumber.isNotBlank()) {
            sessionManager.saveAnimalEnrollment(draft.farmerId, draft.earTagNumber, json)
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_required_documents)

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

        tvDoc1Subtitle = findViewById(R.id.tvDoc1Subtitle)
        btnDoc1Action = findViewById(R.id.btnDoc1Action)

        tvDoc2Subtitle = findViewById(R.id.tvDoc2Subtitle)
        btnDoc2Action = findViewById(R.id.btnDoc2Action)

        tvDoc3Subtitle = findViewById(R.id.tvDoc3Subtitle)
        btnDoc3Action = findViewById(R.id.btnDoc3Action)

        tvEncryptedPillText = findViewById(R.id.tvEncryptedPillText)

        btnAssignToVet = findViewById(R.id.btnAssignToVet)
        btnContinueToReview = findViewById(R.id.btnContinueToReview)
    }

    private fun setupStepperUi() {
        val stepperView = findViewById<View>(R.id.layoutStepper) ?: return
        com.example.cattleinsurance.utils.StepperUtils.configureStepper(stepperView, 5, "Documents")
    }

    private fun populateData() {
        tvFarmerName.text = draft.farmerName
        tvFarmerSubCode.text = "${draft.farmerId} • ${draft.farmerCategory}"
        tvTaskId.text = draft.taskId

        tvDoc1Subtitle.text = "${draft.docIdentityProofName} • ${draft.docIdentityProofSize}"
        tvDoc2Subtitle.text = draft.docBankProofName
        tvDoc3Subtitle.text = draft.docAnimalPhotoName

        tvEncryptedPillText.text = "Documents are encrypted and linked only to ${draft.farmerName}'s application."
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnDoc1Action.setOnClickListener {
            activeDocumentSlot = "IDENTITY"
            documentPickerLauncher.launch("*/*")
        }

        btnDoc2Action.setOnClickListener {
            activeDocumentSlot = "BANK"
            documentPickerLauncher.launch("*/*")
        }

        btnDoc3Action.setOnClickListener {
            activeDocumentSlot = "ANIMAL"
            documentPickerLauncher.launch("image/*")
        }

        btnAssignToVet.setOnClickListener {
            saveDraftToPerAnimalStore()
            btnAssignToVet.isEnabled = false
            lifecycleScope.launch {
                when (val result = ServiceLocator.getWorkflowRepository().action(
                    draft.taskId,
                    WorkflowActionRequest(
                        action = "REQUEST_VET_SUPPORT",
                        reason = "Extension Agent requested veterinary support after document review."
                    )
                )) {
                    is Resource.Success -> {
                        Toast.makeText(this@RequiredDocumentsActivity, "Support request sent to the Assigner. A Vet will be assigned from the queue.", Toast.LENGTH_LONG).show()
                        finish()
                    }
                    is Resource.Error -> {
                        btnAssignToVet.isEnabled = true
                        Toast.makeText(this@RequiredDocumentsActivity, result.message, Toast.LENGTH_LONG).show()
                    }
                    Resource.Loading -> Unit
                }
            }
        }

        btnContinueToReview.setOnClickListener {
            if (!draft.isIdentityProofUploaded && !draft.isBankProofUploaded && !draft.isAnimalPhotoUploaded && !draft.photoTagCloseupCaptured) {
                Toast.makeText(this, "Attach at least one required document or animal photo before continuing.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            saveDraftToPerAnimalStore()
            lifecycleScope.launch {
                val result = EnrollmentWorkflowSync.complete(draft.taskId, "DOCUMENTS", JsonObject().apply {
                    addProperty("identity_attached", draft.isIdentityProofUploaded); addProperty("bank_attached", draft.isBankProofUploaded); addProperty("animal_photo_attached", draft.isAnimalPhotoUploaded || draft.photoTagCloseupCaptured)
                })
                if (result is com.example.cattleinsurance.model.Resource.Success) {
                    val targetClass = draft.getFirstIncompleteStepClass()
                    val enrollmentData = EnrollmentData(taskId = draft.taskId, farmerName = draft.farmerName, farmerCode = draft.farmerId, farmerCategory = draft.farmerCategory, breed = draft.breed)
                    startActivity(Intent(this@RequiredDocumentsActivity, targetClass).apply { putExtra("TASK_ID", draft.taskId); putExtra("ENROLLMENT_DATA", enrollmentData) })
                } else Toast.makeText(this@RequiredDocumentsActivity, "Could not save documents. Please retry.", Toast.LENGTH_LONG).show()
            }
        }
    }
}
