package com.example.cattleinsurance.ui.veterinarian

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.utils.DateTimeUtils
import kotlinx.coroutines.launch

/** Binds every postmortem step header to the selected live workflow case. */
internal fun AppCompatActivity.bindLivePostmortemHeader(workId: String) {
    lifecycleScope.launch {
        when (val response = ServiceLocator.getWorkflowRepository().case(workId)) {
            is Resource.Success -> {
                val c = response.data
                findViewById<android.widget.TextView>(R.id.tvFarmerName)?.text =
                    c.farmerName?.takeIf { it.isNotBlank() } ?: "Farmer record unavailable"
                findViewById<android.widget.TextView>(R.id.tvWorkId)?.text = c.caseNumber
                findViewById<android.widget.TextView>(R.id.tvAnimalInfo)?.text = listOfNotNull(
                    c.animalTagNumber?.takeIf { it.isNotBlank() }, c.animalSpecies?.takeIf { it.isNotBlank() },
                    c.animalBreed?.takeIf { it.isNotBlank() }, c.animalAge?.takeIf { it.isNotBlank() }?.let { "$it years" }
                ).joinToString(" • ").ifBlank { "Animal details not recorded" }
                val timing = c.dueAt?.let(DateTimeUtils::formatToIst) ?: DateTimeUtils.formatToIst(c.createdAt)
                findViewById<android.widget.TextView>(R.id.tvClaimInfo)?.text = "Claim ${c.caseNumber} • $timing"
            }
            else -> Unit
        }
    }
}
