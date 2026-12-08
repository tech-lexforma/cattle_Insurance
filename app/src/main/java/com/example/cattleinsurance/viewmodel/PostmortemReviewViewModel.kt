package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.PostmortemReview
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.repository.CampInchargeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostmortemReviewViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: CampInchargeRepository = ServiceLocator.getCampInchargeRepository()
) : ViewModel() {

    companion object {
        private const val KEY_WORK_ID = "work_id"
    }

    val workId: String?
        get() = savedStateHandle.get<String>(KEY_WORK_ID)

    private val _postmortemDetailState = MutableStateFlow<UiState<PostmortemReview>>(UiState.Loading)
    val postmortemDetailState: StateFlow<UiState<PostmortemReview>> = _postmortemDetailState.asStateFlow()

    private val _actionState = MutableStateFlow<UiState<PostmortemReview>?>(null)
    val actionState: StateFlow<UiState<PostmortemReview>?> = _actionState.asStateFlow()

    fun loadPostmortem(id: String) {
        savedStateHandle[KEY_WORK_ID] = id
        viewModelScope.launch {
            _postmortemDetailState.value = UiState.Loading
            val result = repository.getPostmortemReview(id)
            _postmortemDetailState.value = result
        }
    }

    fun submitReview(remarks: String? = null) {
        val id = workId ?: return
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            val result = repository.submitPostmortemReview(id, remarks)
            _actionState.value = result
        }
    }

    fun resetActionState() {
        _actionState.value = null
    }
}
