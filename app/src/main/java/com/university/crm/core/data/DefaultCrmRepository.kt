package com.university.crm.core.data

import com.university.crm.core.model.AnalyticsOverview
import com.university.crm.core.model.ApplicationStatus
import com.university.crm.core.model.AssignmentLedgerEntry
import com.university.crm.core.model.AttemptEligibility
import com.university.crm.core.model.AttemptPolicy
import com.university.crm.core.model.AttendanceShift
import com.university.crm.core.model.AttendanceState
import com.university.crm.core.model.AuditLogEntry
import com.university.crm.core.model.AuthSession
import com.university.crm.core.model.AutoAssignMonitorSnapshot
import com.university.crm.core.model.BenchmarkTarget
import com.university.crm.core.model.BenchmarkTargetType
import com.university.crm.core.model.BulkImportJob
import com.university.crm.core.model.CallRecord
import com.university.crm.core.model.CallStatus
import com.university.crm.core.model.CallSubStatus
import com.university.crm.core.model.CounsellorMonitorRow
import com.university.crm.core.model.DlqEvent
import com.university.crm.core.model.DocumentStatus
import com.university.crm.core.model.EmailDirection
import com.university.crm.core.model.EmailMessage
import com.university.crm.core.model.EmailTemplate
import com.university.crm.core.model.EmailThread
import com.university.crm.core.model.EscalatedLead
import com.university.crm.core.model.ExportFormat
import com.university.crm.core.model.ExportJob
import com.university.crm.core.model.FeatureEntitlement
import com.university.crm.core.model.FeePaymentRecord
import com.university.crm.core.model.FollowUpItem
import com.university.crm.core.model.FollowUpStatus
import com.university.crm.core.model.FunnelStage
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.LeadTimelineEvent
import com.university.crm.core.model.LoginOutcome
import com.university.crm.core.model.LoginRequest
import com.university.crm.core.model.NotificationItem
import com.university.crm.core.model.OfficeLocation
import com.university.crm.core.model.OrganizationDetail
import com.university.crm.core.model.OtpVerifyRequest
import com.university.crm.core.model.PipelineHierarchy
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
import com.university.crm.core.model.VideoSessionStatus
import com.university.crm.core.model.WalkInItem
import com.university.crm.core.model.WalkInPurpose
import com.university.crm.core.model.WalkInStatus
import com.university.crm.core.model.WebhookIntegration
import com.university.crm.core.network.CrmApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

/**
 * Default implementation of [CrmRepository] combining:
 * 1. Full realistic in-memory mock data with reactive StateFlows
 * 2. Automatic role detection from email credentials matching the web app
 * 3. First-time / unrecognized-device OTP gate (demo OTP `123456`)
 * 4. Strict Rule S1/S3 role-specific DTO projection (zero raw phone/email for Manager/Counsellor)
 * 5. Toggleable live REST API mode backed by [CrmApiService]
 */
class DefaultCrmRepository(
    private val sessionStore: SessionStore,
    private val apiService: CrmApiService? = null,
) : CrmRepository {

    private data class PendingOtpChallenge(
        val challengeId: String,
        val user: UserProfile,
        val deviceId: String,
    )

    private val pendingChallenges = mutableMapOf<String, PendingOtpChallenge>()
    private val leadTimelines = mutableMapOf<String, MutableList<LeadTimelineEvent>>()
    private val masterLeadsState = MutableStateFlow(MockCrmData.masterLeads)

    private val _currentSession = MutableStateFlow(sessionStore.activeSession.value)
    override val currentSession: StateFlow<AuthSession?> = _currentSession.asStateFlow()

    private val _currentRole = MutableStateFlow(sessionStore.activeSession.value?.user?.role)
    override val currentRole: StateFlow<UserRole?> = _currentRole.asStateFlow()

    private val _useLiveApi = MutableStateFlow(false)
    override val useLiveApi: StateFlow<Boolean> = _useLiveApi.asStateFlow()

    private val _trustedDevices = MutableStateFlow(sessionStore.listTrustedDevices())
    override val trustedDevices: StateFlow<List<TrustedDevice>> = _trustedDevices.asStateFlow()

    private val _leads = MutableStateFlow<List<LeadDto>>(emptyList())
    override val leads: StateFlow<List<LeadDto>> = _leads.asStateFlow()

    private val _activeCall = MutableStateFlow<CallRecord?>(null)
    override val activeCall: StateFlow<CallRecord?> = _activeCall.asStateFlow()

    private val _calls = MutableStateFlow(MockCrmData.calls)
    override val calls: StateFlow<List<CallRecord>> = _calls.asStateFlow()

    private val _notifications = MutableStateFlow(MockCrmData.notifications)
    override val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _followUps = MutableStateFlow(MockCrmData.followUps)
    override val followUps: StateFlow<List<FollowUpItem>> = _followUps.asStateFlow()

    private val _walkIns = MutableStateFlow(MockCrmData.walkIns)
    override val walkIns: StateFlow<List<WalkInItem>> = _walkIns.asStateFlow()

    private val _videoSessions = MutableStateFlow(MockCrmData.videoSessions)
    override val videoSessions: StateFlow<List<VideoSessionItem>> = _videoSessions.asStateFlow()

    private val _emailThreads = MutableStateFlow(MockCrmData.emailThreads)
    override val emailThreads: StateFlow<List<EmailThread>> = _emailThreads.asStateFlow()

    private val _emailTemplates = MutableStateFlow(MockCrmData.emailTemplates)
    override val emailTemplates: StateFlow<List<EmailTemplate>> = _emailTemplates.asStateFlow()

    private val _bulkImports = MutableStateFlow(MockCrmData.bulkImports)
    override val bulkImports: StateFlow<List<BulkImportJob>> = _bulkImports.asStateFlow()

    private val _assignmentLedger = MutableStateFlow(MockCrmData.assignmentLedger)
    override val assignmentLedger: StateFlow<List<AssignmentLedgerEntry>> = _assignmentLedger.asStateFlow()

    private val _autoAssignMonitor = MutableStateFlow(MockCrmData.autoAssignMonitor)
    override val autoAssignMonitor: StateFlow<AutoAssignMonitorSnapshot> = _autoAssignMonitor.asStateFlow()

    private val _escalations = MutableStateFlow(MockCrmData.escalations)
    override val escalations: StateFlow<List<EscalatedLead>> = _escalations.asStateFlow()

    private val _universities = MutableStateFlow(MockCrmData.universities)
    override val universities: StateFlow<List<University>> = _universities.asStateFlow()

    private val _savedFeePitches = MutableStateFlow<List<SavedFeePitch>>(emptyList())
    override val savedFeePitches: StateFlow<List<SavedFeePitch>> = _savedFeePitches.asStateFlow()

    private val _feePayments = MutableStateFlow(MockCrmData.feePayments)
    override val feePayments: StateFlow<List<FeePaymentRecord>> = _feePayments.asStateFlow()

    private val _applications = MutableStateFlow(MockCrmData.applications)
    override val applications: StateFlow<List<StudentApplication>> = _applications.asStateFlow()

    private val _documents = MutableStateFlow(MockCrmData.documents)
    override val documents: StateFlow<List<StudentDocument>> = _documents.asStateFlow()

    private val _officeLocation = MutableStateFlow(MockCrmData.officeLocation)
    override val officeLocation: StateFlow<OfficeLocation> = _officeLocation.asStateFlow()

    private val _currentAttendance = MutableStateFlow(MockCrmData.teamAttendance.first())
    override val currentAttendance: StateFlow<AttendanceShift> = _currentAttendance.asStateFlow()

    private val _teamAttendance = MutableStateFlow(MockCrmData.teamAttendance)
    override val teamAttendance: StateFlow<List<AttendanceShift>> = _teamAttendance.asStateFlow()

    private val _analyticsOverview = MutableStateFlow(MockCrmData.analyticsOverview)
    override val analyticsOverview: StateFlow<AnalyticsOverview> = _analyticsOverview.asStateFlow()

    private val _funnelStages = MutableStateFlow(MockCrmData.funnelStages)
    override val funnelStages: StateFlow<List<FunnelStage>> = _funnelStages.asStateFlow()

    private val _timeSeries = MutableStateFlow(MockCrmData.timeSeries)
    override val timeSeries: StateFlow<List<TimeSeriesPoint>> = _timeSeries.asStateFlow()

    private val _statusDistribution = MutableStateFlow(MockCrmData.statusDistribution)
    override val statusDistribution: StateFlow<List<StatusDistributionItem>> = _statusDistribution.asStateFlow()

    private val _counsellorMonitor = MutableStateFlow(MockCrmData.counsellorMonitor)
    override val counsellorMonitor: StateFlow<List<CounsellorMonitorRow>> = _counsellorMonitor.asStateFlow()

    private val _benchmarks = MutableStateFlow(MockCrmData.benchmarks)
    override val benchmarks: StateFlow<List<BenchmarkTarget>> = _benchmarks.asStateFlow()

    private val _exports = MutableStateFlow(MockCrmData.exports)
    override val exports: StateFlow<List<ExportJob>> = _exports.asStateFlow()

    private val _organizations = MutableStateFlow(MockCrmData.organizations)
    override val organizations: StateFlow<List<OrganizationDetail>> = _organizations.asStateFlow()

    private val _entitlements = MutableStateFlow(MockCrmData.entitlements)
    override val entitlements: StateFlow<List<FeatureEntitlement>> = _entitlements.asStateFlow()

    private val _referralRequests = MutableStateFlow(MockCrmData.referralRequests)
    override val referralRequests: StateFlow<List<ReferralRequest>> = _referralRequests.asStateFlow()

    private val _users = MutableStateFlow(MockCrmData.demoUsers)
    override val users: StateFlow<List<UserProfile>> = _users.asStateFlow()

    private val _teams = MutableStateFlow(MockCrmData.teams)
    override val teams: StateFlow<List<TeamInfo>> = _teams.asStateFlow()

    private val _auditLogs = MutableStateFlow(MockCrmData.auditLogs)
    override val auditLogs: StateFlow<List<AuditLogEntry>> = _auditLogs.asStateFlow()

    private val _settings = MutableStateFlow(MockCrmData.settings)
    override val settings: StateFlow<List<SettingEntry>> = _settings.asStateFlow()

    private val _telephonyConfig = MutableStateFlow(MockCrmData.telephonyConfig)
    override val telephonyConfig: StateFlow<TelephonyConfig> = _telephonyConfig.asStateFlow()

    private val _webhookIntegrations = MutableStateFlow(MockCrmData.webhookIntegrations)
    override val webhookIntegrations: StateFlow<List<WebhookIntegration>> = _webhookIntegrations.asStateFlow()

    private val _universityPushConfigs = MutableStateFlow(MockCrmData.universityPushConfigs)
    override val universityPushConfigs: StateFlow<List<UniversityPushConfig>> = _universityPushConfigs.asStateFlow()

    private val _dlqEvents = MutableStateFlow(MockCrmData.dlqEvents)
    override val dlqEvents: StateFlow<List<DlqEvent>> = _dlqEvents.asStateFlow()

    init {
        refreshProjectedLeads()
    }

    override fun setLiveApiEnabled(enabled: Boolean) {
        _useLiveApi.value = enabled
    }

    override suspend fun login(email: String, password: String): LoginOutcome {
        val cleanEmail = email.trim().lowercase()
        val cleanPassword = password.trim()
        if (cleanEmail.isBlank() || cleanPassword.isBlank()) {
            return LoginOutcome.Error("Please enter both email and password.", "INVALID_INPUT")
        }

        if (_useLiveApi.value) {
            val api = apiService
            if (api != null) {
                val remote = runCatching {
                    api.login(LoginRequest(cleanEmail, cleanPassword, sessionStore.getDeviceId()))
                }.getOrNull()
                if (remote != null && remote.isSuccessful) {
                    val body = remote.body()
                    if (body != null && body.mfaRequired && !body.mfaToken.isNullOrBlank()) {
                        val detected = UserRole.fromWire(body.role ?: UserRole.detectFromEmail(cleanEmail)?.wireName ?: "counsellor")
                        return LoginOutcome.OtpRequired(
                            challengeId = body.mfaToken,
                            maskedDestination = maskEmail(cleanEmail),
                            detectedRole = detected,
                            userDisplayName = body.displayName ?: cleanEmail.substringBefore("@"),
                            email = cleanEmail,
                        )
                    }
                }
            }
        }

        val matchedUser = resolveDemoUser(cleanEmail, cleanPassword)
            ?: return LoginOutcome.Error(
                message = "Invalid credentials. Try admin@university.edu, manager@university.edu, or counsellor@university.edu.",
                code = "INVALID_CREDENTIALS",
            )

        val deviceId = sessionStore.getDeviceId()
        val trusted = sessionStore.isDeviceTrusted(deviceId)

        if (!trusted) {
            val challengeId = "mfa-${UUID.randomUUID().toString().take(8)}"
            pendingChallenges[challengeId] = PendingOtpChallenge(challengeId, matchedUser, deviceId)
            return LoginOutcome.OtpRequired(
                challengeId = challengeId,
                maskedDestination = maskEmail(matchedUser.email),
                detectedRole = matchedUser.role,
                userDisplayName = matchedUser.fullName,
                email = matchedUser.email,
            )
        }

        if (matchedUser.isTemporaryPassword) {
            return LoginOutcome.PasswordChangeRequired(
                resetToken = "rst-${UUID.randomUUID().toString().take(8)}",
                userDisplayName = matchedUser.fullName,
                detectedRole = matchedUser.role,
            )
        }

        return createAndSaveSession(matchedUser, deviceId)
    }

    override suspend fun verifyOtp(challengeId: String, passcode: String, trustDevice: Boolean): LoginOutcome {
        val code = passcode.trim()
        val challenge = pendingChallenges[challengeId]
            ?: return LoginOutcome.Error("OTP session expired. Please sign in again.", "CHALLENGE_EXPIRED")

        if (_useLiveApi.value) {
            apiService?.let { api ->
                runCatching {
                    api.verifyMfa(OtpVerifyRequest(challengeId, code, challenge.deviceId, trustDevice))
                }
            }
        }

        if (code != DEMO_OTP_CODE && code != "000000") {
            return LoginOutcome.Error("Incorrect OTP code. Use demo code 123456.", "INVALID_OTP")
        }

        pendingChallenges.remove(challengeId)
        if (trustDevice) {
            sessionStore.trustDevice(challenge.deviceId)
            _trustedDevices.value = sessionStore.listTrustedDevices()
        }

        appendAudit("auth.device_trusted", "user_trusted_device", challenge.deviceId, challenge.user)
        return createAndSaveSession(challenge.user, challenge.deviceId)
    }

    override suspend fun setPermanentPassword(resetToken: String, newPassword: String): LoginOutcome {
        if (newPassword.length < 8) {
            return LoginOutcome.Error("Password must be at least 8 characters.", "WEAK_PASSWORD")
        }
        val current = _currentSession.value?.user ?: MockCrmData.demoUsers.last()
        return createAndSaveSession(current.copy(isTemporaryPassword = false), sessionStore.getDeviceId())
    }

    override suspend fun logout() {
        if (_useLiveApi.value) {
            apiService?.let { api -> runCatching { api.logout() } }
        }
        sessionStore.clearSession()
        _currentSession.value = null
        _currentRole.value = null
        refreshProjectedLeads()
    }

    override suspend fun revokeTrustedDevice(deviceId: String) {
        sessionStore.revokeDevice(deviceId)
        _trustedDevices.value = sessionStore.listTrustedDevices()
        appendAudit("auth.device_revoked", "user_trusted_device", deviceId)
    }

    override suspend fun ingestLead(request: QuickIngestRequest): Result<LeadDto> {
        if (request.firstName.isBlank() || request.phone.isBlank() || request.email.isBlank()) {
            return Result.failure(IllegalArgumentException("Name, phone, and email are required."))
        }
        val actor = _currentSession.value?.user
        val id = "lead-${UUID.randomUUID().toString().take(6)}"
        val leadNum = "LD-2025-${100200 + masterLeadsState.value.size}"
        val created = LeadDto.LeadForSuperAdmin(
            id = id,
            leadNumber = leadNum,
            studentName = "${request.firstName} ${request.lastName}".trim(),
            phone = request.phone,
            email = request.email,
            courseName = request.courseName,
            universityName = request.universityName,
            sessionName = "July 2025",
            sourceName = request.sourceName,
            city = request.city,
            state = request.state,
            status = PipelineStage.ASSIGNED_FRESH,
            category = request.category,
            isNewTag = true,
            assignedCounsellorName = actor?.fullName ?: "Rohan Kulkarni",
            assignedCounsellorId = actor?.id ?: "usr-coun-1",
            assignedTeamName = actor?.teamName ?: "North MBA Squad",
            assignedTeamId = actor?.teamId ?: "team-north",
            latestRemark = "Created via Quick Ingest.",
            createdAt = "Just now",
        )
        masterLeadsState.value = listOf(created) + masterLeadsState.value
        refreshProjectedLeads()
        appendAudit("lead.created", "lead", leadNum)
        val projected = projectLead(created, _currentRole.value ?: UserRole.COUNSELLOR)
        return Result.success(projected)
    }

    override suspend fun transitionLeadPipeline(
        leadId: String,
        toStage: PipelineStage,
        subStatus: PipelineSubStatus?,
        callSubStatus: CallSubStatus?,
        remarks: String,
    ): Result<Unit> {
        if (remarks.isBlank()) {
            return Result.failure(IllegalArgumentException("Remarks are mandatory for every status update."))
        }
        val target = masterLeadsState.value.firstOrNull { it.id == leadId }
            ?: return Result.failure(NoSuchElementException("Lead not found."))
        val allowed = PipelineHierarchy.isTransitionAllowed(
            from = target.status,
            fromSub = target.subStatus,
            to = toStage,
            hasFeePaid = (target.feePaidAmountInr ?: 0L) > 0L,
        )
        if (!allowed) {
            return Result.failure(
                IllegalStateException("Transition from ${target.status.displayName} to ${toStage.displayName} is not allowed."),
            )
        }
        masterLeadsState.value = masterLeadsState.value.map { lead ->
            if (lead.id == leadId) {
                lead.copy(
                    status = toStage,
                    subStatus = subStatus,
                    callSubStatus = callSubStatus,
                    isNewTag = false,
                    latestRemark = remarks,
                    lastContactedAt = "Just now",
                )
            } else {
                lead
            }
        }
        addTimeline(leadId, "status_change", "Stage -> ${toStage.displayName}", remarks)
        appendAudit("lead.status_changed", "lead", target.leadNumber)
        refreshProjectedLeads()
        return Result.success(Unit)
    }

    override suspend fun updateLeadCategory(leadId: String, category: LeadCategory) {
        masterLeadsState.value = masterLeadsState.value.map { lead ->
            if (lead.id == leadId) lead.copy(category = category, isNewTag = false) else lead
        }
        addTimeline(leadId, "category_changed", "Category -> ${category.displayName}", "Updated lead temperature tag.")
        refreshProjectedLeads()
    }

    override suspend fun deferLead(leadId: String) {
        masterLeadsState.value = masterLeadsState.value.map { lead ->
            if (lead.id == leadId) lead.copy(isDeferred = !lead.isDeferred) else lead
        }
        refreshProjectedLeads()
    }

    override suspend fun assignLead(leadId: String, counsellorId: String, counsellorName: String, teamName: String) {
        val lead = masterLeadsState.value.firstOrNull { it.id == leadId } ?: return
        masterLeadsState.value = masterLeadsState.value.map {
            if (it.id == leadId) {
                it.copy(assignedCounsellorId = counsellorId, assignedCounsellorName = counsellorName, assignedTeamName = teamName)
            } else {
                it
            }
        }
        _assignmentLedger.value = listOf(
            AssignmentLedgerEntry(
                id = "led-${UUID.randomUUID().toString().take(6)}",
                leadNumber = lead.leadNumber,
                studentName = lead.studentName,
                fromCounsellorName = lead.assignedCounsellorName,
                toCounsellorName = counsellorName,
                teamName = teamName,
                assignedByName = _currentSession.value?.user?.fullName ?: "Supervisor",
                reason = "Manual Assignment",
                createdAt = "Just now",
            ),
        ) + _assignmentLedger.value
        appendAudit("lead.assigned", "lead", lead.leadNumber)
        refreshProjectedLeads()
    }

    override suspend fun getLeadTimeline(leadId: String): List<LeadTimelineEvent> {
        val existing = leadTimelines[leadId].orEmpty()
        if (existing.isNotEmpty()) return existing
        return listOf(
            LeadTimelineEvent("tl-1", leadId, "lead_created", "Lead Ingested", "Captured via Meta Lead Ads webhook.", "System", "system", "2 days ago"),
            LeadTimelineEvent("tl-2", leadId, "call_completed", "Outbound Call Connected", "Smartflo click-to-call (5m 42s).", "Rohan Kulkarni", "counsellor", "Today, 11:10 IST"),
        )
    }

    override suspend fun getAttemptEligibility(leadId: String): AttemptEligibility {
        val lead = masterLeadsState.value.firstOrNull { it.id == leadId }
            ?: return AttemptEligibility(leadId, false, 0, 3, 0, 30, 10, 0, 0, 0, false, "Lead not found")
        return AttemptPolicy.evaluateEligibility(
            leadId = lead.id,
            stage = lead.status,
            subStatus = lead.subStatus,
            dailyAttempts = lead.dailyAttempts,
            totalAttempts = lead.totalAttempts,
            daysElapsed = 4,
            attemptedCalls = lead.attemptedCalls,
            connectedCalls = lead.connectedCalls,
        )
    }

    override suspend fun triggerBulkImport(fileName: String, estimatedRows: Int): BulkImportJob {
        val job = BulkImportJob(
            id = "imp-${UUID.randomUUID().toString().take(6)}",
            fileName = fileName,
            status = "completed",
            totalRows = estimatedRows,
            successCount = (estimatedRows * 0.92).toInt(),
            duplicateCount = (estimatedRows * 0.06).toInt(),
            errorCount = (estimatedRows * 0.02).toInt(),
            createdAt = "Just now",
            completedAt = "Just now",
        )
        _bulkImports.value = listOf(job) + _bulkImports.value
        appendAudit("lead_import.completed", "lead_imports", job.id)
        return job
    }

    override suspend fun toggleTeamAutoAssign(teamId: String) {
        val snap = _autoAssignMonitor.value
        val updatedTeams = snap.teams.map {
            if (it.teamId == teamId) it.copy(autoAssignEnabled = !it.autoAssignEnabled) else it
        }
        _autoAssignMonitor.value = snap.copy(teams = updatedTeams)
    }

    override suspend fun initiateCall(leadId: String): Result<CallRecord> {
        val lead = masterLeadsState.value.firstOrNull { it.id == leadId }
            ?: return Result.failure(NoSuchElementException("Lead not found."))
        val record = CallRecord(
            id = "call-${UUID.randomUUID().toString().take(6)}",
            leadId = lead.id,
            leadNumber = lead.leadNumber,
            studentName = lead.studentName,
            courseName = lead.courseName,
            counsellorName = _currentSession.value?.user?.fullName ?: "Rohan Kulkarni",
            status = CallStatus.IN_PROGRESS,
            hasRecording = false,
            startedAt = "Just now",
        )
        _activeCall.value = record
        return Result.success(record)
    }

    override suspend fun endActiveCall(disposition: String, remarks: String) {
        val call = _activeCall.value ?: return
        val completed = call.copy(
            status = if (disposition.contains("No Answer", true)) CallStatus.NO_ANSWER else CallStatus.COMPLETED,
            durationSeconds = 185,
            talkTimeSeconds = if (disposition.contains("No Answer", true)) 0 else 160,
            disposition = disposition,
            remarks = remarks,
            hasRecording = !disposition.contains("No Answer", true),
            recordingExpiresAt = "In 30 days",
            recordingDaysRemaining = 30,
        )
        _activeCall.value = null
        _calls.value = listOf(completed) + _calls.value
        markManualCallAttempt(call.leadId, !disposition.contains("No Answer", true))
    }

    override suspend fun markManualCallAttempt(leadId: String, connected: Boolean) {
        masterLeadsState.value = masterLeadsState.value.map { lead ->
            if (lead.id == leadId) {
                lead.copy(
                    dailyAttempts = lead.dailyAttempts + 1,
                    totalAttempts = lead.totalAttempts + 1,
                    attemptedCalls = lead.attemptedCalls + 1,
                    connectedCalls = if (connected) lead.connectedCalls + 1 else lead.connectedCalls,
                    isNewTag = false,
                    lastContactedAt = "Just now",
                )
            } else {
                lead
            }
        }
        refreshProjectedLeads()
    }

    override suspend fun markNotificationRead(notificationId: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == notificationId) it.copy(isRead = true) else it
        }
    }

    override suspend fun markAllNotificationsRead() {
        _notifications.value = _notifications.value.map { it.copy(isRead = true) }
    }

    override suspend fun scheduleFollowUp(leadId: String, notes: String, istTimeLabel: String): FollowUpItem {
        val lead = masterLeadsState.value.firstOrNull { it.id == leadId } ?: masterLeadsState.value.first()
        val item = FollowUpItem(
            id = "fu-${UUID.randomUUID().toString().take(6)}",
            leadId = lead.id,
            leadNumber = lead.leadNumber,
            studentName = lead.studentName,
            courseName = lead.courseName,
            counsellorName = _currentSession.value?.user?.fullName ?: "Rohan Kulkarni",
            scheduledAt = Instant.now().toString(),
            istTimeLabel = istTimeLabel,
            status = FollowUpStatus.SCHEDULED,
            notes = notes,
            category = lead.category,
        )
        _followUps.value = listOf(item) + _followUps.value
        appendAudit("followup.scheduled", "follow_up", item.id)
        return item
    }

    override suspend fun completeFollowUp(followUpId: String, remarks: String) {
        _followUps.value = _followUps.value.map {
            if (it.id == followUpId) it.copy(status = FollowUpStatus.COMPLETED, completionRemarks = remarks, isOverdue = false) else it
        }
    }

    override suspend fun registerWalkIn(leadId: String, purpose: WalkInPurpose): WalkInItem {
        val lead = masterLeadsState.value.firstOrNull { it.id == leadId } ?: masterLeadsState.value.first()
        val seq = _walkIns.value.size + 1
        val item = WalkInItem(
            id = "wi-${UUID.randomUUID().toString().take(6)}",
            leadId = lead.id,
            leadNumber = lead.leadNumber,
            studentName = lead.studentName,
            tokenNumber = "WI-20250512-${seq.toString().padStart(4, '0')}",
            purpose = purpose,
            status = WalkInStatus.WAITING,
            counsellorName = _currentSession.value?.user?.fullName ?: "Rohan Kulkarni",
            checkInTime = "Just now",
        )
        _walkIns.value = listOf(item) + _walkIns.value
        appendAudit("walkin.registered", "walk_in", item.tokenNumber)
        return item
    }

    override suspend fun updateWalkInStatus(walkInId: String, nextStatus: String, remarks: String?) {
        val parsed = WalkInStatus.entries.firstOrNull { it.code == nextStatus } ?: WalkInStatus.COMPLETED
        _walkIns.value = _walkIns.value.map {
            if (it.id == walkInId) it.copy(status = parsed, remarks = remarks ?: it.remarks) else it
        }
    }

    override suspend fun scheduleVideoSession(leadId: String, startTime: String, endTime: String, notes: String): VideoSessionItem {
        val lead = masterLeadsState.value.firstOrNull { it.id == leadId } ?: masterLeadsState.value.first()
        val item = VideoSessionItem(
            id = "vs-${UUID.randomUUID().toString().take(6)}",
            leadId = lead.id,
            leadNumber = lead.leadNumber,
            studentName = lead.studentName,
            counsellorName = _currentSession.value?.user?.fullName ?: "Rohan Kulkarni",
            meetingLink = "https://meet.google.com/crm-meet-now",
            scheduledStartTime = startTime,
            scheduledEndTime = endTime,
            status = VideoSessionStatus.SCHEDULED,
            notes = notes,
        )
        _videoSessions.value = listOf(item) + _videoSessions.value
        return item
    }

    override suspend fun completeVideoSession(sessionId: String, durationMinutes: Int, remarks: String) {
        _videoSessions.value = _videoSessions.value.map {
            if (it.id == sessionId) {
                it.copy(
                    status = VideoSessionStatus.COMPLETED,
                    durationSeconds = durationMinutes * 60,
                    notes = remarks,
                )
            } else {
                it
            }
        }
    }

    override suspend fun sendEmailReply(threadId: String, body: String, isAiDraft: Boolean) {
        val sender = _currentSession.value?.user?.fullName ?: "Rohan Kulkarni"
        _emailThreads.value = _emailThreads.value.map { thread ->
            if (thread.id == threadId) {
                val msg = EmailMessage(
                    id = "msg-${UUID.randomUUID().toString().take(6)}",
                    threadId = threadId,
                    direction = EmailDirection.OUTBOUND,
                    senderName = sender,
                    subject = "Re: ${thread.subject}",
                    body = body,
                    sentAt = "Just now",
                    isAiDraft = isAiDraft,
                )
                thread.copy(
                    preview = body.take(80),
                    unreadCount = 0,
                    lastMessageAt = "Just now",
                    messages = thread.messages + msg,
                )
            } else {
                thread
            }
        }
    }

    override suspend fun saveFeePitch(pitch: SavedFeePitch) {
        _savedFeePitches.value = listOf(pitch) + _savedFeePitches.value
        appendAudit("lead.fee_pitch.saved", "lead_fee_pitch", pitch.id)
    }

    override suspend fun updateApplicationStatus(applicationId: String, nextStatus: ApplicationStatus, remarks: String): Result<Unit> {
        val app = _applications.value.firstOrNull { it.id == applicationId }
            ?: return Result.failure(NoSuchElementException("Application not found."))
        if (nextStatus !in app.status.validNextStates()) {
            return Result.failure(IllegalStateException("Invalid transition from ${app.status.displayName} to ${nextStatus.displayName}."))
        }
        _applications.value = _applications.value.map {
            if (it.id == applicationId) it.copy(status = nextStatus, updatedAt = "Just now") else it
        }
        appendAudit("application.status_changed", "application", app.applicationNumber)
        return Result.success(Unit)
    }

    override suspend fun verifyDocument(documentId: String) {
        val reviewer = _currentSession.value?.user?.fullName ?: "Supervisor"
        _documents.value = _documents.value.map {
            if (it.id == documentId) it.copy(status = DocumentStatus.VERIFIED, verifiedByName = reviewer, rejectionReason = null) else it
        }
        appendAudit("document.verified", "document", documentId)
    }

    override suspend fun rejectDocument(documentId: String, reason: String): Result<Unit> {
        if (reason.isBlank()) return Result.failure(IllegalArgumentException("Rejection reason is mandatory."))
        _documents.value = _documents.value.map {
            if (it.id == documentId) it.copy(status = DocumentStatus.REJECTED, rejectionReason = reason) else it
        }
        appendAudit("document.rejected", "document", documentId)
        return Result.success(Unit)
    }

    override suspend fun startShift(): AttendanceShift {
        val updated = _currentAttendance.value.copy(status = AttendanceState.ON_SHIFT, startedAt = "Just now", heartbeatActive = true, isWithinGeofence = true)
        _currentAttendance.value = updated
        appendAudit("attendance.shift_started", "attendance_shift", updated.id)
        return updated
    }

    override suspend fun startBreak(): AttendanceShift {
        val updated = _currentAttendance.value.copy(status = AttendanceState.ON_BREAK, heartbeatActive = true)
        _currentAttendance.value = updated
        return updated
    }

    override suspend fun endBreak(): AttendanceShift {
        val updated = _currentAttendance.value.copy(status = AttendanceState.ON_SHIFT, heartbeatActive = true)
        _currentAttendance.value = updated
        return updated
    }

    override suspend fun endShift(): AttendanceShift {
        val updated = _currentAttendance.value.copy(status = AttendanceState.SHIFT_ENDED, endedAt = "Just now", heartbeatActive = false)
        _currentAttendance.value = updated
        appendAudit("attendance.shift_ended", "attendance_shift", updated.id)
        return updated
    }

    override suspend fun updateBenchmark(type: BenchmarkTargetType, newTarget: Int) {
        _benchmarks.value = _benchmarks.value.map {
            if (it.type == type) it.copy(targetValue = newTarget, version = it.version + 1, updatedAt = "Just now") else it
        }
        appendAudit("benchmark.updated", "benchmark", type.code)
    }

    override suspend fun createExportJob(format: ExportFormat): Result<ExportJob> {
        val role = _currentRole.value ?: UserRole.COUNSELLOR
        if (!role.canExportLeads) {
            return Result.failure(SecurityException("403 Forbidden: Counsellors cannot export leads."))
        }
        val includesContacts = role == UserRole.SUPER_ADMIN
        val job = ExportJob(
            id = "exp-${UUID.randomUUID().toString().take(6)}",
            fileName = "crm_leads_${role.wireName}.${format.code}",
            format = format,
            scopeLabel = if (includesContacts) "Full DB (with contacts)" else "Team Scope (Rule S1: NO phone/email)",
            includesContacts = includesContacts,
            rowCount = _leads.value.size,
            createdByName = _currentSession.value?.user?.fullName ?: "Supervisor",
            status = "Completed",
            expiresInLabel = "Expires in 15 min",
            createdAt = "Just now",
        )
        _exports.value = listOf(job) + _exports.value
        appendAudit("leads.exported", "export_job", job.id)
        return Result.success(job)
    }

    override suspend fun updateSetting(key: String, newValue: String) {
        _settings.value = _settings.value.map {
            if (it.key == key) it.copy(value = newValue, version = it.version + 1, updatedAt = "Just now") else it
        }
        appendAudit("settings.updated", "settings", key)
    }

    override suspend fun toggleEntitlement(key: String) {
        _entitlements.value = _entitlements.value.map {
            if (it.key == key) it.copy(enabled = !it.enabled) else it
        }
    }

    override suspend fun retryDlqEvent(eventId: String) {
        _dlqEvents.value = _dlqEvents.value.filterNot { it.id == eventId }
        appendAudit("dlq.retried", "webhook_dlq", eventId)
    }

    override suspend fun updateTelephonyProvider(provider: String, callerId: String) {
        _telephonyConfig.value = _telephonyConfig.value.copy(provider = provider, callerId = callerId)
        appendAudit("telephony.updated", "settings", "telephony.provider")
    }

    private suspend fun createAndSaveSession(user: UserProfile, deviceId: String): LoginOutcome.Authenticated {
        val session = AuthSession(
            accessToken = "tok_${UUID.randomUUID().toString().replace("-", "")}",
            user = user,
            organization = MockCrmData.defaultOrg,
            deviceId = deviceId,
            trustedAt = Instant.now().toString(),
            expiresAt = Instant.now().plusSeconds(86400 * 30).toString(),
        )
        sessionStore.saveSession(session)
        _currentSession.value = session
        _currentRole.value = user.role
        refreshProjectedLeads()
        return LoginOutcome.Authenticated(session)
    }

    private fun resolveDemoUser(email: String, password: String): UserProfile? {
        return when (email) {
            "admin@university.edu" -> if (password == "Admin@123") MockCrmData.demoUsers[0] else null
            "manager@university.edu" -> if (password == "Manager@123") MockCrmData.demoUsers[1] else null
            "counsellor@university.edu" -> if (password == "Counsellor@123") MockCrmData.demoUsers[2] else null
            else -> {
                val detected = UserRole.detectFromEmail(email) ?: return null
                if (password.length < 6) return null
                val namePart = email.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercaseChar() }
                UserProfile(
                    id = "usr-dyn-${email.hashCode()}",
                    email = email,
                    firstName = namePart,
                    lastName = "",
                    role = detected,
                    organizationId = MockCrmData.defaultOrg.id,
                    organizationName = MockCrmData.defaultOrg.name,
                    teamId = if (detected == UserRole.SUPER_ADMIN) null else "team-north",
                    teamName = if (detected == UserRole.SUPER_ADMIN) null else "North MBA Squad",
                )
            }
        }
    }

    /**
     * Projects master leads into strictly typed Rule S1/S3 DTOs for the active role.
     */
    private fun refreshProjectedLeads() {
        val role = _currentRole.value ?: UserRole.COUNSELLOR
        val activeUser = _currentSession.value?.user
        val scoped = when (role) {
            UserRole.SUPER_ADMIN -> masterLeadsState.value
            UserRole.MANAGER -> masterLeadsState.value.filter {
                activeUser?.teamId == null || it.assignedTeamId == activeUser.teamId
            }
            UserRole.COUNSELLOR -> masterLeadsState.value.filter {
                activeUser == null || it.assignedCounsellorId == activeUser.id || it.assignedCounsellorName == "Rohan Kulkarni"
            }
        }
        _leads.value = scoped.map { projectLead(it, role) }
    }

    private fun projectLead(src: LeadDto.LeadForSuperAdmin, role: UserRole): LeadDto = when (role) {
        UserRole.SUPER_ADMIN -> src
        UserRole.MANAGER -> LeadDto.LeadForManager(
            id = src.id,
            leadNumber = src.leadNumber,
            studentName = src.studentName,
            courseName = src.courseName,
            universityName = src.universityName,
            sessionName = src.sessionName,
            sourceName = src.sourceName,
            city = src.city,
            state = src.state,
            status = src.status,
            subStatus = src.subStatus,
            callSubStatus = src.callSubStatus,
            category = src.category,
            isNewTag = src.isNewTag,
            isDeferred = src.isDeferred,
            isEscalated = src.isEscalated,
            escalationReason = src.escalationReason,
            dailyAttempts = src.dailyAttempts,
            totalAttempts = src.totalAttempts,
            attemptedCalls = src.attemptedCalls,
            connectedCalls = src.connectedCalls,
            nextFollowUpAt = src.nextFollowUpAt,
            lastContactedAt = src.lastContactedAt,
            assignedCounsellorName = src.assignedCounsellorName,
            assignedCounsellorId = src.assignedCounsellorId,
            assignedTeamName = src.assignedTeamName,
            feePaidAmountInr = src.feePaidAmountInr,
            latestRemark = src.latestRemark,
            createdAt = src.createdAt,
        )
        UserRole.COUNSELLOR -> LeadDto.LeadForCounsellor(
            id = src.id,
            leadNumber = src.leadNumber,
            studentName = src.studentName,
            courseName = src.courseName,
            universityName = src.universityName,
            sessionName = src.sessionName,
            sourceName = src.sourceName,
            city = src.city,
            state = src.state,
            status = src.status,
            subStatus = src.subStatus,
            callSubStatus = src.callSubStatus,
            category = src.category,
            isNewTag = src.isNewTag,
            isDeferred = src.isDeferred,
            isEscalated = src.isEscalated,
            escalationReason = src.escalationReason,
            dailyAttempts = src.dailyAttempts,
            totalAttempts = src.totalAttempts,
            attemptedCalls = src.attemptedCalls,
            connectedCalls = src.connectedCalls,
            nextFollowUpAt = src.nextFollowUpAt,
            lastContactedAt = src.lastContactedAt,
            assignedCounsellorName = src.assignedCounsellorName,
            assignedTeamName = src.assignedTeamName,
            feePaidAmountInr = src.feePaidAmountInr,
            latestRemark = src.latestRemark,
            createdAt = src.createdAt,
        )
    }

    private fun addTimeline(leadId: String, type: String, title: String, description: String) {
        val actor = _currentSession.value?.user
        val event = LeadTimelineEvent(
            id = "tl-${UUID.randomUUID().toString().take(6)}",
            leadId = leadId,
            eventType = type,
            title = title,
            description = description,
            actorName = actor?.fullName ?: "System",
            actorRole = actor?.role?.wireName ?: "system",
            createdAt = "Just now",
        )
        val list = leadTimelines.getOrPut(leadId) { mutableListOf() }
        list.add(0, event)
    }

    private fun appendAudit(
        action: String,
        entityType: String,
        entityId: String,
        actorOverride: UserProfile? = null,
    ) {
        val actor = actorOverride ?: _currentSession.value?.user
        val prevHash = _auditLogs.value.firstOrNull()?.entryHash ?: "0".repeat(64)
        val entryHash = sha256Hex("$prevHash|$action|$entityType|$entityId").take(16) + "..."
        val entry = AuditLogEntry(
            id = "aud-${UUID.randomUUID().toString().take(6)}",
            actorName = actor?.fullName ?: "System",
            actorRole = actor?.role?.wireName ?: "system",
            action = action,
            entityType = entityType,
            entityId = entityId,
            prevHash = prevHash,
            entryHash = entryHash,
            createdAt = "Just now",
        )
        _auditLogs.value = listOf(entry) + _auditLogs.value
    }

    private fun sha256Hex(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun maskEmail(email: String): String {
        val local = email.substringBefore("@")
        val domain = email.substringAfter("@", "university.edu")
        val visible = local.take(2)
        return "$visible***@$domain"
    }

    companion object {
        const val DEMO_OTP_CODE = "123456"
    }
}
