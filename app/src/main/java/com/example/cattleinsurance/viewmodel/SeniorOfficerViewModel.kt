package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.*
import com.example.cattleinsurance.repository.SeniorOfficerDashboardModel
import com.example.cattleinsurance.repository.SeniorOfficerRepository

class SeniorOfficerViewModel(
    private val repository: SeniorOfficerRepository = ServiceLocator.getSeniorOfficerRepository()
) : ViewModel() {

    private val _dashboardState = MutableLiveData<UiState<SeniorOfficerDashboardModel>>()
    val dashboardState: LiveData<UiState<SeniorOfficerDashboardModel>> = _dashboardState

    private val _caseActivitiesState = MutableLiveData<UiState<List<CaseActivityItem>>>()
    val caseActivitiesState: LiveData<UiState<List<CaseActivityItem>>> = _caseActivitiesState

    private val _areaDiseaseDetailsState = MutableLiveData<UiState<AreaDiseaseDetails>>()
    val areaDiseaseDetailsState: LiveData<UiState<AreaDiseaseDetails>> = _areaDiseaseDetailsState

    private val _requestsState = MutableLiveData<UiState<List<SeniorOfficerCaseItem>>>()
    val requestsState: LiveData<UiState<List<SeniorOfficerCaseItem>>> = _requestsState

    private val _myTasksState = MutableLiveData<UiState<List<SeniorOfficerCaseItem>>>()
    val myTasksState: LiveData<UiState<List<SeniorOfficerCaseItem>>> = _myTasksState

    private val _caseReviewState = MutableLiveData<UiState<CaseReviewDetails>>()
    val caseReviewState: LiveData<UiState<CaseReviewDetails>> = _caseReviewState

    private val _caseDocumentsState = MutableLiveData<UiState<List<CaseDocumentItem>>>()
    val caseDocumentsState: LiveData<UiState<List<CaseDocumentItem>>> = _caseDocumentsState

    private val _editCaseResult = MutableLiveData<UiState<Boolean>>()
    val editCaseResult: LiveData<UiState<Boolean>> = _editCaseResult

    private val _reexaminationRequestResult = MutableLiveData<UiState<ReexaminationDetails>>()
    val reexaminationRequestResult: LiveData<UiState<ReexaminationDetails>> = _reexaminationRequestResult

    private val _reexaminationReportState = MutableLiveData<UiState<ReexaminationDetails>>()
    val reexaminationReportState: LiveData<UiState<ReexaminationDetails>> = _reexaminationReportState

    private val _approveCaseResult = MutableLiveData<UiState<Boolean>>()
    val approveCaseResult: LiveData<UiState<Boolean>> = _approveCaseResult

    private val _rejectCaseResult = MutableLiveData<UiState<Boolean>>()
    val rejectCaseResult: LiveData<UiState<Boolean>> = _rejectCaseResult

    private val _caseHistoryState = MutableLiveData<UiState<List<TimelineEvent>>>()
    val caseHistoryState: LiveData<UiState<List<TimelineEvent>>> = _caseHistoryState

    private val _farmersState = MutableLiveData<UiState<List<FarmerRecord>>>()
    val farmersState: LiveData<UiState<List<FarmerRecord>>> = _farmersState

    private val _farmerDetailsState = MutableLiveData<UiState<FarmerRecord>>()
    val farmerDetailsState: LiveData<UiState<FarmerRecord>> = _farmerDetailsState

    private val _registerFarmerResult = MutableLiveData<UiState<Boolean>>()
    val registerFarmerResult: LiveData<UiState<Boolean>> = _registerFarmerResult

    private val _campsAndVillagesState = MutableLiveData<UiState<List<CampVillageOption>>>()
    val campsAndVillagesState: LiveData<UiState<List<CampVillageOption>>> = _campsAndVillagesState

    private val _veterinariansState = MutableLiveData<UiState<List<VeterinarianOption>>>()
    val veterinariansState: LiveData<UiState<List<VeterinarianOption>>> = _veterinariansState

    private val _diseaseHeatmapState = MutableLiveData<UiState<DiseaseHeatmapData>>()
    val diseaseHeatmapState: LiveData<UiState<DiseaseHeatmapData>> = _diseaseHeatmapState

    fun loadDashboardData() {
        _dashboardState.value = repository.getDashboardData()
    }

    fun loadDiseaseHeatmap(diseaseName: String) {
        _diseaseHeatmapState.value = repository.getDiseaseHeatmap(diseaseName)
    }

    fun loadCaseActivities(filter: String = "All") {
        _caseActivitiesState.value = repository.getCaseActivities(filter)
    }

    fun loadAreaDiseaseDetails() {
        _areaDiseaseDetailsState.value = repository.getAreaDiseaseDetails()
    }

    fun loadRequests(filter: String = "All", query: String = "") {
        _requestsState.value = repository.getRequests(filter, query)
    }

    fun loadMyTasks(filter: String = "All", query: String = "") {
        _myTasksState.value = repository.getMyTasks(filter, query)
    }

    fun loadCaseReview(caseId: String) {
        _caseReviewState.value = repository.getCaseReview(caseId)
    }

    fun loadCaseDocuments(caseId: String) {
        _caseDocumentsState.value = repository.getCaseDocuments(caseId)
    }

    fun updateCaseInformation(caseId: String, mobile: String, village: String, category: String, notes: String, reason: String) {
        _editCaseResult.value = repository.updateCaseInformation(caseId, mobile, village, category, notes, reason)
    }

    fun requestReexamination(caseId: String, vetName: String, reason: String, instructions: String, dueDate: String) {
        _reexaminationRequestResult.value = repository.requestReexamination(caseId, vetName, reason, instructions, dueDate)
    }

    fun loadReexaminationReport(caseId: String) {
        _reexaminationReportState.value = repository.getReexaminationReport(caseId)
    }

    fun approveCase(caseId: String, remarks: String, notifyFarmer: Boolean) {
        _approveCaseResult.value = repository.approveCase(caseId, remarks, notifyFarmer)
    }

    fun rejectCase(caseId: String, reason: String, remarks: String, notifyFarmer: Boolean) {
        _rejectCaseResult.value = repository.rejectCase(caseId, reason, remarks, notifyFarmer)
    }

    fun loadCaseHistory(caseId: String) {
        _caseHistoryState.value = repository.getCaseHistory(caseId)
    }

    fun loadFarmers(query: String = "") {
        _farmersState.value = repository.getFarmers(query)
    }

    fun loadFarmerDetails(farmerId: String) {
        _farmerDetailsState.value = repository.getFarmerDetails(farmerId)
    }

    fun registerFarmer(name: String, mobile: String, village: String, address: String, location: String, livestockCount: Int, consent: Boolean) {
        _registerFarmerResult.value = repository.registerFarmer(name, mobile, village, address, location, livestockCount, consent)
    }

    fun loadCampsAndVillages() {
        _campsAndVillagesState.value = repository.getCampsAndVillages()
    }

    fun loadVeterinarians() {
        _veterinariansState.value = repository.getVeterinarians()
    }

    fun selectCampOrVillage(id: String) {
        repository.selectCampOrVillage(id)
        loadCampsAndVillages()
        loadDashboardData()
    }

    fun getSelectedCampName(): String = repository.getSelectedCampName()
}
