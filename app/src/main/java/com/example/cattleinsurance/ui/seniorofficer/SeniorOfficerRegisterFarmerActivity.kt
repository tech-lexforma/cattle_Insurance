package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerRegisterFarmerBinding
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel

class SeniorOfficerRegisterFarmerActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySeniorOfficerRegisterFarmerBinding
    private val viewModel: SeniorOfficerViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerRegisterFarmerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)

        setupSpinners()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupSpinners() {
        val villages = listOf("Select village in Hulikere camp", "Hulikere village", "Keregodu", "Mandya Rural")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, villages)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spVillage.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnCancel.setOnClickListener { finish() }

        binding.cardCaptureLocation.setOnClickListener {
            binding.tvLocationStatus.text = "Location captured: 12.52° N, 76.90° E"
            Toast.makeText(this, "Location captured", Toast.LENGTH_SHORT).show()
        }

        binding.btnRegisterFarmerSubmit.setOnClickListener {
            val name = binding.etFullName.text.toString().trim()
            val mobile = binding.etMobileNumber.text.toString().trim()
            val village = binding.spVillage.selectedItem?.toString() ?: "Hulikere village"
            val address = binding.etAddress.text.toString().trim()
            val location = binding.tvLocationStatus.text.toString().trim()
            val livestockCountStr = binding.etLivestockCount.text.toString().trim()

            if (name.isEmpty()) {
                binding.etFullName.error = "Please enter farmer full name"
                return@setOnClickListener
            }
            if (mobile.length != 10) {
                binding.etMobileNumber.error = "Please enter 10-digit mobile number"
                return@setOnClickListener
            }
            if (address.isEmpty()) {
                binding.etAddress.error = "Please enter address"
                return@setOnClickListener
            }
            if (livestockCountStr.isEmpty()) {
                binding.etLivestockCount.error = "Please enter livestock count"
                return@setOnClickListener
            }
            if (!binding.cbConsent.isChecked) {
                Toast.makeText(this, "Farmer consent is required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val count = livestockCountStr.toIntOrNull() ?: 1
            viewModel.registerFarmer(name, mobile, village, address, location, count, true)
        }
    }

    private fun observeViewModel() {
        viewModel.registerFarmerResult.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    Toast.makeText(this, "Farmer registered successfully!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }
    }
}
