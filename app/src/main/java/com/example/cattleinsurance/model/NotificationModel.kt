package com.example.cattleinsurance.model

data class NotificationModel(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val isUnread: Boolean,
    val iconType: String,
    val doctorName: String = "Dr. Mahesh",
    val doctorNote: String = "He will contact you soon.",
    val dateFull: String = "12 May 2025, 09:15 AM",
    val status: String = "Inprogress"
)
