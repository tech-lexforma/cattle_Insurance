package com.example.cattleinsurance.repository

import android.content.Context
import android.net.Uri

import com.example.cattleinsurance.model.AssignerWorkDetailResponse
import com.example.cattleinsurance.model.AssignerWorkResponse
import com.example.cattleinsurance.model.LoginRequest
import com.example.cattleinsurance.model.LoginResponse
import com.example.cattleinsurance.model.MpcsResponse
import com.example.cattleinsurance.model.OfficeAssistantProfileResponse
import com.example.cattleinsurance.model.ProfilePictureResponse
import com.example.cattleinsurance.model.RegisterRequest
import com.example.cattleinsurance.model.RegisterResponse
import com.example.cattleinsurance.model.StaffLoginRequest
import com.example.cattleinsurance.model.StaffLoginResponse
import com.example.cattleinsurance.model.StaffRegisterRequest
import com.example.cattleinsurance.model.StaffRegisterResponse
import com.example.cattleinsurance.model.VillageResponse
import com.example.cattleinsurance.network.ApiInterface
import com.example.cattleinsurance.network.RetrofitInstance
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response

class MainRepository(
    private val apiInterface: ApiInterface = RetrofitInstance.apiInterface
) {

    suspend fun login(phone: String, pin: String): Response<LoginResponse> {
        return apiInterface.login(LoginRequest(phone = phone, pin = pin))
    }

    suspend fun login(request: LoginRequest): Response<LoginResponse> {
        return apiInterface.login(request)
    }

    suspend fun register(request: RegisterRequest): Response<RegisterResponse> {
        return apiInterface.register(request)
    }

    // Office Assistant APIs
    suspend fun registerOfficeAssistant(request: com.example.cattleinsurance.model.RegisterOfficeAssistantRequest): Response<RegisterResponse> {
        return apiInterface.register(
            RegisterRequest(
                full_name = request.full_name,
                phone = request.phone,
                pin = request.pin,
                role_id = request.role_id,
                role = "OFFICE_ASSISTANT",
                role_name = "OFFICE_ASSISTANT",
                village_id = request.village_id,
                mpcs_id = request.mpcs_id,
                address = request.address,
                consent_given = request.consent_given,
                lang_code = request.lang_code
            )
        )
    }

    suspend fun loginOfficeAssistant(phone: String, pin: String): Response<LoginResponse> {
        return apiInterface.login(LoginRequest(phone = phone, pin = pin, role = "OFFICE_ASSISTANT", role_name = "OFFICE_ASSISTANT"))
    }

    suspend fun loginOfficeAssistant(request: LoginRequest): Response<LoginResponse> {
        return apiInterface.login(request.copy(role = "OFFICE_ASSISTANT", role_name = "OFFICE_ASSISTANT"))
    }

    // Staff Modules (Veterinarian, Extension Agent, Camp Incharge, Senior Officer)
    suspend fun registerVeterinarian(request: StaffRegisterRequest): Response<StaffRegisterResponse> {
        return apiInterface.registerVeterinarian(request)
    }

    suspend fun loginVeterinarian(request: StaffLoginRequest): Response<StaffLoginResponse> {
        return apiInterface.loginVeterinarian(request)
    }

    suspend fun registerExtensionAgent(request: StaffRegisterRequest): Response<StaffRegisterResponse> {
        return apiInterface.registerExtensionAgent(request)
    }

    suspend fun loginExtensionAgent(request: StaffLoginRequest): Response<StaffLoginResponse> {
        return apiInterface.loginExtensionAgent(request)
    }

    suspend fun registerCampIncharge(request: StaffRegisterRequest): Response<StaffRegisterResponse> {
        return apiInterface.registerCampIncharge(request)
    }

    suspend fun loginCampIncharge(request: StaffLoginRequest): Response<StaffLoginResponse> {
        return apiInterface.loginCampIncharge(request)
    }

    suspend fun registerSeniorOfficer(request: StaffRegisterRequest): Response<StaffRegisterResponse> {
        return apiInterface.registerSeniorOfficer(request)
    }

    suspend fun loginSeniorOfficer(request: StaffLoginRequest): Response<StaffLoginResponse> {
        return apiInterface.loginSeniorOfficer(request)
    }

    suspend fun registerOfficeAttender(request: StaffRegisterRequest): Response<StaffRegisterResponse> {
        return apiInterface.registerReporter(request)
    }

    suspend fun loginOfficeAttender(request: StaffLoginRequest): Response<StaffLoginResponse> {
        return apiInterface.loginReporter(request)
    }

    suspend fun getAssignerWorks(userCode: String, authToken: String? = null): Response<AssignerWorkResponse> {
        val authHeader = if (!authToken.isNullOrBlank()) {
            if (authToken.startsWith("Bearer ")) authToken else "Bearer $authToken"
        } else null
        return apiInterface.getAssignerWorks(userCode, authHeader)
    }

    suspend fun getAssignerWorkDetail(userCode: String, workId: String, authToken: String? = null): Response<AssignerWorkDetailResponse> {
        val authHeader = if (!authToken.isNullOrBlank()) {
            if (authToken.startsWith("Bearer ")) authToken else "Bearer $authToken"
        } else null
        return apiInterface.getAssignerWorkDetail(userCode, workId, authHeader)
    }

    suspend fun getOfficeAssistantProfile(userCode: String, authToken: String? = null): Response<OfficeAssistantProfileResponse> {
        val authHeader = if (!authToken.isNullOrBlank()) {
            if (authToken.startsWith("Bearer ")) authToken else "Bearer $authToken"
        } else null
        return apiInterface.getOfficeAssistantProfile(userCode, authHeader)
    }

    suspend fun getVillages(): Response<VillageResponse> {
        return apiInterface.getVillages()
    }

    suspend fun getMpcs(villageId: Long? = null): Response<MpcsResponse> {
        return apiInterface.getMpcs(villageId)
    }

    suspend fun uploadProfilePicture(
        userId: String,
        profilePicture: MultipartBody.Part
    ): Response<ProfilePictureResponse> {
        val userIdBody = userId.toRequestBody("text/plain".toMediaType())
        return apiInterface.uploadProfilePicture(userIdBody, profilePicture)
    }

    suspend fun uploadProfilePicture(
        userId: RequestBody,
        profilePicture: MultipartBody.Part
    ): Response<ProfilePictureResponse> {
        return apiInterface.uploadProfilePicture(userId, profilePicture)
    }

    suspend fun getProfile(farmerCode: String): Response<com.example.cattleinsurance.model.ProfileResponse> {
        return apiInterface.getProfile(farmerCode)
    }

    suspend fun getFarmerDashboard(farmerCode: String): Response<com.example.cattleinsurance.model.FarmerDashboardResponse> {
        return apiInterface.getFarmerDashboard(farmerCode)
    }

    suspend fun getFarmerAnimals(farmerCode: String): Response<com.example.cattleinsurance.model.FarmerAnimalsResponse> {
        return apiInterface.getFarmerAnimals(farmerCode)
    }

    suspend fun getFarmerRequests(farmerCode: String): Response<com.example.cattleinsurance.model.FarmerRequestsResponse> {
        return apiInterface.getFarmerRequests(farmerCode)
    }

    suspend fun getFarmerClaims(farmerCode: String): Response<com.example.cattleinsurance.model.ClaimsResponse> {
        return apiInterface.getFarmerClaims(farmerCode)
    }

    suspend fun getAnimalDetails(farmerCode: String, animalId: String): Response<com.example.cattleinsurance.model.AnimalDetailResponse> {
        return apiInterface.getAnimalDetails(farmerCode, animalId)
    }

    suspend fun getRequestDetail(farmerCode: String, requestId: String): Response<com.example.cattleinsurance.model.RequestDetailResponse> {
        return apiInterface.getRequestDetail(farmerCode, requestId)
    }

    suspend fun cancelFarmerRequest(farmerCode: String, requestId: String): Response<com.example.cattleinsurance.model.CancelRequestResponse> {
        return apiInterface.cancelFarmerRequest(farmerCode, requestId)
    }

    private fun compressImageUri(context: Context, uri: Uri): ByteArray? {
        return try {
            val contentResolver = context.contentResolver
            val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it, null, options)
            }
            val width = options.outWidth
            val height = options.outHeight
            var sampleSize = 1
            while (width / sampleSize > 1280 || height / sampleSize > 1280) {
                sampleSize *= 2
            }
            val decodeOptions = android.graphics.BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it, null, decodeOptions)
            } ?: return null

            val baos = java.io.ByteArrayOutputStream()
            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, baos)
            bitmap.recycle()
            baos.toByteArray()
        } catch (_: Exception) {
            try {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun getRequestTypes(): Response<com.example.cattleinsurance.model.RequestTypesResponse> {
        return apiInterface.getRequestTypes()
    }

    suspend fun submitFarmerRequest(
        farmerCode: String,
        requestType: String,
        description: String,
        animalId: String? = null,
        photoUris: List<String> = emptyList(),
        transferFarmerName: String? = null,
        transferFarmerCode: String? = null,
        context: Context? = null
    ): Response<com.example.cattleinsurance.model.SubmitRequestResponse> {
        val mediaType = "text/plain".toMediaType()
        val partsMap = mutableMapOf<String, RequestBody>()
        partsMap["request_type"] = requestType.toRequestBody(mediaType)
        partsMap["description"] = description.toRequestBody(mediaType)

        if (!animalId.isNullOrBlank()) {
            partsMap["animal_id"] = animalId.toRequestBody(mediaType)
        }

        if (!transferFarmerName.isNullOrBlank()) {
            partsMap["transfer_farmer_name"] = transferFarmerName.toRequestBody(mediaType)
        }

        if (!transferFarmerCode.isNullOrBlank()) {
            partsMap["transfer_farmer_code"] = transferFarmerCode.toRequestBody(mediaType)
            partsMap["transfer_farmer_id"] = transferFarmerCode.toRequestBody(mediaType)
        }

        val photoParts = mutableListOf<MultipartBody.Part>()
        if (context != null && photoUris.isNotEmpty()) {
            photoUris.forEachIndexed { index, uriStr ->
                try {
                    val uri = Uri.parse(uriStr)
                    val bytes = compressImageUri(context, uri)
                    if (bytes != null && bytes.isNotEmpty()) {
                        val requestBody = bytes.toRequestBody("image/jpeg".toMediaType())
                        val fileName = "photo_${System.currentTimeMillis()}_$index.jpg"
                        val part = MultipartBody.Part.createFormData("photos", fileName, requestBody)
                        photoParts.add(part)
                    }
                } catch (e: Exception) {
                    android.util.Log.d("FarmerRequest", "Error reading image URI $uriStr: ${e.message}")
                }
            }
        }

        android.util.Log.d("FarmerRequest", "Number of photos selected: ${photoUris.size}")
        android.util.Log.d("FarmerRequest", "Number of multipart photo parts: ${photoParts.size}")

        val response = apiInterface.submitFarmerRequest(farmerCode, partsMap, photoParts)

        android.util.Log.d("FarmerRequest", "Submission HTTP status: ${response.code()}")
        val photosCount = response.body()?.data?.photos?.size ?: 0
        android.util.Log.d("FarmerRequest", "Number of photos returned by the API: $photosCount")

        return response
    }
}
