package com.university.crm.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.university.crm.core.data.CrmRepository
import com.university.crm.core.model.AnalyticsOverview
import com.university.crm.core.model.AttendanceShift
import com.university.crm.core.model.CounsellorMonitorRow
import com.university.crm.core.model.EscalatedLead
import com.university.crm.core.model.FollowUpItem
import com.university.crm.core.model.FunnelStage
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.OrganizationDetail
import com.university.crm.core.model.ReferralRequest
import com.university.crm.core.model.UserProfile
import com.university.crm.core.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val user: UserProfile? = null,
    val role: UserRole = UserRole.COUNSELLOR,
    val overview: AnalyticsOverview? = null,
    val attendance: AttendanceShift? = null,
    val hotLeads: List<LeadDto> = emptyList(),
    val dueFollowUps: List<FollowUpItem> = emptyList(),
    val funnelStages: List<FunnelStage> = emptyList(),
    val escalations: List<EscalatedLead> = emptyList(),
    val counsellorMonitor: List<CounsellorMonitorRow> = emptyList(),
    val organizations: List<OrganizationDetail> = emptyList(),
    val pendingReferrals: List<ReferralRequest> = emptyList(),
    val unreadNotifications: Int = 0,
    val activeUsersCount: Int = 0,
    val dlqCount: Int = 0,
    val healthyWebhooks: Int = 0,
    val totalWebhooks: Int = 0,
    val autoAssignEnabled: Boolean = true,
    val enabledEntitlementsCount: Int = 0,
    val totalEntitlementsCount: Int = 0,
    val isRefreshing: Boolean = false,
)

class DashboardViewModel(
    private val repository: CrmRepository,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)

    private data class CoreSlice(
        val sessionUser: UserProfile?,
        val role: UserRole,
        val overview: AnalyticsOverview?,
        val attendance: AttendanceShift?,
        val leads: List<LeadDto>,
    )

    private data class CommsSlice(
        val followUps: List<FollowUpItem>,
        val funnel: List<FunnelStage>,
        val escalations: List<EscalatedLead>,
        val monitor: List<CounsellorMonitorRow>,
        val unreadNotifs: Int,
    )

    private data class AdminSlice(
        val orgs: List<OrganizationDetail>,
        val referrals: List<ReferralRequest>,
        val activeUsers: Int,
        val dlqCount: Int,
        val healthyWebhooks: Int,
        val totalWebhooks: Int,
        val autoAssignEnabled: Boolean,
        val enabledEntitlements: Int,
        val totalEntitlements: Int,
    )

    private val coreSlice = combine(
        repository.currentSession,
        repository.currentRole,
        repository.analyticsOverview,
        repository.currentAttendance,
        repository.leads,
    ) { session, role, overview, attendance, leads ->
        CoreSlice(
            sessionUser = session?.user,
            role = role ?: UserRole.COUNSELLOR,
            overview = overview,
            attendance = attendance,
            leads = leads,
        )
    }

    private val commsSlice = combine(
        repository.followUps,
        repository.funnelStages,
        repository.escalations,
        repository.counsellorMonitor,
        repository.notifications,
    ) { followUps, funnel, escalations, monitor, notifications ->
        CommsSlice(
            followUps = followUps,
            funnel = funnel,
            escalations = escalations,
            monitor = monitor,
            unreadNotifs = notifications.count { !it.isRead },
        )
    }

    private val adminPartA = combine(
        repository.organizations,
        repository.referralRequests,
        repository.users,
        repository.dlqEvents,
    ) { orgs, referrals, users, dlq ->
        Triple(orgs, referrals.filter { it.status.equals("pending", ignoreCase = true) }, Pair(users.count { it.isActive }, dlq.size))
    }

    private val adminPartB = combine(
        repository.webhookIntegrations,
        repository.autoAssignMonitor,
        repository.entitlements,
    ) { webhooks, autoAssign, entitlements ->
        Triple(
            Pair(webhooks.count { it.isActive }, webhooks.size),
            autoAssign.rules.enabled,
            Pair(entitlements.count { it.enabled }, entitlements.size),
        )
    }

    private val adminSlice = combine(adminPartA, adminPartB) { a, b ->
        AdminSlice(
            orgs = a.first,
            referrals = a.second,
            activeUsers = a.third.first,
            dlqCount = a.third.second,
            healthyWebhooks = b.first.first,
            totalWebhooks = b.first.second,
            autoAssignEnabled = b.second,
            enabledEntitlements = b.third.first,
            totalEntitlements = b.third.second,
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        coreSlice,
        commsSlice,
        adminSlice,
        isRefreshing,
    ) { core, comms, admin, refreshing ->
        val hotLeads = core.leads
            .filter {
                it.summary.category == LeadCategory.SUPER_HOT || it.summary.category == LeadCategory.HOT
            }
            .take(5)

        val dueFollowUps = comms.followUps
            .filter { it.status.code == "scheduled" || it.status.code == "overdue" || it.isOverdue }
            .sortedByDescending { it.isOverdue }
            .take(5)

        DashboardUiState(
            user = core.sessionUser,
            role = core.role,
            overview = core.overview,
            attendance = core.attendance,
            hotLeads = hotLeads,
            dueFollowUps = dueFollowUps,
            funnelStages = comms.funnel,
            escalations = comms.escalations,
            counsellorMonitor = comms.monitor,
            organizations = admin.orgs,
            pendingReferrals = admin.referrals,
            unreadNotifications = comms.unreadNotifs,
            activeUsersCount = admin.activeUsers,
            dlqCount = admin.dlqCount,
            healthyWebhooks = admin.healthyWebhooks,
            totalWebhooks = admin.totalWebhooks,
            autoAssignEnabled = admin.autoAssignEnabled,
            enabledEntitlementsCount = admin.enabledEntitlements,
            totalEntitlementsCount = admin.totalEntitlements,
            isRefreshing = refreshing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            delay(550)
            isRefreshing.value = false
        }
    }

    fun toggleShift() {
        viewModelScope.launch {
            val state = uiState.value.attendance?.status?.code
            if (state == "on_shift" || state == "on_break") {
                repository.endShift()
            } else {
                repository.startShift()
            }
        }
    }

    fun initiateCall(leadId: String) {
        viewModelScope.launch {
            repository.initiateCall(leadId)
        }
    }

    class Factory(
        private val repository: CrmRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(repository) as T
        }
    }
}
