package com.university.crm.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class CallStatus(val code: String, val displayName: String) {
    INITIATING("initiating", "Initiating"),
    RINGING("ringing", "Ringing"),
    IN_PROGRESS("in_progress", "In Progress"),
    COMPLETED("completed", "Completed"),
    BUSY("busy", "Busy"),
    NO_ANSWER("no_answer", "No Answer"),
    FAILED("failed", "Failed"),
    CANCELLED("cancelled", "Cancelled"),
}

/**
 * Rule S1: Call DTO contains zero raw phone numbers (neither student nor agent).
 */
@Serializable
data class CallRecord(
    val id: String,
    val leadId: String,
    val leadNumber: String,
    val studentName: String,
    val courseName: String,
    val counsellorName: String,
    val direction: String = "outbound",
    val status: CallStatus,
    val durationSeconds: Int = 0,
    val talkTimeSeconds: Int = 0,
    val disposition: String? = null,
    val remarks: String? = null,
    val hasRecording: Boolean = false,
    val recordingExpiresAt: String? = null,
    val recordingDaysRemaining: Int? = null,
    val startedAt: String,
)

@Serializable
data class ContactAttempt(
    val id: String,
    val leadId: String,
    val channel: String,
    val attemptNumberDaily: Int,
    val attemptNumberTotal: Int,
    val attemptedDate: String,
    val counsellorName: String,
)

@Serializable
data class AttemptEligibility(
    val leadId: String,
    val eligible: Boolean,
    val dailyAttempts: Int,
    val dailyTarget: Int = AttemptPolicy.DEFAULT_DAILY_TARGET,
    val totalAttempts: Int,
    val maxTotal: Int = AttemptPolicy.DEFAULT_MAX_TOTAL,
    val windowDays: Int = AttemptPolicy.DEFAULT_WINDOW_DAYS,
    val daysElapsed: Int = 0,
    val attemptedCalls: Int = 0,
    val connectedCalls: Int = 0,
    val isExhausted: Boolean = false,
    val reason: String? = null,
)

/**
 * Contact attempt policy math matching `internal/attempts/policy.go` and `exhaustion.go`.
 * 3/day and 30/10-day are productivity targets (not blocking caps).
 * Day-0 exhaustion is strictly forbidden.
 */
object AttemptPolicy {
    const val DEFAULT_DAILY_TARGET = 3
    const val DEFAULT_MAX_TOTAL = 30
    const val DEFAULT_WINDOW_DAYS = 10

    fun isExhausted(
        totalAttempts: Int,
        daysElapsed: Int,
        maxTotal: Int = DEFAULT_MAX_TOTAL,
        windowDays: Int = DEFAULT_WINDOW_DAYS,
    ): Boolean {
        if (daysElapsed < 1) return false
        return totalAttempts >= maxTotal && daysElapsed >= windowDays
    }

    fun evaluateEligibility(
        leadId: String,
        stage: PipelineStage,
        subStatus: PipelineSubStatus?,
        dailyAttempts: Int,
        totalAttempts: Int,
        daysElapsed: Int,
        attemptedCalls: Int = totalAttempts,
        connectedCalls: Int = 0,
        dailyTarget: Int = DEFAULT_DAILY_TARGET,
        maxTotal: Int = DEFAULT_MAX_TOTAL,
        windowDays: Int = DEFAULT_WINDOW_DAYS,
    ): AttemptEligibility {
        val terminal = PipelineHierarchy.isTerminalState(stage, subStatus)
        val exhausted = isExhausted(totalAttempts, daysElapsed, maxTotal, windowDays)
        val dailyShortfall = (dailyTarget - dailyAttempts).coerceAtLeast(0)
        val reason = when {
            terminal -> "Cycle ended (${stage.displayName})"
            exhausted -> "Attempts exhausted ($totalAttempts/$maxTotal over $daysElapsed days)"
            dailyShortfall > 0 -> "$dailyShortfall more attempt(s) needed for today's target ($dailyTarget/day)"
            else -> "Daily target met ($dailyAttempts/$dailyTarget)"
        }
        return AttemptEligibility(
            leadId = leadId,
            eligible = !terminal,
            dailyAttempts = dailyAttempts,
            dailyTarget = dailyTarget,
            totalAttempts = totalAttempts,
            maxTotal = maxTotal,
            windowDays = windowDays,
            daysElapsed = daysElapsed,
            attemptedCalls = attemptedCalls,
            connectedCalls = connectedCalls,
            isExhausted = exhausted,
            reason = reason,
        )
    }
}

@Serializable
enum class NotificationType(val code: String) {
    FOLLOWUP_DUE("followup_due"),
    FOLLOWUP_OVERDUE("followup_overdue"),
    HOT_LEAD_REMINDER("hot_lead_reminder"),
    MEETING_REMINDER("meeting_reminder"),
    LEAD_ASSIGNED("lead_assigned"),
    BACKLOG_ALERT("backlog_alert"),
    ATTEMPT_SHORTFALL("attempt_shortfall"),
    CIRCUIT_OPEN("university_circuit_open"),
    SYSTEM("system"),
}

/**
 * Rule S1: Notifications never carry raw student phone/email.
 */
@Serializable
data class NotificationItem(
    val id: String,
    val type: NotificationType,
    val title: String,
    val body: String,
    val leadNumber: String? = null,
    val studentName: String? = null,
    val isRead: Boolean = false,
    val createdAt: String,
)

@Serializable
enum class FollowUpStatus(val code: String, val displayName: String) {
    SCHEDULED("scheduled", "Scheduled"),
    COMPLETED("completed", "Completed"),
    OVERDUE("overdue", "Overdue"),
    MISSED("missed", "Missed"),
    RESCHEDULED("rescheduled", "Rescheduled"),
    CANCELLED("cancelled", "Cancelled"),
}

@Serializable
data class FollowUpItem(
    val id: String,
    val leadId: String,
    val leadNumber: String,
    val studentName: String,
    val courseName: String,
    val counsellorName: String,
    val scheduledAt: String,
    val istTimeLabel: String,
    val status: FollowUpStatus,
    val notes: String,
    val completionRemarks: String? = null,
    val category: LeadCategory = LeadCategory.WARM,
    val isOverdue: Boolean = false,
)

@Serializable
enum class WalkInPurpose(val code: String, val displayName: String) {
    CAMPUS_TOUR("campus_tour", "Campus Tour"),
    DOCUMENT_SUBMISSION("document_submission", "Document Submission"),
    IN_PERSON_COUNSELLING("in_person_counselling", "In-Person Counselling"),
    SPOT_ADMISSION("spot_admission", "Spot Admission"),
    GENERAL_INQUIRY("general_inquiry", "General Inquiry"),
}

@Serializable
enum class WalkInStatus(val code: String, val displayName: String) {
    WAITING("waiting", "Waiting"),
    IN_SESSION("in_session", "In Session"),
    COMPLETED("completed", "Completed"),
    NO_SHOW("no_show", "No Show"),
}

@Serializable
data class WalkInItem(
    val id: String,
    val leadId: String,
    val leadNumber: String,
    val studentName: String,
    val tokenNumber: String,
    val purpose: WalkInPurpose,
    val status: WalkInStatus,
    val counsellorName: String,
    val checkInTime: String,
    val remarks: String? = null,
)

@Serializable
enum class VideoSessionStatus(val code: String, val displayName: String) {
    SCHEDULED("scheduled", "Scheduled"),
    STARTED("started", "Started"),
    COMPLETED("completed", "Completed"),
    NO_SHOW("no_show", "No Show"),
    CANCELLED("cancelled", "Cancelled"),
}

@Serializable
enum class CompletionVerification(val code: String, val displayName: String) {
    UNVERIFIED("unverified", "Unverified"),
    API_VERIFIED("api_verified", "API Verified"),
    COUNSELLOR_CONFIRMED("counsellor_confirmed", "Counsellor Confirmed"),
}

@Serializable
data class VideoSessionItem(
    val id: String,
    val leadId: String,
    val leadNumber: String,
    val studentName: String,
    val counsellorName: String,
    val meetingLink: String,
    val scheduledStartTime: String,
    val scheduledEndTime: String,
    val durationSeconds: Int = 0,
    val status: VideoSessionStatus,
    val verification: CompletionVerification = CompletionVerification.UNVERIFIED,
    val notes: String = "",
)

@Serializable
enum class EmailDirection { INBOUND, OUTBOUND }

@Serializable
data class EmailMessage(
    val id: String,
    val threadId: String,
    val direction: EmailDirection,
    val senderName: String,
    val subject: String,
    val body: String,
    val sentAt: String,
    val isAiDraft: Boolean = false,
)

@Serializable
data class EmailThread(
    val id: String,
    val leadId: String,
    val leadNumber: String,
    val studentName: String,
    val subject: String,
    val preview: String,
    val unreadCount: Int = 0,
    val lastMessageAt: String,
    val messages: List<EmailMessage> = emptyList(),
)

@Serializable
data class EmailTemplate(
    val id: String,
    val name: String,
    val subject: String,
    val body: String,
    val category: String,
)
