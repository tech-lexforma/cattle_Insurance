package com.example.cattleinsurance.ui.seniorofficer

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.cattleinsurance.R
import com.example.cattleinsurance.databinding.ActivitySeniorOfficerDashboardBinding
import com.example.cattleinsurance.model.DiseaseHotspotPoint
import com.example.cattleinsurance.model.DiseaseHeatmapData
import com.example.cattleinsurance.model.UiState
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.MpcsModel
import com.example.cattleinsurance.repository.MainRepository
import com.example.cattleinsurance.repository.SessionRepository
import com.example.cattleinsurance.ui.seniorofficer.map.DiseaseClusterItem
import com.example.cattleinsurance.utils.BottomTab
import com.example.cattleinsurance.utils.LocaleHelper
import com.example.cattleinsurance.utils.NavigationUtils
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.viewmodel.SeniorOfficerViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.TileOverlay
import com.google.android.gms.maps.model.TileOverlayOptions
import com.google.maps.android.clustering.ClusterManager
import com.google.maps.android.heatmaps.Gradient
import com.google.maps.android.heatmaps.HeatmapTileProvider
import com.google.maps.android.heatmaps.WeightedLatLng
import com.bumptech.glide.Glide
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

class SeniorOfficerDashboardActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivitySeniorOfficerDashboardBinding
    private val viewModel: SeniorOfficerViewModel by viewModels()

    private var googleMap: GoogleMap? = null
    private var clusterManager: ClusterManager<DiseaseClusterItem>? = null
    private var currentTileOverlay: TileOverlay? = null
    private var currentHeatmapData: DiseaseHeatmapData? = null
    private var isMapReady = false
    private var heatmapRefreshJob: Job? = null
    private var availableMpcs: List<MpcsModel> = emptyList()

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.applyLanguageContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        binding = ActivitySeniorOfficerDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        NavigationUtils.applyWindowInsets(this)
        NavigationUtils.setupBottomNavigation(this, BottomTab.HOME)

        val sessionManager = SessionManager(this)
        val name = sessionManager.getFullName()?.ifEmpty { "Kavitha" } ?: "Kavitha"
        binding.tvOfficerName.text = name
        binding.tvOfficerRole.text = "Senior Officer"
        bindProfilePicture()

        initializeMapView(savedInstanceState)

        setupClickListeners()
        observeViewModel()
        loadMpcsScope()
        loadLiveHeatmap()
    }

    private fun initializeMapView(savedInstanceState: Bundle?) {
        try {
            binding.layoutMapLoading.visibility = View.VISIBLE
            binding.layoutMapError.visibility = View.GONE
            binding.mapView.onCreate(savedInstanceState)
            binding.mapView.getMapAsync(this)
        } catch (e: Exception) {
            e.printStackTrace()
            showMapErrorOverlay("Google Maps Initialization Error", e.message ?: "Unable to load Google Maps SDK.")
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        isMapReady = true
        binding.layoutMapLoading.visibility = View.GONE

        // Map settings
        map.uiSettings.isZoomControlsEnabled = true
        map.uiSettings.isZoomGesturesEnabled = true
        map.uiSettings.isScrollGesturesEnabled = true
        map.uiSettings.isCompassEnabled = true

        clusterManager = ClusterManager(this, map)
        map.setOnCameraIdleListener(clusterManager)
        map.setOnMarkerClickListener(clusterManager)

        clusterManager?.setOnClusterItemClickListener { _ ->
            val intent = Intent(this, SeniorOfficerAreaDiseaseDetailsActivity::class.java)
            startActivity(intent)
            true
        }

        currentHeatmapData?.let {
            renderHeatmapAndHotspots(it)
        }
    }

    private fun renderHeatmapAndHotspots(data: DiseaseHeatmapData) {
        val map = googleMap ?: return
        if (!isMapReady) return

        binding.layoutMapLoading.visibility = View.GONE
        binding.layoutMapError.visibility = View.GONE

        // 1. Clear previous tile overlays & cluster markers
        currentTileOverlay?.remove()
        currentTileOverlay = null
        map.clear()
        clusterManager?.clearItems()

        val hotspots = data.hotspots
        if (hotspots.isEmpty()) {
            Toast.makeText(this, "No disease cases found for selected filter", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // 2. Build WeightedLatLng list for HeatmapTileProvider
            val weightedPoints = hotspots.map { h ->
                WeightedLatLng(LatLng(h.latitude, h.longitude), h.caseCount.toDouble())
            }

            // 3. Configure Gradient: Green (Low) -> Yellow (Moderate) -> Red (High)
            val gradientColors = intArrayOf(
                Color.rgb(102, 225, 0),  // Low density (Green)
                Color.rgb(255, 255, 0),  // Moderate density (Yellow)
                Color.rgb(255, 0, 0)     // High density (Red)
            )
            val startPoints = floatArrayOf(0.2f, 0.5f, 0.9f)
            val gradient = Gradient(gradientColors, startPoints)

            // 4. Build HeatmapTileProvider with radius 40 and opacity 0.75
            val heatmapProvider = HeatmapTileProvider.Builder()
                .weightedData(weightedPoints)
                .gradient(gradient)
                .radius(40)
                .opacity(0.75)
                .build()

            currentTileOverlay = map.addTileOverlay(TileOverlayOptions().tileProvider(heatmapProvider))

            // 5. Add Cluster Items for pin interaction
            val clusterItems = hotspots.map { h ->
                DiseaseClusterItem(
                    latLng = LatLng(h.latitude, h.longitude),
                    itemTitle = h.villageName,
                    itemSnippet = "${h.affectedFarmersCount} affected farmers • ${h.caseCount} cases",
                    severity = h.severity
                )
            }
            clusterManager?.addItems(clusterItems)
            clusterManager?.cluster()

            // 6. Camera positioning to fit all hotspot bounds
            val boundsBuilder = LatLngBounds.Builder()
            hotspots.forEach { boundsBuilder.include(LatLng(it.latitude, it.longitude)) }
            val bounds = boundsBuilder.build()
            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 80))

        } catch (e: Exception) {
            e.printStackTrace()
            showMapErrorOverlay("Heatmap Generation Failed", e.message ?: "Check Google Maps API key configuration.")
        }
    }

    private fun showMapErrorOverlay(title: String, desc: String) {
        binding.layoutMapLoading.visibility = View.GONE
        binding.layoutMapError.visibility = View.VISIBLE
        binding.tvMapErrorTitle.text = title
        binding.tvMapErrorDesc.text = desc
    }

    private fun setupClickListeners() {
        binding.cardSelectDisease.setOnClickListener { view ->
            showDiseaseSelectionMenu(view)
        }

        binding.btnRetryMap.setOnClickListener {
            if (!isNetworkAvailable()) {
                Toast.makeText(this, "No internet connection available.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            initializeMapView(null)
        }

        binding.cardSelectCamp.setOnClickListener { view ->
            showMpcsSelectionMenu(view)
        }

        binding.cardPendingDecision.setOnClickListener {
            val intent = Intent(this, SeniorOfficerTasksActivity::class.java).apply {
                putExtra("FILTER", "Assigned")
            }
            startActivity(intent)
        }

        binding.cardTotalCases.setOnClickListener {
            startActivity(Intent(this, SeniorOfficerTasksActivity::class.java).apply { putExtra("FILTER", "All") })
        }

        binding.cardInProgress.setOnClickListener {
            val intent = Intent(this, SeniorOfficerTasksActivity::class.java).apply {
                putExtra("FILTER", "In progress")
            }
            startActivity(intent)
        }

        binding.cardCompleted.setOnClickListener {
            val intent = Intent(this, SeniorOfficerTasksActivity::class.java).apply {
                putExtra("FILTER", "Completed")
            }
            startActivity(intent)
        }

        binding.cardRegisteredFarmers.setOnClickListener {
            val intent = Intent(this, SeniorOfficerFarmersActivity::class.java)
            startActivity(intent)
        }

        binding.btnViewCaseActivities.setOnClickListener {
            val intent = Intent(this, SeniorOfficerCaseActivitiesActivity::class.java)
            startActivity(intent)
        }

        binding.btnViewAreaDetails.setOnClickListener {
            val intent = Intent(this, SeniorOfficerAreaDiseaseDetailsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showDiseaseSelectionMenu(anchorView: View) {
        val popup = PopupMenu(this, anchorView)
        popup.menu.add(0, 0, 0, "Live operational cases")
        popup.setOnMenuItemClickListener { menuItem ->
            val selectedDisease = menuItem.title.toString()
            binding.tvSelectedDisease.text = selectedDisease
            loadLiveHeatmap()
            true
        }
        popup.show()
    }

    private fun showMpcsSelectionMenu(anchorView: View) {
        val sessionManager = SessionManager(this)
        if (availableMpcs.isEmpty()) {
            Toast.makeText(this, "MPCS list is loading. Please try again.", Toast.LENGTH_SHORT).show()
            return
        }

        val popup = PopupMenu(this, anchorView)
        availableMpcs.forEachIndexed { index, mpcs ->
            popup.menu.add(0, index, index, mpcs.name)
        }

        popup.setOnMenuItemClickListener { menuItem ->
            val selectedMpcs = availableMpcs[menuItem.itemId]
            sessionManager.saveMpcsScope(selectedMpcs.id, selectedMpcs.name)
            binding.tvSelectedCamp.text = selectedMpcs.name
            binding.tvOverviewTitle.text = "Overview · ${selectedMpcs.name}"
            loadLiveDashboardData()
            loadLiveHeatmap()
            Toast.makeText(this, "Dashboard updated for ${selectedMpcs.name}", Toast.LENGTH_SHORT).show()
            true
        }
        popup.show()
    }

    private fun loadMpcsScope() {
        lifecycleScope.launch {
            val session = SessionManager(this@SeniorOfficerDashboardActivity)
            val villageId = session.getVillageId().takeIf { it > 0L }
            availableMpcs = try {
                val response = MainRepository().getMpcs(villageId)
                response.body()?.mpcs?.filter { villageId == null || it.village_id == villageId }
                    .orEmpty()
            } catch (_: Exception) { emptyList() }
            if (availableMpcs.isEmpty()) {
                binding.tvSelectedCamp.text = "No MPCS available"
                binding.tvOverviewTitle.text = "Overview"
                return@launch
            }
            val savedId = session.getMpcsId()
            val selected = availableMpcs.firstOrNull { it.id == savedId } ?: availableMpcs.first()
            session.saveMpcsScope(selected.id, selected.name)
            binding.tvSelectedCamp.text = selected.name
            binding.tvOverviewTitle.text = "Overview · ${selected.name}"
            loadLiveDashboardData()
            loadLiveHeatmap()
        }
    }

    private fun observeViewModel() {
        viewModel.dashboardState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    val data = state.data
                    binding.tvSelectedCamp.text = data.campInfo.name
                    binding.tvOverviewTitle.text = "Overview · ${data.campInfo.name}"
                    binding.tvTotalCases.text = data.overviewStats.totalCases.toString()
                    binding.tvPendingDecision.text = data.overviewStats.pendingDecisionCount.toString()
                    binding.tvInProgress.text = data.overviewStats.inProgressCount.toString()
                    binding.tvCompleted.text = data.overviewStats.completedCount.toString()
                    binding.tvRegisteredFarmers.text = data.overviewStats.registeredFarmersCount.toString()
                    binding.tvApplicationRoles.text = data.overviewStats.applicationRolesCount.toString()

                    binding.tvCaseActivitySubtitle.text = "Today · ${data.campInfo.name}"
                    binding.tvCasesSubmitted.text = String.format("%02d", data.todayActivitySummary.casesSubmitted)
                    binding.tvSentReexam.text = String.format("%02d", data.todayActivitySummary.sentForReexamination)
                    binding.tvFinalDecisions.text = String.format("%02d", data.todayActivitySummary.finalDecisionsRecorded)

                    binding.tvSelectedDisease.text = "Live operational cases"
                }
                is UiState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
        }

    }

    private fun loadLiveDashboardData() {
        lifecycleScope.launch {
            val selectedMpcsId = SessionManager(this@SeniorOfficerDashboardActivity)
                .getMpcsId()
                .takeIf { it > 0L }
            if (selectedMpcsId == null) {
                clearDashboardCounts()
                return@launch
            }
            // The server validates that this MPCS belongs to the signed-in
            // Senior Officer's village. Never derive dashboard metrics from a
            // broad client-side queue.
            when (val result = ServiceLocator.getWorkflowRepository().seniorMpcsQueue(selectedMpcsId)) {
                is Resource.Success -> {
                    val session = SessionManager(this@SeniorOfficerDashboardActivity)
                    val cases = result.data
                    val pending = cases.count { it.caseType == "CLAIM" && it.ownerRole == "SENIOR_OFFICER" }
                    val inProgress = cases.count { it.status !in setOf("CLAIM_PAID", "CLAIM_REJECTED", "REQUEST_RESOLVED", "ENROLLMENT_APPROVED", "ENROLLMENT_REJECTED") }
                    val completed = cases.count { it.status in setOf("CLAIM_PAID", "CLAIM_REJECTED", "REQUEST_RESOLVED", "ENROLLMENT_APPROVED", "ENROLLMENT_REJECTED") }
                    val assignedScope = session.getMpcsName()?.takeIf { it.isNotBlank() } ?: "Selected MPCS"
                    binding.tvSelectedCamp.text = assignedScope
                    binding.tvOverviewTitle.text = "Overview · $assignedScope"
                    binding.tvTotalCases.text = cases.size.toString()
                    binding.tvPendingDecision.text = pending.toString()
                    binding.tvInProgress.text = inProgress.toString()
                    binding.tvCompleted.text = completed.toString()
                    binding.tvRegisteredFarmers.text = cases.map { it.farmerId }.distinct().size.toString()
                    // This is the number of distinct live workflow roles
                    // represented in the selected MPCS queue, not a static
                    // product-wide role count.
                    binding.tvApplicationRoles.text = (cases.map { it.ownerRole } + cases.flatMap { c -> c.tasks.map { it.assignedRole } })
                        .filter { it.isNotBlank() }
                        .distinct()
                        .size
                        .toString()
                    binding.tvCaseActivitySubtitle.text = "Live workflow activity"
                    binding.tvCasesSubmitted.text = String.format("%02d", cases.size)
                    binding.tvSentReexam.text = String.format("%02d", cases.count { it.status == "REEXAMINATION_REQUESTED" })
                    binding.tvFinalDecisions.text = String.format("%02d", cases.count { it.status in setOf("CLAIM_APPROVED", "CLAIM_PAID", "CLAIM_REJECTED") })
                }
                is Resource.Error -> Toast.makeText(this@SeniorOfficerDashboardActivity, result.message, Toast.LENGTH_LONG).show()
                Resource.Loading -> Unit
            }
        }
    }

    private fun clearDashboardCounts() {
        binding.tvTotalCases.text = "0"
        binding.tvPendingDecision.text = "0"
        binding.tvInProgress.text = "0"
        binding.tvCompleted.text = "0"
        binding.tvRegisteredFarmers.text = "0"
        binding.tvApplicationRoles.text = "0"
        binding.tvCasesSubmitted.text = "00"
        binding.tvSentReexam.text = "00"
        binding.tvFinalDecisions.text = "00"
    }

    /** Refreshes the short-lived Storage URL on every foreground return. */
    private fun refreshProfilePicture() {
        lifecycleScope.launch {
            when (val result = SessionRepository().bootstrap()) {
                is Resource.Success -> {
                    SessionManager(this@SeniorOfficerDashboardActivity).saveBootstrap(result.data)
                    val name = SessionManager(this@SeniorOfficerDashboardActivity).getFullName()
                    if (!name.isNullOrBlank()) binding.tvOfficerName.text = name
                    bindProfilePicture()
                }
                else -> bindProfilePicture() // Retain the last valid signed URL while offline.
            }
        }
    }

    private fun bindProfilePicture() {
        val image = binding.ivOfficerAvatar
        val initials = binding.tvOfficerInitials
        val pictureUrl = SessionManager(this).getProfilePicture()?.takeIf { it.isNotBlank() }
        if (pictureUrl == null) {
            image.visibility = View.GONE
            initials.visibility = View.VISIBLE
            initials.text = SessionManager(this).getFullName()
                ?.trim()?.firstOrNull()?.uppercase() ?: "S"
            return
        }
        image.visibility = View.VISIBLE
        initials.visibility = View.GONE
        Glide.with(this)
            .load(pictureUrl)
            .placeholder(R.drawable.ic_role_farmer)
            .error(R.drawable.ic_role_farmer)
            .centerCrop()
            .into(image)
    }

    private fun loadLiveHeatmap() {
        lifecycleScope.launch {
            val mpcsId = SessionManager(this@SeniorOfficerDashboardActivity).getMpcsId().takeIf { it > 0L }
            if (mpcsId == null) {
                showEmptyHeatmap()
                return@launch
            }
            when (val result = ServiceLocator.getWorkflowRepository().heatmap(mpcsId)) {
                is Resource.Success -> {
                    binding.tvSelectedDisease.text = result.data.diseaseName
                    updateHeatmapUi(result.data)
                }
                is Resource.Error -> showMapErrorOverlay("Live heatmap unavailable", result.message)
                Resource.Loading -> Unit
            }
        }
    }

    private fun updateHeatmapUi(heatmapData: DiseaseHeatmapData) {
        currentHeatmapData = heatmapData
        if (heatmapData.hotspots.isEmpty()) {
            showEmptyHeatmap()
            return
        }
        binding.cardHeatmap.visibility = View.VISIBLE
        binding.tvHeatmapCaption.visibility = View.VISIBLE
        binding.layoutHeatmapLegend.visibility = View.VISIBLE
        binding.cardHeatmapSeverity.visibility = View.VISIBLE
        binding.layoutHeatmapSummary.visibility = View.VISIBLE
        binding.tvNoHeatmapData.visibility = View.GONE
        binding.tvHighSeverityArea.text = heatmapData.highSeverityArea
        val topSeverity = heatmapData.hotspots.maxByOrNull { it.caseCount }?.severity
            ?.lowercase()?.replaceFirstChar { it.titlecase() } ?: "No active"
        binding.tvHeatmapSeverityLabel.text = "$topSeverity severity"
        val (severityBackground, severityText) = when (topSeverity.uppercase()) {
            "LOW" -> R.drawable.bg_pill_green to R.color.successGreen
            "MODERATE" -> R.drawable.bg_pill_orange to R.color.terracotta
            "HIGH" -> R.drawable.bg_pill_red to R.color.terracotta
            else -> R.drawable.bg_chip_inactive to R.color.grayText
        }
        binding.tvHeatmapSeverityLabel.setBackgroundResource(severityBackground)
        binding.tvHeatmapSeverityLabel.setTextColor(getColor(severityText))
        binding.tvAffectedFarmersCount.text = heatmapData.highSeverityAffectedFarmers.toString()
        binding.tvRelatedCasesCount.text = heatmapData.highSeverityRelatedCases.toString()
        binding.tvAffectedAreasSummary.text = "${heatmapData.affectedAreasCount} affected area${if (heatmapData.affectedAreasCount == 1) "" else "s"}"
        binding.tvHeatmapTotalsSummary.text = "${heatmapData.affectedFarmersCount} farmer${if (heatmapData.affectedFarmersCount == 1) "" else "s"} • ${heatmapData.totalCasesCount} case${if (heatmapData.totalCasesCount == 1) "" else "s"}"

        renderHeatmapAndHotspots(heatmapData)
    }

    private fun showEmptyHeatmap() {
        currentTileOverlay?.remove()
        currentTileOverlay = null
        googleMap?.clear()
        clusterManager?.clearItems()
        binding.cardHeatmap.visibility = View.GONE
        binding.tvHeatmapCaption.visibility = View.GONE
        binding.layoutHeatmapLegend.visibility = View.GONE
        binding.cardHeatmapSeverity.visibility = View.GONE
        binding.layoutHeatmapSummary.visibility = View.GONE
        binding.tvNoHeatmapData.visibility = View.VISIBLE
        binding.tvHighSeverityArea.text = "No active cases"
        binding.tvAffectedFarmersCount.text = "0"
        binding.tvRelatedCasesCount.text = "0"
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    override fun onResume() {
        super.onResume()
        refreshProfilePicture()
        if (availableMpcs.isEmpty()) loadMpcsScope() else loadLiveDashboardData()
        try { binding.mapView.onResume() } catch (_: Exception) {}
        heatmapRefreshJob?.cancel()
        heatmapRefreshJob = lifecycleScope.launch {
            while (isActive) {
                loadLiveHeatmap()
                delay(30_000)
            }
        }
    }

    override fun onPause() {
        heatmapRefreshJob?.cancel()
        heatmapRefreshJob = null
        super.onPause()
        try { binding.mapView.onPause() } catch (_: Exception) {}
    }

    override fun onDestroy() {
        super.onDestroy()
        try { binding.mapView.onDestroy() } catch (_: Exception) {}
    }

    override fun onLowMemory() {
        super.onLowMemory()
        try { binding.mapView.onLowMemory() } catch (_: Exception) {}
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        try { binding.mapView.onSaveInstanceState(outState) } catch (_: Exception) {}
    }
}
