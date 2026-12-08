package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.EnrollmentReview
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.repository.CampInchargeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EnrollmentReviewViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: CampInchargeRepository = ServiceLocator.getCampInchargeRepository()
) : ViewModel() {

    companion object {
        private const val KEY_APP_ID = "app_id"
    }

    val appId: String?
        get() = savedStateHandle.get<String>(KEY_APP_ID)

    private val _enrollmentDetailState = MutableStateFlow<UiState<EnrollmentReview>>(UiState.Loading)
    val enrollmentDetailState: StateFlow<UiState<EnrollmentReview>> = _enrollmentDetailState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<EnrollmentReview>?>(null)
    val actionState: StateFlow<UiState<EnrollmentReview>?> = _actionState.asStateFlow()

    fun loadEnrollment(id: String) {
        savedStateHandle[KEY_APP_ID] = id
        viewModelScope.launch {
            _enrollmentDetailState.value = UiState.Loading
            val result = repository.getEnrollmentReview(id)
            _enrollmentDetailState.value = result
        }
    }

    fun approveEnrollment(remarks: String? = null) {
        val id = appId ?: return
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.approveEnrollment(id, remarks)
            _actionState.value = result
        }
    }

    fun resetActionState() {
        _actionState.value = null
    }
}
