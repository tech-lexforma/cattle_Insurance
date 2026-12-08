package com.example.cattleinsurance.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class EnrollmentSyncDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "cattle_insurance_sync.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_SYNC_RECORDS = "enrollment_sync_records"

        const val COL_TASK_ID = "task_id"
        const val COL_FARMER_ID = "farmer_id"
        const val COL_FARMER_NAME = "farmer_name"
        const val COL_ANIMAL_ID = "animal_id"
        const val COL_APP_ID = "application_id"
        const val COL_DRAFT_JSON = "draft_data_json"
        const val COL_SYNC_STATE = "sync_state"
        const val COL_TIMESTAMP = "last_sync_timestamp"
        const val COL_ERROR_MSG = "error_message"
        const val COL_RETRY_COUNT = "retry_count"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_SYNC_RECORDS (
                $COL_TASK_ID TEXT PRIMARY KEY,
                $COL_FARMER_ID TEXT,
                $COL_FARMER_NAME TEXT,
                $COL_ANIMAL_ID TEXT,
                $COL_APP_ID TEXT,
                $COL_DRAFT_JSON TEXT,
                $COL_SYNC_STATE TEXT,
                $COL_TIMESTAMP INTEGER,
                $COL_ERROR_MSG TEXT,
                $COL_RETRY_COUNT INTEGER
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_SYNC_RECORDS")
        onCreate(db)
    }

    fun saveOrUpdateRecord(record: EnrollmentSyncRecord): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TASK_ID, record.taskId)
            put(COL_FARMER_ID, record.farmerId)
            put(COL_FARMER_NAME, record.farmerName)
            put(COL_ANIMAL_ID, record.animalId)
            put(COL_APP_ID, record.applicationId)
            put(COL_DRAFT_JSON, record.draftDataJson)
            put(COL_SYNC_STATE, record.syncState)
            put(COL_TIMESTAMP, record.lastSyncTimestamp)
            put(COL_ERROR_MSG, record.errorMessage)
            put(COL_RETRY_COUNT, record.retryCount)
        }

        val rows = db.update(
            TABLE_SYNC_RECORDS,
            values,
            "$COL_TASK_ID = ?",
            arrayOf(record.taskId)
        )

        return if (rows > 0) {
            true
        } else {
            val result = db.insert(TABLE_SYNC_RECORDS, null, values)
            result != -1L
        }
    }

    fun getRecordByTaskId(taskId: String): EnrollmentSyncRecord? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_SYNC_RECORDS,
            null,
            "$COL_TASK_ID = ?",
            arrayOf(taskId),
            null,
            null,
            null
        )

        return cursor.use {
            if (it.moveToFirst()) {
                EnrollmentSyncRecord(
                    taskId = it.getString(it.getColumnIndexOrThrow(COL_TASK_ID)),
                    farmerId = it.getString(it.getColumnIndexOrThrow(COL_FARMER_ID)) ?: "",
                    farmerName = it.getString(it.getColumnIndexOrThrow(COL_FARMER_NAME)) ?: "",
                    animalId = it.getString(it.getColumnIndexOrThrow(COL_ANIMAL_ID)) ?: "",
                    applicationId = it.getString(it.getColumnIndexOrThrow(COL_APP_ID)),
                    draftDataJson = it.getString(it.getColumnIndexOrThrow(COL_DRAFT_JSON)) ?: "",
                    syncState = it.getString(it.getColumnIndexOrThrow(COL_SYNC_STATE)) ?: EnrollmentSyncRecord.STATE_DRAFT,
                    lastSyncTimestamp = it.getLong(it.getColumnIndexOrThrow(COL_TIMESTAMP)),
                    errorMessage = it.getString(it.getColumnIndexOrThrow(COL_ERROR_MSG)),
                    retryCount = it.getInt(it.getColumnIndexOrThrow(COL_RETRY_COUNT))
                )
            } else {
                null
            }
        }
    }

    fun getAllRecords(): List<EnrollmentSyncRecord> {
        val list = mutableListOf<EnrollmentSyncRecord>()
        val db = readableDatabase
        val cursor = db.query(TABLE_SYNC_RECORDS, null, null, null, null, null, "$COL_TIMESTAMP DESC")

        cursor.use {
            while (it.moveToNext()) {
                list.add(
                    EnrollmentSyncRecord(
                        taskId = it.getString(it.getColumnIndexOrThrow(COL_TASK_ID)),
                        farmerId = it.getString(it.getColumnIndexOrThrow(COL_FARMER_ID)) ?: "",
                        farmerName = it.getString(it.getColumnIndexOrThrow(COL_FARMER_NAME)) ?: "",
                        animalId = it.getString(it.getColumnIndexOrThrow(COL_ANIMAL_ID)) ?: "",
                        applicationId = it.getString(it.getColumnIndexOrThrow(COL_APP_ID)),
                        draftDataJson = it.getString(it.getColumnIndexOrThrow(COL_DRAFT_JSON)) ?: "",
                        syncState = it.getString(it.getColumnIndexOrThrow(COL_SYNC_STATE)) ?: EnrollmentSyncRecord.STATE_DRAFT,
                        lastSyncTimestamp = it.getLong(it.getColumnIndexOrThrow(COL_TIMESTAMP)),
                        errorMessage = it.getString(it.getColumnIndexOrThrow(COL_ERROR_MSG)),
                        retryCount = it.getInt(it.getColumnIndexOrThrow(COL_RETRY_COUNT))
                    )
                )
            }
        }
        return list
    }

    fun getPendingRecords(): List<EnrollmentSyncRecord> {
        return getAllRecords().filter {
            it.syncState == EnrollmentSyncRecord.STATE_PENDING_SYNC ||
                    it.syncState == EnrollmentSyncRecord.STATE_FAILED ||
                    it.syncState == EnrollmentSyncRecord.STATE_SYNCING
        }
    }

    fun updateSyncState(
        taskId: String,
        state: String,
        appId: String? = null,
        errorMessage: String? = null
    ) {
        val existing = getRecordByTaskId(taskId) ?: return
        val updated = existing.copy(
            syncState = state,
            applicationId = appId ?: existing.applicationId,
            errorMessage = errorMessage,
            lastSyncTimestamp = System.currentTimeMillis(),
            retryCount = if (state == EnrollmentSyncRecord.STATE_FAILED) existing.retryCount + 1 else existing.retryCount
        )
        saveOrUpdateRecord(updated)
    }

    fun getPendingCount(): Int {
        return getAllRecords().count {
            it.syncState == EnrollmentSyncRecord.STATE_PENDING_SYNC || it.syncState == EnrollmentSyncRecord.STATE_FAILED
        }
    }

    fun getSyncedCount(): Int {
        return getAllRecords().count { it.syncState == EnrollmentSyncRecord.STATE_SYNCED }
    }

    fun getFailedCount(): Int {
        return getAllRecords().count { it.syncState == EnrollmentSyncRecord.STATE_FAILED }
    }
}
