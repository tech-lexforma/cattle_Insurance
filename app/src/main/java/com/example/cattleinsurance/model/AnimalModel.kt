package com.example.cattleinsurance.model

enum class AnimalStatus {
    ALL, INSURED, UNINSURED, EXPIRING, DECEASED, EXPIRED
}

data class AnimalModel(
    val tagNumber: String,
    val farmerName: String,
    val speciesAndAge: String,
    val breed: String,
    val status: AnimalStatus,
    val statusLabel: String,
    val rightBottomDetail: String
)
