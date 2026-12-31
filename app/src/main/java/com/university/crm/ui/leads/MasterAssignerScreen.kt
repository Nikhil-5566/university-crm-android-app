package com.university.crm.ui.leads

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.QueuePlayNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.MetricTile
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

/**
 * Master Assigner screen: round-robin pool monitor, team pointer rotation,
 * and auto-assign rules toggles (Super Admin / authorized Manager).
 */
@Composable
fun MasterAssignerScreen(
    viewModel: LeadsViewModel,
    onBack: () -> Unit,
) {
    val role by viewModel.currentRole.collectAsState()
    val monitor by viewModel.autoAssignMonitor.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it.text)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Master Assigner",
                subtitle = "Round-robin pool & team pointer rotation",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (role?.canAssignLeads != true) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    title = "403 • Access Restricted",
                    subtitle = "Only Super Admin or authorized Managers can configure lead assignment rules.",
                    icon = Icons.Rounded.Block,
                    tone = SemanticTone.DANGER,
                    actionLabel = "Go Back",
                    onActionClick = onBack,
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                StaggeredSpringItem(index = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricTile(
                            label = "Unassigned Pool",
                            value = monitor.unassignedLeadsCount.toString(),
                            icon = Icons.Rounded.QueuePlayNext,
                            tone = if (monitor.unassignedLeadsCount > 0) SemanticTone.WARNING else SemanticTone.SUCCESS,
                            modifier = Modifier.weight(1f),
                        )
                        MetricTile(
                            label = "Daily Cap / Rep",
                            value = if (monitor.rules.dailyCapPerCounsellor == 0) "∞" else monitor.rules.dailyCapPerCounsellor.toString(),
                            icon = Icons.Rounded.Loop,
                            tone = SemanticTone.PRIMARY,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                StaggeredSpringItem(index = 1) {
                    SpringCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Auto-Assign Engine v${monitor.rules.version}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.TextPrimary,
                                )
                                StatusBadge(
                                    label = if (monitor.rules.enabled) "ACTIVE" else "PAUSED",
                                    tone = if (monitor.rules.enabled) SemanticTone.SUCCESS else SemanticTone.WARNING,
                                    showDot = true,
                                )
                            }
                            Text(
                                text = "Strategy: ${monitor.rules.strategy.replace("_", " ").uppercase()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                            Text(
                                text = "Next Team Pointer: ${monitor.nextTeamName ?: "—"} • Next Counsellor: ${monitor.nextCounsellorName ?: "—"}",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = CrmColors.Primary,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(
                                    label = if (monitor.rules.respectWorkingHours) "Working Hrs ON" else "24×7 Pool",
                                    tone = SemanticTone.INFO,
                                )
                                StatusBadge(
                                    label = if (monitor.rules.respectAttendance) "Attendance ON" else "All Active Reps",
                                    tone = SemanticTone.ACCENT,
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Groups, contentDescription = null, tint = CrmColors.Primary)
                    Text(
                        text = "Team Round-Robin Pools (${monitor.teams.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = CrmColors.TextPrimary,
                    )
                }
            }

            itemsIndexed(monitor.teams, key = { _, row -> row.teamId }) { index, row ->
                StaggeredSpringItem(index = index + 2) {
                    SpringCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = row.teamName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = CrmColors.TextPrimary,
                                        )
                                        if (row.isNextInQueue) {
                                            StatusBadge(label = "NEXT IN QUEUE", tone = SemanticTone.SUCCESS)
                                        }
                                    }
                                    Text(
                                        text = "Manager: ${row.managerName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextTertiary,
                                    )
                                }
                                Switch(
                                    checked = row.autoAssignEnabled,
                                    onCheckedChange = { viewModel.toggleTeamAutoAssign(row.teamId) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = CrmColors.Surface,
                                        checkedTrackColor = CrmColors.Primary,
                                        uncheckedTrackColor = CrmColors.Border,
                                    ),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Online: ${row.onlineCounsellors}/${row.activeCounsellors}", style = MaterialTheme.typography.labelSmall, color = CrmColors.SuccessText)
                                Text("Assigned Today: ${row.assignedTodayCount}", style = MaterialTheme.typography.labelSmall, color = CrmColors.Primary)
                                Text("Pending: ${row.unassignedCount}", style = MaterialTheme.typography.labelSmall, color = CrmColors.WarningText)
                            }
                        }
                    }
                }
            }
        }
    }
}
