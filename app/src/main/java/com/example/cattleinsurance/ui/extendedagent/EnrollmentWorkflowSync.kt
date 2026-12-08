package com.example.cattleinsurance.ui.extendedagent

import com.example.cattleinsurance.di.ServiceLocator
import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.model.WorkflowResponse
import com.google.gson.JsonObject

/** Keeps the local, offline-capable draft and the live workflow checklist in sync. */
object EnrollmentWorkflowSync {
    suspend fun complete(taskId: String, step: String, data: JsonObject = JsonObject()): Resource<WorkflowResponse> =
        ServiceLocator.getWorkflowRepository().action(
            taskId,
            WorkflowActionRequest(action = "SAVE_ENROLLMENT_STEP", stepKey = step, isComplete = true, result = data)
        )
}
