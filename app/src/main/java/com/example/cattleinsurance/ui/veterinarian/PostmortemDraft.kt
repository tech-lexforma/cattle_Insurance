package com.example.cattleinsurance.ui.veterinarian

import android.content.Context
import com.google.gson.Gson
import java.io.Serializable

data class PostmortemDraft(
    val workId: String,
    var farmerName: String = "",
    var farmerMobile: String = "",
    var cattleTag: String = "",
    var incidentDate: String = "",
    var incidentTime: String = "",
    var placeOfDeath: String = "",
    var examinationAtIso: String = "",
    var deviceTimeZone: String = "",
    var examinationLatitude: Double? = null,
    var examinationLongitude: Double? = null,
    var examinationAccuracyMetres: Float? = null,
    var examinationLocationLocked: Boolean = false,
    var earTagManuallyEntered: Boolean = false,
    var muzzleMatchPercent: Int? = null,
    var muzzleMatchStatus: String = "",
    var carcassPhotoUri: String? = null,
    var muzzlePhotoUri: String? = null,
    var postmortemFindingPhotoUri: String? = null,
    var ownerSignatureUri: String? = null,
    var ownerRemarks: String = "",
    var vetSignatureUri: String? = null,
    var vetRegistrationNumber: String = "",
    var symptomsObserved: String = "",
    var externalExamNotes: String = "",
    var rigorMortisStatus: String = "",
    var visibleInjuries: String = "",
    var internalExamNotes: String = "",
    var organConditions: String = "",
    var rumenContents: String = "",
    var tentativeCauseOfDeath: String = "",
    var diagnosticNotes: String = "",
    var certificatePhotoUri: String? = null,
    var earTagPhotoUri: String? = null,
    var additionalDocUri: String? = null,
    var summaryNotes: String = "",
    var isFinalDeclarationConfirmed: Boolean = false,
    var currentStep: Int = 1,
    /** Local-only until the postmortem draft endpoint acknowledges the latest revision. */
    var syncState: String = "PENDING",
    var updatedAt: Long = System.currentTimeMillis()
) : Serializable {

    fun missingRequirements(): List<String> = buildList {
        // Gson may restore null for fields saved by an older app version; never
        // crash a field visit while validating a recoverable draft.
        if (examinationAtIso.orEmpty().isBlank() || !examinationLocationLocked) add("locked examination time and GPS location")
        if (muzzleMatchStatus != "MATCHED") add("muzzle verification")
        if (listOf(certificatePhotoUri, earTagPhotoUri, additionalDocUri, muzzlePhotoUri, postmortemFindingPhotoUri).count { !it.isNullOrBlank() } < 4) add("four evidence photos")
        if (!isFinalDeclarationConfirmed) add("Veterinarian declaration")
    }

    fun save(context: Context) {
        syncState = SYNC_PENDING
        val prefs = context.getSharedPreferences("postmortem_drafts", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("draft_json_$workId", Gson().toJson(this))
            .putInt("step_$workId", currentStep)
            .apply()
    }

    companion object {
        const val SYNC_PENDING = "PENDING"
        const val SYNCED = "SYNCED"

        fun load(context: Context, workId: String): PostmortemDraft? {
            val prefs = context.getSharedPreferences("postmortem_drafts", Context.MODE_PRIVATE)
            val json = prefs.getString("draft_json_$workId", null)
            return if (!json.isNullOrBlank()) {
                try {
                    Gson().fromJson(json, PostmortemDraft::class.java)
                } catch (_: Exception) {
                    null
                }
            } else null
        }

        fun markSynced(context: Context, workId: String) {
            val draft = load(context, workId) ?: return
            draft.syncState = SYNCED
            val prefs = context.getSharedPreferences("postmortem_drafts", Context.MODE_PRIVATE)
            prefs.edit().putString("draft_json_$workId", Gson().toJson(draft)).apply()
        }

        fun clear(context: Context, workId: String) {
            val prefs = context.getSharedPreferences("postmortem_drafts", Context.MODE_PRIVATE)
            prefs.edit().remove("draft_json_$workId").remove("step_$workId").apply()
        }
    }
}
