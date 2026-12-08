package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.ReexaminationRequest
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.repository.CampInchargeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CampInchargeRequestsViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: CampInchargeRepository = ServiceLocator.getCampInchargeRepository()
) : ViewModel() {

    companion object {
        private const val KEY_FILTER = "selected_filter_status"
    }

    val selectedFilterStatus: String
        get() = savedStateHandle.get<String>(KEY_FILTER) ?: "All"

    private val _requestsState = MutableStateFlow<UiState<List<ReexaminationRequest>>>(UiState.Loading)
    val requestsState: StateFlow<UiState<List<ReexaminationRequest>>> = _requestsState.asStateFlow()

    init {
        loadRequests()
    }

    fun setFilter(status: String) {
        savedStateHandle[KEY_FILTER] = status
        loadRequests()
    }

    fun loadRequests() {
        viewModelScope.launch {
            _requestsState.value = UiState.Loading
            val filter = selectedFilterStatus
            val result = repository.getRequests(status = filter)
            _requestsState.value = result
        }
    }

    fun refresh() {
        loadRequests()
    }
}
