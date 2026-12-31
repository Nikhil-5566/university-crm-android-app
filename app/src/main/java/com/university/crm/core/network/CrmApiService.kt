package com.university.crm.core.network

import com.university.crm.core.model.AnalyticsOverview
import com.university.crm.core.model.AssignmentLedgerEntry
import com.university.crm.core.model.AttemptEligibility
import com.university.crm.core.model.AuditLogEntry
import com.university.crm.core.model.AutoAssignMonitorSnapshot
import com.university.crm.core.model.BenchmarkTarget
import com.university.crm.core.model.CallRecord
import com.university.crm.core.model.EscalatedLead
import com.university.crm.core.model.FeePaymentRecord
import com.university.crm.core.model.FollowUpItem
import com.university.crm.core.model.LoginRequest
import com.university.crm.core.model.NotificationItem
import com.university.crm.core.model.OtpVerifyRequest
import com.university.crm.core.model.PermanentPasswordRequest
import com.university.crm.core.model.QuickIngestRequest
import com.university.crm.core.model.SettingEntry
import com.university.crm.core.model.StudentApplication
import com.university.crm.core.model.StudentDocument
import com.university.crm.core.model.TelephonyConfig
import com.university.crm.core.model.University
import com.university.crm.core.model.VideoSessionItem
import com.university.crm.core.model.WalkInItem
import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class ApiLoginResponse(
    val mfaRequired: Boolean = false,
    val mfaToken: String? = null,
    val accessToken: String? = null,
    val passwordChangeRequired: Boolean = false,
    val resetToken: String? = null,
    val role: String? = null,
    val displayName: String? = null,
)

@Serializable
data class ApiStatusResponse(
    val status: String,
    val message: String? = null,
)

@Serializable
data class ApiCallInitiateRequest(
    val leadId: String,
)

@Serializable
data class ApiLeadStatusUpdateRequest(
    val status: String,
    val subStatus: String? = null,
    val callSubStatus: String? = null,
    val remarks: String,
    val lossReasonId: String? = null,
)

@Serializable
data class ApiDocRejectRequest(
    val rejectionReason: String,
)

@Serializable
data class ApiSettingUpdateRequest(
    val key: String,
    val value: String,
)

/**
 * Retrofit contract mapped 1:1 to backend `/api/v1/*` routes documented in `docs/map/01..05`.
 */
interface CrmApiService {
    // Health
    @GET("/healthz")
    suspend fun healthz(): Response<ApiStatusResponse>

    // Auth & Identity
    @POST("/api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiLoginResponse>

    @POST("/api/v1/auth/mfa/verify")
    suspend fun verifyMfa(@Body request: OtpVerifyRequest): Response<ApiLoginResponse>

    @POST("/api/v1/auth/set-permanent-password")
    suspend fun setPermanentPassword(@Body request: PermanentPasswordRequest): Response<ApiLoginResponse>

    @POST("/api/v1/auth/logout")
    suspend fun logout(): Response<ApiStatusResponse>

    // Leads & Pipeline
    @POST("/api/v1/leads")
    suspend fun createLead(@Body request: QuickIngestRequest): Response<ApiStatusResponse>

    @POST("/api/v1/leads/{id}/status")
    suspend fun updateLeadStatus(
        @Path("id") leadId: String,
        @Body request: ApiLeadStatusUpdateRequest,
    ): Response<ApiStatusResponse>

    @POST("/api/v1/leads/{id}/defer")
    suspend fun deferLead(@Path("id") leadId: String): Response<ApiStatusResponse>

    @GET("/api/v1/leads/{id}/attempts/eligibility")
    suspend fun getLeadAttemptEligibility(@Path("id") leadId: String): Response<AttemptEligibility>

    @GET("/api/v1/assignments/ledger")
    suspend fun getAssignmentLedger(): Response<List<AssignmentLedgerEntry>>

    @GET("/api/v1/admin/auto-assign/monitor")
    suspend fun getAutoAssignMonitor(): Response<AutoAssignMonitorSnapshot>

    @GET("/api/v1/escalations")
    suspend fun getEscalations(): Response<List<EscalatedLead>>

    // Calls & Recordings (Rule S1: sends lead_id only)
    @POST("/api/v1/calls/initiate")
    suspend fun initiateCall(@Body request: ApiCallInitiateRequest): Response<CallRecord>

    // Notifications
    @GET("/api/v1/notifications")
    suspend fun listNotifications(): Response<List<NotificationItem>>

    @POST("/api/v1/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: String): Response<ApiStatusResponse>

    @POST("/api/v1/notifications/read-all")
    suspend fun markAllNotificationsRead(): Response<ApiStatusResponse>

    // Follow-Ups, Walk-Ins, Video Sessions
    @GET("/api/v1/followups/agenda")
    suspend fun getFollowUpAgenda(@Query("view") view: String = "day"): Response<List<FollowUpItem>>

    @GET("/api/v1/walkins")
    suspend fun listWalkIns(): Response<List<WalkInItem>>

    @GET("/api/v1/video-sessions")
    suspend fun listVideoSessions(): Response<List<VideoSessionItem>>

    // Catalog, Fees, Applications & Documents
    @GET("/api/v1/reference/options")
    suspend fun getReferenceOptions(@Query("compact") compact: Boolean = false): Response<List<University>>

    @GET("/api/v1/admin/fee-payments")
    suspend fun listFeePayments(): Response<List<FeePaymentRecord>>

    @GET("/api/v1/applications")
    suspend fun listApplications(): Response<List<StudentApplication>>

    @GET("/api/v1/applications/{id}/documents")
    suspend fun listApplicationDocuments(@Path("id") appId: String): Response<List<StudentDocument>>

    @POST("/api/v1/documents/{id}/verify")
    suspend fun verifyDocument(@Path("id") docId: String): Response<ApiStatusResponse>

    @POST("/api/v1/documents/{id}/reject")
    suspend fun rejectDocument(
        @Path("id") docId: String,
        @Body body: ApiDocRejectRequest,
    ): Response<ApiStatusResponse>

    // Analytics, Benchmarks, Audit, Settings & Telephony
    @GET("/api/v1/analytics/overview")
    suspend fun getAnalyticsOverview(): Response<AnalyticsOverview>

    @GET("/api/v1/benchmarks")
    suspend fun getBenchmarks(): Response<List<BenchmarkTarget>>

    @GET("/api/v1/audit-logs")
    suspend fun getAuditLogs(@Query("date") date: String? = null): Response<List<AuditLogEntry>>

    @GET("/api/v1/settings")
    suspend fun listSettings(): Response<List<SettingEntry>>

    @PUT("/api/v1/settings")
    suspend fun updateSetting(@Body request: ApiSettingUpdateRequest): Response<ApiStatusResponse>

    @GET("/api/v1/admin/telephony")
    suspend fun getTelephonyConfig(): Response<TelephonyConfig>

    @PATCH("/api/v1/admin/auto-assign/teams/{teamId}")
    suspend fun toggleTeamAutoAssign(@Path("teamId") teamId: String): Response<ApiStatusResponse>
}
