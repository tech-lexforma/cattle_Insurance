package com.example.cattleinsurance.model

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    @SerializedName("full_name")
    val full_name: String,
    @SerializedName("fullName")
    val fullName: String = full_name,

    @SerializedName("phone")
    val phone: String,

    @SerializedName("pin")
    val pin: String,

    @SerializedName("role_id")
    val role_id: Long = 1L,
    @SerializedName("roleId")
    val roleId: Long = role_id,

    @SerializedName("role")
    val role: String? = "OFFICE_ASSISTANT",
    @SerializedName("role_name")
    val role_name: String? = "OFFICE_ASSISTANT",

    @SerializedName("village_id")
    val village_id: Long,
    @SerializedName("villageId")
    val villageId: Long = village_id,

    @SerializedName("mpcs_id")
    val mpcs_id: Long? = null,
    @SerializedName("mpcsId")
    val mpcsId: Long? = mpcs_id,

    @SerializedName("address")
    val address: String,

    @SerializedName("consent_given")
    val consent_given: Boolean = true,
    @SerializedName("consentGiven")
    val consentGiven: Boolean = consent_given,

    @SerializedName("lang_code")
    val lang_code: String = "en",
    @SerializedName("langCode")
    val langCode: String = lang_code,

    @SerializedName("profile_picture")
    val profile_picture: String? = null,
    @SerializedName("profilePicture")
    val profilePicture: String? = profile_picture,
    @SerializedName("avatar")
    val avatar: String? = profile_picture,
    @SerializedName("image")
    val image: String? = profile_picture
)
