package com.example.cattleinsurance.utils

object RoleConstants {
    const val CAMP_INCHARGE = "CAMP_INCHARGE"
    const val CAMP = "CAMP"
    const val FARMER = "FARMER"
    const val VETERINARIAN = "VETERINARIAN"
    const val VET = "VET"
    const val EXTENSION_AGENT = "EXTENSION_AGENT"
    const val AGENT = "AGENT"
    const val EXTENDED_AGENT = "EXTENDED_AGENT"
    const val FIELD_AGENT = "FIELD_AGENT"
    const val OFFICE_ASSISTANT = "OFFICE_ASSISTANT"
    const val INVESTIGATOR = "INVESTIGATOR"
    const val ASSIGNER = "ASSIGNER"
    const val SENIOR_OFFICER = "SENIOR_OFFICER"
    const val SENIOR_INCHARGE = "SENIOR_INCHARGE"
    const val HEAD_OFFICER = "HEAD_OFFICER"
    const val OFFICE_ATTENDER = "OFFICE_ATTENDER"
    const val REPORTER = "REPORTER"

    const val ROLE_ID_VETERINARIAN = 3
    const val ROLE_ID_FARMER = 1
    const val ROLE_ID_ASSIGNER = 2
    const val ROLE_ID_EXTENSION_AGENT = 4
    const val ROLE_ID_CAMP_INCHARGE = 5
    const val ROLE_ID_SENIOR_OFFICER = 6
    const val ROLE_ID_OFFICE_ATTENDER = 7

    fun isCampIncharge(role: String?): Boolean {
        if (role.isNullOrBlank()) return false
        val trimmed = role.trim().uppercase()
        return trimmed == CAMP_INCHARGE || trimmed == CAMP
    }

    fun isAssigner(role: String?): Boolean {
        if (role.isNullOrBlank()) return false
        val trimmed = role.trim().uppercase()
        return trimmed == OFFICE_ASSISTANT || trimmed == INVESTIGATOR || trimmed == ASSIGNER
    }

    fun isExtendedAgent(role: String?): Boolean {
        if (role.isNullOrBlank()) return false
        val trimmed = role.trim().uppercase()
        return trimmed == EXTENSION_AGENT || trimmed == AGENT || trimmed == EXTENDED_AGENT || trimmed == FIELD_AGENT
    }

    fun isVeterinarian(role: String?): Boolean {
        if (role.isNullOrBlank()) return false
        val trimmed = role.trim().uppercase()
        return trimmed == VETERINARIAN || trimmed == VET
    }

    fun isSeniorOfficer(role: String?): Boolean {
        if (role.isNullOrBlank()) return false
        val trimmed = role.trim().uppercase()
        return trimmed == SENIOR_OFFICER || trimmed == SENIOR_INCHARGE || trimmed == HEAD_OFFICER
    }

    fun isOfficeAttender(role: String?): Boolean {
        if (role.isNullOrBlank()) return false
        val trimmed = role.trim().uppercase()
        return trimmed == OFFICE_ATTENDER || trimmed == "ATTENDER" || trimmed == REPORTER
    }

    fun getExpectedRoleId(roleStr: String?): Int? {
        if (roleStr == null) return null
        return when {
            roleStr.trim().uppercase() == FARMER -> ROLE_ID_FARMER
            isAssigner(roleStr) -> ROLE_ID_ASSIGNER
            isVeterinarian(roleStr) -> ROLE_ID_VETERINARIAN
            isExtendedAgent(roleStr) -> ROLE_ID_EXTENSION_AGENT
            isCampIncharge(roleStr) -> ROLE_ID_CAMP_INCHARGE
            isSeniorOfficer(roleStr) -> ROLE_ID_SENIOR_OFFICER
            isOfficeAttender(roleStr) -> ROLE_ID_OFFICE_ATTENDER
            else -> null
        }
    }
}
