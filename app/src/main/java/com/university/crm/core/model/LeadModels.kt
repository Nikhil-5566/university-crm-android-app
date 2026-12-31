package com.university.crm.core.model

import kotlinx.serialization.Serializable

/**
 * Contact groups matching backend Pipeline Hierarchy v2 (`00057_lead_pipeline_hierarchy.sql`).
 */
@Serializable
enum class ContactGroup(val displayName: String) {
    FRESH("Fresh"),
    NOT_CONTACTED("Not Contacted"),
    CONTACTED("Contacted"),
}

/**
 * 9 active Pipeline Hierarchy v2 primary stages.
 * `lost_not_interested` and `not_eligible` are REOPENABLE (`00061`, `00062`).
 */
@Serializable
enum class PipelineStage(
    val code: String,
    val displayName: String,
    val contactGroup: ContactGroup,
    val isTerminal: Boolean = false,
    val isReopenable: Boolean = false,
    val requiresLossReason: Boolean = false,
) {
    ASSIGNED_FRESH("assigned_fresh", "Assigned Fresh", ContactGroup.FRESH),
    NOT_CONTACTED("not_contacted", "Not Contacted", ContactGroup.NOT_CONTACTED),
    CALL_BACK_BUSY("call_back_busy", "Call Back / Busy", ContactGroup.CONTACTED),
    VC_BOOKED("vc_booked", "VC Booked", ContactGroup.CONTACTED),
    INTERESTED("interested", "Interested", ContactGroup.CONTACTED),
    FEE_PAID("fee_paid", "Fee Paid", ContactGroup.CONTACTED),
    ENROLLED_ADMITTED("enrolled_admitted", "Enrolled / Admitted", ContactGroup.CONTACTED, isTerminal = true),
    LOST_NOT_INTERESTED(
        "lost_not_interested",
        "Lost / Not Interested",
        ContactGroup.CONTACTED,
        isReopenable = true,
        requiresLossReason = true,
    ),
    NOT_ELIGIBLE(
        "not_eligible",
        "Not Eligible",
        ContactGroup.CONTACTED,
        isReopenable = true,
    );

    companion object {
        fun fromCode(code: String): PipelineStage =
            entries.firstOrNull { it.code == code.lowercase() } ?: ASSIGNED_FRESH
    }
}

@Serializable
enum class PipelineSubStatus(val code: String, val displayName: String) {
    RINGING("ringing", "Ringing"),
    SWITCHED_OFF("switched_off", "Switched Off"),
    NO_INCOMING("no_incoming", "No Incoming"),
    INVALID("invalid", "Invalid Number"),
    NOT_REACHABLE("not_reachable", "Not Reachable (Exhausted)"),
    FOLLOW_UP("follow_up", "Follow-Up"),
    PROSPECT("prospect", "Prospect"),
    PROMISE_TO_PAY("promise_to_pay", "Promise to Pay"),
    LOST("lost", "Lost"),
}

@Serializable
enum class CallSubStatus(val code: String, val displayName: String) {
    CONNECTED("connected", "Connected"),
    RINGING("ringing", "Ringing"),
    SWITCHED_OFF("switched_off", "Switched Off"),
    NO_INCOMING("no_incoming", "No Incoming"),
    NOT_REACHABLE("not_reachable", "Not Reachable"),
}

@Serializable
enum class LeadCategory(val code: String, val displayName: String, val colorHex: Long) {
    SUPER_HOT("super_hot", "Super Hot", 0xFFDC2626),
    HOT("hot", "Hot", 0xFFEA580C),
    WARM("warm", "Warm", 0xFFD97706),
    COLD("cold", "Cold", 0xFF0284C7),
}

/**
 * Pipeline Hierarchy v2 transition rules mirroring `internal/leads/pipeline.go`.
 */
object PipelineHierarchy {
    fun validSubStatusesFor(stage: PipelineStage): List<PipelineSubStatus> = when (stage) {
        PipelineStage.NOT_CONTACTED -> listOf(
            PipelineSubStatus.RINGING,
            PipelineSubStatus.SWITCHED_OFF,
            PipelineSubStatus.NO_INCOMING,
            PipelineSubStatus.INVALID,
            PipelineSubStatus.NOT_REACHABLE,
        )
        PipelineStage.VC_BOOKED, PipelineStage.INTERESTED -> listOf(
            PipelineSubStatus.FOLLOW_UP,
            PipelineSubStatus.PROSPECT,
            PipelineSubStatus.PROMISE_TO_PAY,
            PipelineSubStatus.LOST,
        )
        else -> emptyList()
    }

    fun validCallSubStatusesFor(stage: PipelineStage, subStatus: PipelineSubStatus?): List<CallSubStatus> {
        if ((stage == PipelineStage.VC_BOOKED || stage == PipelineStage.INTERESTED) &&
            subStatus != null && subStatus != PipelineSubStatus.LOST
        ) {
            return CallSubStatus.entries
        }
        return emptyList()
    }

    fun isTerminalState(stage: PipelineStage, subStatus: PipelineSubStatus?): Boolean =
        stage == PipelineStage.ENROLLED_ADMITTED ||
            (stage == PipelineStage.NOT_CONTACTED && subStatus == PipelineSubStatus.NOT_REACHABLE)

    fun requiresLossReason(stage: PipelineStage, subStatus: PipelineSubStatus?): Boolean =
        stage == PipelineStage.LOST_NOT_INTERESTED ||
            (stage == PipelineStage.NOT_CONTACTED && subStatus == PipelineSubStatus.INVALID) ||
            ((stage == PipelineStage.VC_BOOKED || stage == PipelineStage.INTERESTED) && subStatus == PipelineSubStatus.LOST)

    fun isTransitionAllowed(
        from: PipelineStage,
        fromSub: PipelineSubStatus?,
        to: PipelineStage,
        hasFeePaid: Boolean = false,
    ): Boolean {
        if (isTerminalState(from, fromSub)) return false
        // Cannot move from contacted back to fresh
        if (from.contactGroup == ContactGroup.CONTACTED && to == PipelineStage.ASSIGNED_FRESH) return false
        // Reopening Lost / Not Eligible allowed to any non-fresh stage
        if (from.isReopenable && to == PipelineStage.ASSIGNED_FRESH) return false
        // Enrolled requires prior fee paid
        if (to == PipelineStage.ENROLLED_ADMITTED && !hasFeePaid && from != PipelineStage.FEE_PAID) return false
        return true
    }
}

@Serializable
data class LossReason(
    val id: String,
    val reasonText: String,
    val isActive: Boolean = true,
)

/**
 * Common non-PII surface shared across all roles. Zero raw phone/email fields exist here.
 */
interface LeadSummary {
    val id: String
    val leadNumber: String
    val studentName: String
    val courseName: String
    val universityName: String
    val sessionName: String
    val sourceName: String
    val city: String
    val state: String
    val status: PipelineStage
    val subStatus: PipelineSubStatus?
    val callSubStatus: CallSubStatus?
    val category: LeadCategory
    val isNewTag: Boolean
    val isDeferred: Boolean
    val isEscalated: Boolean
    val escalationReason: String?
    val dailyAttempts: Int
    val totalAttempts: Int
    val attemptedCalls: Int
    val connectedCalls: Int
    val nextFollowUpAt: String?
    val lastContactedAt: String?
    val assignedCounsellorName: String?
    val assignedTeamName: String?
    val feePaidAmountInr: Long?
    val latestRemark: String?
    val createdAt: String
}

/**
 * Rule S1 / S3 Role-Specific DTOs.
 *
 * CRITICAL: `LeadForManager` and `LeadForCounsellor` DO NOT declare `phone` or `email` fields
 * anywhere on the class definition, making accidental contact leakage impossible at compile time.
 */
sealed class LeadDto {
    abstract val summary: LeadSummary

    @Serializable
    data class LeadForSuperAdmin(
        override val id: String,
        override val leadNumber: String,
        override val studentName: String,
        /** Raw decrypted contact — ONLY exists on Super Admin DTO (Rule S1/S3). */
        val phone: String,
        /** Raw decrypted email — ONLY exists on Super Admin DTO (Rule S1/S3). */
        val email: String,
        val additionalPhones: List<String> = emptyList(),
        val additionalEmails: List<String> = emptyList(),
        override val courseName: String,
        override val universityName: String,
        override val sessionName: String,
        override val sourceName: String,
        val campaignName: String? = null,
        override val city: String,
        override val state: String,
        override val status: PipelineStage,
        override val subStatus: PipelineSubStatus? = null,
        override val callSubStatus: CallSubStatus? = null,
        override val category: LeadCategory = LeadCategory.COLD,
        override val isNewTag: Boolean = false,
        override val isDeferred: Boolean = false,
        override val isEscalated: Boolean = false,
        override val escalationReason: String? = null,
        override val dailyAttempts: Int = 0,
        override val totalAttempts: Int = 0,
        override val attemptedCalls: Int = 0,
        override val connectedCalls: Int = 0,
        override val nextFollowUpAt: String? = null,
        override val lastContactedAt: String? = null,
        override val assignedCounsellorName: String? = null,
        val assignedCounsellorId: String? = null,
        override val assignedTeamName: String? = null,
        val assignedTeamId: String? = null,
        override val feePaidAmountInr: Long? = null,
        override val latestRemark: String? = null,
        override val createdAt: String,
    ) : LeadDto(), LeadSummary {
        override val summary: LeadSummary get() = this
    }

    @Serializable
    data class LeadForManager(
        override val id: String,
        override val leadNumber: String,
        override val studentName: String,
        override val courseName: String,
        override val universityName: String,
        override val sessionName: String,
        override val sourceName: String,
        override val city: String,
        override val state: String,
        override val status: PipelineStage,
        override val subStatus: PipelineSubStatus? = null,
        override val callSubStatus: CallSubStatus? = null,
        override val category: LeadCategory = LeadCategory.COLD,
        override val isNewTag: Boolean = false,
        override val isDeferred: Boolean = false,
        override val isEscalated: Boolean = false,
        override val escalationReason: String? = null,
        override val dailyAttempts: Int = 0,
        override val totalAttempts: Int = 0,
        override val attemptedCalls: Int = 0,
        override val connectedCalls: Int = 0,
        override val nextFollowUpAt: String? = null,
        override val lastContactedAt: String? = null,
        override val assignedCounsellorName: String? = null,
        val assignedCounsellorId: String? = null,
        override val assignedTeamName: String? = null,
        override val feePaidAmountInr: Long? = null,
        override val latestRemark: String? = null,
        override val createdAt: String,
    ) : LeadDto(), LeadSummary {
        override val summary: LeadSummary get() = this
    }

    @Serializable
    data class LeadForCounsellor(
        override val id: String,
        override val leadNumber: String,
        override val studentName: String,
        override val courseName: String,
        override val universityName: String,
        override val sessionName: String,
        override val sourceName: String,
        override val city: String,
        override val state: String,
        override val status: PipelineStage,
        override val subStatus: PipelineSubStatus? = null,
        override val callSubStatus: CallSubStatus? = null,
        override val category: LeadCategory = LeadCategory.COLD,
        override val isNewTag: Boolean = false,
        override val isDeferred: Boolean = false,
        override val isEscalated: Boolean = false,
        override val escalationReason: String? = null,
        override val dailyAttempts: Int = 0,
        override val totalAttempts: Int = 0,
        override val attemptedCalls: Int = 0,
        override val connectedCalls: Int = 0,
        override val nextFollowUpAt: String? = null,
        override val lastContactedAt: String? = null,
        override val assignedCounsellorName: String? = null,
        override val assignedTeamName: String? = null,
        override val feePaidAmountInr: Long? = null,
        override val latestRemark: String? = null,
        override val createdAt: String,
    ) : LeadDto(), LeadSummary {
        override val summary: LeadSummary get() = this
    }
}

@Serializable
enum class TriStateFilter { ANY, INCLUDE, EXCLUDE }

@Serializable
data class LeadFilterState(
    val search: String = "",
    val stages: Set<PipelineStage> = emptySet(),
    val categories: Set<LeadCategory> = emptySet(),
    val universityFilter: String? = null,
    val courseFilter: String? = null,
    val onlyNewTag: TriStateFilter = TriStateFilter.ANY,
    val escalatedFilter: TriStateFilter = TriStateFilter.ANY,
    val deferredFilter: TriStateFilter = TriStateFilter.EXCLUDE,
    val hasFollowUp: TriStateFilter = TriStateFilter.ANY,
)

@Serializable
data class LeadTimelineEvent(
    val id: String,
    val leadId: String,
    val eventType: String,
    val title: String,
    val description: String,
    val actorName: String,
    val actorRole: String,
    val createdAt: String,
)

@Serializable
data class QuickIngestRequest(
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val courseName: String,
    val universityName: String,
    val city: String,
    val state: String,
    val sourceName: String = "Manual Quick Ingest",
    val sessionName: String = "2026–27 Jan",
    val additionalPhones: List<String> = emptyList(),
    val additionalEmails: List<String> = emptyList(),
    val assignedCounsellorId: String? = null,
    val assignedCounsellorName: String? = null,
    val category: LeadCategory = LeadCategory.WARM,
)

@Serializable
data class BulkImportJob(
    val id: String,
    val fileName: String,
    val status: String,
    val totalRows: Int,
    val successCount: Int,
    val duplicateCount: Int,
    val errorCount: Int,
    val createdAt: String,
    val completedAt: String? = null,
)

@Serializable
data class AutoAssignRules(
    val strategy: String = "equal_team_round_robin",
    val enabled: Boolean = true,
    val respectWorkingHours: Boolean = false,
    val respectAttendance: Boolean = false,
    val applyToReassignment: Boolean = true,
    val dailyCapPerCounsellor: Int = 25,
    val version: Int = 1,
)

@Serializable
data class TeamDistributionRow(
    val teamId: String,
    val teamName: String,
    val managerName: String,
    val activeCounsellors: Int,
    val onlineCounsellors: Int,
    val unassignedCount: Int,
    val assignedTodayCount: Int,
    val autoAssignEnabled: Boolean,
    val isNextInQueue: Boolean = false,
)

@Serializable
data class AutoAssignMonitorSnapshot(
    val rules: AutoAssignRules,
    val unassignedLeadsCount: Int,
    val nextTeamName: String?,
    val nextCounsellorName: String?,
    val teams: List<TeamDistributionRow>,
)

@Serializable
data class AssignmentLedgerEntry(
    val id: String,
    val leadNumber: String,
    val studentName: String,
    val fromCounsellorName: String?,
    val toCounsellorName: String,
    val teamName: String,
    val assignedByName: String,
    val reason: String,
    val createdAt: String,
)

@Serializable
data class EscalatedLead(
    val id: String,
    val leadNumber: String,
    val studentName: String,
    val courseName: String,
    val assignedCounsellorName: String,
    val teamName: String,
    val escalationReason: String,
    val totalAttempts: Int,
    val reassignmentCount: Int,
    val escalatedAt: String,
)
