package com.example.cattleinsurance.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.cattleinsurance.data.local.EnrollmentSyncDatabaseHelper
import com.example.cattleinsurance.data.local.EnrollmentSyncRecord
import com.example.cattleinsurance.ui.extendedagent.FarmerEnrollmentDraft
import com.example.cattleinsurance.worker.SyncManager
import com.google.gson.Gson
import com.example.cattleinsurance.model.StaffLoginResponse
import com.example.cattleinsurance.model.StaffUser
import com.example.cattleinsurance.model.SessionBootstrapData

class SessionManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "cattle_insurance_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_PHONE = "user_phone"
        private const val KEY_SELECTED_ROLE = "selected_role"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_FARMER_ID = "farmer_id"
        private const val KEY_FULL_NAME = "full_name"
        private const val KEY_ACCESS_TOKEN = "access_token"

        private const val KEY_TOKEN_TYPE = "token_type"
        private const val KEY_EXPIRES_AT = "expires_at"
        private const val KEY_ROLE_ID = "role_id"
        private const val KEY_ROLE_CODE = "role_code"
        private const val KEY_ROLE_NAME = "role_name"
        private const val KEY_VILLAGE_ID = "village_id"
        private const val KEY_VILLAGE_NAME = "village_name"
        private const val KEY_MPCS_ID = "mpcs_id"
        private const val KEY_MPCS_NAME = "mpcs_name"
        private const val KEY_VETERINARIAN_TYPE = "veterinarian_type"
        private const val KEY_ADDRESS = "address"
        private const val KEY_PROFILE_PICTURE = "profile_picture"
        private const val KEY_IS_ACTIVE = "is_active"
        private const val KEY_PERMISSIONS = "permissions"
        private const val KEY_NOTIFICATION_COUNT = "notification_count"
        private const val KEY_SERVER_TIME = "server_time"
        private const val KEY_CONFIGURATION_VERSION = "configuration_version"
        private const val KEY_BOOTSTRAP_FETCHED_AT = "bootstrap_fetched_at"
        const val DRAFT_SYNC_NONE = "NONE"
        const val DRAFT_SYNC_PENDING = "PENDING"
        const val DRAFT_SYNC_SYNCED = "SYNCED"
    }

    fun saveStaffSession(response: StaffLoginResponse, selectedRoleStr: String) {
        val user: StaffUser? = response.user
        val accessToken = response.accessToken
        val tokenType = response.tokenType ?: "Bearer"
        val expiresAt = response.expiresAt ?: 0L

        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_SELECTED_ROLE, selectedRoleStr)
            if (!accessToken.isNullOrBlank()) putString(KEY_ACCESS_TOKEN, accessToken.trim())
            putString(KEY_TOKEN_TYPE, tokenType)
            putLong(KEY_EXPIRES_AT, expiresAt)

            if (user != null) {
                if (user.id != null) putString(KEY_USER_ID, user.id)
                val code = user.userCode
                if (!code.isNullOrEmpty()) putString(KEY_FARMER_ID, code)
                if (user.fullName != null) putString(KEY_FULL_NAME, user.fullName)
                if (user.phone != null) putString(KEY_USER_PHONE, user.phone)
                if (user.roleId != null) putInt(KEY_ROLE_ID, user.roleId)

                user.role?.let { r ->
                    if (r.code != null) putString(KEY_ROLE_CODE, r.code)
                    if (r.name != null) putString(KEY_ROLE_NAME, r.name)
                }

                user.villageId?.let { putLong(KEY_VILLAGE_ID, it) }
                user.village?.name?.let { putString(KEY_VILLAGE_NAME, it) }

                if (user.mpcsId != null) {
                    putLong(KEY_MPCS_ID, user.mpcsId)
                } else {
                    remove(KEY_MPCS_ID)
                }

                if (user.mpcs?.name != null) {
                    putString(KEY_MPCS_NAME, user.mpcs.name)
                } else {
                    remove(KEY_MPCS_NAME)
                }

                if (user.veterinarianType != null) {
                    putString(KEY_VETERINARIAN_TYPE, user.veterinarianType)
                } else {
                    remove(KEY_VETERINARIAN_TYPE)
                }

                if (user.address != null) putString(KEY_ADDRESS, user.address)
                if (user.profilePicture != null) putString(KEY_PROFILE_PICTURE, user.profilePicture)
                putBoolean(KEY_IS_ACTIVE, user.isActive ?: false)
            }
            apply()
        }
    }

    fun setLoggedIn(
        isLoggedIn: Boolean,
        phone: String? = null,
        role: String? = null,
        userId: String? = null,
        farmerId: String? = null,
        fullName: String? = null,
        accessToken: String? = null,
        expiresAt: Long? = null,
        tokenType: String? = null
    ) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
            if (phone != null) putString(KEY_USER_PHONE, phone)
            if (role != null) putString(KEY_SELECTED_ROLE, role)
            if (userId != null) putString(KEY_USER_ID, userId)
            if (farmerId != null) putString(KEY_FARMER_ID, farmerId)
            if (fullName != null) putString(KEY_FULL_NAME, fullName)
            if (!accessToken.isNullOrBlank()) putString(KEY_ACCESS_TOKEN, accessToken.trim())
            if (expiresAt != null) putLong(KEY_EXPIRES_AT, expiresAt)
            if (!tokenType.isNullOrBlank()) putString(KEY_TOKEN_TYPE, tokenType)
            apply()
        }
    }

    /** Stores server-authoritative profile and scope without replacing the current token. */
    fun saveBootstrap(data: SessionBootstrapData) {
        val user = data.user ?: return
        prefs.edit().apply {
            user.id?.let { putString(KEY_USER_ID, it) }
            user.userCode?.let { putString(KEY_FARMER_ID, it) }
            user.fullName?.let { putString(KEY_FULL_NAME, it) }
            user.phone?.let { putString(KEY_USER_PHONE, it) }
            user.roleId?.let { putInt(KEY_ROLE_ID, it) }
            user.role?.code?.let {
                putString(KEY_ROLE_CODE, it)
                putString(KEY_SELECTED_ROLE, it)
            }
            user.role?.name?.let { putString(KEY_ROLE_NAME, it) }
            user.villageId?.let { putLong(KEY_VILLAGE_ID, it) }
            user.village?.name?.let { putString(KEY_VILLAGE_NAME, it) }
            // A Senior Officer is village-scoped and deliberately has no
            // permanent MPCS on their user record. Their selected MPCS is a
            // temporary dashboard scope, so do not erase it each time the
            // bootstrap call refreshes a signed profile-picture URL.
            val isSeniorOfficer = user.role?.code == "SENIOR_OFFICER"
            if (user.mpcsId != null) {
                putLong(KEY_MPCS_ID, user.mpcsId)
            } else if (!isSeniorOfficer) {
                remove(KEY_MPCS_ID)
            }
            if (user.mpcs?.name != null) {
                putString(KEY_MPCS_NAME, user.mpcs.name)
            } else if (!isSeniorOfficer) {
                remove(KEY_MPCS_NAME)
            }
            user.veterinarianType?.let { putString(KEY_VETERINARIAN_TYPE, it) }
            user.address?.let { putString(KEY_ADDRESS, it) }
            user.profilePicture?.let { putString(KEY_PROFILE_PICTURE, it) }
            putBoolean(KEY_IS_ACTIVE, user.isActive == true)
            putStringSet(KEY_PERMISSIONS, data.permissions.toSet())
            putInt(KEY_NOTIFICATION_COUNT, data.notificationCount)
            data.serverTime?.let { putString(KEY_SERVER_TIME, it) }
            data.configurationVersion?.let { putString(KEY_CONFIGURATION_VERSION, it) }
            putLong(KEY_BOOTSTRAP_FETCHED_AT, System.currentTimeMillis())
            apply()
        }
    }

    fun getPermissions(): Set<String> = prefs.getStringSet(KEY_PERMISSIONS, emptySet()) ?: emptySet()
    fun hasPermission(permission: String): Boolean = getPermissions().contains(permission)
    fun getNotificationCount(): Int = prefs.getInt(KEY_NOTIFICATION_COUNT, 0)
    fun getServerTime(): String? = prefs.getString(KEY_SERVER_TIME, null)

    fun isTokenExpired(): Boolean {
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
        if (expiresAt <= 0L) return false
        val currentTimeSeconds = System.currentTimeMillis() / 1000
        return currentTimeSeconds >= expiresAt
    }

    fun isSessionValid(): Boolean {
        if (!isLoggedIn()) return false
        if (isTokenExpired()) {
            logout()
            return false
        }
        return true
    }

    fun saveAccessToken(accessToken: String?) {
        if (!accessToken.isNullOrBlank()) {
            prefs.edit().putString(KEY_ACCESS_TOKEN, accessToken.trim()).apply()
        }
    }

    fun clearAccessToken() {
        prefs.edit().remove(KEY_ACCESS_TOKEN).apply()
    }

    fun getAccessToken(): String? {
        return prefs.getString(KEY_ACCESS_TOKEN, null)
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun getUserPhone(): String? {
        return prefs.getString(KEY_USER_PHONE, null)
    }

    fun getUserId(): String? {
        return prefs.getString(KEY_USER_ID, null)
    }

    fun getFullName(): String? {
        return prefs.getString(KEY_FULL_NAME, null)
    }

    fun getRoleId(): Int {
        return prefs.getInt(KEY_ROLE_ID, 0)
    }

    fun getRoleCode(): String? {
        return prefs.getString(KEY_ROLE_CODE, null)
    }

    fun getRoleName(): String? {
        return prefs.getString(KEY_ROLE_NAME, null)
    }

    fun getVillageName(): String? {
        return prefs.getString(KEY_VILLAGE_NAME, null)
    }

    fun getVillageId(): Long = prefs.getLong(KEY_VILLAGE_ID, 0L)

    fun getMpcsId(): Long = prefs.getLong(KEY_MPCS_ID, 0L)

    fun getMpcsName(): String? {
        return prefs.getString(KEY_MPCS_NAME, null)
    }

    fun saveMpcsName(mpcsName: String?) {
        if (!mpcsName.isNullOrBlank()) {
            prefs.edit().putString(KEY_MPCS_NAME, mpcsName).apply()
        }
    }

    /** The Senior Officer's temporary dashboard scope. It never changes the
     * staff member's registered location; it only filters the current view. */
    fun saveMpcsScope(mpcsId: Long, mpcsName: String) {
        prefs.edit().putLong(KEY_MPCS_ID, mpcsId).putString(KEY_MPCS_NAME, mpcsName).apply()
    }

    fun getVetType(): String? {
        return prefs.getString(KEY_VETERINARIAN_TYPE, null)
    }

    fun getAddress(): String? {
        return prefs.getString(KEY_ADDRESS, null)
    }

    fun getProfilePicture(): String? {
        val value = prefs.getString(KEY_PROFILE_PICTURE, null)?.trim().orEmpty()
        if (value.isBlank()) return null
        if (value.startsWith("http://") || value.startsWith("https://")) return value
        return "https://xfhjzhfyucmahbjosqhf.supabase.co/storage/v1/object/public/user_profiles/$value"
    }

    fun saveProfilePicture(url: String?) {
        if (!url.isNullOrBlank()) prefs.edit().putString(KEY_PROFILE_PICTURE, url).apply()
    }

    fun isAccountActive(): Boolean {
        return prefs.getBoolean(KEY_IS_ACTIVE, false)
    }

    fun updateUserProfile(fullName: String, phone: String) {
        prefs.edit().apply {
            putString(KEY_FULL_NAME, fullName)
            putString(KEY_USER_PHONE, phone)
            apply()
        }
    }

    fun setFarmerId(farmerId: String) {
        prefs.edit().putString(KEY_FARMER_ID, farmerId).apply()
    }

    fun getFarmerId(): String? {
        val id = prefs.getString(KEY_FARMER_ID, null)
        if (!id.isNullOrEmpty()) return id
        return getUserId()
    }

    fun getFarmerCode(): String? {
        val id = getFarmerId()
        if (!id.isNullOrEmpty()) return id
        return "BLC-004-FRM-QXUWSS"
    }

    fun getSelectedRole(): String {
        return prefs.getString(KEY_SELECTED_ROLE, "FARMER") ?: "FARMER"
    }

    fun cancelClaimOrRequest(id: String) {
        if (id.isBlank()) return
        val currentSet = getCancelledClaimIds().toMutableSet()
        currentSet.add(id)
        prefs.edit().putStringSet("cancelled_claim_ids", currentSet).apply()
    }

    fun getCancelledClaimIds(): Set<String> {
        return prefs.getStringSet("cancelled_claim_ids", emptySet()) ?: emptySet()
    }

    fun isClaimCancelled(id: String): Boolean {
        if (id.isBlank()) return false
        return getCancelledClaimIds().contains(id)
    }

    fun removeCancelledClaim(id: String) {
        if (id.isBlank()) return
        val currentSet = getCancelledClaimIds().toMutableSet()
        currentSet.remove(id)
        prefs.edit().putStringSet("cancelled_claim_ids", currentSet).apply()
    }

    fun clearCancelledClaims() {
        prefs.edit().remove("cancelled_claim_ids").apply()
    }

    fun isTaskEnrollmentCompleted(taskId: String): Boolean {
        if (taskId.isBlank()) return false
        return prefs.getBoolean("enrollment_completed_$taskId", false)
    }

    fun setTaskEnrollmentCompleted(taskId: String, animalId: String, isCompleted: Boolean) {
        if (taskId.isBlank()) return
        prefs.edit().apply {
            putBoolean("enrollment_completed_$taskId", isCompleted)
            if (animalId.isNotBlank()) putString("enrollment_animal_id_$taskId", animalId)
            apply()
        }
    }

    fun getTaskEnrolledAnimalId(taskId: String): String? {
        if (taskId.isBlank()) return null
        return prefs.getString("enrollment_animal_id_$taskId", null)
    }

    fun saveEnrollmentDraft(taskId: String, draftDataJson: String) {
        if (taskId.isBlank()) return
        prefs.edit()
            .putString("enrollment_draft_$taskId", draftDataJson)
            .putString("enrollment_draft_sync_$taskId", DRAFT_SYNC_PENDING)
            .apply()
        // SharedPreferences is only the immediate offline cache. Every save is
        // also written to the durable WorkManager queue for a real server sync.
        runCatching {
            val draft: FarmerEnrollmentDraft = Gson().fromJson(draftDataJson, FarmerEnrollmentDraft::class.java)
            EnrollmentSyncDatabaseHelper(appContext).saveOrUpdateRecord(
                EnrollmentSyncRecord(
                    taskId = taskId,
                    farmerId = draft.farmerId,
                    farmerName = draft.farmerName,
                    animalId = draft.earTagNumber,
                    draftDataJson = draftDataJson,
                    syncState = EnrollmentSyncRecord.STATE_PENDING_SYNC,
                )
            )
            SyncManager.scheduleBackgroundSync(appContext)
        }
    }

    fun getEnrollmentDraft(taskId: String): String? {
        if (taskId.isBlank()) return null
        return prefs.getString("enrollment_draft_$taskId", null)
    }

    /** Local data is an offline cache only; a server draft must acknowledge it before it is clean. */
    fun getEnrollmentDraftSyncState(taskId: String): String {
        if (taskId.isBlank()) return DRAFT_SYNC_NONE
        return prefs.getString("enrollment_draft_sync_$taskId", DRAFT_SYNC_NONE) ?: DRAFT_SYNC_NONE
    }

    fun markEnrollmentDraftSynced(taskId: String) {
        if (taskId.isBlank()) return
        prefs.edit().putString("enrollment_draft_sync_$taskId", DRAFT_SYNC_SYNCED).apply()
    }

    fun getPendingEnrollmentDraftIds(): List<String> = prefs.all.keys
        .filter { it.startsWith("enrollment_draft_sync_") && prefs.getString(it, DRAFT_SYNC_NONE) == DRAFT_SYNC_PENDING }
        .map { it.removePrefix("enrollment_draft_sync_") }

    fun getCompositeAnimalKey(farmerId: String?, earTagNumber: String?): String {
        val fId = farmerId?.trim()?.takeIf { it.isNotBlank() } ?: return ""
        val tag = earTagNumber?.trim()?.takeIf { it.isNotBlank() } ?: return ""
        return "${fId}_${tag}"
    }

    fun saveAnimalEnrollment(farmerId: String, earTagNumber: String, draftDataJson: String) {
        if (farmerId.isBlank() || earTagNumber.isBlank()) return
        val key = getCompositeAnimalKey(farmerId, earTagNumber)
        val existingJson = prefs.getString("animal_enrollment_$key", null)

        val finalJson = if (!existingJson.isNullOrBlank()) {
            try {
                val gson = com.google.gson.Gson()
                val existingDraft = gson.fromJson(existingJson, com.example.cattleinsurance.ui.extendedagent.FarmerEnrollmentDraft::class.java)
                val newDraft = gson.fromJson(draftDataJson, com.example.cattleinsurance.ui.extendedagent.FarmerEnrollmentDraft::class.java)
                val merged = existingDraft.mergeFrom(newDraft)
                gson.toJson(merged)
            } catch (_: Exception) {
                draftDataJson
            }
        } else {
            draftDataJson
        }

        prefs.edit().apply {
            putString("animal_enrollment_$key", finalJson)
            val currentSet = prefs.getStringSet("farmer_animal_keys_${farmerId.trim()}", emptySet())?.toMutableSet() ?: mutableSetOf()
            currentSet.add(earTagNumber.trim())
            putStringSet("farmer_animal_keys_${farmerId.trim()}", currentSet)
            apply()
        }
    }

    fun getAnimalEnrollment(farmerId: String, earTagNumber: String): String? {
        if (earTagNumber.isBlank()) return null
        val key = getCompositeAnimalKey(farmerId, earTagNumber)
        val direct = prefs.getString("animal_enrollment_$key", null)
        if (!direct.isNullOrBlank()) return direct

        val allEntries = prefs.all
        for ((pKey, pVal) in allEntries) {
            if (pKey.startsWith("animal_enrollment_") && pKey.endsWith("_$earTagNumber")) {
                if (pVal is String && pVal.isNotBlank()) return pVal
            }
        }
        return null
    }

    fun getAnimalEnrollmentsForFarmer(farmerId: String): List<String> {
        val fId = farmerId.trim()
        val tags = prefs.getStringSet("farmer_animal_keys_$fId", emptySet()) ?: emptySet()
        return tags.mapNotNull { tag -> getAnimalEnrollment(fId, tag) }
    }

    fun logout() {
        // Clear all session preferences, preserving non-sensitive draft markers if any
        val cancelledClaims = getCancelledClaimIds()
        prefs.edit().clear().apply()
        if (cancelledClaims.isNotEmpty()) {
            prefs.edit().putStringSet("cancelled_claim_ids", cancelledClaims).apply()
        }
    }
}
