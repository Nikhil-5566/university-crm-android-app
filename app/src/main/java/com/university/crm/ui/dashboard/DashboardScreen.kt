package com.university.crm.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.university.crm.core.model.UserRole
import com.university.crm.ui.components.AvatarBadge
import com.university.crm.ui.components.RoleBadge
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone
import com.university.crm.ui.theme.springPress

/**
 * Role-aware Counsellor-first Dashboard Screen.
 * Renders tailored widgets for COUNSELLOR, MANAGER (TL), and SUPER_ADMIN.
 * Strictly light-mode with staggered spring entrances.
 */
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOpenNotifications: () -> Unit,
    onOpenLeads: () -> Unit,
    onOpenLeadDetail: (String) -> Unit,
    onOpenCalls: () -> Unit,
    onOpenFollowUps: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenEscalations: () -> Unit,
    onOpenRecordings: () -> Unit,
    onOpenMasterAssigner: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenIntegrations: () -> Unit,
    onOpenOrganizations: () -> Unit,
    onOpenUsersTeams: () -> Unit,
    onOpenBulkImport: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val user = state.user
    val shiftCode = state.attendance?.status?.code ?: "off_shift"
    val shiftTone = when (shiftCode) {
        "on_shift" -> SemanticTone.SUCCESS
        "on_break" -> SemanticTone.WARNING
        else -> SemanticTone.NEUTRAL
    }
    val shiftLabel = when (shiftCode) {
        "on_shift" -> "On Shift"
        "on_break" -> "On Break"
        "shift_ended" -> "Shift Ended"
        else -> "Off Shift"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CrmColors.Canvas)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = CrmSpacing.lg,
                end = CrmSpacing.lg,
                top = CrmSpacing.lg,
                bottom = CrmSpacing.BottomNavHeight + 56.dp,
            ),
        ) {
            // Top greeting header
            item {
                StaggeredSpringItem(index = 0) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                AvatarBadge(
                                    name = user?.fullName ?: "CRM User",
                                    size = 46.dp,
                                    tone = when (state.role) {
                                        UserRole.SUPER_ADMIN -> SemanticTone.ACCENT
                                        UserRole.MANAGER -> SemanticTone.INFO
                                        UserRole.COUNSELLOR -> SemanticTone.PRIMARY
                                    },
                                )
                                Spacer(modifier = Modifier.width(CrmSpacing.md))
                                Column {
                                    Text(
                                        text = "Good day, ${user?.firstName ?: "Team"}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = CrmColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = user?.organizationName ?: "University CRM",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextMuted,
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(CrmSpacing.sm)) {
                                SpringIconButton(
                                    icon = Icons.Outlined.Refresh,
                                    contentDescription = "Refresh dashboard",
                                    onClick = viewModel::refresh,
                                    size = 42.dp,
                                    iconSize = 20.dp,
                                    borderColor = CrmColors.Border,
                                )
                                SpringIconButton(
                                    icon = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    onClick = onOpenNotifications,
                                    size = 42.dp,
                                    iconSize = 20.dp,
                                    borderColor = CrmColors.Border,
                                    tint = if (state.unreadNotifications > 0) CrmColors.Primary else CrmColors.TextPrimary,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(CrmSpacing.md))

                        // Role badge + active shift/attendance pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(CrmSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RoleBadge(
                                roleLabel = state.role.displayName,
                                roleKey = state.role.wireName,
                            )
                            StatusBadge(
                                label = shiftLabel,
                                tone = shiftTone,
                                modifier = Modifier.springPress(onClick = onOpenAttendance),
                            )
                            if (state.unreadNotifications > 0) {
                                StatusBadge(
                                    label = "${state.unreadNotifications} alerts",
                                    tone = SemanticTone.PRIMARY,
                                    showDot = false,
                                    modifier = Modifier.springPress(onClick = onOpenNotifications),
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(CrmSpacing.lg))
            }

            // Refresh indicator
            item {
                AnimatedVisibility(
                    visible = state.isRefreshing,
                    enter = fadeIn(CrmMotion.snappySpec()),
                    exit = fadeOut(CrmMotion.snappySpec()),
                ) {
                    Column {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = CrmColors.Primary,
                            trackColor = CrmColors.PrimarySurface,
                        )
                        Spacer(modifier = Modifier.height(CrmSpacing.md))
                    }
                }
            }

            // Role-Specific Widgets
            item {
                when (state.role) {
                    UserRole.COUNSELLOR -> CounsellorDashboardWidgets(
                        state = state,
                        onQuickIngest = onOpenLeads,
                        onStartCall = { leadId ->
                            viewModel.initiateCall(leadId)
                            onOpenCalls()
                        },
                        onOpenCalls = onOpenCalls,
                        onOpenFollowUps = onOpenFollowUps,
                        onOpenLeads = onOpenLeads,
                        onOpenLeadDetail = onOpenLeadDetail,
                        onOpenAttendance = onOpenAttendance,
                        onToggleShift = viewModel::toggleShift,
                    )

                    UserRole.MANAGER -> ManagerDashboardWidgets(
                        state = state,
                        onOpenEscalations = onOpenEscalations,
                        onOpenRecordings = onOpenRecordings,
                        onOpenMasterAssigner = onOpenMasterAssigner,
                        onOpenAnalytics = onOpenAnalytics,
                        onOpenAttendance = onOpenAttendance,
                    )

                    UserRole.SUPER_ADMIN -> AdminDashboardWidgets(
                        state = state,
                        onOpenAnalytics = onOpenAnalytics,
                        onOpenIntegrations = onOpenIntegrations,
                        onOpenUsersTeams = onOpenUsersTeams,
                        onOpenOrganizations = onOpenOrganizations,
                        onOpenAttendance = onOpenAttendance,
                        onOpenBulkImport = onOpenBulkImport,
                    )
                }
            }
        }
    }
}
