package com.example.cattleinsurance.model

data class AssignerRequestModel(
    val requestId: String,
    val title: String,
    val farmerName: String,
    val cattleTag: String,
    val submittedDate: String
)
