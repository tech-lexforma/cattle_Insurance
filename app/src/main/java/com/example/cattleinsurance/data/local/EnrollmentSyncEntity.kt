package com.example.cattleinsurance.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "enrollment_sync_records")
data class EnrollmentSyncEntity(
    @PrimaryKey
    val taskId: String,
    val farmerId: String,
    val farmerName: String,
    val animalId: String,
    val applicationId: String? = null,
    val draftDataJson: String,
    val syncState: String = STATE_DRAFT, // DRAFT, PENDING_SYNC, SYNCING, SYNCED, FAILED
    val lastSyncTimestamp: Long = System.currentTimeMillis(),
    val errorMessage: String? = null,
    val retryCount: Int = 0
) {
    companion object {
        const val STATE_DRAFT = "DRAFT"
        const val STATE_PENDING_SYNC = "PENDING_SYNC"
        const val STATE_SYNCING = "SYNCING"
        const val STATE_SYNCED = "SYNCED"
        const val STATE_FAILED = "FAILED"
    }
}
