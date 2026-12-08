package com.example.cattleinsurance.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.repository.MainRepository
import com.example.cattleinsurance.repository.SessionRepository
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.ui.farmer.MyDetailsActivity
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.bumptech.glide.Glide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream

class ProfileActivity : AppCompatActivity() {

    private lateinit var profilePic: RelativeLayout
    private lateinit var ivProfileAvatar: ImageView

    private lateinit var optionLanguage: LinearLayout
    private lateinit var optionMyDetails: LinearLayout
    private lateinit var optionNotifications: LinearLayout
    private lateinit var optionAboutApp: LinearLayout
    private lateinit var optionLogout: LinearLayout

    private val repository = MainRepository()

    private val pickGalleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            ivProfileAvatar.setImageURI(uri)
            ivProfileAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
            uploadPhoto(null, uri)
        }
    }

    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        if (bitmap != null) {
            ivProfileAvatar.setImageBitmap(bitmap)
            ivProfileAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
            uploadPhoto(bitmap, null)
        }
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            takePictureLauncher.launch(null)
        } else {
            Toast.makeText(this, "Camera permission is required to capture photo", Toast.LENGTH_SHORT).show()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupClickListeners()
        NavigationUtils.setupBottomNavigation(this, BottomTab.PROFILE)
    }

    override fun onResume() {
        super.onResume()
        updateLanguageSubtitle()
        refreshProfilePicture()
    }

    private fun refreshProfilePicture() {
        lifecycleScope.launch {
            when (val result = SessionRepository().bootstrap()) {
                is Resource.Success -> {
                    SessionManager(this@ProfileActivity).saveBootstrap(result.data)
                    setupProfileData()
                }
                else -> Unit // A previously saved image remains available offline.
            }
        }
    }

    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileRole: TextView
    private lateinit var tvProfilePhone: TextView
    private lateinit var tvFarmerId: TextView
    private lateinit var tvLanguageSubtitle: TextView

    private fun initializeViews() {
        profilePic = findViewById(R.id.profilePic)
        ivProfileAvatar = findViewById(R.id.ivProfileAvatar)

        tvProfileName = findViewById(R.id.tvProfileName)
        tvProfileRole = findViewById(R.id.tvProfileRole)
        tvProfilePhone = findViewById(R.id.tvProfilePhone)
        tvFarmerId = findViewById(R.id.tvFarmerId)
        tvLanguageSubtitle = findViewById(R.id.tvLanguageSubtitle)

        optionLanguage = findViewById(R.id.optionLanguage)
        optionMyDetails = findViewById(R.id.optionMyDetails)
        optionNotifications = findViewById(R.id.optionNotifications)
        optionAboutApp = findViewById(R.id.optionAboutApp)
        optionLogout = findViewById(R.id.optionLogout)

        setupProfileData()
        updateLanguageSubtitle()
    }

    private fun updateLanguageSubtitle() {
        val currentLang = LocaleHelper.getLanguage(this)
        tvLanguageSubtitle.text = when (currentLang) {
            "kn" -> getString(R.string.kannada)
            "hi" -> getString(R.string.hindi)
            else -> getString(R.string.english)
        }
    }

    private fun setupProfileData() {
        val sessionManager = SessionManager(this)
        val role = sessionManager.getSelectedRole()
        val userPhone = sessionManager.getUserPhone() ?: ""
        val userCode = sessionManager.getFarmerId() ?: sessionManager.getUserId() ?: ""
        val savedName = sessionManager.getFullName()
        val villageName = sessionManager.getVillageName()
        val mpcsName = sessionManager.getMpcsName()
        val vetType = sessionManager.getVetType()

        sessionManager.getProfilePicture()?.takeIf { it.isNotBlank() }?.let { url ->
            Glide.with(this).load(url).placeholder(R.drawable.ic_role_farmer).error(R.drawable.ic_role_farmer).centerCrop().into(ivProfileAvatar)
        }

        tvProfileName.text = if (!savedName.isNullOrBlank()) savedName else "User"

        if (userPhone.isNotBlank()) {
            tvProfilePhone.text = if (userPhone.startsWith("+91")) userPhone else "+91 $userPhone"
            tvProfilePhone.visibility = View.VISIBLE
        } else {
            tvProfilePhone.visibility = View.GONE
        }

        if (userCode.isNotBlank()) {
            tvFarmerId.text = "User ID: $userCode"
            tvFarmerId.visibility = View.VISIBLE
        } else {
            tvFarmerId.visibility = View.GONE
        }

        val isSeniorOfficer = com.example.cattleinsurance.utils.RoleConstants.isSeniorOfficer(role)

        val roleDisplayName = when {
            isSeniorOfficer -> "Senior Officer"
            com.example.cattleinsurance.utils.RoleConstants.isVeterinarian(role) -> {
                if (vetType.equals("permanent", true)) "Permanent Vet" else "Veterinarian"
            }
            com.example.cattleinsurance.utils.RoleConstants.isExtendedAgent(role) -> "Extension Agent"
            com.example.cattleinsurance.utils.RoleConstants.isCampIncharge(role) -> "Camp Incharge"
            com.example.cattleinsurance.utils.RoleConstants.isAssigner(role) -> "Assigner"
            com.example.cattleinsurance.utils.RoleConstants.isOfficeAttender(role) -> "Office Attender"
            else -> "Farmer"
        }

        if (isSeniorOfficer) {
            // Senior Officer: Role + Village ONLY (NO MPCS)
            val parts = listOfNotNull(roleDisplayName, villageName).filter { it.isNotBlank() }
            tvProfileRole.text = parts.joinToString(" • ")
        } else {
            // All other roles: Role + Village + MPCS (if available)
            val parts = listOfNotNull(roleDisplayName, villageName, mpcsName).filter { it.isNotBlank() }
            tvProfileRole.text = parts.joinToString(" • ")
        }

        if (com.example.cattleinsurance.utils.RoleConstants.isAssigner(role) && userCode.isNotBlank()) {
            fetchOfficeAssistantProfile(userCode)
        }
    }

    private fun fetchOfficeAssistantProfile(userCode: String) {
        val sessionManager = SessionManager(this)
        val authToken = sessionManager.getAccessToken()
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = repository.getOfficeAssistantProfile(userCode, authToken)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val profile = response.body()?.data
                        if (profile != null) {
                            if (!profile.fullName.isNullOrEmpty()) tvProfileName.text = profile.fullName
                            val village = profile.zone ?: sessionManager.getVillageName()
                            val mpcs = profile.mpcsName ?: sessionManager.getMpcsName()
                            val parts = listOfNotNull("Assigner", village, mpcs).filter { it.isNotBlank() }
                            tvProfileRole.text = parts.joinToString(" • ")
                            if (!profile.phone.isNullOrEmpty()) {
                                val p = profile.phone
                                tvProfilePhone.text = if (p.startsWith("+91")) p else "+91 $p"
                                tvProfilePhone.visibility = View.VISIBLE
                            }
                            if (!profile.userCode.isNullOrEmpty()) {
                                tvFarmerId.text = "User ID: ${profile.userCode}"
                                tvFarmerId.visibility = View.VISIBLE
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Keep local session fallback
            }
        }
    }

    private fun setupClickListeners() {
        val openImageSourceListener = View.OnClickListener { showImageSourceDialog() }
        profilePic.setOnClickListener(openImageSourceListener)
        ivProfileAvatar.setOnClickListener(openImageSourceListener)

        optionLanguage.setOnClickListener {
            val intent = Intent(this, ProfileLanguageActivity::class.java).apply {
                putExtra("FROM_SETTINGS", true)
            }
            startActivity(intent)
        }

        optionMyDetails.setOnClickListener {
            startActivity(Intent(this, MyDetailsActivity::class.java))
        }

        optionNotifications.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

        optionAboutApp.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("About App")
                .setMessage("Cattle Insurance App v1.0.0\nEmpowering Farmers with Seamless Digital Cattle Insurance.")
                .setPositiveButton("OK", null)
                .show()
        }

        optionLogout.setOnClickListener {
            SessionManager(this).logout()
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            val intent = Intent(this, RoleSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun showImageSourceDialog() {
        val options = arrayOf("Choose from Gallery", "Capture Photo")
        AlertDialog.Builder(this)
            .setTitle("Select Profile Picture")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openGallery()
                    1 -> openCamera()
                }
            }
            .show()
    }

    private fun openGallery() {
        pickGalleryLauncher.launch("image/*")
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            takePictureLauncher.launch(null)
        } else {
            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun uploadPhoto(bitmap: Bitmap?, uri: Uri?) {
        val userUuid = SessionManager(this).getUserId()
        if (userUuid.isNullOrBlank()) {
            Toast.makeText(this, "Your session is missing profile information. Please sign in again.", Toast.LENGTH_LONG).show()
            return
        }

        val part = when {
            bitmap != null -> prepareFilePartFromBitmap(bitmap)
            uri != null -> prepareFilePartFromUri(uri)
            else -> null
        }

        if (part == null) {
            Toast.makeText(this, "File size exceeds 5MB limit", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val response = repository.uploadProfilePicture(userUuid, part)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val body = response.body()
                        val storedUrl = body?.profilePictureUrl
                            ?: body?.user?.profilePictureUrl
                            ?: body?.publicUrl
                            ?: body?.user?.profilePicture
                        SessionManager(this@ProfileActivity).saveProfilePicture(storedUrl)
                        if (!storedUrl.isNullOrBlank()) {
                            Glide.with(this@ProfileActivity).load(storedUrl).placeholder(R.drawable.ic_role_farmer).error(R.drawable.ic_role_farmer).centerCrop().into(ivProfileAvatar)
                        }
                        // Persist the server-authoritative signed URL straight
                        // away. This is the same URL that dashboard headers
                        // consume after a process restart or a later login.
                        lifecycleScope.launch {
                            when (val bootstrap = SessionRepository().bootstrap()) {
                                is Resource.Success -> {
                                    SessionManager(this@ProfileActivity).saveBootstrap(bootstrap.data)
                                    setupProfileData()
                                }
                                else -> Unit // Keep the just-uploaded preview if offline.
                            }
                        }
                        Toast.makeText(this@ProfileActivity, "Profile picture updated successfully", Toast.LENGTH_SHORT).show()
                    } else {
                        val errorMsg = response.body()?.error ?: "Upload failed (${response.code()})"
                        Toast.makeText(this@ProfileActivity, errorMsg, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@ProfileActivity, e.localizedMessage ?: "Error uploading photo", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun prepareFilePartFromBitmap(bitmap: Bitmap): MultipartBody.Part {
        val scaled = scaleBitmap(bitmap, 800)
        val file = File(cacheDir, "profile_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
            out.flush()
        }
        val requestFile = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        return MultipartBody.Part.createFormData("profile_picture", file.name, requestFile)
    }

    private fun prepareFilePartFromUri(uri: Uri): MultipartBody.Part? {
        val scaled = decodeAndScaleBitmapFromUri(uri, 800) ?: return null
        val file = File(cacheDir, "profile_${System.currentTimeMillis()}.jpg")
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

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    private fun decodeAndScaleBitmapFromUri(uri: Uri, maxDimension: Int): Bitmap? {
        return try {
            val options = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it, null, options)
            }

            var sampleSize = 1
            while (options.outWidth / sampleSize > maxDimension || options.outHeight / sampleSize > maxDimension) {
                sampleSize *= 2
            }

            val scaleOptions = android.graphics.BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }

            val scaledBitmap = contentResolver.openInputStream(uri)?.use {
                android.graphics.BitmapFactory.decodeStream(it, null, scaleOptions)
            } ?: return null

            scaleBitmap(scaledBitmap, maxDimension)
        } catch (e: Exception) {
            null
        }
    }
}
