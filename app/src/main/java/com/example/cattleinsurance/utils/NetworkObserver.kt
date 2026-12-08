package com.example.cattleinsurance.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

enum class NetworkStatus {
    ONLINE,
    OFFLINE,
    WEAK_CONNECTION
}

class NetworkObserver(context: Context) {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _statusLiveData = MutableLiveData<NetworkStatus>(getCurrentNetworkStatus())
    val statusLiveData: LiveData<NetworkStatus> = _statusLiveData

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            val capabilities = connectivityManager.getNetworkCapabilities(network)
            val isCellular = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
            _statusLiveData.postValue(if (isCellular) NetworkStatus.WEAK_CONNECTION else NetworkStatus.ONLINE)
        }

        override fun onLost(network: Network) {
            _statusLiveData.postValue(NetworkStatus.OFFLINE)
        }

        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            val isCellular = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
            val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            if (!hasInternet) {
                _statusLiveData.postValue(NetworkStatus.OFFLINE)
            } else if (isCellular) {
                _statusLiveData.postValue(NetworkStatus.WEAK_CONNECTION)
            } else {
                _statusLiveData.postValue(NetworkStatus.ONLINE)
            }
        }
    }

    fun startListening() {
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(request, networkCallback)
        } catch (e: Exception) {
            _statusLiveData.postValue(getCurrentNetworkStatus())
        }
    }

    fun stopListening() {
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback)
        } catch (e: Exception) {
            // Ignored
        }
    }

    fun isOnline(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun getCurrentNetworkStatus(): NetworkStatus {
        val activeNetwork = connectivityManager.activeNetwork ?: return NetworkStatus.OFFLINE
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return NetworkStatus.OFFLINE

        val hasInternet = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        if (!hasInternet) return NetworkStatus.OFFLINE

        val isCellular = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        return if (isCellular) NetworkStatus.WEAK_CONNECTION else NetworkStatus.ONLINE
    }
}
