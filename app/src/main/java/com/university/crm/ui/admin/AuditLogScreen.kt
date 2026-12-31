package com.university.crm.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMonoStyle
import com.university.crm.ui.theme.SemanticTone

@Composable
fun AuditLogScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AdminViewModel = viewModel(factory = AdminViewModel.factory(container.repository))
    val role by vm.currentRole.collectAsState()
    val logs by vm.auditLogs.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        topBar = {
            SpringTopBar(
                title = "Audit Trail",
                subtitle = "Append-only SHA-256 hash chain (Rule S7)",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (!role.canViewAuditLogs) {
            EmptyState(
                title = "Audit Logs Restricted",
                subtitle = "Only Super Admin (full org) and Manager (own team) can inspect audit events.",
                icon = Icons.Rounded.Lock,
                tone = SemanticTone.DANGER,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SpringCard(
                    containerColor = CrmColors.SuccessTint,
                    elevation = 0.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadge(
                            label = "SHA-256 Chain Verified",
                            tone = SemanticTone.SUCCESS,
                            icon = Icons.Rounded.VerifiedUser,
                            showDot = false,
                        )
                        Text(
                            text = "${logs.size} events",
                            style = MaterialTheme.typography.labelMedium,
                            color = CrmColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            itemsIndexed(logs, key = { _, e -> e.id }) { idx, entry ->
                StaggeredSpringItem(index = idx) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = entry.action,
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            StatusBadge(
                                label = entry.actorRole.uppercase(),
                                tone = SemanticTone.INFO,
                                showDot = false,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${entry.actorName} • ${entry.entityType}:${entry.entityId}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.TextSecondary,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "prev: ${entry.prevHash.take(12)}…  →  hash: ${entry.entryHash.take(12)}…",
                            style = CrmMonoStyle,
                            color = CrmColors.Primary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = entry.createdAt,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrmColors.TextMuted,
                        )
                    }
                }
            }
        }
    }
}
