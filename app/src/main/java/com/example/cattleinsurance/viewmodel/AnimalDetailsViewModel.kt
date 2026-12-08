package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.model.AnimalDetailData
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.repository.MainRepository
import com.google.gson.JsonParser
import kotlinx.coroutines.launch

class AnimalDetailsViewModel(
    private val repository: MainRepository = MainRepository()
) : ViewModel() {

    private val _animalDetailResult = MutableLiveData<Resource<AnimalDetailData>>()
    val animalDetailResult: LiveData<Resource<AnimalDetailData>> get() = _animalDetailResult

    fun fetchAnimalDetails(farmerCode: String, animalId: String) {
        _animalDetailResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val response = repository.getAnimalDetails(farmerCode, animalId)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success != false && body.data != null) {
                        _animalDetailResult.value = Resource.Success(body.data)
                    } else if (!body.error.isNullOrEmpty()) {
                        _animalDetailResult.value = Resource.Error(body.error)
                    } else {
                        _animalDetailResult.value = Resource.Error("Animal details not found")
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Failed to load animal details (${response.code()})"
                    _animalDetailResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _animalDetailResult.value = Resource.Error(e.localizedMessage ?: "Network error occurred", e)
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
