package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class ProfilePictureUser(
    @SerializedName("id") val id: String? = null,
    @SerializedName("user_code") val userCode: String? = null,
    @SerializedName("full_name") val fullName: String? = null,
    @SerializedName("profile_picture") val profilePicture: String? = null,
    @SerializedName("profile_picture_url") val profilePictureUrl: String? = null
)

data class ProfilePictureResponse(
    @SerializedName("success") val success: Boolean? = false,
    @SerializedName("message") val message: String? = null,
    @SerializedName("error") val error: String? = null,
    @SerializedName("url") val url: String? = null,
    @SerializedName("public_url") val publicUrl: String? = null,
    @SerializedName("profile_picture_url") val profilePictureUrl: String? = null,
    @SerializedName("user") val user: ProfilePictureUser? = null
)
