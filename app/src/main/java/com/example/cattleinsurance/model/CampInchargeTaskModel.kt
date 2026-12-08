package com.example.cattleinsurance.model

enum class CampTaskType {
    ENROLLMENT, POSTMORTEM
}

data class CampInchargeTaskModel(
    val id: String,
    val type: CampTaskType,
    val title: String,
    val statusText: String,
    val farmerName: String,
    val village: String,
    val extraId: String
)
