package com.example.cattleinsurance.ui.extendedagent

import java.io.Serializable

enum class TaskStatus : Serializable {
    ALL, COMPLETED, IN_PROGRESS, ASSIGNED
}

data class ExtendedAgentTaskModel(
    val id: String,
    val caseType: String = "ENROLLMENT",
    val title: String,
    val farmerName: String,
    val farmerCode: String,
    val farmerPhone: String,
    val farmerCategory: String = "",
    val cattleTag: String,
    val cattleBreed: String,
    val location: String,
    val landmark: String = "",
    val cattleCountInfo: String = "",
    val scheduleTime: String = "Not scheduled",
    val distanceText: String = "",
    val badgeText: String = "",
    val status: TaskStatus = TaskStatus.ASSIGNED,
    val description: String = "",
    val village: String = "",
    val district: String = ""
) : Serializable
