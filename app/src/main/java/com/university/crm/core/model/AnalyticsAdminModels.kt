package com.university.crm.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class AttendanceState(val code: String, val displayName: String) {
    OFF_SHIFT("off_shift", "Off Shift"),
    ON_SHIFT("on_shift", "On Shift"),
    ON_BREAK("on_break", "On Break"),
    SHIFT_ENDED("shift_ended", "Shift Ended"),
    AUTO_CLOSED("auto_closed", "Auto Closed"),
}

@Serializable
data class OfficeLocation(
    val id: String,
    val name: String,
    val formattedAddress: String,
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Int = 200,
)

@Serializable
data class AttendanceShift(
    val id: String,
    val userId: String,
    val userName: String,
    val roleName: String,
    val workDate: String,
    val status: AttendanceState,
    val startedAt: String? = null,
    val endedAt: String? = null,
    val distanceMeters: Int? = null,
    val isWithinGeofence: Boolean = true,
    val netWorkMinutes: Int = 0,
    val totalBreakMinutes: Int = 0,
    val isLate: Boolean = false,
    val heartbeatActive: Boolean = false,
)

@Serializable
data class AnalyticsOverview(
    val totalLeads: Int,
    val freshLeads: Int,
    val callsToday: Int,
    val connectedToday: Int,
    val followUpsDueToday: Int,
    val overdueFollowUps: Int,
    val walkInsToday: Int,
    val videoSessionsToday: Int,
    val admissionsClosedWeek: Int,
    val totalRevenueInr: Long,
    val avgConversionPercent: Double,
    val attemptCompliancePercent: Double,
    val nrTargetMetPercent: Double,
)

@Serializable
data class FunnelStage(
    val name: String,
    val count: Int,
    val conversionPercent: Double,
    val dropOffPercent: Double,
)

@Serializable
data class TimeSeriesPoint(
    val label: String,
    val value: Int,
    val secondaryValue: Int = 0,
)

@Serializable
data class StatusDistributionItem(
    val label: String,
    val count: Int,
    val colorHex: Long,
)

@Serializable
data class CounsellorMonitorRow(
    val counsellorId: String,
    val counsellorName: String,
    val teamName: String,
    val liveStatus: String,
    val callsToday: Int,
    val connectedToday: Int,
    val dailyAttempts: Int,
    val nrTargetStatus: String,
    val revenueInr: Long,
)

@Serializable
enum class BenchmarkTargetType(val code: String, val displayName: String, val defaultTarget: Int, val group: String) {
    DAILY_CALLS("daily_calls", "Daily Calls", 50, "Calling & Outreach"),
    CONNECTED_CALLS("connected_calls", "Connected Calls", 20, "Calling & Outreach"),
    WALK_INS("walk_ins", "Walk-Ins", 5, "Counselling & Engagement"),
    VIDEO_SESSIONS("video_sessions", "Video Sessions", 3, "Counselling & Engagement"),
    LEADS_ASSIGNED("leads_assigned", "Leads Assigned", 25, "Pipeline & Admissions"),
    REGISTRATIONS("registrations", "Registrations", 5, "Pipeline & Admissions"),
    ADMISSIONS("admissions", "Admissions Closed", 2, "Pipeline & Admissions"),
}

@Serializable
data class BenchmarkTarget(
    val type: BenchmarkTargetType,
    val targetValue: Int,
    val currentValue: Int,
    val version: Int = 1,
    val updatedAt: String,
) {
    val progressFraction: Float
        get() = if (targetValue <= 0) 0f else (currentValue.toFloat() / targetValue.toFloat()).coerceIn(0f, 1.5f)
}

@Serializable
enum class ExportFormat(val code: String, val displayName: String) {
    CSV("csv", "CSV (.csv)"),
    XLSX("xlsx", "Excel (.xlsx)"),
}

@Serializable
data class ExportJob(
    val id: String,
    val fileName: String,
    val format: ExportFormat,
    val scopeLabel: String,
    val includesContacts: Boolean,
    val rowCount: Int,
    val createdByName: String,
    val status: String,
    val expiresInLabel: String,
    val createdAt: String,
)

@Serializable
data class OrganizationDetail(
    val id: String,
    val name: String,
    val code: String,
    val orgType: String,
    val referralCode: String,
    val isPlatformOwner: Boolean,
    val isActive: Boolean,
    val userCount: Int,
    val activeFeaturesCount: Int,
)

@Serializable
data class FeatureEntitlement(
    val key: String,
    val label: String,
    val category: String,
    val enabled: Boolean,
)

@Serializable
data class ReferralRequest(
    val id: String,
    val applicantOrgName: String,
    val contactName: String,
    val referredByCode: String,
    val status: String,
    val createdAt: String,
)

@Serializable
data class TeamInfo(
    val id: String,
    val name: String,
    val managerName: String,
    val memberCount: Int,
    val autoAssignEnabled: Boolean = true,
)

@Serializable
data class AuditLogEntry(
    val id: String,
    val actorName: String,
    val actorRole: String,
    val action: String,
    val entityType: String,
    val entityId: String,
    val prevHash: String,
    val entryHash: String,
    val createdAt: String,
)

@Serializable
data class SettingEntry(
    val key: String,
    val label: String,
    val category: String,
    val value: String,
    val version: Int = 1,
    val updatedAt: String,
)

@Serializable
data class TelephonyConfig(
    val provider: String,
    val baseUrl: String,
    val callerId: String,
    val hasApiKey: Boolean,
    val maskedApiKey: String,
    val webhookUrl: String,
    val webhookHealthy: Boolean = true,
)
