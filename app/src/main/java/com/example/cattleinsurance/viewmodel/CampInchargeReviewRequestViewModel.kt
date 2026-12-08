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

class CampInchargeReviewRequestViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: CampInchargeRepository = ServiceLocator.getCampInchargeRepository()
) : ViewModel() {

    companion object {
        private const val KEY_REMARKS = "et_remarks_text"
        private const val KEY_REQUEST_ID = "request_id"
    }

    val remarks: String
        get() = savedStateHandle.get<String>(KEY_REMARKS) ?: ""

    val requestId: String?
        get() = savedStateHandle.get<String>(KEY_REQUEST_ID)

    private val _requestDetailState = MutableStateFlow<UiState<ReexaminationRequest>>(UiState.Loading)
    val requestDetailState: StateFlow<UiState<ReexaminationRequest>> = _requestDetailState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<ReexaminationRequest>?>(null)
    val actionState: StateFlow<UiState<ReexaminationRequest>?> = _actionState.asStateFlow()

    fun updateRemarks(text: String) {
        savedStateHandle[KEY_REMARKS] = text
    }

    fun loadRequest(id: String) {
        savedStateHandle[KEY_REQUEST_ID] = id
        viewModelScope.launch {
            _requestDetailState.value = UiState.Loading
            val result = repository.getRequestDetail(id)
            _requestDetailState.value = result
        }
    }

    fun approveRequest() {
        val id = requestId ?: return
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.approveRequest(id, remarks)
            _actionState.value = result
        }
    }

    fun declineRequest() {
        val id = requestId ?: return
        if (remarks.isBlank()) {
            _actionState.value = UiState.Error("Please provide a reason if declining this request.")
            return
        }
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.declineRequest(id, remarks)
            _actionState.value = result
        }
    }

    fun resetActionState() {
        _actionState.value = null
    }
}
