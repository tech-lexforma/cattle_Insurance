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
    val rightBottomDetail: String,
    /** Canonical backend identifier. UI always displays [tagNumber], while
     * workflow mutations use this value to avoid sending an ear tag as an ID. */
    val backendId: String = ""
)
