package com.example.cattleinsurance.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.model.AnimalModel
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.repository.MainRepository
import com.google.gson.JsonParser
import kotlinx.coroutines.launch

class AnimalsViewModel(
    private val repository: MainRepository = MainRepository()
) : ViewModel() {

    private val _animalsResult = MutableLiveData<Resource<List<AnimalModel>>>()
    val animalsResult: LiveData<Resource<List<AnimalModel>>> get() = _animalsResult

    fun fetchFarmerAnimals(farmerCode: String, farmerName: String = "") {
        _animalsResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val response = repository.getFarmerAnimals(farmerCode)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val dtoList = body.data
                    if (body.success != false && dtoList != null) {
                        val animalsList = dtoList.map { it.toAnimalModel(farmerName) }
                        _animalsResult.value = Resource.Success(animalsList)
                    } else if (!body.error.isNullOrEmpty()) {
                        _animalsResult.value = Resource.Error(body.error)
                    } else {
                        val animalsList = dtoList?.map { it.toAnimalModel(farmerName) } ?: emptyList()
                        _animalsResult.value = Resource.Success(animalsList)
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Failed to load animals (${response.code()})"
                    _animalsResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _animalsResult.value = Resource.Error(e.localizedMessage ?: "Network error occurred", e)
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
