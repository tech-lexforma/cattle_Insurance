package com.example.cattleinsurance.model

data class CampInchargeRequestModel(
    val id: String,
    val title: String,
    val workCode: String,
    val statusText: String, // e.g. "Pending approval", "Approved", "Declined"
    val farmerName: String,
    val cattleTag: String,
    val requestedBy: String,
    val reasonNote: String
)
