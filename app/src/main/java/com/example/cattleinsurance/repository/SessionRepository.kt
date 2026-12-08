package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.SessionBootstrapData
import com.example.cattleinsurance.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The only authenticated identity/scope source used before opening a role workspace. */
class SessionRepository {
    private val api = RetrofitInstance.apiInterface

    suspend fun bootstrap(): Resource<SessionBootstrapData> = withContext(Dispatchers.IO) {
        try {
            val response = api.getSessionBootstrap()
            val body = response.body()
            when {
                response.isSuccessful && body?.success == true && body.data?.user != null ->
                    Resource.Success(body.data)
                response.code() == 401 -> Resource.Error("Your session has expired. Please sign in again.")
                else -> Resource.Error(body?.error ?: "Unable to restore your session (${response.code()})")
            }
        } catch (error: Exception) {
            Resource.Error(error.message ?: "Unable to reach the session service", error)
        }
    }
}
