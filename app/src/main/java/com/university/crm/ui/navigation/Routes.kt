package com.university.crm.ui.navigation

/**
 * Single source of truth for all Compose Navigation route strings.
 * Every route declared here is registered in [CrmNavHost].
 */
object Routes {
    // Auth & Onboarding
    const val LOGIN = "auth/login"
    const val DEVICE_OTP = "auth/device-otp"
    const val FORCE_PASSWORD_CHANGE = "auth/force-password-change"
    const val REFERRAL_JOIN = "auth/referral-join"

    // 5 Primary Bottom Nav Tabs (Counsellor-first CRM)
    const val DASHBOARD = "tab/dashboard"
    const val LEADS = "tab/leads"
    const val CALLS = "tab/calls"
    const val FOLLOW_UPS = "tab/follow-ups"
    const val MORE = "tab/more"

    // Leads Operations
    const val LEAD_DETAIL = "leads/detail/{leadId}"
    const val BULK_IMPORT = "leads/bulk-import"
    const val MASTER_ASSIGNER = "leads/master-assigner"
    const val ASSIGNMENT_LEDGER = "leads/assignment-ledger"
    const val ESCALATIONS = "leads/escalations"

    // Communications
    const val RECORDINGS = "comms/recordings"
    const val WALK_INS = "comms/walk-ins"
    const val VIDEO_MEET = "comms/video-meet"
    const val EMAIL_INBOX = "comms/email-inbox"
    const val NOTIFICATIONS = "comms/notifications"

    // Catalog, Fees & Applications
    const val CATALOG = "catalog/universities"
    const val EMI_CALCULATOR = "catalog/emi-calculator"
    const val FEE_PAYMENTS = "catalog/fee-payments"
    const val APPLICATIONS = "catalog/applications"
    const val DOCUMENTS = "catalog/documents"

    // Attendance, Analytics & Exports
    const val ATTENDANCE = "analytics/attendance"
    const val ANALYTICS = "analytics/overview"
    const val BENCHMARKS = "analytics/benchmarks"
    const val EXPORTS = "analytics/exports"

    // Administration & Platform
    const val AUDIT_LOGS = "admin/audit-logs"
    const val SETTINGS = "admin/settings"
    const val ORGANIZATIONS = "admin/organizations"
    const val INTEGRATIONS = "admin/integrations"
    const val TELEPHONY_CONFIG = "admin/telephony-config"
    const val USERS_TEAMS = "admin/users-teams"
    const val SECURITY_DEVICES = "admin/security-devices"

    fun leadDetail(leadId: String): String = "leads/detail/$leadId"
}
