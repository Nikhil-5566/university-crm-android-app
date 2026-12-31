package com.university.crm.core.model

import kotlinx.serialization.Serializable

/**
 * CRM roles matching backend `user_role` enum (`00003_users.sql`, `00066_multi_org_entitlements.sql`).
 * Strictly enforced server-side (Rule S2); client gating is cosmetic only.
 */
@Serializable
enum class UserRole(
    val wireName: String,
    val displayName: String,
    val rank: Int,
) {
    SUPER_ADMIN(wireName = "super_admin", displayName = "Super Admin", rank = 4),
    MANAGER(wireName = "manager", displayName = "TL / Manager", rank = 2),
    COUNSELLOR(wireName = "counsellor", displayName = "Counsellor", rank = 1);

    val canViewRawContact: Boolean get() = this == SUPER_ADMIN
    val canBulkImport: Boolean get() = this == SUPER_ADMIN
    val canAssignLeads: Boolean get() = this == SUPER_ADMIN || this == MANAGER
    val canExportFullDb: Boolean get() = this == SUPER_ADMIN
    val canExportLeads: Boolean get() = this == SUPER_ADMIN || this == MANAGER
    val canListenRecordings: Boolean get() = this == SUPER_ADMIN || this == MANAGER
    val canDeleteRecordings: Boolean get() = this == SUPER_ADMIN
    val canViewAuditLogs: Boolean get() = this == SUPER_ADMIN || this == MANAGER
    val canEditSettings: Boolean get() = this == SUPER_ADMIN
    val canEditBenchmarks: Boolean get() = this == SUPER_ADMIN
    val canVerifyDocuments: Boolean get() = this == SUPER_ADMIN || this == MANAGER
    val canIssueOffers: Boolean get() = this == SUPER_ADMIN || this == MANAGER
    val canViewEscalations: Boolean get() = this == SUPER_ADMIN || this == MANAGER
    val canManageOrganizations: Boolean get() = this == SUPER_ADMIN
    val canManageIntegrations: Boolean get() = this == SUPER_ADMIN
    val canViewTeamAttendance: Boolean get() = this == SUPER_ADMIN || this == MANAGER
    val canViewOrgRevenue: Boolean get() = this == SUPER_ADMIN

    companion object {
        fun fromWire(value: String): UserRole = when (value.lowercase()) {
            "super_admin", "org_admin", "admin" -> SUPER_ADMIN
            "manager", "tl", "team_lead" -> MANAGER
            else -> COUNSELLOR
        }

        /**
         * Detects role automatically from email credentials matching the web app demo accounts.
         */
        fun detectFromEmail(email: String): UserRole? {
            val normalized = email.trim().lowercase()
            return when {
                normalized == "admin@university.edu" -> SUPER_ADMIN
                normalized == "manager@university.edu" -> MANAGER
                normalized == "counsellor@university.edu" -> COUNSELLOR
                normalized.startsWith("admin") || normalized.startsWith("super") -> SUPER_ADMIN
                normalized.startsWith("manager") || normalized.startsWith("tl") -> MANAGER
                normalized.startsWith("counsellor") || normalized.startsWith("counselor") -> COUNSELLOR
                else -> null
            }
        }
    }
}

@Serializable
data class UserProfile(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val role: UserRole,
    val organizationId: String,
    val organizationName: String,
    val teamId: String? = null,
    val teamName: String? = null,
    val agentPhone: String? = null,
    val agentExtension: String? = null,
    val mfaEnabled: Boolean = true,
    val isPlatformOwner: Boolean = false,
    val isTemporaryPassword: Boolean = false,
    val isActive: Boolean = true,
    val autoAssignEnabled: Boolean = true,
    val autoAssignDailyCap: Int? = null,
    val lastLoginAt: String? = null,
) {
    val fullName: String get() = "$firstName $lastName".trim()
    val initials: String
        get() = listOfNotNull(
            firstName.firstOrNull()?.uppercaseChar(),
            lastName.firstOrNull()?.uppercaseChar(),
        ).joinToString("").ifEmpty { "U" }
}

@Serializable
data class OrganizationSummary(
    val id: String,
    val name: String,
    val code: String,
    val isPlatformOwner: Boolean = false,
    val isActive: Boolean = true,
    val referralCode: String = "REF-UNIV0001",
    val orgType: String = "in_house",
)

@Serializable
data class DeviceInfo(
    val deviceId: String,
    val deviceName: String,
    val platform: String = "Android",
    val osVersion: String = "14",
    val appVersion: String = "1.0.0",
)

@Serializable
data class TrustedDevice(
    val deviceId: String,
    val deviceName: String,
    val platform: String,
    val lastIp: String,
    val lastVerifiedAt: String,
    val isCurrent: Boolean = false,
)

@Serializable
data class AuthSession(
    val accessToken: String,
    val user: UserProfile,
    val organization: OrganizationSummary,
    val deviceId: String,
    val trustedAt: String,
    val expiresAt: String,
)

/**
 * Outcome of `POST /api/v1/auth/login` mirroring the backend MFA & device-trust flow.
 */
sealed class LoginOutcome {
    data class Authenticated(val session: AuthSession) : LoginOutcome()

    data class OtpRequired(
        val challengeId: String,
        val maskedDestination: String,
        val detectedRole: UserRole,
        val userDisplayName: String,
        val email: String,
        val supportsTotp: Boolean = true,
        val expiresInSeconds: Int = 300,
    ) : LoginOutcome()

    data class PasswordChangeRequired(
        val resetToken: String,
        val userDisplayName: String,
        val detectedRole: UserRole,
    ) : LoginOutcome()

    data class Error(
        val message: String,
        val code: String = "AUTH_ERROR",
        val isAccountLocked: Boolean = false,
    ) : LoginOutcome()
}

@Serializable
data class LoginRequest(
    val email: String,
    val password: String,
    val deviceId: String,
)

@Serializable
data class OtpVerifyRequest(
    val challengeId: String,
    val passcode: String,
    val deviceId: String,
    val trustDevice: Boolean = true,
)

@Serializable
data class PermanentPasswordRequest(
    val resetToken: String,
    val newPassword: String,
)
