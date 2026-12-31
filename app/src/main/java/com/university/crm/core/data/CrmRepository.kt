package com.university.crm.core.data

import com.university.crm.core.model.AnalyticsOverview
import com.university.crm.core.model.ApplicationStatus
import com.university.crm.core.model.AssignmentLedgerEntry
import com.university.crm.core.model.AttemptEligibility
import com.university.crm.core.model.AttendanceShift
import com.university.crm.core.model.AuditLogEntry
import com.university.crm.core.model.AuthSession
import com.university.crm.core.model.AutoAssignMonitorSnapshot
import com.university.crm.core.model.BenchmarkTarget
import com.university.crm.core.model.BenchmarkTargetType
import com.university.crm.core.model.BulkImportJob
import com.university.crm.core.model.CallRecord
import com.university.crm.core.model.CallSubStatus
import com.university.crm.core.model.CounsellorMonitorRow
import com.university.crm.core.model.DlqEvent
import com.university.crm.core.model.EmailTemplate
import com.university.crm.core.model.EmailThread
import com.university.crm.core.model.EscalatedLead
import com.university.crm.core.model.ExportFormat
import com.university.crm.core.model.ExportJob
import com.university.crm.core.model.FeatureEntitlement
import com.university.crm.core.model.FeePaymentRecord
import com.university.crm.core.model.FollowUpItem
import com.university.crm.core.model.FunnelStage
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.LeadTimelineEvent
import com.university.crm.core.model.LoginOutcome
import com.university.crm.core.model.NotificationItem
import com.university.crm.core.model.OfficeLocation
import com.university.crm.core.model.OrganizationDetail
import com.university.crm.core.model.PipelineStage
import com.university.crm.core.model.PipelineSubStatus
import com.university.crm.core.model.QuickIngestRequest
import com.university.crm.core.model.ReferralRequest
import com.university.crm.core.model.SavedFeePitch
import com.university.crm.core.model.SettingEntry
import com.university.crm.core.model.StatusDistributionItem
import com.university.crm.core.model.StudentApplication
import com.university.crm.core.model.StudentDocument
import com.university.crm.core.model.TeamInfo
import com.university.crm.core.model.TelephonyConfig
import com.university.crm.core.model.TimeSeriesPoint
import com.university.crm.core.model.TrustedDevice
import com.university.crm.core.model.University
import com.university.crm.core.model.UniversityPushConfig
import com.university.crm.core.model.UserProfile
import com.university.crm.core.model.UserRole
import com.university.crm.core.model.VideoSessionItem
import com.university.crm.core.model.WalkInItem
import com.university.crm.core.model.WalkInPurpose
import com.university.crm.core.model.WebhookIntegration
import kotlinx.coroutines.flow.StateFlow

/**
 * Single reactive repository contract for all CRM modules across UI layers.
 * Supports full in-memory realistic mock mode AND toggleable live REST API mode.
 */
interface CrmRepository {
    // Session & Mode
    val currentSession: StateFlow<AuthSession?>
    val currentRole: StateFlow<UserRole?>
    val useLiveApi: StateFlow<Boolean>
    val trustedDevices: StateFlow<List<TrustedDevice>>

    // Reactive Data Streams (all mutations update these StateFlows immediately)
    val leads: StateFlow<List<LeadDto>>
    val activeCall: StateFlow<CallRecord?>
    val calls: StateFlow<List<CallRecord>>
    val notifications: StateFlow<List<NotificationItem>>
    val followUps: StateFlow<List<FollowUpItem>>
    val walkIns: StateFlow<List<WalkInItem>>
    val videoSessions: StateFlow<List<VideoSessionItem>>
    val emailThreads: StateFlow<List<EmailThread>>
    val emailTemplates: StateFlow<List<EmailTemplate>>
    val bulkImports: StateFlow<List<BulkImportJob>>
    val assignmentLedger: StateFlow<List<AssignmentLedgerEntry>>
    val autoAssignMonitor: StateFlow<AutoAssignMonitorSnapshot>
    val escalations: StateFlow<List<EscalatedLead>>
    val universities: StateFlow<List<University>>
    val savedFeePitches: StateFlow<List<SavedFeePitch>>
    val feePayments: StateFlow<List<FeePaymentRecord>>
    val applications: StateFlow<List<StudentApplication>>
    val documents: StateFlow<List<StudentDocument>>
    val officeLocation: StateFlow<OfficeLocation>
    val currentAttendance: StateFlow<AttendanceShift>
    val teamAttendance: StateFlow<List<AttendanceShift>>
    val analyticsOverview: StateFlow<AnalyticsOverview>
    val funnelStages: StateFlow<List<FunnelStage>>
    val timeSeries: StateFlow<List<TimeSeriesPoint>>
    val statusDistribution: StateFlow<List<StatusDistributionItem>>
    val counsellorMonitor: StateFlow<List<CounsellorMonitorRow>>
    val benchmarks: StateFlow<List<BenchmarkTarget>>
    val exports: StateFlow<List<ExportJob>>
    val organizations: StateFlow<List<OrganizationDetail>>
    val entitlements: StateFlow<List<FeatureEntitlement>>
    val referralRequests: StateFlow<List<ReferralRequest>>
    val users: StateFlow<List<UserProfile>>
    val teams: StateFlow<List<TeamInfo>>
    val auditLogs: StateFlow<List<AuditLogEntry>>
    val settings: StateFlow<List<SettingEntry>>
    val telephonyConfig: StateFlow<TelephonyConfig>
    val webhookIntegrations: StateFlow<List<WebhookIntegration>>
    val universityPushConfigs: StateFlow<List<UniversityPushConfig>>
    val dlqEvents: StateFlow<List<DlqEvent>>

    // Auth & Device Trust
    fun setLiveApiEnabled(enabled: Boolean)
    suspend fun login(email: String, password: String): LoginOutcome
    suspend fun verifyOtp(challengeId: String, passcode: String, trustDevice: Boolean = true): LoginOutcome
    suspend fun setPermanentPassword(resetToken: String, newPassword: String): LoginOutcome
    suspend fun logout()
    suspend fun revokeTrustedDevice(deviceId: String)

    // Leads & Pipeline
    suspend fun ingestLead(request: QuickIngestRequest): Result<LeadDto>
    suspend fun transitionLeadPipeline(
        leadId: String,
        toStage: PipelineStage,
        subStatus: PipelineSubStatus? = null,
        callSubStatus: CallSubStatus? = null,
        remarks: String,
    ): Result<Unit>
    suspend fun updateLeadCategory(leadId: String, category: LeadCategory)
    suspend fun deferLead(leadId: String)
    suspend fun assignLead(leadId: String, counsellorId: String, counsellorName: String, teamName: String)
    suspend fun getLeadTimeline(leadId: String): List<LeadTimelineEvent>
    suspend fun getAttemptEligibility(leadId: String): AttemptEligibility
    suspend fun triggerBulkImport(fileName: String, estimatedRows: Int): BulkImportJob
    suspend fun toggleTeamAutoAssign(teamId: String)

    // Calls & Comms
    suspend fun initiateCall(leadId: String): Result<CallRecord>
    suspend fun endActiveCall(disposition: String, remarks: String)
    suspend fun markManualCallAttempt(leadId: String, connected: Boolean)
    suspend fun markNotificationRead(notificationId: String)
    suspend fun markAllNotificationsRead()
    suspend fun scheduleFollowUp(leadId: String, notes: String, istTimeLabel: String): FollowUpItem
    suspend fun completeFollowUp(followUpId: String, remarks: String)
    suspend fun registerWalkIn(leadId: String, purpose: WalkInPurpose): WalkInItem
    suspend fun updateWalkInStatus(walkInId: String, nextStatus: String, remarks: String? = null)
    suspend fun scheduleVideoSession(leadId: String, startTime: String, endTime: String, notes: String): VideoSessionItem
    suspend fun completeVideoSession(sessionId: String, durationMinutes: Int, remarks: String)
    suspend fun sendEmailReply(threadId: String, body: String, isAiDraft: Boolean = false)

    // Catalog, Fees, Applications & Documents
    suspend fun saveFeePitch(pitch: SavedFeePitch)
    suspend fun updateApplicationStatus(applicationId: String, nextStatus: ApplicationStatus, remarks: String): Result<Unit>
    suspend fun verifyDocument(documentId: String)
    suspend fun rejectDocument(documentId: String, reason: String): Result<Unit>

    // Attendance, Analytics, Exports & Admin
    suspend fun startShift(): AttendanceShift
    suspend fun startBreak(): AttendanceShift
    suspend fun endBreak(): AttendanceShift
    suspend fun endShift(): AttendanceShift
    suspend fun updateBenchmark(type: BenchmarkTargetType, newTarget: Int)
    suspend fun createExportJob(format: ExportFormat): Result<ExportJob>
    suspend fun updateSetting(key: String, newValue: String)
    suspend fun toggleEntitlement(key: String)
    suspend fun retryDlqEvent(eventId: String)
    suspend fun updateTelephonyProvider(provider: String, callerId: String)
}
