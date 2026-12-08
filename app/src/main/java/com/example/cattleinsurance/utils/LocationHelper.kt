package com.example.cattleinsurance.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.content.ContextCompat

object LocationHelper {

    fun captureCurrentLocation(
        context: Context,
        onLocationCaptured: (lat: Double, lng: Double, accuracy: Float) -> Unit,
        onError: (message: String) -> Unit
    ) {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            onError("Location permission required")
            return
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (locationManager == null) {
            onError("Location service unavailable")
            return
        }

        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!isGpsEnabled && !isNetworkEnabled) {
            onError("Please enable GPS/Location in device settings")
            return
        }

        try {
            val lastKnownGps = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            val lastKnownNetwork = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

            val bestLastKnown = when {
                lastKnownGps != null && lastKnownNetwork != null -> if (lastKnownGps.time > lastKnownNetwork.time) lastKnownGps else lastKnownNetwork
                lastKnownGps != null -> lastKnownGps
                else -> lastKnownNetwork
            }

            if (bestLastKnown != null) {
                onLocationCaptured(bestLastKnown.latitude, bestLastKnown.longitude, bestLastKnown.accuracy)
            } else {
                val provider = if (isGpsEnabled) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        locationManager.removeUpdates(this)
                        onLocationCaptured(location.latitude, location.longitude, location.accuracy)
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(p: String?, s: Int, e: Bundle?) {}
                    override fun onProviderEnabled(p: String) {}
                    override fun onProviderDisabled(p: String) {}
                }
                locationManager.requestSingleUpdate(provider, listener, null)
            }
        } catch (e: SecurityException) {
            onError("Location permission denied")
        } catch (e: Exception) {
            onError("Could not capture GPS location")
        }
    }
}
