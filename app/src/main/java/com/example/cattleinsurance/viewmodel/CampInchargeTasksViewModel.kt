package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.CampInchargeTaskModel
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.repository.CampInchargeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CampInchargeTasksViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: CampInchargeRepository = ServiceLocator.getCampInchargeRepository()
) : ViewModel() {

    companion object {
        private const val KEY_TASK_FILTER = "selected_task_filter"
    }

    val selectedTaskFilter: String
        get() = savedStateHandle.get<String>(KEY_TASK_FILTER) ?: "All"

    private val _tasksState = MutableStateFlow<UiState<List<CampInchargeTaskModel>>>(UiState.Loading)
    val tasksState: StateFlow<UiState<List<CampInchargeTaskModel>>> = _tasksState.asStateFlow()

    init {
        loadTasks()
    }

    fun setFilter(filter: String) {
        savedStateHandle[KEY_TASK_FILTER] = filter
        loadTasks()
    }

    fun loadTasks() {
        viewModelScope.launch {
            _tasksState.value = UiState.Loading
            val result = repository.getTasks(filterType = selectedTaskFilter)
            _tasksState.value = result
        }
    }
}
