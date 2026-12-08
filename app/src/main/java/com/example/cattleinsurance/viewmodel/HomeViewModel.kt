package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.model.FarmerDashboardResponse
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.repository.MainRepository
import com.google.gson.JsonParser
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: MainRepository = MainRepository()
) : ViewModel() {

    private val _dashboardResult = MutableLiveData<Resource<FarmerDashboardResponse>>()
    val dashboardResult: LiveData<Resource<FarmerDashboardResponse>> get() = _dashboardResult

    fun fetchFarmerDashboard(farmerCode: String) {
        _dashboardResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val response = repository.getFarmerDashboard(farmerCode)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success == true || body.data != null) {
                        _dashboardResult.value = Resource.Success(body)
                    } else {
                        val errorMsg = body.error ?: "Failed to load dashboard"
                        _dashboardResult.value = Resource.Error(errorMsg)
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Failed to load dashboard (${response.code()})"
                    _dashboardResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _dashboardResult.value = Resource.Error(e.localizedMessage ?: "Network error occurred", e)
            }
        }
    }

    private fun parseErrorResponseBody(errorBodyString: String?): String? {
        if (errorBodyString.isNullOrEmpty()) return null
        return try {
            val jsonObject = JsonParser.parseString(errorBodyString).asJsonObject
            val code = if (jsonObject.has("code") && !jsonObject.get("code").isJsonNull) jsonObject.get("code").asString else null
            val error = if (jsonObject.has("error") && !jsonObject.get("error").isJsonNull) jsonObject.get("error").asString else null
            val message = if (jsonObject.has("message") && !jsonObject.get("message").isJsonNull) jsonObject.get("message").asString else null

            if (code == "UNAUTHORIZED_LEGACY_JWT" ||
                message?.contains("JWT", ignoreCase = true) == true ||
                message?.contains("expired", ignoreCase = true) == true ||
                message?.contains("UNAUTHORIZED", ignoreCase = true) == true) {
                "Invalid or expired access token"
            } else {
                error ?: message
            }
        } catch (e: Exception) {
            null
        }
    }
}
