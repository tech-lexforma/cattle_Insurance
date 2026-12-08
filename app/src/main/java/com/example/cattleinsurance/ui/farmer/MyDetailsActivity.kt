package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.ScrollView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.repository.MainRepository
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MyDetailsActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var etFullName: EditText
    private lateinit var etMobileNumber: EditText
    private lateinit var etAddress: EditText
    private lateinit var cardVillage: MaterialCardView
    private lateinit var etVillage: EditText
    private lateinit var ivVillageDropdown: ImageView
    private lateinit var cardCooperative: MaterialCardView
    private lateinit var etCooperative: EditText
    private lateinit var ivCooperativeDropdown: ImageView
    private lateinit var btnSaveChanges: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var scrollViewContent: ScrollView

    private val repository = MainRepository()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_details)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        disableAllFields()
        fetchProfileData()
        NavigationUtils.setupBottomNavigation(this, BottomTab.PROFILE)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        etFullName = findViewById(R.id.etFullName)
        etMobileNumber = findViewById(R.id.etMobileNumber)
        etAddress = findViewById(R.id.etAddress)
        cardVillage = findViewById(R.id.cardVillage)
        etVillage = findViewById(R.id.etVillage)
        ivVillageDropdown = findViewById(R.id.ivVillageDropdown)
        cardCooperative = findViewById(R.id.cardCooperative)
        etCooperative = findViewById(R.id.etCooperative)
        ivCooperativeDropdown = findViewById(R.id.ivCooperativeDropdown)
        btnSaveChanges = findViewById(R.id.btnSaveChanges)
        progressBar = findViewById(R.id.progressBar)
        scrollViewContent = findViewById(R.id.scrollViewContent)

        btnBack.setOnClickListener { finish() }
    }

    private fun disableAllFields() {
        // Disable Full Name
        etFullName.isEnabled = false
        etFullName.isFocusable = false

        // Disable Mobile Number
        etMobileNumber.isEnabled = false
        etMobileNumber.isFocusable = false

        // Disable Address
        etAddress.isEnabled = false
        etAddress.isFocusable = false

        // Disable Village
        etVillage.isEnabled = false
        etVillage.isFocusable = false
        cardVillage.isEnabled = false
        cardVillage.isClickable = false
        cardVillage.setOnClickListener(null)
        ivVillageDropdown.visibility = View.GONE

        // Disable MPCS / DCS Cooperative
        etCooperative.isEnabled = false
        etCooperative.isFocusable = false
        cardCooperative.isEnabled = false
        cardCooperative.isClickable = false
        cardCooperative.setOnClickListener(null)
        ivCooperativeDropdown.visibility = View.GONE

        // Hide Save Changes button
        btnSaveChanges.visibility = View.GONE
    }

    private fun fetchProfileData() {
        val sessionManager = SessionManager(this)
        val role = sessionManager.getSelectedRole()
        val farmerCode = sessionManager.getFarmerCode() ?: "FRM-000123"

        if (com.example.cattleinsurance.utils.RoleConstants.isSeniorOfficer(role)) {
            cardCooperative.visibility = View.GONE
        } else {
            cardCooperative.visibility = View.VISIBLE
        }

        // Show centered loader and hide content while API is loading
        progressBar.visibility = View.VISIBLE
        scrollViewContent.visibility = View.GONE

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = repository.getProfile(farmerCode)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()
                        val data = body?.user ?: body?.data ?: body?.profile

                        val name = data?.getResolvedFullName() ?: sessionManager.getFullName() ?: ""
                        val phone = data?.getResolvedPhone() ?: sessionManager.getUserPhone() ?: ""
                        val address = data?.address ?: sessionManager.getAddress() ?: ""
                        val village = data?.getResolvedVillage() ?: sessionManager.getVillageName() ?: ""
                        val mpcs = data?.getResolvedMpcs() ?: sessionManager.getMpcsName() ?: ""

                        etFullName.setText(name)
                        etMobileNumber.setText(if (phone.isNotBlank()) (if (phone.startsWith("+91")) phone else "+91 $phone") else "")
                        etAddress.setText(address)
                        etVillage.setText(village)
                        etCooperative.setText(mpcs)
                    } else {
                        fallbackToSessionData(sessionManager)
                    }
                    // Hide loader and display loaded content
                    progressBar.visibility = View.GONE
                    scrollViewContent.visibility = View.VISIBLE
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    fallbackToSessionData(sessionManager)
                    progressBar.visibility = View.GONE
                    scrollViewContent.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun fallbackToSessionData(sessionManager: SessionManager) {
        val name = sessionManager.getFullName() ?: ""
        val phone = sessionManager.getUserPhone() ?: ""
        val address = sessionManager.getAddress() ?: ""
        val village = sessionManager.getVillageName() ?: ""
        val mpcs = sessionManager.getMpcsName() ?: ""

        etFullName.setText(name)
        etMobileNumber.setText(if (phone.isNotBlank()) (if (phone.startsWith("+91")) phone else "+91 $phone") else "")
        etAddress.setText(address)
        etVillage.setText(village)
        etCooperative.setText(mpcs)
    }
}
