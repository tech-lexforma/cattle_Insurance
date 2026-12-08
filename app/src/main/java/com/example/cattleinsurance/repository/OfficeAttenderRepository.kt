package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.*

interface OfficeAttenderRepository {
    fun getDashboardStats(): UiState<AttenderDashboardStats>
    fun getRecentRequests(limit: Int = 5): UiState<List<AttenderRequestItem>>
    fun getRequests(filterStatus: String = "All", searchQuery: String = ""): UiState<List<AttenderRequestItem>>
    fun getRequestDetails(requestId: String): UiState<AttenderRequestItem>
    fun searchAnimalByEarTag(earTag: String): UiState<AttenderAnimalInfo>
    fun searchFarmers(query: String): UiState<List<AttenderFarmerInfo>>
    fun getRequestTypes(): UiState<List<RequestTypeOption>>
    fun createRequest(
        typeCode: String,
        farmerId: String,
        farmerName: String,
        farmerMobile: String,
        earTag: String?,
        subject: String,
        description: String,
        receivingFarmerName: String?,
        receivingFarmerId: String?,
        attachments: List<AttenderAttachment>
    ): UiState<AttenderRequestItem>
    fun getProfile(): UiState<OfficeAttenderUser>
}
