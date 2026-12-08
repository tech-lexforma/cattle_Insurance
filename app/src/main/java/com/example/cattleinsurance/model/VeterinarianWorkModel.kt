package com.example.cattleinsurance.model

data class VeterinarianWorkModel(
    val workId: String,
    val title: String,
    val farmerName: String,
    val cattleTag: String,
    val location: String,
    val linkedClaim: String? = null,
    val buttonText: String,
    /** Server-derived task state shown on the Vet dashboard. */
    val statusLabel: String = "Assigned"
)
