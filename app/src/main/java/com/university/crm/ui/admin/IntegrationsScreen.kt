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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Webhook
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.core.model.CircuitBreakerState
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

@Composable
fun IntegrationsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AdminViewModel = viewModel(factory = AdminViewModel.factory(container.repository))
    val role by vm.currentRole.collectAsState()
    val webhooks by vm.webhookIntegrations.collectAsState()
    val pushConfigs by vm.universityPushConfigs.collectAsState()
    val dlqEvents by vm.dlqEvents.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Integrations & DLQ",
                subtitle = "Inbound webhooks, ERP circuit breaker & retry queue",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (!role.canManageIntegrations) {
            EmptyState(
                title = "Super Admin Access Only",
                subtitle = "Webhook secrets, University ERP sync, and DLQ replay are restricted.",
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
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = "Inbound Omnichannel Webhooks (${webhooks.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            itemsIndexed(webhooks, key = { _, w -> w.id }) { idx, hook ->
                StaggeredSpringItem(index = idx) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hook.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${hook.provider.displayName} • ${hook.endpointPath}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                                Text(
                                    text = "${hook.eventsToday} events today • Last: ${hook.lastEventAt ?: "—"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextMuted,
                                )
                            }
                            StatusBadge(
                                label = if (hook.signatureVerified) "HMAC OK" else "CHECK",
                                tone = if (hook.signatureVerified) SemanticTone.SUCCESS else SemanticTone.WARNING,
                                icon = Icons.Rounded.Webhook,
                                showDot = false,
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "University ERP Push & Circuit Breakers",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            itemsIndexed(pushConfigs, key = { _, c -> c.id }) { idx, cfg ->
                StaggeredSpringItem(index = idx) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cfg.universityName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${cfg.httpMethod} ${cfg.endpointUrl}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                                Text(
                                    text = "Failures: ${cfg.failureCount} • API Key: ${if (cfg.hasApiKey) "Stored (write-only)" else "Missing"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextMuted,
                                )
                            }
                            StatusBadge(
                                label = cfg.circuitState.name,
                                tone = when (cfg.circuitState) {
                                    CircuitBreakerState.CLOSED -> SemanticTone.SUCCESS
                                    CircuitBreakerState.HALF_OPEN -> SemanticTone.WARNING
                                    CircuitBreakerState.OPEN -> SemanticTone.DANGER
                                },
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Dead-Letter Queue (${dlqEvents.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            if (dlqEvents.isEmpty()) {
                item {
                    SpringCard(
                        containerColor = CrmColors.SuccessTint,
                        elevation = 0.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Dead-Letter Queue is Empty — all webhooks processed cleanly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.Success,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            } else {
                itemsIndexed(dlqEvents, key = { _, e -> e.id }) { idx, evt ->
                    StaggeredSpringItem(index = idx) {
                        SpringCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${evt.provider.displayName} • ${evt.externalEventId}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrmColors.TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = evt.errorMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.Danger,
                                    )
                                    Text(
                                        text = "Retries: ${evt.retryCount} • Failed: ${evt.failedAt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrmColors.TextMuted,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            SpringButton(
                                text = "Retry DLQ Event",
                                onClick = { vm.retryDlqEvent(evt.id) },
                                leadingIcon = Icons.Rounded.Refresh,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}
