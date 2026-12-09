package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class FarmerInfo(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("photo_url") val photoUrl: String? = null
)

data class DashboardSummary(
    @SerializedName("my_animals") val myAnimals: Int? = 0,
    @SerializedName("insured_animals") val insuredAnimals: Int? = 0,
    @SerializedName("active_claims") val activeClaims: Int? = 0,
    @SerializedName("open_requests") val openRequests: Int? = 0,
    @SerializedName("total_requests") val totalRequests: Int? = 0,
    @SerializedName("settled_claims") val settledClaims: Int? = 0,
    @SerializedName("settled_claim_amount") val settledClaimAmount: Any? = null,
    @SerializedName("settled_amount") val settledAmount: Any? = null
) {
    fun getFormattedSettledAmount(): Double {
        val amountObj = settledClaimAmount ?: settledAmount
        return when (amountObj) {
            is Number -> amountObj.toDouble()
            is String -> amountObj.toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
    }
}

data class DashboardClaimStep(
    @SerializedName("code") val code: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("subtitle") val subtitle: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("date") val date: String? = null,
    @SerializedName("time") val time: String? = null,
    @SerializedName("approved_amount") val approvedAmount: Any? = null,
    @SerializedName("currency") val currency: String? = null,
    @SerializedName("payment_status") val paymentStatus: String? = null,
    @SerializedName("reason") val reason: String? = null,
    @SerializedName("completed") val completed: Boolean? = null,
    @SerializedName("active") val active: Boolean? = null
)

data class DashboardClaim(
    @SerializedName("claim_id") val claimId: String? = null,
    @SerializedName("claim_number") val claimNumber: String? = null,
    @SerializedName("id") val id: Any? = null,
    @SerializedName("current_status") val currentStatus: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("steps") val steps: List<DashboardClaimStep>? = null
)

data class FarmerDashboardData(
    @SerializedName("farmer") val farmer: FarmerInfo? = null,
    @SerializedName("summary") val summary: DashboardSummary? = null,
    @SerializedName("claim_status") val claimStatus: List<DashboardClaim>? = null
)

data class FarmerDashboardResponse(
    @SerializedName("success") val success: Boolean? = false,
    @SerializedName("data") val data: FarmerDashboardData? = null,
    @SerializedName("error") val error: String? = null
)
