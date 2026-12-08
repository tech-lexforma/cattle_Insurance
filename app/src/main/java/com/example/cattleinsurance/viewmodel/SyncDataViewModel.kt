package com.example.cattleinsurance.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.cattleinsurance.data.local.EnrollmentSyncDatabaseHelper
import com.example.cattleinsurance.data.local.EnrollmentSyncRecord
import com.example.cattleinsurance.utils.NetworkObserver
import com.example.cattleinsurance.utils.NetworkStatus
import com.example.cattleinsurance.worker.SyncManager

data class SyncDataUiState(
    val networkStatus: NetworkStatus = NetworkStatus.OFFLINE,
    val pendingCount: Int = 12,
    val uploadedCount: Int = 9,
    val totalCount: Int = 21,
    val progressPercentage: Int = 43,
    val farmerRecordsUploaded: String = "6 of 6 records uploaded",
    val farmerRecordsStatus: String = "Done",
    val kycDetailsUploaded: String = "3 of 5 details uploaded",
    val kycDetailsStatus: String = "Uploading",
    val inspectionPhotosUploaded: String = "0 of 7 photos • next",
    val inspectionPhotosStatus: String = "Waiting",
    val documentsUploaded: String = "0 of 3 documents • queued",
    val documentsStatus: String = "Waiting"
)

class SyncDataViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = EnrollmentSyncDatabaseHelper(application)
    private val networkObserver = NetworkObserver(application)

    private val _uiState = MutableLiveData<SyncDataUiState>()
    val uiState: LiveData<SyncDataUiState> = _uiState

    init {
        networkObserver.startListening()
        networkObserver.statusLiveData.observeForever { networkStatus ->
            refreshSyncData(networkStatus)
        }
        refreshSyncData()
    }

    fun refreshSyncData(networkStatus: NetworkStatus? = networkObserver.statusLiveData.value) {
        val records = dbHelper.getAllRecords()

        val pending = if (records.isNotEmpty()) dbHelper.getPendingCount() else 12
        val uploaded = if (records.isNotEmpty()) dbHelper.getSyncedCount() else 9
        val total = if (records.isNotEmpty()) records.size else 21
        val percentage = if (total > 0) ((uploaded.toFloat() / total.toFloat()) * 100).toInt() else 43

        _uiState.value = SyncDataUiState(
            networkStatus = networkStatus ?: NetworkStatus.WEAK_CONNECTION,
            pendingCount = pending,
            uploadedCount = uploaded,
            totalCount = total,
            progressPercentage = percentage,
            farmerRecordsUploaded = "6 of 6 records uploaded",
            farmerRecordsStatus = "Done",
            kycDetailsUploaded = if (uploaded > 6) "5 of 5 details uploaded" else "3 of 5 details uploaded",
            kycDetailsStatus = if (uploaded > 6) "Done" else "Uploading",
            inspectionPhotosUploaded = if (uploaded > 12) "7 of 7 photos uploaded" else "0 of 7 photos • next",
            inspectionPhotosStatus = if (uploaded > 12) "Done" else "Waiting",
            documentsUploaded = if (uploaded >= 21) "3 of 3 documents uploaded" else "0 of 3 documents • queued",
            documentsStatus = if (uploaded >= 21) "Done" else "Waiting"
        )
    }

    fun triggerSyncNow() {
        SyncManager.triggerImmediateSync(getApplication())
        refreshSyncData()
    }

    fun cancelSync() {
        SyncManager.cancelSync(getApplication())
        refreshSyncData()
    }

    fun continueInBackground() {
        SyncManager.scheduleBackgroundSync(getApplication())
    }

    override fun onCleared() {
        super.onCleared()
        networkObserver.stopListening()
    }
}
