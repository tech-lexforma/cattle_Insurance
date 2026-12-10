package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.AnimalModel
import com.example.cattleinsurance.model.AnimalStatus
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.viewmodel.AnimalsViewModel
import java.util.Locale
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class AnimalsActivity : AppCompatActivity() {

    private lateinit var etSearch: EditText
    private lateinit var chipAll: TextView
    private lateinit var chipInsured: TextView
    private lateinit var chipUninsured: TextView
    private lateinit var chipExpiring: TextView
    private lateinit var chipDeceased: TextView
    private lateinit var rvAnimals: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var progressBar: ProgressBar

    private lateinit var navHome: LinearLayout
    private lateinit var navAnimals: LinearLayout

    private lateinit var adapter: AnimalsAdapter
    private val allAnimalsList = mutableListOf<AnimalModel>()
    private var selectedStatus: AnimalStatus = AnimalStatus.ALL
    private var currentSearchQuery: String = ""

    private val animalsViewModel: AnimalsViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_animals)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupRecyclerView()
        setupSearchAndFilters()
        updateChipSelection(selectedStatus)
        observeViewModel()
        fetchFarmerAnimals()
        setupNavigation()
    }

    private fun initializeViews() {
        etSearch = findViewById(R.id.etSearch)
        chipAll = findViewById(R.id.chipAll)
        chipInsured = findViewById(R.id.chipInsured)
        chipUninsured = findViewById(R.id.chipUninsured)
        chipExpiring = findViewById(R.id.chipExpiring)
        chipDeceased = findViewById(R.id.chipDeceased)
        rvAnimals = findViewById(R.id.rvAnimals)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        progressBar = findViewById(R.id.progressBar)

        navHome = findViewById(R.id.navHome)
        navAnimals = findViewById(R.id.navAnimals)

        val btnBack = findViewById<View>(R.id.btnBack)
        btnBack?.setOnClickListener { finish() }
        findViewById<View>(R.id.btnRegisterNewCattle).setOnClickListener {
            startActivity(android.content.Intent(this, RaiseRequestStep1Activity::class.java))
        }
    }

    private fun fetchFarmerAnimals() {
        val sessionManager = SessionManager(this)
        val farmerCode = sessionManager.getFarmerCode()
        val fullName = sessionManager.getFullName() ?: ""

        if (!farmerCode.isNullOrEmpty()) {
            animalsViewModel.fetchFarmerAnimals(farmerCode, fullName)
        } else {
            allAnimalsList.clear()
            filterAnimals()
        }
    }

    private fun observeViewModel() {
        animalsViewModel.animalsResult.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    layoutEmptyState.visibility = View.GONE
                    rvAnimals.visibility = View.GONE
                }
                is Resource.Success -> {
                    progressBar.visibility = View.GONE
                    allAnimalsList.clear()
                    allAnimalsList.addAll(resource.data)
                    filterAnimals()
                    applyPaidPostmortemStatus()
                }
                is Resource.Error -> {
                    progressBar.visibility = View.GONE
                    val msg = resource.message
                    if (msg.contains("Invalid or expired", ignoreCase = true) ||
                        msg.contains("Session expired", ignoreCase = true) ||
                        msg.contains("UNAUTHORIZED", ignoreCase = true) ||
                        msg.contains("Invalid JWT", ignoreCase = true) ||
                        msg.contains("401", ignoreCase = true)) {
                        Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_LONG).show()
                        val intent = android.content.Intent(this, com.example.cattleinsurance.ui.LoginActivity::class.java).apply {
                            flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        filterAnimals()
                    }
                }
            }
        }
    }

    @Suppress("unused")
    private fun setupSampleData() {
        allAnimalsList.clear()
        allAnimalsList.add(
            AnimalModel(
                tagNumber = "KA-12345",
                farmerName = "Thimmakka P.",
                speciesAndAge = "Cow • 4 Years",
                breed = "Breed: HF Cross",
                status = AnimalStatus.INSURED,
                statusLabel = "Insured",
                rightBottomDetail = ""
            )
        )
        allAnimalsList.add(
            AnimalModel(
                tagNumber = "KA-24680",
                farmerName = "Basavaraju N.",
                speciesAndAge = "Cow • 3 Years",
                breed = "Breed: HF Cross",
                status = AnimalStatus.UNINSURED,
                statusLabel = "Uninsured",
                rightBottomDetail = "Needs Verification"
            )
        )
        allAnimalsList.add(
            AnimalModel(
                tagNumber = "KA-12345",
                farmerName = "Thimmakka P.",
                speciesAndAge = "Cow • 4 Years",
                breed = "Breed: HF Cross",
                status = AnimalStatus.DECEASED,
                statusLabel = "Deceased",
                rightBottomDetail = "Claim amount pending assessment"
            )
        )
        allAnimalsList.add(
            AnimalModel(
                tagNumber = "KA-24680",
                farmerName = "Basavaraju N.",
                speciesAndAge = "Cow • 3 Years",
                breed = "Breed: HF Cross",
                status = AnimalStatus.EXPIRED,
                statusLabel = "Expired",
                rightBottomDetail = "Expired on 26/05/2026"
            )
        )
    }

    private fun setupRecyclerView() {
        adapter = AnimalsAdapter(allAnimalsList)
        rvAnimals.layoutManager = LinearLayoutManager(this)
        rvAnimals.adapter = adapter
    }

    /** The animal endpoint owns animal data; the live workflow confirms when a
     * paid death/postmortem claim has made an animal deceased. */
    private fun applyPaidPostmortemStatus() {
        lifecycleScope.launch {
            when (val result = com.example.cattleinsurance.di.ServiceLocator
                .getWorkflowRepository().mappedQueue("mine")) {
                is Resource.Success -> {
                    val deceasedReferences = result.data.asSequence()
                        .filter { case ->
                            case.caseType.equals("CLAIM", true) &&
                                case.status.equals("CLAIM_PAID", true) &&
                                isDeathPostmortemClaim(case.requestPurpose, case.notes)
                        }
                        .flatMap { case -> sequenceOf(case.animalId, case.animalTagNumber) }
                        .filter { !it.isNullOrBlank() }
                        .map { it!!.trim().lowercase(Locale.ROOT) }
                        .toSet()
                    if (deceasedReferences.isEmpty()) return@launch

                    val updated = allAnimalsList.map { animal ->
                        val tagMatches = deceasedReferences.contains(animal.tagNumber.trim().lowercase(Locale.ROOT))
                        val idMatches = animal.backendId.isNotBlank() &&
                            deceasedReferences.contains(animal.backendId.trim().lowercase(Locale.ROOT))
                        if (tagMatches || idMatches) animal.copy(
                            status = AnimalStatus.DECEASED,
                            statusLabel = "Deceased",
                            rightBottomDetail = "Death claim paid"
                        ) else animal
                    }
                    allAnimalsList.clear()
                    allAnimalsList.addAll(updated)
                    filterAnimals()
                }
                else -> Unit
            }
        }
    }

    private fun isDeathPostmortemClaim(requestPurpose: String?, notes: String?): Boolean {
        val detail = "$requestPurpose $notes"
        return detail.contains("death", true) || detail.contains("postmortem", true)
    }

    private fun setupSearchAndFilters() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s?.toString()?.trim() ?: ""
                filterAnimals()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        chipAll.setOnClickListener { updateChipSelection(AnimalStatus.ALL) }
        chipInsured.setOnClickListener { updateChipSelection(AnimalStatus.INSURED) }
        chipUninsured.setOnClickListener { updateChipSelection(AnimalStatus.UNINSURED) }
        chipExpiring.setOnClickListener { updateChipSelection(AnimalStatus.EXPIRING) }
        chipDeceased.setOnClickListener { updateChipSelection(AnimalStatus.DECEASED) }
    }

    private fun updateChipSelection(status: AnimalStatus) {
        selectedStatus = status

        val chips = listOf(chipAll, chipInsured, chipUninsured, chipExpiring, chipDeceased)
        val statuses = listOf(AnimalStatus.ALL, AnimalStatus.INSURED, AnimalStatus.UNINSURED, AnimalStatus.EXPIRING, AnimalStatus.DECEASED)

        val paddingHorizontal = (16 * resources.displayMetrics.density).toInt()

        chips.forEachIndexed { index, chip ->
            if (statuses[index] == status) {
                chip.setBackgroundResource(R.drawable.bg_chip_active)
                chip.setTextColor(ContextCompat.getColor(this, R.color.white))
                chip.setTypeface(null, Typeface.BOLD)
            } else {
                chip.setBackgroundResource(R.drawable.bg_chip_inactive)
                chip.setTextColor(ContextCompat.getColor(this, R.color.grayText))
                chip.setTypeface(null, Typeface.NORMAL)
            }
            chip.setPadding(paddingHorizontal, 0, paddingHorizontal, 0)
        }

        filterAnimals()
    }

    private fun filterAnimals() {
        val filtered = allAnimalsList.filter { animal ->
            val matchesStatus = when (selectedStatus) {
                AnimalStatus.ALL -> true
                AnimalStatus.INSURED -> animal.status == AnimalStatus.INSURED
                AnimalStatus.UNINSURED -> animal.status == AnimalStatus.UNINSURED
                AnimalStatus.EXPIRING -> (animal.status == AnimalStatus.EXPIRING || animal.status == AnimalStatus.EXPIRED)
                AnimalStatus.DECEASED -> animal.status == AnimalStatus.DECEASED
                AnimalStatus.EXPIRED -> animal.status == AnimalStatus.EXPIRED
            }

            val query = currentSearchQuery.lowercase(Locale.ROOT)
            val matchesSearch = query.isEmpty() ||
                    animal.tagNumber.lowercase(Locale.ROOT).contains(query) ||
                    animal.farmerName.lowercase(Locale.ROOT).contains(query) ||
                    animal.statusLabel.lowercase(Locale.ROOT).contains(query) ||
                    animal.breed.lowercase(Locale.ROOT).contains(query)

            matchesStatus && matchesSearch
        }

        adapter.updateList(filtered)

        if (progressBar.visibility != View.VISIBLE) {
            if (filtered.isEmpty()) {
                layoutEmptyState.visibility = View.VISIBLE
                rvAnimals.visibility = View.GONE
            } else {
                layoutEmptyState.visibility = View.GONE
                rvAnimals.visibility = View.VISIBLE
            }
        } else {
            layoutEmptyState.visibility = View.GONE
        }
    }

    private fun setupNavigation() {
        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }
}
