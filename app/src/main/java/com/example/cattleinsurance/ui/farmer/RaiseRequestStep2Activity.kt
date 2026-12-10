package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.RequestTypeItem
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.RequestViewModel
import com.google.android.material.card.MaterialCardView

class RaiseRequestStep2Activity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var cardTypeRetagging: MaterialCardView
    private lateinit var cardTypeInsuranceRenewal: MaterialCardView
    private lateinit var cardTypeAnimalTransfer: MaterialCardView
    private lateinit var cardTypePostmortem: MaterialCardView
    private lateinit var cardTypeOther: MaterialCardView

    private lateinit var tvTitleRetagging: TextView
    private lateinit var tvTitleInsuranceRenewal: TextView
    private lateinit var tvTitleAnimalTransfer: TextView
    private lateinit var tvTitlePostmortem: TextView
    private lateinit var tvTitleOther: TextView

    private lateinit var btnNext: Button

    private var hasAnimals: Boolean = true
    private var selectedCattleTag: String = ""
    private var selectedCattleId: String = ""
    private var selectedCattleSpecies: String = ""

    private var selectedTypeCode: String = "insurance_renewal_or_new"
    private var selectedTypeId: String = "2"
    private var selectedTypeName: String = ""

    private var requestTypesList = listOf<RequestTypeItem>()
    private val requestViewModel: RequestViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_raise_request_step2)

        NavigationUtils.applyWindowInsets(this)

        hasAnimals = intent.getBooleanExtra("HAS_ANIMALS", true)
        selectedCattleTag = intent.getStringExtra("SELECTED_CATTLE_TAG") ?: ""
        selectedCattleId = intent.getStringExtra("SELECTED_CATTLE_ID") ?: ""
        selectedCattleSpecies = intent.getStringExtra("SELECTED_CATTLE_SPECIES") ?: ""

        initializeViews()
        setupStepperIndicator()
        observeViewModel()
        requestViewModel.fetchRequestTypes()
        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        cardTypeRetagging = findViewById(R.id.cardTypeRetagging)
        cardTypeInsuranceRenewal = findViewById(R.id.cardTypeInsuranceRenewal)
        cardTypeAnimalTransfer = findViewById(R.id.cardTypeAnimalTransfer)
        cardTypePostmortem = findViewById(R.id.cardTypePostmortem)
        cardTypeOther = findViewById(R.id.cardTypeOther)

        tvTitleRetagging = findViewById(R.id.tvTitleRetagging)
        tvTitleInsuranceRenewal = findViewById(R.id.tvTitleInsuranceRenewal)
        tvTitleAnimalTransfer = findViewById(R.id.tvTitleAnimalTransfer)
        tvTitlePostmortem = findViewById(R.id.tvTitlePostmortem)
        tvTitleOther = findViewById(R.id.tvTitleOther)

        btnNext = findViewById(R.id.btnNext)

        btnBack.setOnClickListener { finish() }

        setupTypeCardClickListeners()

        btnNext.setOnClickListener {
            // Death reporting is a CLAIM, never an enrollment/service request.
            // Keeping it in this familiar request journey lets the Assigner see
            // it in the same MPCS queue while the case type still routes only
            // to a Veterinarian and the postmortem workflow.
            if (selectedTypeCode == "death_postmortem_claim") {
                if (selectedCattleTag.isBlank() || selectedCattleId.isBlank() || selectedCattleTag == "N/A" || selectedCattleTag == RaiseRequestStep1Activity.NEW_CATTLE_TAG || !hasAnimals) {
                    Toast.makeText(this, "Select an insured animal before reporting a death.", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                startActivity(Intent(this, RaiseClaimActivity::class.java).apply {
                    putExtra("SELECTED_CATTLE_TAG", selectedCattleTag)
                    putExtra("SELECTED_CATTLE_ID", selectedCattleId)
                })
                return@setOnClickListener
            }

            // Validation: retagging & animal_transfer require mandatory animal selection
            if (selectedTypeCode == "retagging" || selectedTypeCode == "animal_transfer") {
                if (selectedCattleTag.isBlank() || selectedCattleTag == "N/A" || selectedCattleTag == RaiseRequestStep1Activity.NEW_CATTLE_TAG || !hasAnimals) {
                    val message = if (selectedTypeCode == "retagging") {
                        "Please select an animal for retagging request."
                    } else {
                        "Please select an animal for animal transfer request."
                    }
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
            }

            val intent = Intent(this, RaiseRequestStep3Activity::class.java).apply {
                putExtra("HAS_ANIMALS", hasAnimals)
                putExtra("SELECTED_CATTLE_TAG", selectedCattleTag)
                putExtra("SELECTED_CATTLE_SPECIES", selectedCattleSpecies)
                putExtra("SELECTED_TYPE", selectedTypeName)
                putExtra("SELECTED_TYPE_CODE", selectedTypeCode)
                putExtra("SELECTED_TYPE_ID", selectedTypeId)
            }
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        requestViewModel.requestTypesResult.observe(this) { resource ->
            if (resource is Resource.Success) {
                requestTypesList = resource.data
                updateTypeCardLabels()
            }
        }
    }

    private fun updateTypeCardLabels() {
        val currentLang = LocaleHelper.getLanguage(this)

        requestTypesList.forEach { item ->
            val code = item.code ?: ""
            val name = item.name ?: ""

            when (code) {
                "retagging" -> {
                    tvTitleRetagging.text = if (currentLang == "kn") getString(R.string.requestTypeRetagging) else name.ifEmpty { getString(R.string.requestTypeRetagging) }
                }
                "insurance_renewal_or_new" -> {
                    tvTitleInsuranceRenewal.text = if (currentLang == "kn") getString(R.string.requestTypeInsuranceRenewal) else name.ifEmpty { getString(R.string.requestTypeInsuranceRenewal) }
                }
                "animal_transfer" -> {
                    tvTitleAnimalTransfer.text = if (currentLang == "kn") getString(R.string.requestTypeAnimalTransfer) else name.ifEmpty { getString(R.string.requestTypeAnimalTransfer) }
                }
                "other" -> {
                    tvTitleOther.text = if (currentLang == "kn") getString(R.string.requestTypeOther) else name.ifEmpty { getString(R.string.requestTypeOther) }
                }
            }
        }
    }

    private fun setupStepperIndicator() {
        // Step 2 in 4-step flow OR Step 1 in 3-step flow
        val currentStep = if (hasAnimals) 2 else 1
        NavigationUtils.setupStepper(this, hasAnimals = hasAnimals, currentStep = currentStep)
    }

    private fun setupTypeCardClickListeners() {
        cardTypeRetagging.setOnClickListener {
            val item = requestTypesList.find { it.code == "retagging" }
            selectType("retagging", item?.id ?: "1", tvTitleRetagging.text.toString(), cardTypeRetagging)
        }

        cardTypeInsuranceRenewal.setOnClickListener {
            val item = requestTypesList.find { it.code == "insurance_renewal_or_new" }
            selectType("insurance_renewal_or_new", item?.id ?: "2", tvTitleInsuranceRenewal.text.toString(), cardTypeInsuranceRenewal)
        }

        cardTypeAnimalTransfer.setOnClickListener {
            val item = requestTypesList.find { it.code == "animal_transfer" }
            selectType("animal_transfer", item?.id ?: "3", tvTitleAnimalTransfer.text.toString(), cardTypeAnimalTransfer)
        }

        cardTypePostmortem.setOnClickListener {
            selectType("death_postmortem_claim", "claim", tvTitlePostmortem.text.toString(), cardTypePostmortem)
        }

        cardTypeOther.setOnClickListener {
            val item = requestTypesList.find { it.code == "other" }
            selectType("other", item?.id ?: "4", tvTitleOther.text.toString(), cardTypeOther)
        }

        // Default selection: Insurance Renewal or New Insurance
        selectType("insurance_renewal_or_new", "2", getString(R.string.requestTypeInsuranceRenewal), cardTypeInsuranceRenewal)
    }

    private fun selectType(code: String, id: String, typeName: String, selectedCard: MaterialCardView) {
        selectedTypeCode = code
        selectedTypeId = id
        selectedTypeName = typeName

        val allCards = listOf(cardTypeRetagging, cardTypeInsuranceRenewal, cardTypeAnimalTransfer, cardTypePostmortem, cardTypeOther)
        allCards.forEach { card ->
            if (card == selectedCard) {
                card.setCardBackgroundColor(Color.parseColor("#EBF4FA"))
                card.strokeColor = Color.parseColor("#0072BC")
                card.strokeWidth = (2 * resources.displayMetrics.density).toInt()
            } else {
                card.setCardBackgroundColor(Color.WHITE)
                card.strokeColor = Color.parseColor("#E8E0D5")
                card.strokeWidth = (1 * resources.displayMetrics.density).toInt()
            }
        }
    }
}
