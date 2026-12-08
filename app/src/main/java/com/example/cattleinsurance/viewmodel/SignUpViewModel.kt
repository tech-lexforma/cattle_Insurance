package com.example.cattleinsurance.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.model.MpcsModel
import com.example.cattleinsurance.model.RegisterRequest
import com.example.cattleinsurance.model.RegisterResponse
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.StaffRegisterRequest
import com.example.cattleinsurance.model.StaffRegisterResponse
import com.example.cattleinsurance.model.VillageModel
import com.example.cattleinsurance.repository.MainRepository
import com.example.cattleinsurance.utils.RoleConstants
import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

class SignUpViewModel(
    private val repository: MainRepository = MainRepository()
) : ViewModel() {

    private val _registerResult = MutableLiveData<Resource<RegisterResponse>>()
    val registerResult: LiveData<Resource<RegisterResponse>> get() = _registerResult

    private val _staffRegisterResult = MutableLiveData<Resource<StaffRegisterResponse>>()
    val staffRegisterResult: LiveData<Resource<StaffRegisterResponse>> get() = _staffRegisterResult

    private val _villages = MutableLiveData<List<VillageModel>>()
    val villages: LiveData<List<VillageModel>> get() = _villages

    private val _mpcsList = MutableLiveData<List<MpcsModel>>()
    val mpcsList: LiveData<List<MpcsModel>> get() = _mpcsList

    // Pre-populated schema dataset matching exact primary keys from Supabase database
    private val defaultVillages = listOf(
        VillageModel(id = 1L, name = "ANEKAL", district = "BANGALORE RURAL"),
        VillageModel(id = 2L, name = "BANGALORECITY", district = "BANGALORE URBAN"),
        VillageModel(id = 3L, name = "BENGALURU", district = "BANGALORE URBAN"),
        VillageModel(id = 4L, name = "MANDYA", district = "MANDYA")
    )

    private val defaultMpcsList = listOf(
        // ANEKAL (village_id = 1) - Real Supabase IDs 6 to 13
        MpcsModel(id = 6L, name = "A MEDIHELLI M P C S", village_id = 1L),
        MpcsModel(id = 7L, name = "ADIGARAHALLI M P C S", village_id = 1L),
        MpcsModel(id = 8L, name = "ADIGONDANAHALLI M P C S", village_id = 1L),
        MpcsModel(id = 9L, name = "ADUUR M P C S", village_id = 1L),
        MpcsModel(id = 10L, name = "AHYANABOGANALLI M P C S", village_id = 1L),
        MpcsModel(id = 11L, name = "ALLI BOMMANAHALLI M P C S", village_id = 1L),
        MpcsModel(id = 12L, name = "ANEKAL KASABA VSSN", village_id = 1L),
        MpcsModel(id = 13L, name = "ANEKAL SRI BANSHAKARI HANDLOOMS WEAVERS CO-OP-SO", village_id = 1L),

        // BANGALORECITY (village_id = 2) - Real Supabase IDs 1 to 5
        MpcsModel(id = 1L, name = "ANNAMMMADEVI CREDIT CO-OP-SO", village_id = 2L),
        MpcsModel(id = 2L, name = "ANNAPOORNA MAHILA CREDIT CO-OP-SO", village_id = 2L),
        MpcsModel(id = 3L, name = "ANNAPOORNESHWARI H B C S", village_id = 2L),
        MpcsModel(id = 4L, name = "ANNAPOORNESHWARI H B C S (VIJAYANAGARA)", village_id = 2L),
        MpcsModel(id = 5L, name = "ANNAPURNA CONSUMERS CO-OP-SO", village_id = 2L),

        // BENGALURU (village_id = 3)
        MpcsModel(id = 14L, name = "BENGALURU DAIRY MILK PRODUCERS CO-OP UNION LTD", village_id = 3L),
        MpcsModel(id = 15L, name = "BENGALURU URBAN MPCS", village_id = 3L),
        MpcsModel(id = 16L, name = "BENGALURU NORTH MPCS", village_id = 3L),
        MpcsModel(id = 17L, name = "BENGALURU SOUTH MPCS", village_id = 3L),
        MpcsModel(id = 18L, name = "YELAHANKA MPCS", village_id = 3L),

        // MANDYA (village_id = 4)
        MpcsModel(id = 19L, name = "MANDYA DAIRY CO-OP UNION LTD", village_id = 4L),
        MpcsModel(id = 20L, name = "HULIKERE MPCS", village_id = 4L),
        MpcsModel(id = 21L, name = "KEREGODU MPCS", village_id = 4L),
        MpcsModel(id = 22L, name = "BASARALU MPCS", village_id = 4L)
    )

    init {
        _villages.value = defaultVillages
        _mpcsList.value = defaultMpcsList
        fetchVillagesAndMpcs()
    }

    fun fetchVillagesAndMpcs() {
        viewModelScope.launch {
            try {
                val vResp = repository.getVillages()
                if (vResp.isSuccessful && vResp.body()?.villages != null) {
                    val list = vResp.body()!!.villages!!
                    if (list.isNotEmpty()) {
                        _villages.value = list
                    }
                }

                val mResp = repository.getMpcs()
                if (mResp.isSuccessful && mResp.body()?.mpcs != null) {
                    val list = mResp.body()!!.mpcs!!
                    if (list.isNotEmpty()) {
                        _mpcsList.value = list
                    }
                }
            } catch (_: Exception) {
                // Keep pre-populated schema list on exception
            }
        }
    }

    fun registerStaff(
        context: Context,
        request: StaffRegisterRequest,
        roleStr: String,
        bitmap: Bitmap?,
        uri: Uri?
    ) {
        _staffRegisterResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val jsonBody = Gson().toJson(request)
                Log.d("SignUpViewModel", "Registering Staff Role: $roleStr")
                Log.d("SignUpViewModel", "Request Body: $jsonBody")

                val response = when {
                    RoleConstants.isVeterinarian(roleStr) -> repository.registerVeterinarian(request)
                    RoleConstants.isExtendedAgent(roleStr) -> repository.registerExtensionAgent(request)
                    RoleConstants.isCampIncharge(roleStr) -> repository.registerCampIncharge(request)
                    RoleConstants.isSeniorOfficer(roleStr) -> repository.registerSeniorOfficer(request)
                    RoleConstants.isOfficeAttender(roleStr) -> repository.registerOfficeAttender(request)
                    else -> repository.registerVeterinarian(request)
                }

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success == true) {
                        val createdUserUuid = body.user?.id
                        if (!createdUserUuid.isNullOrEmpty()) {
                            val part = when {
                                bitmap != null -> prepareFilePartFromBitmap(context, bitmap)
                                uri != null -> prepareFilePartFromUri(context, uri) ?: prepareDefaultAvatarPart(context)
                                else -> prepareDefaultAvatarPart(context)
                            }
                            try {
                                repository.uploadProfilePicture(createdUserUuid, part)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        _staffRegisterResult.value = Resource.Success(body)
                    } else {
                        val errorMsg = body.error ?: body.message ?: "Registration failed"
                        _staffRegisterResult.value = Resource.Error(errorMsg)
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: when (response.code()) {
                        400 -> "Invalid registration data. Please check form inputs."
                        409 -> "An account with this mobile number already exists."
                        403 -> "Registration restricted or access denied."
                        else -> "Registration failed (${response.code()})"
                    }
                    _staffRegisterResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _staffRegisterResult.value = Resource.Error(
                    e.localizedMessage ?: "Network error. Please check your internet connection.", e
                )
            }
        }
    }

    fun registerWithImage(context: Context, request: RegisterRequest, bitmap: Bitmap?, uri: Uri?, roleStr: String = "FARMER") {
        _registerResult.value = Resource.Loading
        viewModelScope.launch {
            try {
                val isOfficeAssistant = roleStr == "OFFICE_ASSISTANT" || roleStr == "ASSIGNER"
                val response = if (isOfficeAssistant) {
                    val officeReq = com.example.cattleinsurance.model.RegisterOfficeAssistantRequest(
                        full_name = request.full_name,
                        phone = request.phone,
                        pin = request.pin,
                        role_id = 2L,
                        village_id = request.village_id,
                        mpcs_id = request.mpcs_id,
                        address = request.address,
                        consent_given = request.consent_given,
                        lang_code = request.lang_code
                    )

                    val jsonBody = Gson().toJson(officeReq)
                    Log.d("SignUpViewModel", "Registering Office Assistant through the shared registration API")
                    Log.d("SignUpViewModel", "Request Body: $jsonBody")

                    repository.registerOfficeAssistant(officeReq)
                } else {
                    val jsonBody = Gson().toJson(request)
                    Log.d("SignUpViewModel", "POST https://xfhjzhfyucmahbjosqhf.supabase.co/functions/v1/register")
                    Log.d("SignUpViewModel", "Request Body: $jsonBody")

                    repository.register(request)
                }

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success == true) {
                        val createdUserUuid = body.user?.id

                        val part = when {
                            bitmap != null -> prepareFilePartFromBitmap(context, bitmap)
                            uri != null -> prepareFilePartFromUri(context, uri) ?: prepareDefaultAvatarPart(context)
                            else -> prepareDefaultAvatarPart(context)
                        }

                        if (!createdUserUuid.isNullOrEmpty()) {
                            try {
                                repository.uploadProfilePicture(createdUserUuid, part)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }

                        _registerResult.value = Resource.Success(body)
                    } else {
                        val errorMsg = body.error ?: body.message ?: "Registration failed"
                        _registerResult.value = Resource.Error(errorMsg)
                    }
                } else {
                    val errorBodyStr = response.errorBody()?.string()
                    val parsedError = parseErrorResponseBody(errorBodyStr)
                    val errorMessage = parsedError ?: "Registration failed (${response.code()})"
                    _registerResult.value = Resource.Error(errorMessage)
                }
            } catch (e: Exception) {
                _registerResult.value = Resource.Error(e.localizedMessage ?: "Registration failed", e)
            }
        }
    }

    private fun prepareFilePartFromBitmap(context: Context, bitmap: Bitmap): MultipartBody.Part {
        val scaled = scaleBitmap(bitmap, 800)
        val file = File(context.cacheDir, "profile_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
            out.flush()
        }
        val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("profile_picture", file.name, requestFile)
    }

    private fun prepareFilePartFromUri(context: Context, uri: Uri): MultipartBody.Part? {
        val scaled = decodeAndScaleBitmapFromUri(context, uri) ?: return null
        val file = File(context.cacheDir, "profile_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
            out.flush()
        }
        val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("profile_picture", file.name, requestFile)
    }

    private fun prepareDefaultAvatarPart(context: Context): MultipartBody.Part {
        val file = File(context.cacheDir, "default_profile_${System.currentTimeMillis()}.jpg")
        val drawable = ContextCompat.getDrawable(context, R.drawable.ic_avatar_placeholder)
        val bitmap = if (drawable != null) {
            drawableToBitmap(drawable)
        } else {
            createBitmap(120, 120)
        }
        val scaled = scaleBitmap(bitmap, 300)
        FileOutputStream(file).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
            out.flush()
        }
        val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("profile_picture", file.name, requestFile)
    }

    private fun scaleBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }

        val aspectRatio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int

        if (width > height) {
            newWidth = maxDimension
            newHeight = (maxDimension / aspectRatio).toInt()
        } else {
            newHeight = maxDimension
            newWidth = (maxDimension * aspectRatio).toInt()
        }

        return bitmap.scale(newWidth, newHeight)
    }

    private fun decodeAndScaleBitmapFromUri(context: Context, uri: Uri, maxDimension: Int = 800): Bitmap? {
        return try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, options)
            }

            var sampleSize = 1
            while (options.outWidth / sampleSize > maxDimension || options.outHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }

            val scaleOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }

            val scaledBitmap = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, scaleOptions)
            } ?: return null

            scaleBitmap(scaledBitmap, maxDimension)
        } catch (_: Exception) {
            null
        }
    }

    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable) {
            return drawable.bitmap
        }
        val bitmap = createBitmap(
            drawable.intrinsicWidth.coerceAtLeast(1),
            drawable.intrinsicHeight.coerceAtLeast(1)
        )
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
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
        } catch (_: Exception) {
            null
        }
    }
}
