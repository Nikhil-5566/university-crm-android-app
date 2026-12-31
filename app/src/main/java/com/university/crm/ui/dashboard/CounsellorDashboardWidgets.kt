package com.university.crm.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.LeadCategory
import com.university.crm.ui.components.AvatarBadge
import com.university.crm.ui.components.MetricTile
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringListItem
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmShapes
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone
import com.university.crm.ui.theme.springPress

/**
 * Counsellor-first dashboard widgets: daily call target, quick action strip,
 * due/overdue follow-ups, hot leads (Rule S1 — zero raw phone/email), and funnel snapshot.
 */
@Composable
fun CounsellorDashboardWidgets(
    state: DashboardUiState,
    onQuickIngest: () -> Unit,
    onStartCall: (String) -> Unit,
    onOpenCalls: () -> Unit,
    onOpenFollowUps: () -> Unit,
    onOpenLeads: () -> Unit,
    onOpenLeadDetail: (String) -> Unit,
    onOpenAttendance: () -> Unit,
    onToggleShift: () -> Unit,
) {
    val callsToday = state.overview?.callsToday ?: 0
    val callTarget = 50
    val connectedToday = state.overview?.connectedToday ?: 0
    val followUpsDue = state.overview?.followUpsDueToday ?: 0
    val overdueCount = state.overview?.overdueFollowUps ?: 0

    // Row 1: Primary KPIs
    StaggeredSpringItem(index = 1) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CrmSpacing.md),
        ) {
            MetricTile(
                label = "Calls Today",
                value = "$callsToday / $callTarget",
                icon = Icons.Outlined.Call,
                tone = SemanticTone.PRIMARY,
                trendText = "$connectedToday connected",
                trendTone = SemanticTone.SUCCESS,
                modifier = Modifier.weight(1f),
                onClick = onOpenCalls,
            )
            MetricTile(
                label = "Follow-ups",
                value = "$followUpsDue",
                icon = Icons.Outlined.Schedule,
                tone = if (overdueCount > 0) SemanticTone.DANGER else SemanticTone.WARNING,
                trendText = if (overdueCount > 0) "$overdueCount overdue" else "All on track",
                trendTone = if (overdueCount > 0) SemanticTone.DANGER else SemanticTone.SUCCESS,
                modifier = Modifier.weight(1f),
                onClick = onOpenFollowUps,
            )
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.md))

    // Call Target Progress Card
    StaggeredSpringItem(index = 2) {
        val targetFraction by animateFloatAsState(
            targetValue = (callsToday.toFloat() / callTarget.toFloat()).coerceIn(0f, 1f),
            animationSpec = CrmMotion.gentleSpec(),
            label = "daily_call_progress",
        )
        SpringCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenCalls,
            contentPadding = CrmSpacing.lg,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Daily Call Target",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrmColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${(targetFraction * 100).toInt()}% completed • Policy: 3/day per lead",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextMuted,
                    )
                }
                StatusBadge(
                    label = "${state.overview?.attemptCompliancePercent?.toInt() ?: 0}% Policy",
                    tone = SemanticTone.INFO,
                    showDot = false,
                )
            }
            Spacer(modifier = Modifier.height(CrmSpacing.md))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(CrmColors.PrimarySurface),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(targetFraction)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(CrmColors.Primary),
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.lg))

    // Quick Action Strip
    StaggeredSpringItem(index = 3) {
        val onShift = state.attendance?.status?.code == "on_shift" ||
            state.attendance?.status?.code == "on_break"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CrmSpacing.sm),
        ) {
            QuickActionTile(
                icon = Icons.Outlined.PersonAdd,
                label = "Quick Lead",
                tone = SemanticTone.PRIMARY,
                onClick = onQuickIngest,
                modifier = Modifier.weight(1f),
            )
            QuickActionTile(
                icon = Icons.Outlined.Call,
                label = "Start Call",
                tone = SemanticTone.SUCCESS,
                onClick = onOpenCalls,
                modifier = Modifier.weight(1f),
            )
            QuickActionTile(
                icon = Icons.Outlined.CalendarToday,
                label = "Follow-up",
                tone = SemanticTone.WARNING,
                onClick = onOpenFollowUps,
                modifier = Modifier.weight(1f),
            )
            QuickActionTile(
                icon = if (onShift) Icons.Outlined.CheckCircle else Icons.Outlined.LocationOn,
                label = if (onShift) "On Shift" else "Check-In",
                tone = if (onShift) SemanticTone.SUCCESS else SemanticTone.ACCENT,
                onClick = onOpenAttendance,
                modifier = Modifier.weight(1f),
            )
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.xl))

    // Due & Overdue Follow-ups
    StaggeredSpringItem(index = 4) {
        DashboardSectionHeader(
            title = "Follow-ups Due",
            actionLabel = "Calendar",
            onActionClick = onOpenFollowUps,
        )
        Spacer(modifier = Modifier.height(CrmSpacing.sm))
        if (state.dueFollowUps.isEmpty()) {
            SpringCard(modifier = Modifier.fillMaxWidth(), elevation = 0.dp) {
                Text(
                    text = "All caught up! No follow-ups due right now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrmColors.TextSecondary,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(CrmSpacing.sm)) {
                state.dueFollowUps.take(3).forEach { followUp ->
                    SpringListItem(
                        title = followUp.studentName,
                        subtitle = "${followUp.courseName} • ${followUp.istTimeLabel}",
                        leadingContent = {
                            AvatarBadge(
                                name = followUp.studentName,
                                size = 40.dp,
                                tone = if (followUp.isOverdue) SemanticTone.DANGER else SemanticTone.WARNING,
                            )
                        },
                        trailingContent = {
                            StatusBadge(
                                label = if (followUp.isOverdue) "Overdue" else "Due",
                                tone = if (followUp.isOverdue) SemanticTone.DANGER else SemanticTone.WARNING,
                            )
                        },
                        showChevron = false,
                        onClick = { onOpenLeadDetail(followUp.leadId) },
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.xl))

    // Hot Leads Queue (Rule S1: ZERO raw phone/email)
    StaggeredSpringItem(index = 5) {
        DashboardSectionHeader(
            title = "Hot Leads",
            actionLabel = "View all",
            onActionClick = onOpenLeads,
        )
        Spacer(modifier = Modifier.height(CrmSpacing.sm))
        Column(verticalArrangement = Arrangement.spacedBy(CrmSpacing.sm)) {
            state.hotLeads.take(4).forEach { leadDto ->
                val summary = leadDto.summary
                val isSuperHot = summary.category == LeadCategory.SUPER_HOT
                SpringListItem(
                    title = summary.studentName,
                    subtitle = "${summary.courseName} • ${summary.status.displayName} (${summary.dailyAttempts}/3 today)",
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isSuperHot) CrmColors.DangerSurface else CrmColors.WarningSurface),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Whatshot,
                                contentDescription = null,
                                tint = if (isSuperHot) CrmColors.Danger else CrmColors.Warning,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    },
                    trailingContent = {
                        SpringIconButton(
                            icon = Icons.Outlined.Call,
                            contentDescription = "Call ${summary.studentName}",
                            onClick = { onStartCall(summary.id) },
                            containerColor = CrmColors.SuccessSurface,
                            tint = CrmColors.Success,
                            size = 40.dp,
                            iconSize = 18.dp,
                        )
                    },
                    showChevron = false,
                    onClick = { onOpenLeadDetail(summary.id) },
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.xl))

    // Conversion Funnel Snapshot
    if (state.funnelStages.isNotEmpty()) {
        StaggeredSpringItem(index = 6) {
            SpringCard(modifier = Modifier.fillMaxWidth(), contentPadding = CrmSpacing.lg) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.TrendingUp,
                            contentDescription = null,
                            tint = CrmColors.Accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(CrmSpacing.sm))
                        Text(
                            text = "Conversion Funnel Snapshot",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    StatusBadge(
                        label = "${state.overview?.avgConversionPercent?.let { "%.1f".format(it) } ?: "0.0"}% conv",
                        tone = SemanticTone.ACCENT,
                        showDot = false,
                    )
                }

                Spacer(modifier = Modifier.height(CrmSpacing.md))

                val maxCount = state.funnelStages.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1
                Column(verticalArrangement = Arrangement.spacedBy(CrmSpacing.sm)) {
                    state.funnelStages.forEach { stage ->
                        val ratio by animateFloatAsState(
                            targetValue = (stage.count.toFloat() / maxCount.toFloat()).coerceIn(0.06f, 1f),
                            animationSpec = CrmMotion.gentleSpec(),
                            label = "funnel_${stage.name}",
                        )
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = stage.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${stage.count} (${stage.conversionPercent.toInt()}%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(CrmColors.SurfaceSubtle),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(CrmColors.Accent),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tone: SemanticTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = when (tone) {
        SemanticTone.PRIMARY -> CrmColors.Primary
        SemanticTone.ACCENT -> CrmColors.Accent
        SemanticTone.SUCCESS -> CrmColors.Success
        SemanticTone.WARNING -> CrmColors.Warning
        SemanticTone.DANGER -> CrmColors.Danger
        SemanticTone.INFO -> CrmColors.Info
        SemanticTone.NEUTRAL -> CrmColors.TextSecondary
    }
    val surface = when (tone) {
        SemanticTone.PRIMARY -> CrmColors.PrimarySurface
        SemanticTone.ACCENT -> CrmColors.AccentSurface
        SemanticTone.SUCCESS -> CrmColors.SuccessSurface
        SemanticTone.WARNING -> CrmColors.WarningSurface
        SemanticTone.DANGER -> CrmColors.DangerSurface
        SemanticTone.INFO -> CrmColors.InfoSurface
        SemanticTone.NEUTRAL -> CrmColors.SurfaceSubtle
    }

    Column(
        modifier = modifier
            .clip(CrmShapes.large)
            .background(CrmColors.Surface)
            .border(1.dp, CrmColors.Border, CrmShapes.large)
            .springPress(onClick = onClick)
            .padding(vertical = CrmSpacing.md, horizontal = CrmSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(surface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = CrmColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun DashboardSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = CrmColors.TextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = CrmColors.Primary,
                )
            }
        }
    }
}
