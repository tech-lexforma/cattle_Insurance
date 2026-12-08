package com.example.cattleinsurance.ui.assigner

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.cattleinsurance.R
import com.example.cattleinsurance.ui.extendedagent.ExtendedAgentTaskDetailActivity
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager

class AssignedSuccessActivity : AppCompatActivity() {

    private lateinit var tvWorkId: TextView
    private lateinit var tvAssignedTo: TextView
    private lateinit var tvAssignedRole: TextView
    private lateinit var tvAssignedOn: TextView
    private lateinit var tvAssignmentType: TextView
    private lateinit var tvVisitDate: TextView
    private lateinit var tvTimeSlot: TextView
    private lateinit var tvLocation: TextView
    private lateinit var btnBackToRequest: Button

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_assigned_success)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        populateData()
        setupClickListeners()

        val isFromExtendedAgent = intent.getBooleanExtra("IS_FROM_EXTENDED_AGENT", false)
        if (isFromExtendedAgent) {
            NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
        } else {
            NavigationUtils.setupBottomNavigation(this, BottomTab.REQUEST)
        }
    }

    private fun initializeViews() {
        tvWorkId = findViewById(R.id.tvWorkId)
        tvAssignedTo = findViewById(R.id.tvAssignedTo)
        tvAssignedRole = findViewById(R.id.tvAssignedRole)
        tvAssignedOn = findViewById(R.id.tvAssignedOn)
        tvAssignmentType = findViewById(R.id.tvAssignmentType)
        tvVisitDate = findViewById(R.id.tvVisitDate)
        tvTimeSlot = findViewById(R.id.tvTimeSlot)
        tvLocation = findViewById(R.id.tvLocation)
        btnBackToRequest = findViewById(R.id.btnBackToRequest)
    }

    private fun populateData() {
        val workId = intent.getStringExtra("WORK_ID")
        if (workId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work ID missing. Please select a valid task."
            )
            return
        }
        val assignedTo = intent.getStringExtra("ASSIGNED_TO") ?: "Personnel"
        val role = intent.getStringExtra("ROLE") ?: "Role"

        tvWorkId.text = workId
        tvAssignedTo.text = assignedTo
        tvAssignedRole.text = role

        val visitSchedule = intent.getStringExtra("SCHEDULED_VISIT")
        val scheduledDate = intent.getStringExtra("VISIT_DATE")
            ?: visitSchedule?.split("•")?.getOrNull(0)?.trim()
            ?: if (!visitSchedule.isNullOrBlank()) com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(visitSchedule) else "Today"

        val scheduledTime = intent.getStringExtra("VISIT_TIME_SLOT")
            ?: visitSchedule?.split("•")?.getOrNull(1)?.trim()
            ?: "10:00 AM"

        val location = intent.getStringExtra("VISIT_LOCATION")
            ?: intent.getStringExtra("LOCATION")
            ?: SessionManager(this).getVillageName()
            ?: "Farmer Address"

        tvVisitDate.text = scheduledDate
        tvTimeSlot.text = scheduledTime
        tvLocation.text = location

        val isFromExtendedAgent = intent.getBooleanExtra("IS_FROM_EXTENDED_AGENT", false)
        if (isFromExtendedAgent) {
            btnBackToRequest.text = "Back to Tasks Details"
        }
    }

    private fun setupClickListeners() {
        val isFromExtendedAgent = intent.getBooleanExtra("IS_FROM_EXTENDED_AGENT", false)
        val taskId = intent.getStringExtra("TASK_ID") ?: intent.getStringExtra("WORK_ID") ?: ""

        btnBackToRequest.setOnClickListener {
            val assignedName = tvAssignedTo.text.toString()
            Toast.makeText(this, "Task successfully assigned to $assignedName", Toast.LENGTH_SHORT).show()

            if (isFromExtendedAgent) {
                val intent = Intent(this, ExtendedAgentTaskDetailActivity::class.java).apply {
                    putExtra("TASK_ID", taskId)
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(intent)
                finish()
            } else {
                val intent = Intent(this, AssignerDashboardActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                }
                startActivity(intent)
                finish()
            }
        }
    }
}
