package com.example.cattleinsurance.worker

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.cattleinsurance.data.local.EnrollmentSyncDatabaseHelper
import com.example.cattleinsurance.data.local.EnrollmentSyncRecord
import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.ui.extendedagent.FarmerEnrollmentDraft
import com.example.cattleinsurance.utils.SessionManager
import com.example.cattleinsurance.utils.NetworkObserver
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.runBlocking

class SyncWorker(
    context: Context,
    params: WorkerParameters,
) : Worker(context, params) {

    private val dbHelper = EnrollmentSyncDatabaseHelper(applicationContext)
    private val networkObserver = NetworkObserver(applicationContext)

    override fun doWork(): ListenableWorker.Result {
        if (!networkObserver.isOnline()) {
            return ListenableWorker.Result.retry()
        }
        if (!SessionManager(applicationContext).isSessionValid()) {
            // Preserve queued data; a later signed-in session will retry it.
            return ListenableWorker.Result.retry()
        }

        val pendingRecords = dbHelper.getPendingRecords()
        if (pendingRecords.isEmpty()) {
            return ListenableWorker.Result.success()
        }

        var allSuccessful = true

        for (record in pendingRecords) {
            dbHelper.updateSyncState(record.taskId, EnrollmentSyncRecord.STATE_SYNCING)

            try {
                val draft = Gson().fromJson(record.draftDataJson, FarmerEnrollmentDraft::class.java)
                    ?: error("Enrollment draft is unreadable")
                val failure = runBlocking { syncDraft(record.taskId, draft) }
                if (failure != null) error(failure)
                draft.syncStatus = "Synced"
                dbHelper.saveOrUpdateRecord(
                    record.copy(
                        draftDataJson = Gson().toJson(draft),
                        syncState = EnrollmentSyncRecord.STATE_SYNCED,
                        lastSyncTimestamp = System.currentTimeMillis(),
                        errorMessage = null,
                    )
                )
                SessionManager(applicationContext).markEnrollmentDraftSynced(record.taskId)
            } catch (e: Exception) {
                allSuccessful = false
                dbHelper.updateSyncState(
                    record.taskId,
                    EnrollmentSyncRecord.STATE_FAILED,
                    errorMessage = e.message ?: "Network error during background sync",
                )
            }
        }

        return if (allSuccessful) ListenableWorker.Result.success() else ListenableWorker.Result.retry()
    }

    /** Replays only completed local steps; server upserts make retries idempotent. */
    private suspend fun syncDraft(taskId: String, draft: FarmerEnrollmentDraft): String? {
        val steps = mutableListOf<Pair<String, JsonObject>>()
        if (draft.isKycValidated) steps += "KYC" to JsonObject().apply {
            addProperty("farmer_name", draft.farmerName); addProperty("mobile", draft.mobileNumber)
        }
        if (draft.isAadhaarVerified) steps += "AADHAAR" to JsonObject().apply { addProperty("aadhaar_last4", draft.aadhaarLast4) }
        if (draft.isBankVerified) steps += "BANK" to JsonObject().apply {
            addProperty("bank_name", draft.bankName); addProperty("account_last4", draft.accountLast4); addProperty("ifsc", draft.ifscCode)
        }
        if (draft.isTagActivated) steps += "TAGGING" to JsonObject().apply {
            addProperty("tag_activated", true); addProperty("ear_tag_number", draft.earTagNumber)
            addProperty("tagging_location", draft.taggingLocation); addProperty("gps_coordinates", draft.gpsCoordinates)
            addProperty("location_accuracy", draft.locationAccuracy)
        }
        if (draft.isIdentityProofUploaded || draft.isBankProofUploaded || draft.isAnimalPhotoUploaded || draft.photoTagCloseupCaptured) {
            steps += "DOCUMENTS" to JsonObject().apply { addProperty("documents_attached", true) }
        }
        if (draft.isMuzzleCaptured) steps += "MUZZLE" to JsonObject().apply { addProperty("muzzle_id", draft.muzzleId) }
        if (draft.isBcsSaved) steps += "BCS" to JsonObject().apply { addProperty("bcs_score", draft.bodyScore) }
        if (draft.confirmedInsuredAmount != null) steps += "INSURED_AMOUNT" to JsonObject().apply {
            addProperty("confirmed_amount", draft.confirmedInsuredAmount); addProperty("estimated_premium", draft.estimatedPremium)
        }
        if (draft.isFarmerConsentConfirmed) steps += "REVIEW" to JsonObject().apply { addProperty("farmer_consent", true) }

        for ((key, data) in steps) {
            when (val result = ServiceLocator.getWorkflowRepository().action(
                taskId,
                WorkflowActionRequest(action = "SAVE_ENROLLMENT_STEP", stepKey = key, isComplete = true, result = data)
            )) {
                is Resource.Error -> return result.message
                else -> Unit
            }
        }
        return null
    }
}
