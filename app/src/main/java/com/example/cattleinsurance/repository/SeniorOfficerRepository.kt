package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.*

interface SeniorOfficerRepository {
    fun getDashboardData(): UiState<SeniorOfficerDashboardModel>
    fun getDiseaseHeatmap(diseaseName: String = "Foot-and-mouth disease"): UiState<DiseaseHeatmapData>
    fun getCaseActivities(filter: String = "All"): UiState<List<CaseActivityItem>>
    fun getAreaDiseaseDetails(): UiState<AreaDiseaseDetails>
    fun getRequests(filter: String = "All", query: String = ""): UiState<List<SeniorOfficerCaseItem>>
    fun getMyTasks(filter: String = "All", query: String = ""): UiState<List<SeniorOfficerCaseItem>>
    fun getCaseReview(caseId: String): UiState<CaseReviewDetails>
    fun getCaseDocuments(caseId: String): UiState<List<CaseDocumentItem>>
    fun updateCaseInformation(caseId: String, mobile: String, village: String, category: String, notes: String, reason: String): UiState<Boolean>
    fun requestReexamination(caseId: String, vetName: String, reason: String, instructions: String, dueDate: String): UiState<ReexaminationDetails>
    fun getReexaminationReport(caseId: String): UiState<ReexaminationDetails>
    fun approveCase(caseId: String, remarks: String, notifyFarmer: Boolean): UiState<Boolean>
    fun rejectCase(caseId: String, reason: String, remarks: String, notifyFarmer: Boolean): UiState<Boolean>
    fun getCaseHistory(caseId: String): UiState<List<TimelineEvent>>
    fun getFarmers(query: String = ""): UiState<List<FarmerRecord>>
    fun getFarmerDetails(farmerId: String): UiState<FarmerRecord>
    fun registerFarmer(name: String, mobile: String, village: String, address: String, location: String, livestockCount: Int, consent: Boolean): UiState<Boolean>
    fun getCampsAndVillages(): UiState<List<CampVillageOption>>
    fun getVeterinarians(): UiState<List<VeterinarianOption>>
    fun selectCampOrVillage(id: String): UiState<Boolean>
    fun getSelectedCampName(): String
}

data class SeniorOfficerDashboardModel(
    val campInfo: CampInfo = CampInfo(),
    val overviewStats: OverviewStats = OverviewStats(),
    val todayActivitySummary: TodayActivitySummary = TodayActivitySummary(),
    val heatmapData: DiseaseHeatmapData = DiseaseHeatmapData(),
    val areaDiseaseDetails: AreaDiseaseDetails = AreaDiseaseDetails()
)
