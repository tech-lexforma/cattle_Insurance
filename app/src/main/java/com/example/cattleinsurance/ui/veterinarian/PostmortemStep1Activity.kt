package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.widget.EditText
import android.widget.CheckBox
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.cattleinsurance.R
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.LocationHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class PostmortemStep1Activity : AppCompatActivity() {

    companion object {
        private val ISO_DATE_FORMAT = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.US)
    }

    private lateinit var btnBack: View
    private lateinit var tvFarmerName: TextView
    private lateinit var tvWorkId: TextView
    private lateinit var btnSaveForLater: View
    private lateinit var btnContinueStep2: Button
    private var workId: String = ""
    private val locationPermission = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants[android.Manifest.permission.ACCESS_FINE_LOCATION] == true) captureAndLockLocation() else Toast.makeText(this, "High-accuracy location permission is required to continue.", Toast.LENGTH_LONG).show()
    }
    private val earTagScanner = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val tag = result.data?.getStringExtra("SCANNED_VALUE")?.trim().orEmpty()
        if (result.resultCode == RESULT_OK && tag.isNotBlank()) {
            findViewById<EditText>(R.id.etEarTagNo).setText(tag)
            findViewById<CheckBox>(R.id.cbEarTagMatch).isChecked = true
            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = tvFarmerName.text.toString())
            draft.cattleTag = tag
            draft.earTagManuallyEntered = false
            draft.save(this)
            Toast.makeText(this, "Ear tag scanned: $tag", Toast.LENGTH_SHORT).show()
        }
    }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_postmortem_step1)

        NavigationUtils.applyWindowInsets(this)

        initializeViews()
        setupClickListeners()

        NavigationUtils.setupBottomNavigation(this, BottomTab.ANIMALS)
    }

    private fun initializeViews() {
        btnBack = findViewById(R.id.btnBack)
        tvFarmerName = findViewById(R.id.tvFarmerName)
        tvWorkId = findViewById(R.id.tvWorkId)
        btnSaveForLater = findViewById(R.id.btnSaveForLater)
        btnContinueStep2 = findViewById(R.id.btnContinueStep2)

        val workId = intent.getStringExtra("WORK_ID")
        if (workId.isNullOrBlank()) {
            com.example.cattleinsurance.utils.MissingCaseViewHelper.showMissingCaseError(
                this,
                findViewById(R.id.main),
                "Work ID missing. Please select a valid task from your queue."
            )
            return
        }

        val farmerName = intent.getStringExtra("FARMER_NAME").orEmpty().ifBlank { "Farmer details unavailable" }

        this.workId = workId
        tvWorkId.text = workId
        tvFarmerName.text = farmerName

        val draft = PostmortemDraft.load(this, workId)
        if (draft != null) {
            tvFarmerName.text = draft.farmerName.ifBlank { farmerName }
            findViewById<TextView>(R.id.etRequestedBy)?.text = draft.farmerName
        }
        findViewById<EditText>(R.id.etEarTagNo).apply {
            setText(draft?.cattleTag.orEmpty())
            setOnFocusChangeListener { _, focused -> if (!focused && text.toString().isNotBlank()) saveManualEarTag() }
        }
        findViewById<View>(R.id.ivScanEarTag).setOnClickListener {
            earTagScanner.launch(Intent(this, com.example.cattleinsurance.ui.extendedagent.QrBarcodeScannerActivity::class.java).putExtra("SCANNER_TITLE", "Scan the animal ear tag"))
        }
        val time = findViewById<EditText>(R.id.etPostmortemDateTime)
        if (draft?.examinationAtIso.isNullOrBlank()) {
            val now = Date()
            val created = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            created.examinationAtIso = ISO_DATE_FORMAT.format(now)
            created.deviceTimeZone = TimeZone.getDefault().id
            created.save(this)
            time.setText(com.example.cattleinsurance.utils.DateTimeUtils.formatDateTimeIst(now))
        } else {
            val capturedAt = runCatching { ISO_DATE_FORMAT.parse(draft!!.examinationAtIso) }.getOrNull() ?: Date()
            time.setText(com.example.cattleinsurance.utils.DateTimeUtils.formatDateTimeIst(capturedAt))
        }
        time.isEnabled = false
        if (draft?.examinationLocationLocked == true) {
            renderGpsLocation(draft)
        } else {
            findViewById<TextView>(R.id.tvExamLocationAddress).text = "Acquiring GPS location…"
            findViewById<TextView>(R.id.tvExamGpsCoordinates).text = "GPS unavailable"
            captureAndLockLocation()
        }
        bindLivePostmortemHeader(workId)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvEditExamLocation).setOnClickListener { editReadableLocation() }

        btnSaveForLater.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val reqBy = findViewById<TextView>(R.id.etRequestedBy)?.text?.toString() ?: farmerName

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 1
            draft.farmerName = reqBy
            draft.save(this)

            Toast.makeText(this, "Postmortem draft saved for $workId (Step 1) ✓", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnContinueStep2.setOnClickListener {
            val workId = tvWorkId.text.toString()
            val farmerName = tvFarmerName.text.toString()
            val reqBy = findViewById<TextView>(R.id.etRequestedBy)?.text?.toString() ?: farmerName

            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = farmerName)
            draft.currentStep = 2
            draft.farmerName = reqBy
            draft.save(this)

            val intent = Intent(this, PostmortemStep2Activity::class.java).apply {
                putExtra("WORK_ID", workId)
                putExtra("FARMER_NAME", farmerName)
            }
            startActivity(intent)
        }
    }

    private fun captureAndLockLocation() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            locationPermission.launch(arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION, android.Manifest.permission.ACCESS_COARSE_LOCATION))
            return
        }
        LocationHelper.captureCurrentLocation(this, { lat, lng, accuracy ->
            if (accuracy > 50f) {
                Toast.makeText(this, "Improving GPS accuracy… current accuracy ${accuracy.toInt()} m", Toast.LENGTH_LONG).show()
                return@captureCurrentLocation
            }
            val address = try { Geocoder(this, Locale.getDefault()).getFromLocation(lat, lng, 1)?.firstOrNull()?.getAddressLine(0) } catch (_: Exception) { null }
            val text = address ?: String.format(Locale.US, "%.6f, %.6f", lat, lng)
            val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = tvFarmerName.text.toString())
            draft.placeOfDeath = text; draft.examinationLatitude = lat; draft.examinationLongitude = lng; draft.examinationAccuracyMetres = accuracy; draft.examinationLocationLocked = true; draft.save(this)
            renderGpsLocation(draft)
        }, { message -> Toast.makeText(this, "$message. Enable GPS to continue.", Toast.LENGTH_LONG).show() })
    }

    private fun renderGpsLocation(draft: PostmortemDraft) {
        findViewById<TextView>(R.id.tvExamLocationAddress).text = draft.placeOfDeath.ifBlank { "GPS location captured" }
        val gpsText = if (draft.examinationLatitude != null && draft.examinationLongitude != null) {
            "GPS: %.6f, %.6f • ±%d m".format(Locale.US, draft.examinationLatitude, draft.examinationLongitude, draft.examinationAccuracyMetres?.toInt() ?: 0)
        } else "GPS location unavailable"
        findViewById<TextView>(R.id.tvExamGpsCoordinates).text = gpsText
    }

    private fun editReadableLocation() {
        val draft = PostmortemDraft.load(this, workId) ?: return
        val input = EditText(this).apply { setText(draft.placeOfDeath); setSelection(text.length) }
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Correct examination location")
            .setMessage("The GPS coordinates and accuracy remain locked. Update only the readable address.")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                input.text.toString().trim().takeIf { it.isNotBlank() }?.let {
                    draft.placeOfDeath = it
                    draft.save(this)
                    renderGpsLocation(draft)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun saveManualEarTag() {
        val tag = findViewById<EditText>(R.id.etEarTagNo).text.toString().trim()
        if (tag.isBlank()) return
        val draft = PostmortemDraft.load(this, workId) ?: PostmortemDraft(workId = workId, farmerName = tvFarmerName.text.toString())
        draft.cattleTag = tag
        draft.earTagManuallyEntered = true
        draft.save(this)
    }
}
