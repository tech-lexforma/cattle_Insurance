package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.AssignerDashboardResponse
import com.example.cattleinsurance.model.AssignerGenericResponse
import com.example.cattleinsurance.model.AssignerRequestDetailResponse
import com.example.cattleinsurance.model.AssignerRequestsResponse
import com.example.cattleinsurance.model.AssignerWorkDetailResponse
import com.example.cattleinsurance.model.AssignmentDetailsResponse
import com.example.cattleinsurance.model.AuditHistoryResponse
import com.example.cattleinsurance.model.PersonnelListResponse
import com.example.cattleinsurance.model.PersonnelPayload
import com.example.cattleinsurance.model.ResolveRequestResponse
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkCategoryResponse
import com.example.cattleinsurance.network.ApiInterface
import com.example.cattleinsurance.network.RetrofitInstance
import com.example.cattleinsurance.utils.JwtUtils
import org.json.JSONObject
import retrofit2.Response

class AssignerRepository(
    private val apiInterface: ApiInterface = RetrofitInstance.apiInterface
) {

    private fun <T> checkTokenValid(): Resource<T>? {
        val token = RetrofitInstance.getSessionToken()
        val isValid = JwtUtils.validateAndLogToken(token)
        if (!isValid) {
            return Resource.Error("Invalid or expired access token")
        }
        return null
    }

    private fun parseErrorMessage(response: Response<*>): String {
        return try {
            val errorBody = response.errorBody()?.string()
            if (!errorBody.isNullOrBlank()) {
                val json = JSONObject(errorBody)
                val err = if (json.has("error") && !json.isNull("error")) {
                    json.getString("error")
                } else if (json.has("message") && !json.isNull("message")) {
                    json.getString("message")
                } else null
                if (!err.isNullOrBlank()) return err
            }
            when (response.code()) {
                400 -> "Bad Request: Invalid parameters"
                401 -> "Invalid or expired access token"
                403 -> "Access denied: You do not have permission for this action."
                404 -> "Requested record not found."
                409 -> "Conflict: Action cannot be performed or personnel unavailable."
                500 -> "Server error. Please try again later."
                else -> "Request failed with status ${response.code()}"
            }
        } catch (_: Exception) {
            "Request failed with status ${response.code()}"
        }
    }

    suspend fun getDashboard(): Resource<AssignerDashboardResponse> {
        checkTokenValid<AssignerDashboardResponse>()?.let { return it }
        return try {
            val response = apiInterface.getAssignerDashboard()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch dashboard")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getRequests(status: String? = null): Resource<AssignerRequestsResponse> {
        checkTokenValid<AssignerRequestsResponse>()?.let { return it }
        return try {
            val response = apiInterface.getAssignerRequests(status)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch requests")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getRequestDetail(requestId: String): Resource<AssignerRequestDetailResponse> {
        checkTokenValid<AssignerRequestDetailResponse>()?.let { return it }
        return try {
            val response = apiInterface.getAssignerRequestDetail(requestId)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch request details")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getPersonnel(role: String? = "all"): Resource<PersonnelListResponse> {
        checkTokenValid<PersonnelListResponse>()?.let { return it }
        return try {
            val response = apiInterface.getAssignerPersonnel(role)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch personnel list")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun assignPersonnel(requestId: String, personnelId: String, scheduledAt: String? = null): Resource<AssignerGenericResponse<Any>> {
        checkTokenValid<AssignerGenericResponse<Any>>()?.let { return it }
        return try {
            val response = apiInterface.assignPersonnel(requestId, PersonnelPayload(personnelId, scheduledAt))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to assign personnel")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getActiveWork(): Resource<WorkCategoryResponse> {
        checkTokenValid<WorkCategoryResponse>()?.let { return it }
        return try {
            val response = apiInterface.getActiveWork()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch active work")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getPendingWork(): Resource<WorkCategoryResponse> {
        checkTokenValid<WorkCategoryResponse>()?.let { return it }
        return try {
            val response = apiInterface.getPendingWork()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch pending work")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getCompletedWork(): Resource<WorkCategoryResponse> {
        checkTokenValid<WorkCategoryResponse>()?.let { return it }
        return try {
            val response = apiInterface.getCompletedWork()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch completed work")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getHistoryWork(): Resource<WorkCategoryResponse> {
        checkTokenValid<WorkCategoryResponse>()?.let { return it }
        return try {
            val response = apiInterface.getHistoryWork()
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch work history")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getWorkDetail(workId: String): Resource<AssignerWorkDetailResponse> {
        checkTokenValid<AssignerWorkDetailResponse>()?.let { return it }
        return try {
            val response = apiInterface.getWorkDetail(workId)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.message ?: "Failed to fetch work detail")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun markEmergency(requestId: String): Resource<AssignerGenericResponse<Any>> {
        checkTokenValid<AssignerGenericResponse<Any>>()?.let { return it }
        return try {
            val response = apiInterface.markEmergency(requestId)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to mark emergency")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun distributeSupportingPersonnel(requestId: String, personnelId: String): Resource<AssignerGenericResponse<Any>> {
        checkTokenValid<AssignerGenericResponse<Any>>()?.let { return it }
        return try {
            val response = apiInterface.distributeSupportingPersonnel(requestId, PersonnelPayload(personnelId))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to assign supporting personnel")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getAssignmentDetails(requestId: String): Resource<AssignmentDetailsResponse> {
        checkTokenValid<AssignmentDetailsResponse>()?.let { return it }
        return try {
            val response = apiInterface.getAssignmentDetails(requestId)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch assignment details")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun getAssignmentHistory(requestId: String): Resource<AuditHistoryResponse> {
        checkTokenValid<AuditHistoryResponse>()?.let { return it }
        return try {
            val response = apiInterface.getAssignmentHistory(requestId)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to fetch assignment history")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun completePersonnelWork(requestId: String, personnelId: String): Resource<AssignerGenericResponse<Any>> {
        checkTokenValid<AssignerGenericResponse<Any>>()?.let { return it }
        return try {
            val response = apiInterface.completePersonnelWork(requestId, PersonnelPayload(personnelId))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to complete personnel work")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }

    suspend fun resolveRequest(requestId: String): Resource<ResolveRequestResponse> {
        checkTokenValid<ResolveRequestResponse>()?.let { return it }
        return try {
            val response = apiInterface.resolveRequest(requestId)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                if (body.success == true) {
                    Resource.Success(body)
                } else {
                    Resource.Error(body.error ?: body.message ?: "Failed to resolve request")
                }
            } else {
                Resource.Error(parseErrorMessage(response))
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error occurred", e)
        }
    }
}
