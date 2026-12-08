package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class ProfileResponse(
    @SerializedName("success") val success: Boolean? = true,
    @SerializedName("message") val message: String? = null,
    @SerializedName("user") val user: ProfileData? = null,
    @SerializedName("data") val data: ProfileData? = null,
    @SerializedName("profile") val profile: ProfileData? = null
)

data class ProfileData(
    @SerializedName("id") val id: String? = null,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("mobile") val mobile: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("village_name") val villageName: String? = null,
    @SerializedName("village") val village: Any? = null,
    @SerializedName("mpcs_name") val mpcsName: String? = null,
    @SerializedName("cooperative") val cooperative: String? = null,
    @SerializedName("mpcs") val mpcs: Any? = null,
    @SerializedName("farmer_code") val farmerCode: String? = null,
    @SerializedName("user_code") val userCode: String? = null
) {
    fun getResolvedFullName(): String? = fullName ?: name
    fun getResolvedPhone(): String? = phone ?: mobile

    fun getResolvedVillage(): String? {
        if (!villageName.isNullOrBlank()) return villageName
        if (village is String && village.isNotBlank()) return village
        if (village is Map<*, *>) {
            return (village["name"] ?: village["village_name"]) as? String
        }
        return null
    }

    fun getResolvedMpcs(): String? {
        if (!mpcsName.isNullOrBlank()) return mpcsName
        if (!cooperative.isNullOrBlank()) return cooperative
        if (mpcs is String && mpcs.isNotBlank()) return mpcs
        if (mpcs is Map<*, *>) {
            return (mpcs["name"] ?: mpcs["mpcs_name"]) as? String
        }
        return null
    }
}
