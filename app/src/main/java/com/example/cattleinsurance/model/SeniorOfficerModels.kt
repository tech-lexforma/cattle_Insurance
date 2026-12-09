package com.example.cattleinsurance.model

data class CampInfo(
    val id: String = "CAMP-01",
    val name: String = "Hulikere camp",
    val societyName: String = "Mandya Dairy Society"
)

data class OverviewStats(
    val totalCases: Int = 248,
    val pendingDecisionCount: Int = 18,
    val inProgressCount: Int = 34,
    val completedCount: Int = 196,
    val registeredFarmersCount: Int = 186,
    val applicationRolesCount: Int = 6
)

data class TodayActivitySummary(
    val casesSubmitted: Int = 8,
    val sentForReexamination: Int = 3,
    val finalDecisionsRecorded: Int = 12
)

data class DiseaseHotspotPoint(
    val diseaseId: String,
    val diseaseName: String,
    val campId: String,
    val villageName: String,
    val latitude: Double,
    val longitude: Double,
    val caseCount: Int,
    val affectedFarmersCount: Int,
    val severity: String, // "HIGH", "MODERATE", "LOW"
    val reportedDate: String,
    val isDemoData: Boolean = true
)

data class HeatmapAreaPoint(
    val areaId: String,
    val areaName: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double = 600.0,
    val severity: String, // "HIGH", "MODERATE", "LOW"
    val affectedFarmers: Int,
    val affectedLivestock: Int,
    val relatedCases: Int,
    val activeCases: Int = 0,
    val completedCases: Int = 0,
    val lastReported: String = "18 Nov 2026",
    val notes: String = ""
)

data class DiseaseHeatmapData(
    val diseaseName: String = "Foot-and-mouth disease",
    val selectedCamp: String = "Hulikere camp",
    val timeRange: String = "Last 30 days",
    val affectedAreasCount: Int = 3,
    val affectedFarmersCount: Int = 24,
    val totalCasesCount: Int = 31,
    val highSeverityArea: String = "Hulikere East",
    val highSeverityAffectedFarmers: Int = 12,
    val highSeverityRelatedCases: Int = 17,
    /** Exact live workflow records included in the displayed related-case count. */
    val highSeverityCaseIds: List<String> = emptyList(),
    val hotspots: List<DiseaseHotspotPoint> = emptyList(),
    val mapAreas: List<HeatmapAreaPoint> = listOf(
        HeatmapAreaPoint("A1", "Hulikere East", 12.5250, 76.9050, 700.0, "HIGH", 12, 26, 17, 11, 6),
        HeatmapAreaPoint("A2", "Hulikere South", 12.5120, 76.8920, 500.0, "MODERATE", 8, 14, 10, 5, 5),
        HeatmapAreaPoint("A3", "Keregodu", 12.5320, 76.8810, 400.0, "LOW", 4, 8, 4, 1, 3)
    )
)

data class AffectedFarmerSummary(
    val name: String,
    val livestockCount: Int,
    val activeCasesCount: Int,
    val farmerId: String = ""
)

data class AreaDiseaseDetails(
    val areaName: String = "Hulikere East",
    val diseaseName: String = "Foot-and-mouth disease",
    val severity: String = "High severity",
    val societyName: String = "Mandya Dairy Society",
    val campName: String = "Hulikere camp",
    val affectedFarmers: Int = 12,
    val affectedLivestock: Int = 26,
    val relatedCases: Int = 17,
    val activeCases: Int = 11,
    val completedCases: Int = 6,
    val lastReported: String = "18 Nov 2026",
    val monitoringNotes: String = "Multiple suspected cases reported within the same area. Veterinary visits and laboratory confirmation are in progress.\n\nSeverity is based on reported case concentration, not a confirmed diagnosis.",
    val recentFarmers: List<AffectedFarmerSummary> = emptyList()
)

data class CaseActivityItem(
    val id: String,
    val activityType: String, // "SUBMITTED", "REEXAMINATION", "FINAL_DECISION"
    val timeText: String,
    val caseNumber: String,
    val farmerName: String,
    val subtitle: String,
    val campName: String
)

data class SeniorOfficerCaseItem(
    val caseId: String,
    val farmerName: String,
    /** Internal farmer UUID used only to open the complete workflow journey. */
    val workflowFarmerId: String = "",
    val farmerId: String = "",
    val mobile: String = "",
    val village: String = "",
    val cattleTag: String = "",
    val animalType: String = "",
    val category: String,
    val status: String, // "Assigned", "In progress", "Completed", "Approved", "Pending", "Declined"
    val statusText: String = "",
    val updatedTime: String,
    val campName: String = "Hulikere",
    val societyName: String = "Mandya Dairy Society",
    /** True only for the top-level Senior Officer Work list. */
    val isFarmerSummary: Boolean = false
)

data class CaseReviewDetails(
    val caseId: String = "CASE-24521",
    val category: String = "Postmortem claim",
    val submitDate: String = "16 Nov 2026",
    val societyName: String = "Mandya Dairy Society",
    val campName: String = "Hulikere",
    val campInchargeName: String = "Ganesh",
    val farmerName: String = "Ramesh H.",
    val farmerId: String = "FRM-000123",
    val mobile: String = "+91 98765 43210",
    val village: String = "Hulikere, Mandya",
    val cattleTag: String = "KA-45217",
    val animalDetails: String = "Jersey Cross • Female",
    val age: String = "4 years",
    val farmerLivestockVerified: Boolean = true,
    val vetExamComplete: Boolean = true,
    val evidenceDocsCount: Int = 4,
    val campInchargeReviewStatus: String = "Recommended",
    val examDoctorId: String = "vet-uuid-101",
    val examDoctorName: String = "Dr. Anitha",
    val examDate: String = "17 Nov 2026"
)

data class CaseDocumentItem(
    val id: String,
    val title: String,
    val typeText: String,
    val sizeText: String,
    val isVerified: Boolean = true
)

data class VeterinarianOption(
    val id: String,
    val name: String,
    val licenseNumber: String = "",
    val type: String = "contract"
)

data class ReexaminationDetails(
    val reqId: String = "RE-0068",
    val caseId: String = "CASE-24521",
    val farmerName: String = "Ramesh H.",
    val earTag: String = "KA-45217",
    val campName: String = "Hulikere",
    val societyName: String = "Mandya Dairy Society",
    val assignedVetId: String = "vet-uuid-101",
    val assignedVet: String = "Dr. Anitha",
    val dueDate: String = "20 Nov 2026",
    val requestedBy: String = "Kavitha • Head Officer",
    val instructions: String = "Clarify the examination date and provide supporting images for the pneumonia findings.",
    val vetResponseText: String = "Examination date confirmed as 17 Nov 2026. Additional photographs and the signed report have been uploaded. Findings remain consistent with acute pneumonia.",
    val updatedReportPdfName: String = "Updated report.pdf",
    val supportingImagesCount: Int = 3,
    val submitTimestamp: String = "20 Nov 2026, 9:15 AM",
    val vetNotificationStatus: String = "Delivered",
    val campInchargeNotificationStatus: String = "Delivered",
    val notificationTimestamp: String = "18 Nov 2026 • 11:20 AM"
)

data class LivestockItem(
    val tagNumber: String,
    val breed: String,
    val age: String
)

data class FarmerCaseSummary(
    val caseId: String,
    val category: String,
    val tagNumber: String,
    val status: String // "Pending decision", "In progress", "Completed"
)

data class FarmerRecord(
    val farmerId: String,
    val name: String,
    val registeredDate: String,
    val societyName: String = "Mandya Dairy Society",
    val campName: String = "Hulikere",
    val mobile: String,
    val village: String,
    val talukDistrict: String = "Mandya, Karnataka",
    val address: String,
    val locationCoords: String = "12.52° N, 76.90° E",
    val cattleCount: Int,
    val casesCount: Int,
    val pendingCasesCount: Int,
    val inProgressCasesCount: Int,
    val completedCasesCount: Int,
    val statusSummary: String, // e.g. "1 pending", "1 in progress", "All completed"
    val livestockList: List<LivestockItem> = emptyList(),
    val caseHistoryList: List<FarmerCaseSummary> = emptyList()
)

data class TimelineEvent(
    val id: String,
    val timestamp: String,
    val title: String,
    val description: String
)

data class CampVillageOption(
    val id: String,
    val name: String,
    val isCamp: Boolean, // true for camp, false for village
    val isSelected: Boolean = false
)
