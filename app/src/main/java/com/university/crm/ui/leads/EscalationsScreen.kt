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
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
 * Escalations, unattended lead reassignment alerts, attempt shortfall, and backlog monitor.
 * Manager sees own team; Super Admin sees org-wide; Counsellor sees 403 Restricted.
 */
@Composable
fun EscalationsScreen(
    viewModel: LeadsViewModel,
    onLeadClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    val role by viewModel.currentRole.collectAsState()
    val escalations by viewModel.escalations.collectAsState()

    Scaffold(
        containerColor = CrmColors.Canvas,
        topBar = {
            SpringTopBar(
                title = "Escalations & Backlog",
                subtitle = "SLA alerts, attempt shortfall & backlog monitor",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (role?.canViewEscalations != true) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    title = "403 • Access Restricted",
                    subtitle = "Escalations and backlog alerts are visible only to Managers and Super Admins.",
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
                            label = "Escalated Leads",
                            value = escalations.size.toString(),
                            icon = Icons.Rounded.PriorityHigh,
                            tone = SemanticTone.DANGER,
                            modifier = Modifier.weight(1f),
                        )
                        MetricTile(
                            label = "Shortfall Target",
                            value = "30/day",
                            icon = Icons.Rounded.WarningAmber,
                            tone = SemanticTone.WARNING,
                            subtitle = "Backlog alert @ 20%",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (escalations.isEmpty()) {
                item {
                    EmptyState(
                        title = "All clear!",
                        subtitle = "No escalated leads or SLA breaches require attention right now.",
                        tone = SemanticTone.SUCCESS,
                    )
                }
            } else {
                itemsIndexed(escalations, key = { _, e -> e.id }) { index, item ->
                    StaggeredSpringItem(index = index + 1) {
                        SpringCard(onClick = { onLeadClick(item.id) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${item.studentName} (${item.leadNumber})",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = CrmColors.TextPrimary,
                                        )
                                        Text(
                                            text = "${item.courseName} • ${item.teamName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrmColors.TextTertiary,
                                        )
                                    }
                                    StatusBadge(
                                        label = item.escalationReason.replace("_", " "),
                                        tone = SemanticTone.DANGER,
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Owner: ${item.assignedCounsellorName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                    Text(
                                        text = "${item.totalAttempts} attempts • ${item.reassignmentCount} reassign(s)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = CrmColors.WarningText,
                                    )
                                }
                                Text(
                                    text = "Escalated: ${item.escalatedAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextTertiary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
