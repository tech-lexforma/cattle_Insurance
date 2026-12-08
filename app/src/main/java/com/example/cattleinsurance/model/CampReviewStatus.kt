package com.example.cattleinsurance.model

enum class CampReviewStatus(val label: String) {
    PENDING("Pending approval"),
    APPROVED("Approved"),
    DECLINED("Declined"),
    UNDER_REVIEW("Under review"),
    COMPLETED("Completed");

    companion object {
        fun fromString(str: String?): CampReviewStatus {
            if (str.isNullOrBlank()) return PENDING
            return values().firstOrNull { 
                it.name.equals(str, ignoreCase = true) || it.label.equals(str, ignoreCase = true) 
            } ?: PENDING
        }
    }
}
