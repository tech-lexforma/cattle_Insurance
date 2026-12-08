package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.*
import com.example.cattleinsurance.repository.WorkflowRepository
import kotlinx.coroutines.launch

class OfficeAttenderViewModel : ViewModel() {
    private val workflowRepository = ServiceLocator.getWorkflowRepository()

    private val _statsState = MutableLiveData<UiState<AttenderDashboardStats>>()
    val statsState: LiveData<UiState<AttenderDashboardStats>> = _statsState

    private val _recentRequestsState = MutableLiveData<UiState<List<AttenderRequestItem>>>()
    val recentRequestsState: LiveData<UiState<List<AttenderRequestItem>>> = _recentRequestsState

    private val _requestsState = MutableLiveData<UiState<List<AttenderRequestItem>>>()
    val requestsState: LiveData<UiState<List<AttenderRequestItem>>> = _requestsState

    private val _requestDetailsState = MutableLiveData<UiState<AttenderRequestItem>>()
    val requestDetailsState: LiveData<UiState<AttenderRequestItem>> = _requestDetailsState

    private val _searchAnimalState = MutableLiveData<UiState<AttenderAnimalInfo>>()
    val searchAnimalState: LiveData<UiState<AttenderAnimalInfo>> = _searchAnimalState

    private val _searchFarmersState = MutableLiveData<UiState<List<AttenderFarmerInfo>>>()
    val searchFarmersState: LiveData<UiState<List<AttenderFarmerInfo>>> = _searchFarmersState

    private val _requestTypesState = MutableLiveData<UiState<List<RequestTypeOption>>>()
    val requestTypesState: LiveData<UiState<List<RequestTypeOption>>> = _requestTypesState

    private val _createRequestResult = MutableLiveData<UiState<AttenderRequestItem>>()
    val createRequestResult: LiveData<UiState<AttenderRequestItem>> = _createRequestResult

    private val _profileState = MutableLiveData<UiState<OfficeAttenderUser>>()
    val profileState: LiveData<UiState<OfficeAttenderUser>> = _profileState

    fun loadDashboardData() {
        viewModelScope.launch {
            when (val result = workflowRepository.mappedQueue("mine")) {
                is Resource.Success -> {
                    val items = result.data.map(::liveItem)
                    _statsState.value = UiState.Success(
                        AttenderDashboardStats(
                            totalRequests = items.size,
                            openRequests = items.count { it.status == "open" },
                            inProgressRequests = items.count { it.status == "in_progress" },
                            resolvedRequests = items.count { it.status == "resolved" }
                        )
                    )
                    _recentRequestsState.value = UiState.Success(items.take(5))
                }
                is Resource.Error -> {
                    _statsState.value = UiState.Error(result.message)
                    _recentRequestsState.value = UiState.Error(result.message)
                }
                Resource.Loading -> Unit
            }
        }
    }

    fun loadRequests(filterStatus: String = "All", searchQuery: String = "") {
        viewModelScope.launch {
            when (val result = workflowRepository.mappedQueue("mine")) {
                is Resource.Success -> {
                    val normalizedFilter = filterStatus.replace(" ", "_").lowercase()
                    val query = searchQuery.trim().lowercase()
                    val items = result.data.map(::liveItem).filter { item ->
                        (normalizedFilter == "all" || item.status == normalizedFilter) &&
                            (query.isBlank() || listOf(item.requestId, item.farmerName, item.earTagNumber, item.typeName)
                                .filterNotNull().any { it.lowercase().contains(query) })
                    }
                    _requestsState.value = UiState.Success(items)
                }
                is Resource.Error -> _requestsState.value = UiState.Error(result.message)
                Resource.Loading -> Unit
            }
        }
    }

    private fun liveItem(c: WorkflowCaseDto): AttenderRequestItem {
        val status = when (c.status) {
            "REQUEST_SUBMITTED", "CLAIM_SUBMITTED", "REEXAMINATION_REQUESTED" -> "open"
            "REQUEST_RESOLVED", "CLAIM_PAID", "CLAIM_REJECTED", "REQUEST_CANCELLED" -> "resolved"
            else -> "in_progress"
        }
        val requestPurpose = requestPurpose(c.caseType, c.requestPurpose, c.notes)
        return AttenderRequestItem(
            requestId = c.id,
            typeCode = c.caseType,
            typeName = requestPurpose,
            farmerId = c.farmerCode ?: c.farmerId,
            farmerName = c.farmerName ?: "Farmer",
            farmerMobile = c.farmerPhone.orEmpty(),
            farmerVillage = c.farmerVillageName.orEmpty(),
            farmerSociety = c.farmerMpcsName.orEmpty(),
            earTagNumber = c.animalTagNumber ?: c.animalId,
            status = status,
            statusDisplay = status.replace('_', ' ').replaceFirstChar { it.titlecase() },
            lastUpdatedDate = com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(c.createdAt),
            createdDate = com.example.cattleinsurance.utils.DateTimeUtils.formatToIst(c.createdAt),
            subject = "$requestPurpose • ${c.caseNumber}",
            description = c.notes.orEmpty()
        )
    }

    /** SERVICE_REQUEST is the workflow container.  The human-visible label
     * comes from the request purpose recorded by the Attender. */
    private fun requestPurpose(caseType: String, storedPurpose: String?, notes: String?): String {
        if (!storedPurpose.isNullOrBlank()) return storedPurpose
        if (caseType != "SERVICE_REQUEST") {
            return caseType.replace('_', ' ').lowercase().replaceFirstChar { it.titlecase() }
        }
        return when {
            notes.orEmpty().startsWith("Retagging request:", ignoreCase = true) -> "Retagging"
            notes.orEmpty().startsWith("Insurance renewal request:", ignoreCase = true) -> "Insurance renewal"
            notes.orEmpty().startsWith("Animal transfer request:", ignoreCase = true) -> "Animal transfer"
            else -> "Farmer service request"
        }
    }

    fun loadRequestDetails(requestId: String) {
        viewModelScope.launch {
            when (val result = workflowRepository.case(requestId)) {
                is Resource.Success -> _requestDetailsState.value = UiState.Success(liveItem(result.data))
                is Resource.Error -> _requestDetailsState.value = UiState.Error(result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun searchAnimalByEarTag(earTag: String) {
        viewModelScope.launch {
            when (val result = workflowRepository.attenderAnimal(earTag)) {
                is Resource.Success -> _searchAnimalState.value = UiState.Success(result.data)
                is Resource.Error -> _searchAnimalState.value = UiState.Error(result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun resetAnimalSearch() {
        _searchAnimalState.value = UiState.Empty
    }

    fun searchFarmers(query: String) {
        viewModelScope.launch {
            when (val result = workflowRepository.attenderFarmers(query)) {
                is Resource.Success -> _searchFarmersState.value = UiState.Success(result.data)
                is Resource.Error -> _searchFarmersState.value = UiState.Error(result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun loadRequestTypes() {
        viewModelScope.launch {
            try {
                val response = com.example.cattleinsurance.repository.MainRepository().getRequestTypes()
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    _requestTypesState.value = UiState.Success((body.data ?: emptyList()).map {
                        RequestTypeOption(it.id.orEmpty(), it.code.orEmpty(), it.name.orEmpty(), it.description.orEmpty())
                    })
                } else _requestTypesState.value = UiState.Error(body?.error ?: "Unable to load request types")
            } catch (error: Exception) {
                _requestTypesState.value = UiState.Error(error.message ?: "Unable to load request types")
            }
        }
    }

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
    ) {
        _createRequestResult.value = UiState.Error("Requests are created through the live workflow submission screen.")
    }

    fun loadProfile() {
        val session = com.example.cattleinsurance.network.RetrofitInstance.getAppContext()?.let {
            com.example.cattleinsurance.utils.SessionManager(it)
        }
        _profileState.value = UiState.Success(OfficeAttenderUser(
            id = session?.getUserId().orEmpty(),
            fullName = session?.getFullName().orEmpty(),
            phone = session?.getUserPhone().orEmpty(),
            societyName = session?.getMpcsName().orEmpty(),
            userCode = session?.getFarmerId().orEmpty()
        ))
    }
}
