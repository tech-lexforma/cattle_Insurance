package com.example.cattleinsurance.ui.extendedagent

import java.io.Serializable

data class EnrollmentData(
    val taskId: String = "",
    val farmerName: String = "",
    val farmerCode: String = "",
    val farmerCategory: String = "",
    val animalName: String = "",
    val breed: String = "",
    val gender: String = "",
    val ageWeightInfo: String = "",
    var muzzleId: String = "",
    var isMuzzleCaptured: Boolean = false,
    var bodyScore: Float = 0f,
    var bcsConditionText: String = "",
    var isBcsSaved: Boolean = false,
    var baseAnimalValue: Int = 0,
    var bcsAdjustment: Int = 0,
    var finalInsuredAmount: Int = 0,
    var earTagNumber: String = ""
) : Serializable
