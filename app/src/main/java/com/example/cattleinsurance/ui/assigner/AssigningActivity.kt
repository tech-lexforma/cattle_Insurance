package com.example.cattleinsurance.ui.assigner

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.google.android.material.card.MaterialCardView

class AssigningActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var tvSourceRequestTitle: TextView
    private lateinit var tvSourceRequestSubtitle: TextView
    private lateinit var etTaskTitle: EditText
    private lateinit var cardPriority: MaterialCardView
    private lateinit var etPriority: EditText
    private lateinit var btnAssignPersonnel: MaterialCardView
    private lateinit var tvAssignedPersonnel: TextView
    private lateinit var btnContinue: Button

    private val priorityOptions = arrayOf("High", "Medium", "Low")

    private val assignPersonnelLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK && result.data != null) {
            val selectedPersonnel = result.data?.getStringExtra("SELECTED_PERSONNEL") ?: "Suresh R."
            tvAssignedPersonnel.text = "Assigned: $selectedPersonnel"
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assigning)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateData()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvSourceRequestTitle = findViewById(R.id.tvSourceRequestTitle)
        tvSourceRequestSubtitle = findViewById(R.id.tvSourceRequestSubtitle)
        etTaskTitle = findViewById(R.id.etTaskTitle)
        cardPriority = findViewById(R.id.cardPriority)
        etPriority = findViewById(R.id.etPriority)
        btnAssignPersonnel = findViewById(R.id.btnAssignPersonnel)
        tvAssignedPersonnel = findViewById(R.id.tvAssignedPersonnel)
        btnContinue = findViewById(R.id.btnContinue)
    }

    private fun populateData() {
        val reqId = intent.getStringExtra("REQUEST_ID") ?: "REQ-001250"
        val title = intent.getStringExtra("TITLE") ?: "Veterinary Emergency"
        val farmer = intent.getStringExtra("FARMER_NAME").orEmpty().ifBlank { "Farmer details unavailable" }
        val tag = intent.getStringExtra("CATTLE_TAG") ?: "KA-12345"

        tvSourceRequestTitle.text = "$reqId: $title"
        tvSourceRequestSubtitle.text = "Farmer: $farmer | Tag: $tag"
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }

        val openPriorityPicker = { showPriorityPickerDialog() }
        cardPriority.setOnClickListener { openPriorityPicker() }
        etPriority.setOnClickListener { openPriorityPicker() }

        btnAssignPersonnel.setOnClickListener {
            val reqId = intent.getStringExtra("REQUEST_ID") ?: "REQ-001250"
            val title = intent.getStringExtra("TITLE") ?: "Veterinary Visit"
            val farmer = intent.getStringExtra("FARMER_NAME").orEmpty().ifBlank { "Farmer details unavailable" }

            val intent = Intent(this, AssignPersonnelActivity::class.java).apply {
                putExtra("REQUEST_ID", reqId)
                putExtra("TITLE", title)
                putExtra("FARMER_NAME", farmer)
            }
            assignPersonnelLauncher.launch(intent)
        }

        btnContinue.setOnClickListener {
            val taskTitle = etTaskTitle.text.toString().trim()
            val personnel = tvAssignedPersonnel.text.toString().replace("Assigned: ", "").trim()

            if (taskTitle.isEmpty()) {
                etTaskTitle.error = "Please enter task title"
                return@setOnClickListener
            }

            val intent = Intent(this, AssignedSuccessActivity::class.java).apply {
                putExtra("WORK_ID", "WRK-004521")
                putExtra("ASSIGNED_TO", if (personnel == "Assign Personnel") "Dr. Kumar V." else personnel)
                putExtra("ROLE", "Veterinarian")
            }
            startActivity(intent)
        }
    }

    private fun showCustomDropdownDialog(options: Array<String>, onOptionSelected: (String) -> Unit) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)

        val dialogView = layoutInflater.inflate(R.layout.dialog_custom_dropdown, null)
        val optionsContainer = dialogView.findViewById<LinearLayout>(R.id.layoutOptionsContainer)

        options.forEach { option ->
            val itemView = layoutInflater.inflate(R.layout.item_dropdown_option, optionsContainer, false) as TextView
            itemView.text = option
            itemView.setOnClickListener {
                onOptionSelected(option)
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

    private fun showPriorityPickerDialog() {
        showCustomDropdownDialog(priorityOptions) { selectedPriority ->
            etPriority.setText(selectedPriority)
        }
    }
}
