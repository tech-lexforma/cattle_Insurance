package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class OfficeAssistantProfileData(
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("user_code") val userCode: String? = null,
    @SerializedName("role") val role: String? = null,
    @SerializedName("zone") val zone: String? = null,
    @SerializedName("mpcs_name") val mpcsName: String? = null,
    @SerializedName("village_name") val villageName: String? = null,
    @SerializedName("profile_picture_url") val profilePictureUrl: String? = null,
    @SerializedName("total_assigned_works") val totalAssignedWorks: Int = 0,
    @SerializedName("active_works_count") val activeWorksCount: Int = 0,
    @SerializedName("completed_works_count") val completedWorksCount: Int = 0
)

data class OfficeAssistantProfileResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null,
    @SerializedName("data") val data: OfficeAssistantProfileData? = null
)
