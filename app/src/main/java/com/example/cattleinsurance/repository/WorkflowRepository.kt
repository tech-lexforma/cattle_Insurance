package com.example.cattleinsurance.repository

import com.example.cattleinsurance.model.Resource
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.model.WorkflowCreateRequest
import com.example.cattleinsurance.model.WorkflowResponse
import com.example.cattleinsurance.model.WorkflowCaseDto
import com.example.cattleinsurance.model.WorkflowTaskDto
import com.example.cattleinsurance.model.WorkflowPolicyDto
import com.example.cattleinsurance.model.WorkflowDocumentDto
import com.example.cattleinsurance.model.DiseaseHeatmapData
import com.example.cattleinsurance.model.SeniorPersonDto
import com.example.cattleinsurance.model.SeniorPersonActionRequest
import com.example.cattleinsurance.model.AttenderAnimalInfo
import com.example.cattleinsurance.model.AttenderFarmerInfo
import com.example.cattleinsurance.network.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Single live API gateway for every role's workflow queue and mutations. */
class WorkflowRepository {
    private val api = RetrofitInstance.apiInterface

    suspend fun queue(queue: String = "mine"): Resource<WorkflowResponse> = call { api.getWorkflowCases(queue) }
    suspend fun attenderAnimal(earTag: String): Resource<AttenderAnimalInfo> = when (val result = call {
        api.getOfficeAttenderLookup(lookup = "animal", earTag = earTag)
    }) {
        is Resource.Success -> try {
            val item = result.data.data?.takeIf { it.isJsonObject }?.asJsonObject
                ?: return Resource.Error("Animal details were not returned")
            Resource.Success(AttenderAnimalInfo(
                earTagNumber = item.string("ear_tag_number"),
                animalName = item.string("animal_name"),
                registrationId = item.string("registration_id"),
                species = item.string("species"), breed = item.string("breed"), age = item.string("age"),
                farmerName = item.string("farmer_name"), farmerId = item.string("farmer_id"),
                village = item.string("village"), society = item.string("society"),
                insuranceStatus = item.string("insurance_status"), policyNumber = item.nullableString("policy_number")
            ))
        } catch (error: Exception) { Resource.Error(error.message ?: "Invalid animal details", error) }
        is Resource.Error -> Resource.Error(result.message, result.cause)
        Resource.Loading -> Resource.Loading
    }
    suspend fun attenderFarmers(query: String): Resource<List<AttenderFarmerInfo>> = when (val result = call {
        api.getOfficeAttenderLookup(lookup = "farmers", query = query)
    }) {
        is Resource.Success -> try {
            Resource.Success(result.data.data?.takeIf { it.isJsonArray }?.asJsonArray?.map { raw ->
                val item = raw.asJsonObject
                AttenderFarmerInfo(item.string("farmer_id"), item.string("farmer_name"), item.string("mobile"), item.string("village"), item.string("society"))
            } ?: emptyList())
        } catch (error: Exception) { Resource.Error(error.message ?: "Invalid farmer details", error) }
        is Resource.Error -> Resource.Error(result.message, result.cause)
        Resource.Loading -> Resource.Loading
    }
    suspend fun case(caseId: String): Resource<WorkflowCaseDto> = when (val result = call { api.getWorkflowCase(caseId) }) {
        is Resource.Success -> try {
            val raw = result.data.data?.takeIf { it.isJsonObject }?.asJsonObject
                ?: return Resource.Error("Case details were not returned")
            Resource.Success(parseCase(raw))
        } catch (error: Exception) {
            Resource.Error(error.message ?: "Invalid case details", error)
        }
        is Resource.Error -> Resource.Error(result.message, result.cause)
        Resource.Loading -> Resource.Loading
    }
    suspend fun seniorMpcsQueue(mpcsId: Long): Resource<List<WorkflowCaseDto>> = mapCases(call { api.getSeniorMpcsCases(mpcsId) })
    suspend fun heatmap(mpcsId: Long? = null): Resource<DiseaseHeatmapData> = when (val result = call { api.getDiseaseHeatmap(mpcsId) }) {
        is Resource.Success -> try {
            Resource.Success(com.google.gson.Gson().fromJson(result.data.data, DiseaseHeatmapData::class.java))
        } catch (error: Exception) {
            Resource.Error(error.message ?: "Invalid heatmap response", error)
        }
        is Resource.Error -> Resource.Error(result.message, result.cause)
        Resource.Loading -> Resource.Loading
    }

    suspend fun mappedQueue(queue: String = "mine"): Resource<List<WorkflowCaseDto>> {
        return mapCases(queue(queue))
    }
    private fun mapCases(result: Resource<WorkflowResponse>): Resource<List<WorkflowCaseDto>> {
        return when (result) {
            is Resource.Success -> Resource.Success(
                result.data.data?.takeIf { it.isJsonArray }?.asJsonArray?.mapNotNull { item ->
                    val c = item.asJsonObject
                    parseCase(c)
                } ?: emptyList()
            )
            is Resource.Error -> Resource.Error(result.message, result.cause)
            Resource.Loading -> Resource.Loading
        }
    }

    private fun parseCase(c: com.google.gson.JsonObject): WorkflowCaseDto {
        val tasks = c.getAsJsonArray("workflow_tasks")?.map { raw ->
            val t = raw.asJsonObject
            WorkflowTaskDto(
                t.string("id"), t.string("task_type"), t.string("status"),
                t.string("assigned_role"), t.nullableString("assigned_user_id"),
                t.get("result")?.takeIf { it.isJsonObject }?.asJsonObject
            )
        } ?: emptyList()
        val documents = c.getAsJsonArray("workflow_documents")?.mapNotNull { raw ->
            val document = raw.asJsonObject
            document.nullableString("id")?.let {
                WorkflowDocumentDto(it, document.nullableString("url"), document.nullableString("content_type"), document.nullableString("storage_path"))
            }
        } ?: emptyList()
        return WorkflowCaseDto(
            c.string("id"), c.string("case_number"), c.string("case_type"),
            c.string("farmer_id"), c.string("animal_id"), c.string("status"),
            c.string("owner_role"), c.nullableString("due_at") ?: c.nullableString("scheduled_at"), c.nullableString("notes"), c.string("created_at"), tasks,
            c.nullableString("farmer_name"), c.nullableString("farmer_phone"),
            c.nullableString("farmer_code"), c.nullableLong("farmer_mpcs_id"),
            c.nullableString("animal_tag_number"),
            c.nullableString("farmer_village_name"), c.nullableString("farmer_mpcs_name"),
            c.nullableString("animal_species"), c.nullableString("animal_breed"), c.nullableString("animal_age"),
            c.nullableString("assigned_vet_name"), c.nullableString("assigned_vet_code"), c.nullableString("edit_reason"),
            c.getAsJsonArray("edit_sections")?.mapNotNull { it.takeUnless { value -> value.isJsonNull }?.asString } ?: emptyList(),
            c.nullableString("camp_review_status"),
            c.nullableString("camp_incharge_name"),
            c.get("quote")?.takeIf { it.isJsonObject }?.asJsonObject?.nullableString("request_purpose"),
            c.get("policy")?.takeUnless { it.isJsonNull }?.asJsonObject?.let { policy ->
                WorkflowPolicyDto(policy.nullableString("policy_number"), policy.nullableDouble("sum_insured"),
                    policy.nullableDouble("premium_paid"), policy.nullableString("coverage_type"),
                    policy.nullableString("valid_until"), policy.nullableString("status"))
            },
            documents,
            c.nullableDouble("approved_amount"),
            c.nullableDouble("claim_amount") ?: c.nullableDouble("amount"),
            c.nullableString("payment_status"),
            c.nullableString("approved_at"),
            c.nullableString("final_decision_at"),
            c.nullableString("updated_at")
        )
    }
    suspend fun create(request: WorkflowCreateRequest): Resource<WorkflowResponse> = call { api.createWorkflowCase(request) }
    suspend fun action(caseId: String, request: WorkflowActionRequest): Resource<WorkflowResponse> =
        call { api.performWorkflowAction(caseId, request) }
    suspend fun uploadEvidence(caseId: okhttp3.RequestBody, evidence: okhttp3.MultipartBody.Part): Resource<WorkflowResponse> =
        call { api.uploadWorkflowEvidence(caseId, evidence) }

    suspend fun seniorPeople(mpcsId: Long, roleId: Int): Resource<List<SeniorPersonDto>> = when (val result = call { api.getSeniorPeople(mpcsId, roleId) }) {
        is Resource.Success -> try {
            val rows = result.data.data?.takeIf { it.isJsonArray }?.asJsonArray?.mapNotNull { raw ->
                val item = raw.asJsonObject
                SeniorPersonDto(item.string("id"), item.string("name"), item.nullableString("phone"), item.nullableString("code"), item.string("role_name"),
                    item.get("is_active")?.takeUnless { it.isJsonNull }?.asBoolean ?: false,
                    item.get("active_assignments")?.takeUnless { it.isJsonNull }?.asInt ?: 0,
                    item.get("in_progress")?.takeUnless { it.isJsonNull }?.asInt ?: 0,
                    item.get("completed_work")?.takeUnless { it.isJsonNull }?.asInt ?: 0)
            } ?: emptyList()
            Resource.Success(rows)
        } catch (e: Exception) { Resource.Error(e.message ?: "Invalid people response", e) }
        is Resource.Error -> Resource.Error(result.message, result.cause)
        Resource.Loading -> Resource.Loading
    }

    suspend fun setSeniorPersonActive(mpcsId: Long, userId: String, isActive: Boolean): Resource<WorkflowResponse> =
        call { api.updateSeniorPerson(mpcsId, SeniorPersonActionRequest(userId = userId, isActive = isActive)) }
    suspend fun updateSeniorPersonProfile(mpcsId: Long, userId: String, name: String, phone: String): Resource<WorkflowResponse> =
        call { api.updateSeniorPerson(mpcsId, SeniorPersonActionRequest(action = "UPDATE_PROFILE", userId = userId, fullName = name, phone = phone)) }

    private suspend fun call(block: suspend () -> retrofit2.Response<WorkflowResponse>): Resource<WorkflowResponse> =
        withContext(Dispatchers.IO) {
            try {
                val response = block()
                val body = response.body()
                if (response.isSuccessful && body?.success == true) Resource.Success(body)
                else if (response.code() == 401) {
                    Resource.Error("Your session has expired. Please sign in again.")
                } else Resource.Error(body?.error ?: "Workflow request failed (${response.code()})")
            } catch (error: Exception) {
                Resource.Error(error.message ?: "Unable to reach workflow service", error)
            }
        }
}

private fun com.google.gson.JsonObject.string(name: String) = get(name)?.takeUnless { it.isJsonNull }?.asString.orEmpty()
private fun com.google.gson.JsonObject.nullableString(name: String) = get(name)?.takeUnless { it.isJsonNull }?.asString
private fun com.google.gson.JsonObject.nullableLong(name: String) = get(name)?.takeUnless { it.isJsonNull }?.asLong
private fun com.google.gson.JsonObject.nullableDouble(name: String) = get(name)?.takeUnless { it.isJsonNull }?.asDouble
