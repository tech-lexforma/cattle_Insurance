package com.example.cattleinsurance.ui.extendedagent

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.google.android.material.button.MaterialButton

class ExtendedAgentMyDetailsActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var etFullName: EditText
    private lateinit var etPhoneNumber: EditText
    private lateinit var etAddress: EditText
    private lateinit var spMpcs: AutoCompleteTextView
    private lateinit var spVillage: AutoCompleteTextView
    private lateinit var etDob: EditText
    private lateinit var spGender: AutoCompleteTextView
    private lateinit var btnSaveChanges: MaterialButton

    private lateinit var sessionManager: SessionManager

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_extended_agent_my_details)

        sessionManager = SessionManager(this)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.PROFILE)

        initializeViews()
        setupDropdowns()
        populateExistingDetails()
        setupListeners()
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        etFullName = findViewById(R.id.etFullName)
        etPhoneNumber = findViewById(R.id.etPhoneNumber)
        etAddress = findViewById(R.id.etAddress)
        spMpcs = findViewById(R.id.spMpcs)
        spVillage = findViewById(R.id.spVillage)
        etDob = findViewById(R.id.etDob)
        spGender = findViewById(R.id.spGender)
        btnSaveChanges = findViewById(R.id.btnSaveChanges)
    }

    private fun setupDropdowns() {
        // Gender options
        val genderOptions = arrayOf("Male", "Female", "Other")
        val genderAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, genderOptions)
        spGender.setAdapter(genderAdapter)

        // MPCS / DCS options
        val mpcsOptions = arrayOf(
            "Mandya Dairy Cooperative Society",
            "Hulikere Milk Producer Cooperative",
            "Pandavapura MPCS",
            "Srirangapatna DCS"
        )
        val mpcsAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, mpcsOptions)
        spMpcs.setAdapter(mpcsAdapter)

        // Village Options (Enabled when MPCS selected)
        spMpcs.setOnItemClickListener { _, _, position, _ ->
            spVillage.isEnabled = true
            val villages = when (position) {
                0 -> arrayOf("Hulikere", "Mandya Town", "Kersalu")
                1 -> arrayOf("Hulikere Village", "Bommenahalli")
                2 -> arrayOf("Pandavapura", "Baby Grama")
                else -> arrayOf("Srirangapatna", "Ganjam")
            }
            val villageAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, villages)
            spVillage.setAdapter(villageAdapter)
            spVillage.setText("", false)
        }
    }

    private fun populateExistingDetails() {
        val name = sessionManager.getFullName()
        val phone = sessionManager.getUserPhone()

        etFullName.setText(if (!name.isNullOrEmpty()) name else "Suresh R.")
        etPhoneNumber.setText(if (!phone.isNullOrEmpty()) {
            if (phone.startsWith("+91")) phone else "+91 $phone"
        } else {
            "+91 98452 12334"
        })
        etAddress.setText("Hulikere Farm Road, Mandya")
        etDob.setText("15/08/1990")
        spGender.setText("Male", false)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        btnSaveChanges.setOnClickListener {
            val name = etFullName.text.toString().trim()
            val phone = etPhoneNumber.text.toString().trim()

            if (name.isEmpty()) {
                etFullName.error = "Full Name is required"
                return@setOnClickListener
            }

            if (phone.isEmpty() || phone.length < 10) {
                etPhoneNumber.error = "Valid phone number is required"
                return@setOnClickListener
            }

            // Save locally
            sessionManager.updateUserProfile(name, phone)

            Toast.makeText(this, "Profile details saved successfully!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
