package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.model.AssignerDashboardResponse
import com.example.cattleinsurance.model.AssignerRequestDetailResponse
import com.example.cattleinsurance.model.AssignerRequestsResponse
import com.example.cattleinsurance.model.AssignerWorkDetailResponse
import com.example.cattleinsurance.model.AssignmentDetailsResponse
import com.example.cattleinsurance.model.AuditHistoryResponse
import com.example.cattleinsurance.model.PersonnelListResponse
import com.example.cattleinsurance.model.ResolveRequestResponse
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkCategoryResponse
import com.example.cattleinsurance.repository.AssignerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AssignerViewModel(
    private val repository: AssignerRepository = AssignerRepository()
) : ViewModel() {

    private val _dashboardState = MutableStateFlow<Resource<AssignerDashboardResponse>>(Resource.Loading)
    val dashboardState: StateFlow<Resource<AssignerDashboardResponse>> = _dashboardState

    private val _requestsState = MutableStateFlow<Resource<AssignerRequestsResponse>>(Resource.Loading)
    val requestsState: StateFlow<Resource<AssignerRequestsResponse>> = _requestsState

    private val _requestDetailState = MutableStateFlow<Resource<AssignerRequestDetailResponse>>(Resource.Loading)
    val requestDetailState: StateFlow<Resource<AssignerRequestDetailResponse>> = _requestDetailState

    private val _personnelState = MutableStateFlow<Resource<PersonnelListResponse>>(Resource.Loading)
    val personnelState: StateFlow<Resource<PersonnelListResponse>> = _personnelState

    private val _workCategoryState = MutableStateFlow<Resource<WorkCategoryResponse>>(Resource.Loading)
    val workCategoryState: StateFlow<Resource<WorkCategoryResponse>> = _workCategoryState

    private val _workDetailState = MutableStateFlow<Resource<AssignerWorkDetailResponse>>(Resource.Loading)
    val workDetailState: StateFlow<Resource<AssignerWorkDetailResponse>> = _workDetailState

    private val _assignmentDetailsState = MutableStateFlow<Resource<AssignmentDetailsResponse>>(Resource.Loading)
    val assignmentDetailsState: StateFlow<Resource<AssignmentDetailsResponse>> = _assignmentDetailsState

    private val _auditHistoryState = MutableStateFlow<Resource<AuditHistoryResponse>>(Resource.Loading)
    val auditHistoryState: StateFlow<Resource<AuditHistoryResponse>> = _auditHistoryState

    private val _actionState = MutableStateFlow<Resource<String>>(Resource.Success(""))
    val actionState: StateFlow<Resource<String>> = _actionState

    fun loadDashboard() {
        viewModelScope.launch {
            _dashboardState.value = Resource.Loading
            _dashboardState.value = repository.getDashboard()
        }
    }

    fun loadRequests(statusFilter: String? = null) {
        viewModelScope.launch {
            _requestsState.value = Resource.Loading
            _requestsState.value = repository.getRequests(statusFilter)
        }
    }

    fun loadRequestDetail(requestId: String) {
        viewModelScope.launch {
            _requestDetailState.value = Resource.Loading
            _requestDetailState.value = repository.getRequestDetail(requestId)
        }
    }

    fun loadPersonnel(role: String? = "all") {
        viewModelScope.launch {
            _personnelState.value = Resource.Loading
            _personnelState.value = repository.getPersonnel(role)
        }
    }

    fun loadWorkCategory(category: String) {
        viewModelScope.launch {
            _workCategoryState.value = Resource.Loading
            val result = when (category.lowercase()) {
                "active" -> repository.getActiveWork()
                "pending" -> repository.getPendingWork()
                "completed" -> repository.getCompletedWork()
                "history" -> repository.getHistoryWork()
                else -> repository.getActiveWork()
            }
            _workCategoryState.value = result
        }
    }

    fun loadWorkDetail(workId: String) {
        viewModelScope.launch {
            _workDetailState.value = Resource.Loading
            _workDetailState.value = repository.getWorkDetail(workId)
        }
    }

    fun loadAssignmentDetails(requestId: String) {
        viewModelScope.launch {
            _assignmentDetailsState.value = Resource.Loading
            _assignmentDetailsState.value = repository.getAssignmentDetails(requestId)
        }
    }

    fun loadAssignmentHistory(requestId: String) {
        viewModelScope.launch {
            _auditHistoryState.value = Resource.Loading
            _auditHistoryState.value = repository.getAssignmentHistory(requestId)
        }
    }

    fun assignPersonnel(requestId: String, personnelId: String, scheduledAt: String? = null) {
        viewModelScope.launch {
            _actionState.value = Resource.Loading
            when (val res = repository.assignPersonnel(requestId, personnelId, scheduledAt)) {
                is Resource.Success -> {
                    val msg = res.data.message ?: "Personnel assigned successfully"
                    _actionState.value = Resource.Success(msg)
                }
                is Resource.Error -> {
                    _actionState.value = Resource.Error(res.message, res.cause)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun markEmergency(requestId: String) {
        viewModelScope.launch {
            _actionState.value = Resource.Loading
            when (val res = repository.markEmergency(requestId)) {
                is Resource.Success -> {
                    val msg = res.data.message ?: "Emergency marked successfully"
                    _actionState.value = Resource.Success(msg)
                }
                is Resource.Error -> {
                    _actionState.value = Resource.Error(res.message, res.cause)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun distributeSupportingPersonnel(requestId: String, personnelId: String) {
        viewModelScope.launch {
            _actionState.value = Resource.Loading
            when (val res = repository.distributeSupportingPersonnel(requestId, personnelId)) {
                is Resource.Success -> {
                    val msg = res.data.message ?: "Supporting personnel assigned successfully"
                    _actionState.value = Resource.Success(msg)
                }
                is Resource.Error -> {
                    _actionState.value = Resource.Error(res.message, res.cause)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun completePersonnelWork(requestId: String, personnelId: String) {
        viewModelScope.launch {
            _actionState.value = Resource.Loading
            when (val res = repository.completePersonnelWork(requestId, personnelId)) {
                is Resource.Success -> {
                    val msg = res.data.message ?: "Personnel work completed successfully"
                    _actionState.value = Resource.Success(msg)
                }
                is Resource.Error -> {
                    _actionState.value = Resource.Error(res.message, res.cause)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun resolveRequest(requestId: String) {
        viewModelScope.launch {
            _actionState.value = Resource.Loading
            when (val res = repository.resolveRequest(requestId)) {
                is Resource.Success -> {
                    val msg = res.data.message ?: "Request resolved successfully"
                    _actionState.value = Resource.Success(msg)
                }
                is Resource.Error -> {
                    _actionState.value = Resource.Error(res.message, res.cause)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun resetActionState() {
        _actionState.value = Resource.Success("")
    }
}
