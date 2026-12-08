package com.example.cattleinsurance.model

data class EnrollmentReview(
    val id: String,
    val farmerName: String,
    val farmerId: String,
    val village: String,
    val animalBreed: String,
    val animalGender: String,
    val age: String,
    val weight: String,
    val stage: String,
    val milkYield: String,
    val earTag: String,
    val muzzleId: String,
    val muzzleImages: List<DocumentItem> = emptyList(),
    val bodyConditionScore: String,
    val bodyConditionImages: List<DocumentItem> = emptyList(),
    val insuredAmountEstimate: String,
    val documents: List<DocumentItem> = emptyList(),
    val status: CampReviewStatus,
    val remarks: String? = null,
    val timestamp: String = "Today"
)
