package com.example.cattleinsurance.model

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale

data class ClaimFarmerDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("photo_url") val photoUrl: String? = null
)

data class ClaimDescriptionDto(
    @SerializedName("original") val original: String? = null,
    @SerializedName("originalLanguage") val originalLanguage: String? = null,
    @SerializedName("en") val en: String? = null,
    @SerializedName("kn") val kn: String? = null
) {
    fun getDisplayDescription(langCode: String = "en"): String {
        return if (langCode == "kn" && !kn.isNullOrBlank()) {
            kn
        } else if (!en.isNullOrBlank()) {
            en
        } else if (!original.isNullOrBlank()) {
            original
        } else {
            "Insurance claim"
        }
    }
}

data class ClaimTimelineItemDto(
    @SerializedName("name") val name: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("date") val date: String? = null,
    @SerializedName("time") val time: String? = null,
    @SerializedName("reason") val reason: String? = null
) {
    fun toTimelineStepModel(formattedAmountStr: String? = null): TimelineStepModel {
        val stepName = name ?: title ?: "Step"
        val statusLower = (status ?: "").lowercase()
        val isDone = statusLower == "completed" || statusLower == "approved" || statusLower == "paid"
        val isInProgress = statusLower == "in_progress" || statusLower == "active" || statusLower == "under_review" || stepName.contains("review", ignoreCase = true)
        val isRejected = statusLower == "rejected" || statusLower.contains("reject")

        var dateDisplay = when {
            !date.isNullOrBlank() && !time.isNullOrBlank() -> "$date, $time"
            !date.isNullOrBlank() -> date
            !reason.isNullOrBlank() -> reason
            else -> if (isInProgress) "In Progress" else status ?: ""
        }

        if (isDone && !formattedAmountStr.isNullOrBlank() &&
            (stepName.contains("Approved", ignoreCase = true) || stepName.contains("Payment", ignoreCase = true) || stepName.contains("Paid", ignoreCase = true))) {
            dateDisplay = "$formattedAmountStr • $dateDisplay"
        }

        val stepStatusType = when {
            isRejected -> "rejected"
            isInProgress -> "in_progress"
            isDone -> "completed"
            else -> "pending"
        }

        return TimelineStepModel(
            title = stepName,
            date = dateDisplay,
            isCompleted = isDone,
            stepStatusType = stepStatusType
        )
    }
}

data class ClaimItemDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("claimNo") val claimNo: String? = null,
    @SerializedName("farmer") val farmer: ClaimFarmerDto? = null,
    @SerializedName("animalId") val animalId: String? = null,
    @SerializedName("amount") val amount: Double? = 0.0,
    @SerializedName("approvedAmount") val approvedAmount: Double? = null,
    @SerializedName("description") val description: Any? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("uiStatus") val uiStatus: String? = null,
    @SerializedName("submittedAt") val submittedAt: String? = null,
    @SerializedName("timeline") val timeline: List<ClaimTimelineItemDto>? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("updatedAt") val updatedAt: String? = null,
    @SerializedName("rejectionReason") val rejectionReason: String? = null
) {
    fun getFormattedAmount(): String {
        val amt = approvedAmount ?: amount ?: 0.0
        return String.format(Locale.getDefault(), "₹%,d", amt.toLong())
    }

    fun getDisplayDescription(langCode: String = "en"): String {
        return when (description) {
            is String -> description
            else -> {
                try {
                    val gson = Gson()
                    val jsonStr = gson.toJson(description)
                    val descDto = gson.fromJson(jsonStr, ClaimDescriptionDto::class.java)
                    descDto?.getDisplayDescription(langCode) ?: "Insurance claim"
                } catch (_: Exception) {
                    "Insurance claim"
                }
            }
        }
    }

    fun toClaimModel(langCode: String = "en"): ClaimModel {
        val finalClaimNo = claimNo ?: id ?: "CLM-000000"
        val farmerName = farmer?.name ?: "Farmer"
        val finalAmount = getFormattedAmount()
        val descStr = getDisplayDescription(langCode)

        val statusUpper = (status ?: "").uppercase()
        val parsedStatus = when {
            statusUpper.contains("REVIEW") || statusUpper.contains("UNDER") || statusUpper == "SUBMITTED" || statusUpper.contains("PROGRESS") -> ClaimStatus.REVIEW
            statusUpper == "PAID" -> ClaimStatus.PAID
            statusUpper == "APPROVED" -> ClaimStatus.APPROVED
            statusUpper == "REJECTED" -> ClaimStatus.REJECTED
            statusUpper.contains("PM") -> ClaimStatus.PM_PENDING
            else -> if (uiStatus?.contains("Approved", ignoreCase = true) == true) ClaimStatus.APPROVED else ClaimStatus.REVIEW
        }

        val finalStatusLabel = uiStatus ?: when (parsedStatus) {
            ClaimStatus.REVIEW -> "In Review"
            ClaimStatus.APPROVED -> "Approved"
            ClaimStatus.PAID -> "Paid"
            ClaimStatus.REJECTED -> "Rejected"
            ClaimStatus.PM_PENDING -> "PM Pending"
        }

        val timelineStepModels = timeline?.map { it.toTimelineStepModel(finalAmount) } ?: emptyList()
        val dateDisplay = formatSubmittedDate(submittedAt ?: createdAt ?: "")

        return ClaimModel(
            claimId = finalClaimNo,
            farmerName = farmerName,
            amount = finalAmount,
            status = parsedStatus,
            statusLabel = finalStatusLabel,
            pendingDays = if (parsedStatus == ClaimStatus.REVIEW) "17d pending" else null,
            dateSubmitted = dateDisplay,
            animalId = animalId ?: "KA-00000",
            description = descStr,
            timelineSteps = timelineStepModels
        )
    }

    private fun formatSubmittedDate(dateIso: String): String {
        if (dateIso.isBlank()) return "Recently"
        return com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(dateIso)
    }
}

data class ClaimsSummaryDto(
    @SerializedName("submitted") val submitted: Int? = 0,
    @SerializedName("vetAssigned") val vetAssigned: Int? = 0,
    @SerializedName("pmCompleted") val pmCompleted: Int? = 0,
    @SerializedName("review") val review: Int? = 0,
    @SerializedName("inReview") val inReview: Int? = 0,
    @SerializedName("in_review") val inReviewSnake: Int? = 0,
    @SerializedName("approved") val approved: Int? = 0,
    @SerializedName("paid") val paid: Int? = 0,
    @SerializedName("rejected") val rejected: Int? = 0
) {
    fun getReviewCount(): Int {
        val direct = inReview ?: inReviewSnake ?: review ?: 0
        val sub = submitted ?: 0
        val vet = vetAssigned ?: 0
        val pm = pmCompleted ?: 0
        return direct + sub + vet + pm
    }
}

data class ClaimsDataData(
    @SerializedName("farmerId") val farmerId: String? = null,
    @SerializedName("summary") val summary: ClaimsSummaryDto? = null,
    @SerializedName("claims") val claims: List<ClaimItemDto>? = null,
    @SerializedName("count") val count: Int? = 0
)

data class ClaimsResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: ClaimsDataData? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)
