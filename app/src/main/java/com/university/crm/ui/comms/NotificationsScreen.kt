package com.university.crm.ui.comms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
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
import com.university.crm.core.model.NotificationType
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

/**
 * Real-time notification feed (SSE + Web Push events): follow-ups, escalations,
 * lead assignments, benchmarks, and backlog alerts (Rule S1: zero PII in body).
 */
@Composable
fun NotificationsScreen(
    viewModel: CommsViewModel,
    onBack: () -> Unit,
) {
    val notifications by viewModel.notifications.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val unreadCount = notifications.count { !it.isRead }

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
                title = "Notifications",
                subtitle = if (unreadCount > 0) "$unreadCount unread alert(s)" else "All caught up",
                onBackClick = onBack,
                actions = {
                    if (unreadCount > 0) {
                        SpringIconButton(
                            icon = Icons.Rounded.DoneAll,
                            contentDescription = "Mark all read",
                            onClick = { viewModel.markAllNotificationsRead() },
                            size = 40.dp,
                            iconSize = 20.dp,
                            tint = CrmColors.Primary,
                            containerColor = CrmColors.PrimaryContainer,
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (notifications.isEmpty()) {
            EmptyState(
                title = "No notifications",
                subtitle = "Follow-up reminders, escalations, and assignments will appear here live.",
                icon = Icons.Rounded.Notifications,
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(notifications, key = { _, n -> n.id }) { index, item ->
                    val tone = when (item.type) {
                        NotificationType.FOLLOWUP_OVERDUE, NotificationType.BACKLOG_ALERT, NotificationType.CIRCUIT_OPEN -> SemanticTone.DANGER
                        NotificationType.HOT_LEAD_REMINDER, NotificationType.ATTEMPT_SHORTFALL -> SemanticTone.WARNING
                        NotificationType.FOLLOWUP_DUE, NotificationType.MEETING_REMINDER -> SemanticTone.INFO
                        NotificationType.LEAD_ASSIGNED -> SemanticTone.SUCCESS
                        NotificationType.SYSTEM -> SemanticTone.NEUTRAL
                    }
                    StaggeredSpringItem(index = index) {
                        SpringCard(
                            onClick = { viewModel.markNotificationRead(item.id) },
                            containerColor = if (item.isRead) CrmColors.Surface else CrmColors.PrimaryContainer,
                            borderColor = if (item.isRead) CrmColors.Border else CrmColors.PrimaryBorder,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (item.isRead) FontWeight.Medium else FontWeight.Bold,
                                        ),
                                        color = CrmColors.TextPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (!item.isRead) {
                                        StatusBadge(
                                            label = "NEW",
                                            tone = tone,
                                            icon = Icons.Rounded.NotificationsActive,
                                        )
                                    }
                                }
                                Text(
                                    text = item.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = listOfNotNull(item.leadNumber, item.studentName).joinToString(" • ").ifEmpty { item.type.code },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = CrmColors.TextSecondary,
                                    )
                                    Text(
                                        text = item.createdAt,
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
}
