package com.example.cattleinsurance.ui.campincharge

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import kotlinx.coroutines.launch

/** Camp review for a Vet-verified enrollment only. Normal EA enrollment never enters here. */
class CampEnrollmentReviewActivity : AppCompatActivity() {
    private lateinit var workId: String
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camp_enrollment_review)
        workId = intent.getStringExtra("WORK_ID").orEmpty()
        if (workId.isBlank()) { finish(); return }
        findViewById<TextView>(R.id.tvWorkId).text = workId
        findViewById<TextView>(R.id.tvFarmerName).text = intent.getStringExtra("FARMER_NAME") ?: "Farmer"
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnApproveVetVerification).setOnClickListener { decide("CAMP_APPROVE", "Vet verification approved. Return enrollment to Extension Agent for final policy approval.") }
        findViewById<Button>(R.id.btnReturnToVet).setOnClickListener { requestCorrection() }
    }
    private fun requestCorrection() {
        val reason = EditText(this).apply { hint = "Mandatory correction reason"; minLines = 3 }
        AlertDialog.Builder(this).setTitle("Return to Veterinarian").setMessage("The Vet task will become active again. The revised Vet report returns to Camp review.").setView(reason)
            .setPositiveButton("Return to Vet") { _, _ ->
                val text = reason.text.toString().trim()
                if (text.isBlank()) Toast.makeText(this, "Correction reason is required.", Toast.LENGTH_LONG).show() else decide("CAMP_CORRECT", text)
            }.setNegativeButton("Cancel", null).show()
    }
    private fun decide(action: String, note: String) = lifecycleScope.launch {
        when (val result = ServiceLocator.getWorkflowRepository().action(workId, WorkflowActionRequest(action = action, note = note, reason = note))) {
            is Resource.Success -> { Toast.makeText(this@CampEnrollmentReviewActivity, "Decision saved.", Toast.LENGTH_LONG).show(); finish() }
            is Resource.Error -> Toast.makeText(this@CampEnrollmentReviewActivity, result.message, Toast.LENGTH_LONG).show()
            Resource.Loading -> Unit
        }
    }
}
