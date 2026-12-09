package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale

data class AnimalOwnerDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("name") val name: String? = null
)

data class AnimalPhotoDto(
    @SerializedName("type") val type: String? = null,
    @SerializedName("url") val url: String? = null
)

data class AnimalInformationDto(
    @SerializedName("species") val species: String? = null,
    @SerializedName("breed") val breed: String? = null,
    @SerializedName("age") val age: String? = null,
    @SerializedName("gender") val gender: String? = null,
    @SerializedName("color_markings") val colorMarkings: String? = null
)

data class AnimalInsuranceDto(
    @SerializedName("policy_number") val policyNumber: String? = null,
    @SerializedName("sum_insured") val sumInsured: Any? = null,
    @SerializedName("premium_paid") val premiumPaid: Any? = null,
    @SerializedName("valid_until") val validUntil: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("coverage_type") val coverageType: String? = null,
    @SerializedName("policy_document_url") val policyDocumentUrl: String? = null
) {
    fun getFormattedSumInsured(): String {
        return when (sumInsured) {
            is Number -> String.format(Locale.getDefault(), "₹ %,d", sumInsured.toLong())
            is String -> if (sumInsured.startsWith("₹")) sumInsured else "₹ $sumInsured"
            else -> "Valuation pending"
        }
    }

    fun getFormattedPremiumPaid(): String {
        return when (premiumPaid) {
            is Number -> String.format(Locale.getDefault(), "₹ %,d", premiumPaid.toLong())
            is String -> if (premiumPaid.startsWith("₹")) premiumPaid else "₹ $premiumPaid"
            else -> "Premium pending"
        }
    }

    fun getFormattedValidUntil(): String {
        if (validUntil.isNullOrBlank()) return "Not available"
        return try {
            val dateStr = if (validUntil.contains("T")) validUntil.split("T")[0] else validUntil
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val date = inputFormat.parse(dateStr)
            if (date != null) outputFormat.format(date) else validUntil
        } catch (_: Exception) {
            validUntil
        }
    }
}

data class AnimalTagActivationDto(
    @SerializedName("state") val state: String? = null,
    @SerializedName("activated_at") val activatedAt: String? = null,
    @SerializedName("location_text") val locationText: String? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("accuracy_meters") val accuracyMeters: Double? = null
)

data class AnimalReferenceDetailsDto(
    @SerializedName("vaccination_details") val vaccinationDetails: String? = null,
    @SerializedName("last_ai_date") val lastAiDate: String? = null,
    @SerializedName("last_calving_date") val lastCalvingDate: String? = null,
    @SerializedName("total_calvings") val totalCalvings: Int? = null
)

data class AnimalReferenceUpdateRequest(
    @SerializedName("vaccination_details") val vaccinationDetails: String? = null,
    @SerializedName("last_ai_date") val lastAiDate: String? = null,
    @SerializedName("last_calving_date") val lastCalvingDate: String? = null,
    @SerializedName("total_calvings") val totalCalvings: Int? = null
)

data class AnimalDetailData(
    @SerializedName("id") val id: String? = null,
    @SerializedName("tag_number") val tagNumber: String? = null,
    @SerializedName("owner") val owner: AnimalOwnerDto? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("tag_verification_status") val tagVerificationStatus: String? = null,
    @SerializedName("tag_activation") val tagActivation: AnimalTagActivationDto? = null,
    @SerializedName("reference_details") val referenceDetails: AnimalReferenceDetailsDto? = null,
    @SerializedName("photos") val photos: List<AnimalPhotoDto>? = null,
    @SerializedName("animal_information") val animalInformation: AnimalInformationDto? = null,
    @SerializedName("insurance") val insurance: AnimalInsuranceDto? = null
)

data class AnimalDetailResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: AnimalDetailData? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)
