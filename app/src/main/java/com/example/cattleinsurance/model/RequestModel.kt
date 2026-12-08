package com.example.cattleinsurance.model

enum class RequestStatus {
    ALL, OPEN, IN_PROGRESS, RESOLVED, WAITING_FOR_FARMER, CANCELED
}

data class RequestModel(
    val requestId: String,
    val title: String,
    val animalDetail: String,
    val updatedDate: String,
    val status: RequestStatus,
    val statusLabel: String
)
