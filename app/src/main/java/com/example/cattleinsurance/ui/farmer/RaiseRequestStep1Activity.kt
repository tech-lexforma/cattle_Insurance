package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.AnimalModel
import com.example.cattleinsurance.model.AnimalStatus
import com.example.cattleinsurance.network.RetrofitInstance
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RaiseRequestStep1Activity : AppCompatActivity() {

    companion object {
        const val NEW_CATTLE_TAG = "NEW_CATTLE"
    }

    private lateinit var btnBack: MaterialCardView
    private lateinit var etSearchCattle: EditText
    private lateinit var layoutCattleContainer: LinearLayout
    private lateinit var progressBar: ProgressBar
    private lateinit var btnNext: Button

    private val allCattleList = mutableListOf<AnimalModel>()
    private var selectedCattleTag: String = ""
    private var selectedCattleId: String = ""
    private var selectedCattleSpecies: String = ""
    private var selectedCattleCard: MaterialCardView? = null

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_raise_request_step1)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupStepperIndicator()
        fetchFarmerAnimalsAndSetup()
        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        etSearchCattle = findViewById(R.id.etSearchCattle)
        layoutCattleContainer = findViewById(R.id.layoutCattleContainer)
        progressBar = findViewById(R.id.progressBar)
        btnNext = findViewById(R.id.btnNext)

        btnBack.setOnClickListener { finish() }

        btnNext.setOnClickListener {
            val intent = Intent(this, RaiseRequestStep2Activity::class.java).apply {
                putExtra("HAS_ANIMALS", true)
                putExtra("SELECTED_CATTLE_TAG", selectedCattleTag)
                putExtra("SELECTED_CATTLE_ID", selectedCattleId)
                putExtra("SELECTED_CATTLE_SPECIES", selectedCattleSpecies)
            }
            startActivity(intent)
        }

        etSearchCattle.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterCattle(s?.toString()?.trim() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupStepperIndicator() {
        NavigationUtils.setupStepper(this, hasAnimals = true, currentStep = 1)
    }

    private fun fetchFarmerAnimalsAndSetup() {
        val sessionManager = SessionManager(this)
        val farmerCode = sessionManager.getFarmerCode()
        val fullName = sessionManager.getFullName() ?: ""

        if (farmerCode.isNullOrEmpty()) {
            allCattleList.clear()
            // A newly registered farmer may not yet have a farmer code or an
            // existing animal. Keep the new-cattle card visible so enrollment
            // can start from scratch instead of showing an empty dead end.
            layoutCattleContainer.visibility = View.VISIBLE
            renderCattleList(emptyList())
            return
        }

        progressBar.visibility = View.VISIBLE
        layoutCattleContainer.visibility = View.GONE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val response = RetrofitInstance.apiInterface.getFarmerAnimals(farmerCode)
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        val dtoList = response.body()?.data
                        if (!dtoList.isNullOrEmpty()) {
                            val animals = dtoList.map { it.toAnimalModel(fullName) }
                            allCattleList.clear()
                            allCattleList.addAll(animals)
                            layoutCattleContainer.visibility = View.VISIBLE
                            renderCattleList(allCattleList)
                        } else {
                            // A valid farmer profile with no animals is the
                            // normal first-registration path.
                            layoutCattleContainer.visibility = View.VISIBLE
                            renderCattleList(emptyList())
                        }
                    } else {
                        allCattleList.clear()
                        // Never turn a failed/stale list lookup into a dead
                        // end. The farmer can still register newly bought
                        // cattle, and the field worker will complete tagging.
                        layoutCattleContainer.visibility = View.VISIBLE
                        renderCattleList(emptyList())
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    allCattleList.clear()
                    layoutCattleContainer.visibility = View.VISIBLE
                    renderCattleList(emptyList())
                }
            }
        }
    }

    private fun setupSampleCattleData() {
        allCattleList.clear()
        allCattleList.add(AnimalModel("KA-12345", "Farmer", "Cow • 4 Years", "Breed: HF Cross", AnimalStatus.INSURED, "Insured", ""))
        allCattleList.add(AnimalModel("KA-67890", "Farmer", "Cow • 6 Years", "Breed: HF Cross", AnimalStatus.INSURED, "Insured", ""))
        allCattleList.add(AnimalModel("KA-13579", "Farmer", "Buffalo • 5 Years", "Breed: Murrah", AnimalStatus.INSURED, "Insured", ""))

        layoutCattleContainer.visibility = View.VISIBLE
        renderCattleList(allCattleList)
    }

    private fun renderCattleList(list: List<AnimalModel>) {
        layoutCattleContainer.removeAllViews()
        val inflater = LayoutInflater.from(this)

        // Farmers can begin a new-insurance journey before an animal has a tag.
        // The Extension Agent validates all fields and replaces this draft state
        // with the real tagged animal during enrollment.
        val newCattleCard = inflater.inflate(R.layout.item_select_cattle_card, layoutCattleContainer, false) as MaterialCardView
        newCattleCard.findViewById<TextView>(R.id.tvCattleTag).text = "Register newly bought cattle"
        newCattleCard.findViewById<TextView>(R.id.tvCattleSpeciesAge).text = "Tagging and insurance will be completed by an Extension Agent"
        newCattleCard.findViewById<TextView>(R.id.tvStatusBadge).text = "New"
        newCattleCard.setOnClickListener {
            selectCattleCard(NEW_CATTLE_TAG, "", "New cattle — tag pending", newCattleCard)
        }
        layoutCattleContainer.addView(newCattleCard)

        list.forEachIndexed { index, animal ->
            val cardView = inflater.inflate(R.layout.item_select_cattle_card, layoutCattleContainer, false) as MaterialCardView
            val tvTag = cardView.findViewById<TextView>(R.id.tvCattleTag)
            val tvSpeciesAge = cardView.findViewById<TextView>(R.id.tvCattleSpeciesAge)
            val tvStatusBadge = cardView.findViewById<TextView>(R.id.tvStatusBadge)

            tvTag.text = animal.tagNumber
            tvSpeciesAge.text = animal.speciesAndAge
            tvStatusBadge.text = animal.statusLabel

            cardView.setOnClickListener {
                selectCattleCard(animal.tagNumber, animal.backendId, animal.speciesAndAge, cardView)
            }

            layoutCattleContainer.addView(cardView)

            if (index == 0) {
                selectCattleCard(animal.tagNumber, animal.backendId, animal.speciesAndAge, cardView)
            }
        }
        if (list.isEmpty()) selectCattleCard(NEW_CATTLE_TAG, "", "New cattle — tag pending", newCattleCard)
    }

    private fun selectCattleCard(tag: String, backendId: String, species: String, card: MaterialCardView) {
        selectedCattleTag = tag
        selectedCattleId = backendId
        selectedCattleSpecies = species

        selectedCattleCard?.apply {
            setCardBackgroundColor(Color.WHITE)
            strokeColor = Color.parseColor("#E8E0D5")
            strokeWidth = (1 * resources.displayMetrics.density).toInt()
        }

        selectedCattleCard = card
        card.setCardBackgroundColor(Color.parseColor("#EBF4FA"))
        card.strokeColor = Color.parseColor("#0072BC")
        card.strokeWidth = (2 * resources.displayMetrics.density).toInt()
    }

    private fun filterCattle(query: String) {
        if (query.isEmpty()) {
            renderCattleList(allCattleList)
            return
        }
        val filtered = allCattleList.filter {
            it.tagNumber.contains(query, ignoreCase = true) ||
                    it.speciesAndAge.contains(query, ignoreCase = true) ||
                    it.breed.contains(query, ignoreCase = true)
        }
        renderCattleList(filtered)
    }
}
