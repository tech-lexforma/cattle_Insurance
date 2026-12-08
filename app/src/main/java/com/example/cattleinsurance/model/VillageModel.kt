package com.example.cattleinsurance.model

data class VillageModel(
    val id: Long,
    val name: String,
    val district: String? = null,
    val code: String? = null
)
