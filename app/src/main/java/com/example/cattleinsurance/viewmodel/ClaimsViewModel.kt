package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.model.ClaimModel
import com.example.cattleinsurance.model.ClaimsSummaryDto
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.repository.MainRepository
import com.google.gson.JsonParser
import kotlinx.coroutines.launch

data class ClaimsDataResult(
    val claims: List<ClaimModel>,
    val summary: ClaimsSummaryDto?
)

class ClaimsViewModel(
    private val repository: MainRepository = MainRepository()
) : ViewModel() {

    private val _claimsResult = MutableLiveData<Resource<ClaimsDataResult>>()
    val claimsResult: LiveData<Resource<ClaimsDataResult>> get() = _claimsResult

    fun fetchFarmerClaims(farmerCode: String, langCode: String = "en") {
        _claimsResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val response = repository.getFarmerClaims(farmerCode)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val data = body.data
                    val claimsDtoList = data?.claims
                    if (body.success != false && claimsDtoList != null) {
                        // Treat the server response as untrusted at the UI boundary.  A farmer
                        // must never see another farmer's claim if an endpoint is misconfigured.
                        val claimModels = claimsDtoList
                            .filter { it.farmer?.id == farmerCode }
                            .map { it.toClaimModel(langCode) }
                        _claimsResult.value = Resource.Success(ClaimsDataResult(claimModels, data.summary))
                    } else if (!body.error.isNullOrEmpty()) {
                        _claimsResult.value = Resource.Error(body.error)
                    } else {
                        val claimModels = claimsDtoList
                            ?.filter { it.farmer?.id == farmerCode }
                            ?.map { it.toClaimModel(langCode) }
                            ?: emptyList()
                        _claimsResult.value = Resource.Success(ClaimsDataResult(claimModels, data?.summary))
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Failed to load claims (${response.code()})"
                    _claimsResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _claimsResult.value = Resource.Error(e.localizedMessage ?: "Network error occurred", e)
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
