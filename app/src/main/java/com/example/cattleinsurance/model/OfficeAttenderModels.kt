package com.example.cattleinsurance.model

data class OfficeAttenderUser(
    val id: String = "HO-00134",
    val fullName: String = "Suresh",
    val roleName: String = "Office Attender",
    val phone: String = "+91 98450 23334",
    val campName: String = "Hulikere camp",
    val societyName: String = "Mandya Dairy Society",
    val userCode: String = "HO-00134"
)

data class AttenderAnimalInfo(
    val earTagNumber: String,
    val animalName: String = "Gauri",
    val registrationId: String = "REG-KA-45217",
    val species: String = "Cow (Dairy)",
    val breed: String = "Jersey Cross",
    val age: String = "4 years",
    val farmerName: String = "Ramesh H.",
    val farmerId: String = "FRM-000148",
    val village: String = "Hulikere village",
    val society: String = "Mandya Dairy Society",
    val camp: String = "Hulikere camp",
    val insuranceStatus: String = "Insured",
    val policyNumber: String? = "POL-2025-99812"
)

data class AttenderFarmerInfo(
    val farmerId: String,
    val farmerName: String,
    val mobile: String,
    val village: String = "Hulikere village",
    val society: String = "Mandya Dairy Society",
    val camp: String = "Hulikere camp"
)

data class AttenderAttachment(
    val id: String,
    val name: String,
    val displaySize: String,
    val mimeType: String, // "image/jpeg", "image/png", "application/pdf"
    val uriString: String? = null
)

data class AttenderTimelineEvent(
    val id: String,
    val title: String,
    val timestamp: String,
    val description: String,
    val status: String = "open"
)

data class AttenderRequestItem(
    val requestId: String,
    val typeCode: String, // "retagging", "insurance_renewal_or_new", "animal_transfer", "other"
    val typeName: String,
    val farmerId: String,
    val farmerName: String,
    val farmerMobile: String = "",
    val farmerVillage: String = "Hulikere village",
    val farmerSociety: String = "Mandya Dairy Society",
    val earTagNumber: String? = null,
    val status: String, // "open", "in_progress", "resolved"
    val statusDisplay: String = "Open",
    val lastUpdatedDate: String,
    val createdDate: String = "01 Dec 2026",
    val createdBy: String = "Suresh (Office Attender)",
    val subject: String = "",
    val description: String = "",
    val animalInfo: AttenderAnimalInfo? = null,
    val receivingFarmerName: String? = null,
    val receivingFarmerId: String? = null,
    val attachments: List<AttenderAttachment> = emptyList(),
    val timeline: List<AttenderTimelineEvent> = emptyList()
)

data class AttenderDashboardStats(
    val totalRequests: Int = 44,
    val openRequests: Int = 8,
    val inProgressRequests: Int = 12,
    val resolvedRequests: Int = 24
)

data class RequestTypeOption(
    val id: String,
    val code: String, // "retagging", "insurance_renewal_or_new", "animal_transfer", "other"
    val name: String,
    val description: String = ""
)
