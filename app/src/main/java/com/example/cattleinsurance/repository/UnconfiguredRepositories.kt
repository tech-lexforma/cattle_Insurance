package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.*

/** Fail closed until legacy screens receive their live WorkflowRepository contract. */
private const val NOT_CONNECTED = "This screen is not connected to the live workflow API yet."
private fun unavailable() = UiState.Error(NOT_CONNECTED)

object UnconfiguredCaseRepository : ICaseRepository {
    private fun failure() = Result.failure<Nothing>(IllegalStateException(NOT_CONNECTED))
    override fun getAllCases() = emptyList<CaseModel>()
    override fun getCaseById(caseId: String): CaseModel? = null
    override fun getCasesByRole(role: String) = emptyList<CaseModel>()
    override fun getCasesByFarmer(farmerId: String) = emptyList<CaseModel>()
    override fun getCasesByType(type: CaseType) = emptyList<CaseModel>()
    override fun getCasesByTaskType(taskType: TaskType) = emptyList<CaseModel>()
    override fun createCase(caseModel: CaseModel): CaseModel = throw IllegalStateException(NOT_CONNECTED)
    override fun createChildTask(parentCaseId: String, taskType: TaskType, assignedRole: String, assignedUserId: String?, dueDate: String?) = failure()
    override fun updateChildTaskStatus(taskId: String, newStatus: CaseStatus, notes: String?) = failure()
    override fun requestVetSupport(caseId: String, actorName: String, reason: String, notes: String?) = failure()
    override fun submitVetSupportResult(caseId: String, actorName: String, notes: String) = failure()
    override fun approveEnrollmentByEa(caseId: String, actorName: String) = failure()
    override fun assignPersonnel(caseId: String, assignedBy: String, assignedVetId: String?, assignedEaId: String?, taskType: TaskType?, priority: String?, dueDate: String?) = failure()
    override fun submitEaCompletion(caseId: String, actorName: String, notes: String?, photos: List<String>) = failure()
    override fun submitVetMuzzleVerification(caseId: String, actorName: String, isVerified: Boolean, notes: String?, photos: List<String>) = failure()
    override fun submitVetEnrollmentInspection(caseId: String, actorName: String, notes: String?, documents: List<String>) = failure()
    override fun submitVetReport(caseId: String, actorName: String, notes: String?, documents: List<String>) = failure()
    override fun reviewByCampIncharge(caseId: String, action: String, reason: String?, returnOwnerRole: String?) = failure()
    override fun finalDecisionBySeniorOfficer(caseId: String, action: String, reason: String?) = failure()
    override fun updatePaymentStatus(caseId: String, newPaymentStatus: PaymentStatus) = failure()
    override fun addTimelineEvent(caseId: String, event: CaseTimelineEvent): CaseModel? = null
}

object UnconfiguredCampInchargeRepository : CampInchargeRepository {
    override suspend fun getRequests(status: String?, page: Int) = unavailable()
    override suspend fun getRequestDetail(id: String) = unavailable()
    override suspend fun approveRequest(id: String, remarks: String?) = unavailable()
    override suspend fun declineRequest(id: String, remarks: String) = unavailable()
    override suspend fun getTasks(page: Int, filterType: String?) = unavailable()
    override suspend fun getEnrollmentReview(id: String) = unavailable()
    override suspend fun approveEnrollment(id: String, remarks: String?) = unavailable()
    override suspend fun getPostmortemReview(id: String) = unavailable()
    override suspend fun submitPostmortemReview(id: String, remarks: String?) = unavailable()
    override fun setSimulateError(shouldError: Boolean) = Unit
    override fun setSimulateEmpty(shouldBeEmpty: Boolean) = Unit
}

object UnconfiguredSeniorOfficerRepository : SeniorOfficerRepository {
    override fun getDashboardData() = unavailable()
    override fun getDiseaseHeatmap(diseaseName: String) = unavailable()
    override fun getCaseActivities(filter: String) = unavailable()
    override fun getAreaDiseaseDetails() = unavailable()
    override fun getRequests(filter: String, query: String) = unavailable()
    override fun getMyTasks(filter: String, query: String) = unavailable()
    override fun getCaseReview(caseId: String) = unavailable()
    override fun getCaseDocuments(caseId: String) = unavailable()
    override fun updateCaseInformation(caseId: String, mobile: String, village: String, category: String, notes: String, reason: String) = unavailable()
    override fun requestReexamination(caseId: String, vetName: String, reason: String, instructions: String, dueDate: String) = unavailable()
    override fun getReexaminationReport(caseId: String) = unavailable()
    override fun approveCase(caseId: String, remarks: String, notifyFarmer: Boolean) = unavailable()
    override fun rejectCase(caseId: String, reason: String, remarks: String, notifyFarmer: Boolean) = unavailable()
    override fun getCaseHistory(caseId: String) = unavailable()
    override fun getFarmers(query: String) = unavailable()
    override fun getFarmerDetails(farmerId: String) = unavailable()
    override fun registerFarmer(name: String, mobile: String, village: String, address: String, location: String, livestockCount: Int, consent: Boolean) = unavailable()
    override fun getCampsAndVillages() = unavailable()
    override fun getVeterinarians() = unavailable()
    override fun selectCampOrVillage(id: String) = unavailable()
    override fun getSelectedCampName() = ""
}

object UnconfiguredOfficeAttenderRepository : OfficeAttenderRepository {
    override fun getDashboardStats() = unavailable()
    override fun getRecentRequests(limit: Int) = unavailable()
    override fun getRequests(filterStatus: String, searchQuery: String) = unavailable()
    override fun getRequestDetails(requestId: String) = unavailable()
    override fun searchAnimalByEarTag(earTag: String) = unavailable()
    override fun searchFarmers(query: String) = unavailable()
    override fun getRequestTypes() = unavailable()
    override fun createRequest(typeCode: String, farmerId: String, farmerName: String, farmerMobile: String, earTag: String?, subject: String, description: String, receivingFarmerName: String?, receivingFarmerId: String?, attachments: List<AttenderAttachment>) = unavailable()
    override fun getProfile() = unavailable()
}
