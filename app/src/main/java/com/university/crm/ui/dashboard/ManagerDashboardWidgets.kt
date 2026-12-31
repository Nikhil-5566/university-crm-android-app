package com.university.crm.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.ui.components.AvatarBadge
import com.university.crm.ui.components.MetricTile
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringListItem
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone

/**
 * TL / Manager dashboard widgets: team KPIs, backlog escalations,
 * top/bottom counsellor performance, recordings shortcut, and assignment toggle.
 */
@Composable
fun ManagerDashboardWidgets(
    state: DashboardUiState,
    onOpenEscalations: () -> Unit,
    onOpenRecordings: () -> Unit,
    onOpenMasterAssigner: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenAttendance: () -> Unit,
) {
    val overview = state.overview
    val sortedMonitor = state.counsellorMonitor.sortedByDescending { it.callsToday }

    // Row 1: Team KPIs
    StaggeredSpringItem(index = 1) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CrmSpacing.md),
        ) {
            MetricTile(
                label = "Team Calls Today",
                value = "${overview?.callsToday ?: 0}",
                icon = Icons.Outlined.Groups,
                tone = SemanticTone.PRIMARY,
                trendText = "${overview?.connectedToday ?: 0} connected",
                trendTone = SemanticTone.SUCCESS,
                modifier = Modifier.weight(1f),
                onClick = onOpenAnalytics,
            )
            MetricTile(
                label = "Escalations",
                value = "${state.escalations.size}",
                icon = Icons.Outlined.PriorityHigh,
                tone = if (state.escalations.isNotEmpty()) SemanticTone.DANGER else SemanticTone.SUCCESS,
                trendText = if (state.escalations.isNotEmpty()) "Needs action" else "Clear",
                trendTone = if (state.escalations.isNotEmpty()) SemanticTone.DANGER else SemanticTone.SUCCESS,
                modifier = Modifier.weight(1f),
                onClick = onOpenEscalations,
            )
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.md))

    // Row 2: Quick Manager Shortcuts
    StaggeredSpringItem(index = 2) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CrmSpacing.md),
        ) {
            SpringCard(
                modifier = Modifier.weight(1f),
                onClick = onOpenRecordings,
                contentPadding = CrmSpacing.lg,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Mic,
                    contentDescription = null,
                    tint = CrmColors.Accent,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.height(CrmSpacing.sm))
                Text(
                    text = "Team Recordings",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Audited 30-day archive",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrmColors.TextMuted,
                )
            }

            SpringCard(
                modifier = Modifier.weight(1f),
                onClick = onOpenMasterAssigner,
                contentPadding = CrmSpacing.lg,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SwapHoriz,
                        contentDescription = null,
                        tint = CrmColors.Primary,
                        modifier = Modifier.size(22.dp),
                    )
                    StatusBadge(
                        label = if (state.autoAssignEnabled) "ON" else "OFF",
                        tone = if (state.autoAssignEnabled) SemanticTone.SUCCESS else SemanticTone.NEUTRAL,
                        showDot = false,
                    )
                }
                Spacer(modifier = Modifier.height(CrmSpacing.sm))
                Text(
                    text = "Auto-Assign",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Round-robin pool controls",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrmColors.TextMuted,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.xl))

    // Counsellor Performance Leaderboard
    StaggeredSpringItem(index = 3) {
        DashboardSectionHeader(
            title = "Team Monitor",
            actionLabel = "Full report",
            onActionClick = onOpenAnalytics,
        )
        Spacer(modifier = Modifier.height(CrmSpacing.sm))
        Column(verticalArrangement = Arrangement.spacedBy(CrmSpacing.sm)) {
            sortedMonitor.take(5).forEach { row ->
                val tone = when (row.nrTargetStatus.lowercase()) {
                    "met" -> SemanticTone.SUCCESS
                    "partial" -> SemanticTone.WARNING
                    "zero" -> SemanticTone.DANGER
                    else -> SemanticTone.INFO
                }
                SpringListItem(
                    title = row.counsellorName,
                    subtitle = "${row.callsToday} calls • ${row.connectedToday} connected • ${row.liveStatus}",
                    leadingContent = {
                        AvatarBadge(
                            name = row.counsellorName,
                            size = 40.dp,
                            tone = tone,
                        )
                    },
                    trailingContent = {
                        StatusBadge(
                            label = "NR: ${row.nrTargetStatus.uppercase()}",
                            tone = tone,
                            showDot = false,
                        )
                    },
                    showChevron = false,
                    onClick = onOpenAttendance,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.xl))

    // Unanswered / Backlog Escalations
    StaggeredSpringItem(index = 4) {
        DashboardSectionHeader(
            title = "Backlog Escalations",
            actionLabel = "Manage",
            onActionClick = onOpenEscalations,
        )
        Spacer(modifier = Modifier.height(CrmSpacing.sm))
        if (state.escalations.isEmpty()) {
            SpringCard(modifier = Modifier.fillMaxWidth(), elevation = 0.dp) {
                Text(
                    text = "No unattended escalations right now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrmColors.TextSecondary,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(CrmSpacing.sm)) {
                state.escalations.take(3).forEach { esc ->
                    SpringListItem(
                        title = "${esc.studentName} (${esc.leadNumber})",
                        subtitle = "${esc.escalationReason} • ${esc.assignedCounsellorName}",
                        leadingIcon = Icons.Outlined.PriorityHigh,
                        leadingTone = SemanticTone.DANGER,
                        trailingContent = {
                            StatusBadge(
                                label = "${esc.totalAttempts} att.",
                                tone = SemanticTone.WARNING,
                                showDot = false,
                            )
                        },
                        showChevron = true,
                        onClick = onOpenEscalations,
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.xl))

    // Weekly Conversion Banner
    StaggeredSpringItem(index = 5) {
        SpringCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = CrmColors.InfoSurface,
            borderColor = CrmColors.InfoBorder,
            elevation = 0.dp,
            onClick = onOpenAnalytics,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.TrendingUp,
                    contentDescription = null,
                    tint = CrmColors.Info,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(CrmSpacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Team Attempt Compliance: ${overview?.attemptCompliancePercent?.toInt() ?: 0}%",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrmColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Admissions this week: ${overview?.admissionsClosedWeek ?: 0} • NR Target met: ${overview?.nrTargetMetPercent?.toInt() ?: 0}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextSecondary,
                    )
                }
            }
        }
    }
}
