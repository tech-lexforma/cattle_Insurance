package com.example.cattleinsurance.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.model.LoginRequest
import com.example.cattleinsurance.model.LoginResponse
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.StaffLoginRequest
import com.example.cattleinsurance.model.StaffLoginResponse
import com.example.cattleinsurance.repository.MainRepository
import com.example.cattleinsurance.utils.RoleConstants
import com.google.gson.JsonParser
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: MainRepository = MainRepository()
) : ViewModel() {

    private val _loginResult = MutableLiveData<Resource<LoginResponse>>()
    val loginResult: LiveData<Resource<LoginResponse>> get() = _loginResult

    private val _staffLoginResult = MutableLiveData<Resource<StaffLoginResponse>>()
    val staffLoginResult: LiveData<Resource<StaffLoginResponse>> get() = _staffLoginResult

    fun loginStaff(phone: String, pin: String, roleStr: String) {
        _staffLoginResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val req = StaffLoginRequest(phone = phone, pin = pin)
                Log.d("LoginViewModel", "Logging in staff: $roleStr, phone: $phone")

                val response = when {
                    RoleConstants.isVeterinarian(roleStr) -> repository.loginVeterinarian(req)
                    RoleConstants.isExtendedAgent(roleStr) -> repository.loginExtensionAgent(req)
                    RoleConstants.isCampIncharge(roleStr) -> repository.loginCampIncharge(req)
                    RoleConstants.isSeniorOfficer(roleStr) -> repository.loginSeniorOfficer(req)
                    RoleConstants.isOfficeAttender(roleStr) -> repository.loginOfficeAttender(req)
                    else -> repository.loginVeterinarian(req)
                }

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val user = body.user

                    if (body.success == true && user != null) {
                        // Check active status
                        if (user.isActive == false) {
                            _staffLoginResult.value = Resource.Error("Your account is pending approval or inactive. Please contact your administrator.")
                            return@launch
                        }

                        // Check token
                        if (body.accessToken.isNullOrBlank()) {
                            _staffLoginResult.value = Resource.Error("Authentication failed: Missing access token.")
                            return@launch
                        }

                        // Check role ID match if present
                        val expectedRoleId = RoleConstants.getExpectedRoleId(roleStr)
                        if (expectedRoleId != null && user.roleId != null && user.roleId != expectedRoleId) {
                            _staffLoginResult.value = Resource.Error("Role mismatch. Selected module does not match account role.")
                            return@launch
                        }

                        _staffLoginResult.value = Resource.Success(body)
                    } else {
                        val errorMsg = body.error ?: body.message ?: "Login failed"
                        _staffLoginResult.value = Resource.Error(errorMsg)
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: when (response.code()) {
                        401 -> "Invalid mobile number or PIN."
                        403 -> "Your account is pending approval or inactive. Please contact your administrator."
                        400 -> "Invalid login request."
                        429 -> "Too many login attempts. Please try again later."
                        else -> "Login failed (${response.code()})"
                    }
                    _staffLoginResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _staffLoginResult.value = Resource.Error(
                    e.localizedMessage ?: "Network error. Please check your internet connection.", e
                )
            }
        }
    }

    fun login(phone: String, pin: String, roleStr: String = "FARMER") {
        _loginResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val roleNameForReq = when {
                    RoleConstants.isAssigner(roleStr) -> "OFFICE_ASSISTANT"
                    RoleConstants.isOfficeAttender(roleStr) -> "OFFICE_ATTENDER"
                    else -> "FARMER"
                }
                val loginReq = LoginRequest(
                    phone = phone,
                    pin = pin,
                    role = roleNameForReq,
                    role_name = roleNameForReq
                )

                // The shared login endpoint issues the signed JWT accepted by workflow
                // APIs.  The legacy Office Assistant endpoint returns an opaque session
                // token, which cannot authenticate queue/action calls.
                val response = repository.login(loginReq)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success == true) {
                        val expectedRoleId = RoleConstants.getExpectedRoleId(roleStr)
                        val actualRoleId = body.user?.roleId ?: body.data?.user?.roleId
                        if (expectedRoleId != null && actualRoleId != null && actualRoleId != expectedRoleId) {
                            _loginResult.value = Resource.Error(
                                "This mobile number is registered for a different role. Select the correct role to sign in."
                            )
                        } else {
                            _loginResult.value = Resource.Success(body)
                        }
                    } else {
                        val errorMessage = body.error ?: body.message ?: "Login failed"
                        _loginResult.value = Resource.Error(errorMessage)
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Login failed (${response.code()})"
                    _loginResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _loginResult.value = Resource.Error(e.localizedMessage ?: "Network error occurred", e)
            }
        }
    }

    private fun parseErrorResponseBody(errorBodyString: String?): String? {
        if (errorBodyString.isNullOrEmpty()) return null
        return try {
            val jsonObject = JsonParser.parseString(errorBodyString).asJsonObject
            if (jsonObject.has("error") && !jsonObject.get("error").isJsonNull) {
                jsonObject.get("error").asString
            } else if (jsonObject.has("message") && !jsonObject.get("message").isJsonNull) {
                jsonObject.get("message").asString
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
}
