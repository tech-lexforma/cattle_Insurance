package com.example.cattleinsurance.ui.seniorofficer.map

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem

class DiseaseClusterItem(
    private val latLng: LatLng,
    private val itemTitle: String,
    private val itemSnippet: String,
    val severity: String // "HIGH", "MODERATE", "LOW"
) : ClusterItem {

    override fun getPosition(): LatLng = latLng

    override fun getTitle(): String = itemTitle

    override fun getSnippet(): String = itemSnippet

    override fun getZIndex(): Float? = 0f
}
