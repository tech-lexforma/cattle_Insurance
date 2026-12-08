package com.example.cattleinsurance.model

sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<out T>(val data: T) : UiState<T>()
    object Empty : UiState<Nothing>()
    data class Error(val message: String, val throwable: Throwable? = null) : UiState<Nothing>()
}
