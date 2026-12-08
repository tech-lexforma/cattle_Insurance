package com.example.cattleinsurance.model

data class MpcsModel(
    val id: Long,
    val name: String,
    val village_id: Long,
    val mobile_number: String? = null,
    val email: String? = null
)
