package com.example.cattleinsurance.ui.farmer

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.google.android.material.card.MaterialCardView

class NotificationDetailActivity : AppCompatActivity() {

    private lateinit var btnBack: MaterialCardView
    private lateinit var ivDetailIcon: ImageView
    private lateinit var tvDetailTitle: TextView
    private lateinit var tvDetailBody: TextView
    private lateinit var tvDoctorName: TextView
    private lateinit var tvDoctorNote: TextView
    private lateinit var tvDetailDate: TextView
    private lateinit var tvDetailStatusPill: TextView

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_detail)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateData()
        NavigationUtils.setupBottomNavigation(this, BottomTab.PROFILE)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        ivDetailIcon = findViewById(R.id.ivDetailIcon)
        tvDetailTitle = findViewById(R.id.tvDetailTitle)
        tvDetailBody = findViewById(R.id.tvDetailBody)
        tvDoctorName = findViewById(R.id.tvDoctorName)
        tvDoctorNote = findViewById(R.id.tvDoctorNote)
        tvDetailDate = findViewById(R.id.tvDetailDate)
        tvDetailStatusPill = findViewById(R.id.tvDetailStatusPill)

        btnBack.setOnClickListener { finish() }
    }

    private fun populateData() {
        val title = intent.getStringExtra("TITLE") ?: "Request Assigned"
        val body = intent.getStringExtra("BODY") ?: "Your request (REQ-001245) for Veterinary Visit has been assigned to"
        val doctorName = intent.getStringExtra("DOCTOR_NAME") ?: "Dr. Mahesh"
        val doctorNote = intent.getStringExtra("DOCTOR_NOTE") ?: "He will contact you soon."
        val dateFull = intent.getStringExtra("DATE_FULL") ?: "12 May 2025, 09:15 AM"
        val status = intent.getStringExtra("STATUS") ?: "Inprogress"
        val iconType = intent.getStringExtra("ICON_TYPE") ?: "stethoscope"

        tvDetailTitle.text = title
        tvDetailBody.text = body
        tvDoctorName.text = doctorName
        tvDoctorNote.text = doctorNote
        tvDetailDate.text = dateFull
        tvDetailStatusPill.text = status

        when (iconType) {
            "stethoscope" -> ivDetailIcon.setImageResource(R.drawable.ic_stethoscope)
            "shield" -> ivDetailIcon.setImageResource(R.drawable.ic_shield_check)
            "search" -> ivDetailIcon.setImageResource(R.drawable.ic_search)
            else -> ivDetailIcon.setImageResource(R.drawable.ic_bell)
        }
    }
}
