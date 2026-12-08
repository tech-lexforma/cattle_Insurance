package com.example.cattleinsurance.model

data class VeterinarianTaskModel(
    val workId: String,
    val title: String,
    val farmerName: String,
    val cattleTag: String,
    val location: String,
    val scheduleTime: String,
    val claimInfo: String? = null,
    val status: String,
    /** Server task type is retained for routing and filters; labels are presentation only. */
    val taskType: String = "",
    val caseType: String = ""
)
