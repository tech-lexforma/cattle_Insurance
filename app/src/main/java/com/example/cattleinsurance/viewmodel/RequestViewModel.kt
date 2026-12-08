package com.example.cattleinsurance.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.model.RequestModel
import com.example.cattleinsurance.model.RequestTypeItem
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.repository.MainRepository
import com.google.gson.JsonParser
import kotlinx.coroutines.launch

class RequestViewModel(
    private val repository: MainRepository = MainRepository()
) : ViewModel() {

    private val _requestsResult = MutableLiveData<Resource<List<RequestModel>>>()
    val requestsResult: LiveData<Resource<List<RequestModel>>> get() = _requestsResult

    private val _requestTypesResult = MutableLiveData<Resource<List<RequestTypeItem>>>()
    val requestTypesResult: LiveData<Resource<List<RequestTypeItem>>> get() = _requestTypesResult

    private val _requestDetailResult = MutableLiveData<Resource<com.example.cattleinsurance.model.RequestDetailData>>()
    val requestDetailResult: LiveData<Resource<com.example.cattleinsurance.model.RequestDetailData>> get() = _requestDetailResult

    private val _cancelResult = MutableLiveData<Resource<String>>()
    val cancelResult: LiveData<Resource<String>> get() = _cancelResult

    private val _submitResult = MutableLiveData<Resource<String>>()
    val submitResult: LiveData<Resource<String>> get() = _submitResult

    private val defaultRequestTypes = listOf(
        RequestTypeItem(id = "1", code = "retagging", name = "Retagging", description = "Request for cattle re-tagging"),
        RequestTypeItem(id = "2", code = "insurance_renewal_or_new", name = "Insurance Renewal or New Insurance", description = "Request for insurance renewal or new cattle insurance"),
        RequestTypeItem(id = "3", code = "animal_transfer", name = "Request for Animal Transfer", description = "Request to transfer animal ownership to another farmer"),
        RequestTypeItem(id = "4", code = "other", name = "Other", description = "Other general queries or requests")
    )

    fun fetchRequestTypes() {
        _requestTypesResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val response = repository.getRequestTypes()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val list = body.data
                    if (body.success != false && !list.isNullOrEmpty()) {
                        _requestTypesResult.value = Resource.Success(list)
                    } else {
                        _requestTypesResult.value = Resource.Success(defaultRequestTypes)
                    }
                } else {
                    _requestTypesResult.value = Resource.Success(defaultRequestTypes)
                }
            } catch (e: Exception) {
                _requestTypesResult.value = Resource.Success(defaultRequestTypes)
            }
        }
    }

    fun fetchFarmerRequests(farmerCode: String) {
        _requestsResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val response = repository.getFarmerRequests(farmerCode)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val dtoList = body.data
                    if (body.success != false && dtoList != null) {
                        val requestsList = dtoList.map { it.toRequestModel() }
                        _requestsResult.value = Resource.Success(requestsList)
                    } else if (!body.error.isNullOrEmpty()) {
                        _requestsResult.value = Resource.Error(body.error)
                    } else {
                        val requestsList = dtoList?.map { it.toRequestModel() } ?: emptyList()
                        _requestsResult.value = Resource.Success(requestsList)
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Failed to load requests (${response.code()})"
                    _requestsResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _requestsResult.value = Resource.Error(e.localizedMessage ?: "Network error occurred", e)
            }
        }
    }

    fun fetchRequestDetail(farmerCode: String, requestId: String) {
        _requestDetailResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val response = repository.getRequestDetail(farmerCode, requestId)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success != false && body.data != null) {
                        _requestDetailResult.value = Resource.Success(body.data)
                    } else {
                        _requestDetailResult.value = Resource.Error(body.error ?: body.message ?: "Request details not found")
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Failed to load request details (${response.code()})"
                    _requestDetailResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _requestDetailResult.value = Resource.Error(e.localizedMessage ?: "Network error occurred", e)
            }
        }
    }

    fun cancelFarmerRequest(farmerCode: String, requestId: String) {
        _cancelResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val response = repository.cancelFarmerRequest(farmerCode, requestId)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success != false) {
                        _cancelResult.value = Resource.Success(body.message ?: "Request cancelled successfully")
                    } else {
                        _cancelResult.value = Resource.Error(body.error ?: body.message ?: "Failed to cancel request")
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Failed to cancel request (${response.code()})"
                    _cancelResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _cancelResult.value = Resource.Error(e.localizedMessage ?: "Network error occurred", e)
            }
        }
    }

    fun submitFarmerRequest(
        farmerCode: String,
        requestType: String,
        description: String,
        animalId: String? = null,
        attachedUris: List<String> = emptyList(),
        transferFarmerName: String? = null,
        transferFarmerCode: String? = null,
        context: Context? = null
    ) {
        _submitResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val response = repository.submitFarmerRequest(
                    farmerCode = farmerCode,
                    requestType = requestType,
                    description = description,
                    animalId = animalId,
                    photoUris = attachedUris,
                    transferFarmerName = transferFarmerName,
                    transferFarmerCode = transferFarmerCode,
                    context = context
                )
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success != false) {
                        val reqId = body.data?.id ?: "REQ-2026-000010"
                        _submitResult.value = Resource.Success(reqId)
                    } else {
                        _submitResult.value = Resource.Error(body.error ?: body.message ?: "Failed to submit request")
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Failed to submit request (${response.code()})"
                    _submitResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _submitResult.value = Resource.Error(e.localizedMessage ?: "Network error occurred", e)
            }
        }
    }

    private fun parseErrorResponseBody(errorBodyString: String?): String? {
        if (errorBodyString.isNullOrEmpty()) return null
        return try {
            val jsonObject = JsonParser.parseString(errorBodyString).asJsonObject
            val code = if (jsonObject.has("code") && !jsonObject["code"].isJsonNull) jsonObject["code"].asString else null
            val error = if (jsonObject.has("error") && !jsonObject["error"].isJsonNull) jsonObject["error"].asString else null
            val message = if (jsonObject.has("message") && !jsonObject["message"].isJsonNull) jsonObject["message"].asString else null

            if (code == "UNAUTHORIZED_LEGACY_JWT" ||
                message?.contains("JWT", ignoreCase = true) == true ||
                message?.contains("expired", ignoreCase = true) == true ||
                message?.contains("UNAUTHORIZED", ignoreCase = true) == true) {
                "Invalid or expired access token"
            } else {
                error ?: message
            }
        } catch (_: Exception) {
            null
        }
    }
}
