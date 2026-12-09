package com.example.cattleinsurance.network

import com.example.cattleinsurance.model.AnimalDetailResponse
import com.example.cattleinsurance.model.AnimalReferenceUpdateRequest
import com.example.cattleinsurance.model.AssignerWorkDetailResponse
import com.example.cattleinsurance.model.AssignerWorkResponse
import com.example.cattleinsurance.model.CancelRequestPayload
import com.example.cattleinsurance.model.CancelRequestResponse
import com.example.cattleinsurance.model.ClaimsResponse
import com.example.cattleinsurance.model.FarmerAnimalsResponse
import com.example.cattleinsurance.model.FarmerDashboardResponse
import com.example.cattleinsurance.model.FarmerRequestsResponse
import com.example.cattleinsurance.model.LoginRequest
import com.example.cattleinsurance.model.LoginResponse
import com.example.cattleinsurance.model.MpcsResponse
import com.example.cattleinsurance.model.OfficeAssistantProfileResponse
import com.example.cattleinsurance.model.ProfilePictureResponse
import com.example.cattleinsurance.model.ProfileResponse
import com.example.cattleinsurance.model.RegisterRequest
import com.example.cattleinsurance.model.RegisterResponse
import com.example.cattleinsurance.model.RequestDetailResponse
import com.example.cattleinsurance.model.SessionBootstrapResponse
import com.example.cattleinsurance.model.StaffLoginRequest
import com.example.cattleinsurance.model.StaffLoginResponse
import com.example.cattleinsurance.model.StaffRegisterRequest
import com.example.cattleinsurance.model.StaffRegisterResponse
import com.example.cattleinsurance.model.SubmitRequestResponse
import com.example.cattleinsurance.model.VillageResponse
import com.example.cattleinsurance.model.WorkflowActionRequest
import com.example.cattleinsurance.model.WorkflowCreateRequest
import com.example.cattleinsurance.model.WorkflowResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiInterface {

    @GET("bootstrap")
    suspend fun getSessionBootstrap(): Response<SessionBootstrapResponse>

    @GET("workflow")
    suspend fun getWorkflowCases(@Query("queue") queue: String = "mine"): Response<WorkflowResponse>

    @GET("workflow")
    suspend fun getOfficeAttenderLookup(
        @Query("lookup") lookup: String,
        @Query("ear_tag") earTag: String? = null,
        @Query("query") query: String? = null
    ): Response<WorkflowResponse>

    @GET("workflow/{caseId}")
    suspend fun getWorkflowCase(@Path("caseId") caseId: String): Response<WorkflowResponse>

    @GET("senior-cases")
    suspend fun getSeniorMpcsCases(@Query("mpcs_id") mpcsId: Long): Response<WorkflowResponse>

    @GET("disease-heatmap")
    suspend fun getDiseaseHeatmap(@Query("mpcs_id") mpcsId: Long? = null): Response<WorkflowResponse>

    @GET("senior-admin")
    suspend fun getSeniorPeople(@Query("mpcs_id") mpcsId: Long, @Query("role_id") roleId: Int): Response<WorkflowResponse>

    @POST("senior-admin")
    suspend fun updateSeniorPerson(@Query("mpcs_id") mpcsId: Long, @Body request: com.example.cattleinsurance.model.SeniorPersonActionRequest): Response<WorkflowResponse>

    @POST("workflow")
    suspend fun createWorkflowCase(@Body request: WorkflowCreateRequest): Response<WorkflowResponse>

    @POST("workflow/{caseId}/action")
    suspend fun performWorkflowAction(
        @Path("caseId") caseId: String,
        @Body request: WorkflowActionRequest
    ): Response<WorkflowResponse>

    @Multipart
    @POST("workflow-evidence")
    suspend fun uploadWorkflowEvidence(
        @Part("case_id") caseId: RequestBody,
        @Part evidenceFile: MultipartBody.Part
    ): Response<WorkflowResponse>

    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    // Staff Modules (Veterinarian, Extension Agent, Camp Incharge, Senior Officer)
    @POST("register")
    suspend fun registerVeterinarian(
        @Body request: StaffRegisterRequest
    ): Response<StaffRegisterResponse>

    @POST("login")
    suspend fun loginVeterinarian(
        @Body request: StaffLoginRequest
    ): Response<StaffLoginResponse>

    @POST("register")
    suspend fun registerExtensionAgent(
        @Body request: StaffRegisterRequest
    ): Response<StaffRegisterResponse>

    @POST("login")
    suspend fun loginExtensionAgent(
        @Body request: StaffLoginRequest
    ): Response<StaffLoginResponse>

    @POST("register")
    suspend fun registerCampIncharge(
        @Body request: StaffRegisterRequest
    ): Response<StaffRegisterResponse>

    @POST("login")
    suspend fun loginCampIncharge(
        @Body request: StaffLoginRequest
    ): Response<StaffLoginResponse>

    @POST("register")
    suspend fun registerSeniorOfficer(
        @Body request: StaffRegisterRequest
    ): Response<StaffRegisterResponse>

    @POST("login")
    suspend fun loginSeniorOfficer(
        @Body request: StaffLoginRequest
    ): Response<StaffLoginResponse>

    // Office Attender (Reporter) Authentication
    @POST("register")
    suspend fun registerReporter(
        @Body request: StaffRegisterRequest
    ): Response<StaffRegisterResponse>

    @POST("login")
    suspend fun loginReporter(
        @Body request: StaffLoginRequest
    ): Response<StaffLoginResponse>

    // Office Assistant Works & Work Details
    @GET("assigner-work")
    suspend fun getAssignerWorks(
        @Header("X-User-Code") userCode: String,
        @Header("Authorization") authorization: String? = null
    ): Response<AssignerWorkResponse>

    @GET("assigner-work/{workId}")
    suspend fun getAssignerWorkDetail(
        @Header("X-User-Code") userCode: String,
        @Path("workId") workId: String,
        @Header("Authorization") authorization: String? = null
    ): Response<AssignerWorkDetailResponse>

    // Office Assistant Profile
    @GET("office-assistant-profile")
    suspend fun getOfficeAssistantProfile(
        @Header("X-User-Code") userCode: String,
        @Header("Authorization") authorization: String? = null
    ): Response<OfficeAssistantProfileResponse>

    // Supabase Assigner Endpoints
    @GET("assigner/dashboard")
    suspend fun getAssignerDashboard(): Response<com.example.cattleinsurance.model.AssignerDashboardResponse>

    @GET("assigner/requests")
    suspend fun getAssignerRequests(
        @Query("status") status: String? = null
    ): Response<com.example.cattleinsurance.model.AssignerRequestsResponse>

    @GET("assigner/requests/{requestId}")
    suspend fun getAssignerRequestDetail(
        @Path("requestId") requestId: String
    ): Response<com.example.cattleinsurance.model.AssignerRequestDetailResponse>

    @GET("assigner/personnel")
    suspend fun getAssignerPersonnel(
        @Query("role") role: String? = "all"
    ): Response<com.example.cattleinsurance.model.PersonnelListResponse>

    @POST("assigner/requests/{requestId}/personnel")
    suspend fun assignPersonnel(
        @Path("requestId") requestId: String,
        @Body payload: com.example.cattleinsurance.model.PersonnelPayload
    ): Response<com.example.cattleinsurance.model.AssignerGenericResponse<Any>>

    @GET("assigner/work/active")
    suspend fun getActiveWork(): Response<com.example.cattleinsurance.model.WorkCategoryResponse>

    @GET("assigner/work/pending")
    suspend fun getPendingWork(): Response<com.example.cattleinsurance.model.WorkCategoryResponse>

    @GET("assigner/work/completed")
    suspend fun getCompletedWork(): Response<com.example.cattleinsurance.model.WorkCategoryResponse>

    @GET("assigner/work/history")
    suspend fun getHistoryWork(): Response<com.example.cattleinsurance.model.WorkCategoryResponse>

    @GET("assigner/work/{workId}")
    suspend fun getWorkDetail(
        @Path("workId") workId: String
    ): Response<com.example.cattleinsurance.model.AssignerWorkDetailResponse>

    @POST("assigner/requests/{requestId}/emergency")
    suspend fun markEmergency(
        @Path("requestId") requestId: String
    ): Response<com.example.cattleinsurance.model.AssignerGenericResponse<Any>>

    @POST("assigner/requests/{requestId}/distribute")
    suspend fun distributeSupportingPersonnel(
        @Path("requestId") requestId: String,
        @Body payload: com.example.cattleinsurance.model.PersonnelPayload
    ): Response<com.example.cattleinsurance.model.AssignerGenericResponse<Any>>

    @GET("assigner/requests/{requestId}/assignments")
    suspend fun getAssignmentDetails(
        @Path("requestId") requestId: String
    ): Response<com.example.cattleinsurance.model.AssignmentDetailsResponse>

    @GET("assigner/requests/{requestId}/history")
    suspend fun getAssignmentHistory(
        @Path("requestId") requestId: String
    ): Response<com.example.cattleinsurance.model.AuditHistoryResponse>

    @POST("assigner/requests/{requestId}/complete")
    suspend fun completePersonnelWork(
        @Path("requestId") requestId: String,
        @Body payload: com.example.cattleinsurance.model.PersonnelPayload
    ): Response<com.example.cattleinsurance.model.AssignerGenericResponse<Any>>

    @POST("assigner/requests/{requestId}/resolve")
    suspend fun resolveRequest(
        @Path("requestId") requestId: String
    ): Response<com.example.cattleinsurance.model.ResolveRequestResponse>

    @GET("villages")
    suspend fun getVillages(): Response<VillageResponse>

    @GET("mpcs")
    suspend fun getMpcs(@Query("village_id") villageId: Long? = null): Response<MpcsResponse>

    @Multipart
    @POST("profile-picture")
    suspend fun uploadProfilePicture(
        @Part("user_id") userId: RequestBody,
        @Part profile_picture: MultipartBody.Part
    ): Response<ProfilePictureResponse>

    @GET("profile")
    suspend fun getProfile(
        @Header("X-Farmer-Code") farmerCode: String
    ): Response<ProfileResponse>

    @GET("farmer-dashboard")
    suspend fun getFarmerDashboard(
        @Header("X-Farmer-Code") farmerCode: String
    ): Response<FarmerDashboardResponse>

    @GET("farmer-animals")
    suspend fun getFarmerAnimals(
        @Header("X-Farmer-Code") farmerCode: String
    ): Response<FarmerAnimalsResponse>

    @GET("farmer-requests")
    suspend fun getFarmerRequests(
        @Header("X-Farmer-Code") farmerCode: String
    ): Response<FarmerRequestsResponse>

    @GET("request-types")
    suspend fun getRequestTypes(): Response<com.example.cattleinsurance.model.RequestTypesResponse>

    @GET("claims")
    suspend fun getFarmerClaims(
        @Header("X-Farmer-Code") farmerCode: String
    ): Response<ClaimsResponse>

    @GET("connect-vet")
    suspend fun getAnimalDetails(
        @Header("X-Farmer-Code") farmerCode: String,
        @Query("animal_id") animalId: String
    ): Response<AnimalDetailResponse>

    @PATCH("connect-vet")
    suspend fun updateAnimalReferenceDetails(
        @Header("X-Farmer-Code") farmerCode: String,
        @Query("animal_id") animalId: String,
        @Body request: AnimalReferenceUpdateRequest
    ): Response<AnimalDetailResponse>

    @GET("farmer-requests/{requestId}")
    suspend fun getRequestDetail(
        @Header("X-Farmer-Code") farmerCode: String,
        @Path("requestId") requestId: String
    ): Response<RequestDetailResponse>

    @PATCH("farmer-requests/{requestId}")
    suspend fun cancelFarmerRequest(
        @Header("X-Farmer-Code") farmerCode: String,
        @Path("requestId") requestId: String,
        @Body payload: CancelRequestPayload = CancelRequestPayload()
    ): Response<CancelRequestResponse>

    @Multipart
    @POST("farmer-requests")
    suspend fun submitFarmerRequest(
        @Header("X-Farmer-Code") farmerCode: String,
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photoParts: List<MultipartBody.Part> = emptyList()
    ): Response<SubmitRequestResponse>
}
