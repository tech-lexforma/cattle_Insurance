package com.example.cattleinsurance.model

data class PostmortemReview(
    val id: String,
    val workId: String,
    val farmerName: String,
    val cattleTag: String,
    val animalBreed: String,
    val animalGender: String,
    val age: String,
    val claimNo: String,
    val policyNo: String,
    val reportedDeathDate: String,
    val pmDate: String,
    val location: String,
    val causeOfDeath: String,
    val autopsyNotes: String,
    val vetName: String,
    val evidence: List<DocumentItem> = emptyList(),
    val status: CampReviewStatus,
    val remarks: String? = null,
    val timestamp: String = "Today"
)
