package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName
import java.util.Locale

data class FarmerAnimalDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("tag_number") val tagNumber: String? = null,
    @SerializedName("tag") val tag: String? = null,
    @SerializedName("farmer_name") val farmerNameRaw: com.google.gson.JsonElement? = null,
    @SerializedName("farmer") val farmerRaw: com.google.gson.JsonElement? = null,
    @SerializedName("species") val species: String? = null,
    @SerializedName("age") val ageRaw: com.google.gson.JsonElement? = null,
    @SerializedName("species_and_age") val speciesAndAge: String? = null,
    @SerializedName("breed") val breed: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("status_label") val statusLabel: String? = null,
    @SerializedName("sum_insured") val sumInsured: Any? = null,
    @SerializedName("right_bottom_detail") val rightBottomDetail: String? = null,
    @SerializedName("details") val details: String? = null
) {
    private fun extractDeepString(elem: com.google.gson.JsonElement?, keys: List<String>): String? {
        if (elem == null || elem.isJsonNull) return null
        if (elem.isJsonPrimitive) {
            val str = elem.asString
            if (str.isNotBlank()) return str
        }
        if (elem.isJsonObject) {
            val obj = elem.asJsonObject
            for (k in keys) {
                if (obj.has(k) && !obj.get(k).isJsonNull) {
                    val child = obj.get(k)
                    val result = extractDeepString(child, listOf("name", "title", "full_name", "farmer_code", "id"))
                    if (!result.isNullOrBlank()) return result
                }
            }
        }
        return null
    }

    fun toAnimalModel(defaultFarmerName: String = ""): AnimalModel {
        val finalTag = tagNumber ?: tag ?: id ?: "KA-12345"

        val extractedFarmer = extractDeepString(farmerNameRaw, listOf("name", "farmer_name", "full_name"))
            ?: extractDeepString(farmerRaw, listOf("name", "farmer_name", "full_name"))
        val finalFarmer = if (!extractedFarmer.isNullOrBlank()) extractedFarmer else defaultFarmerName.ifBlank { "Thimmakka P." }

        val ageStr = extractDeepString(ageRaw, listOf("age")) ?: ""

        val finalSpeciesAge = when {
            !speciesAndAge.isNullOrBlank() -> speciesAndAge
            !species.isNullOrBlank() && ageStr.isNotBlank() -> "$species • $ageStr"
            !species.isNullOrBlank() -> "$species • 4 Years"
            else -> "Cow • 4 Years"
        }

        val rawBreed = breed ?: "HF Cross"
        val finalBreed = if (rawBreed.startsWith("Breed:", ignoreCase = true)) rawBreed else "Breed: $rawBreed"

        val statusUpper = (status ?: "").uppercase()
        val parsedStatus = when {
            statusUpper.contains("INSURED") && !statusUpper.contains("UNINSURED") -> AnimalStatus.INSURED
            statusUpper.contains("UNINSURED") -> AnimalStatus.UNINSURED
            statusUpper.contains("DECEASED") -> AnimalStatus.DECEASED
            statusUpper.contains("EXPIRED") -> AnimalStatus.EXPIRED
            statusUpper.contains("EXPIRING") -> AnimalStatus.EXPIRING
            else -> AnimalStatus.INSURED
        }

        val finalStatusLabel = statusLabel ?: when (parsedStatus) {
            AnimalStatus.INSURED -> "Insured"
            AnimalStatus.UNINSURED -> "Uninsured"
            AnimalStatus.DECEASED -> "Deceased"
            AnimalStatus.EXPIRED -> "Expired"
            AnimalStatus.EXPIRING -> "Expiring"
            else -> "Insured"
        }

        val sumInsuredStr = when (sumInsured) {
            is Number -> String.format(Locale.getDefault(), "%,d", sumInsured.toLong())
            is String -> sumInsured
            else -> ""
        }

        val finalRightBottomDetail = when {
            !rightBottomDetail.isNullOrBlank() && !rightBottomDetail.contains("Valuation pending", ignoreCase = true) -> rightBottomDetail
            !details.isNullOrBlank() && !details.contains("Valuation pending", ignoreCase = true) -> details
            sumInsuredStr.isNotBlank() -> "Sum Insured: ₹ $sumInsuredStr"
            parsedStatus == AnimalStatus.UNINSURED -> "Needs Verification"
            parsedStatus == AnimalStatus.DECEASED -> "Claim amount pending assessment"
            parsedStatus == AnimalStatus.EXPIRED -> "Expired"
            else -> ""
        }

        return AnimalModel(
            tagNumber = finalTag,
            farmerName = finalFarmer,
            speciesAndAge = finalSpeciesAge,
            breed = finalBreed,
            status = parsedStatus,
            statusLabel = finalStatusLabel,
            rightBottomDetail = finalRightBottomDetail,
            backendId = id.orEmpty()
        )
    }
}

data class FarmerAnimalsResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("data") val data: List<FarmerAnimalDto>? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("message") val message: String? = null
)
