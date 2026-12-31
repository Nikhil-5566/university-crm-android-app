package com.university.crm.ui.comms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.CallStatus
import com.university.crm.core.model.UserRole
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.MetricTile
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

/**
 * Masked click-to-call dialer & recent CDR call log (Rule S1: ZERO raw phone numbers).
 * Shows Smartflo / FakeTelephony provider chip, daily call target progress, and outcome pills.
 */
@Composable
fun CallsScreen(
    viewModel: CommsViewModel,
    onOpenRecordings: () -> Unit = {},
    onLeadClick: (String) -> Unit = {},
) {
    val role by viewModel.currentRole.collectAsState()
    val leads by viewModel.leads.collectAsState()
    val calls by viewModel.calls.collectAsState()
    val activeCall by viewModel.activeCall.collectAsState()
    val telephony by viewModel.telephonyConfig.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it.text)
            viewModel.clearMessage()
        }
    }

    val connectedCount = calls.count { it.status == CallStatus.COMPLETED }
    val targetCalls = 30
    val progress = (calls.size / targetCalls.toFloat()).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = CrmColors.Canvas,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                SpringTopBar(
                    title = "Calls & Dialer",
                    subtitle = "Masked Click-to-Call • Rule S1 Zero Contact Exposure",
                    actions = {
                        if (role != UserRole.COUNSELLOR) {
                            SpringIconButton(
                                icon = Icons.Rounded.GraphicEq,
                                contentDescription = "Recordings",
                                onClick = onOpenRecordings,
                                size = 40.dp,
                                iconSize = 20.dp,
                                tint = CrmColors.Accent,
                                containerColor = CrmColors.AccentContainer,
                            )
                        }
                    },
                )
            },
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 148.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Provider status & target progress
                item {
                    StaggeredSpringItem(index = 0) {
                        SpringCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Daily Call Target",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = CrmColors.TextPrimary,
                                    )
                                    StatusBadge(
                                        label = if (telephony.provider.lowercase() == "smartflo") "Smartflo Live" else "FakeTelephony Sim",
                                        tone = if (telephony.webhookHealthy) SemanticTone.SUCCESS else SemanticTone.WARNING,
                                        showDot = true,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = CrmColors.Primary,
                                    trackColor = CrmColors.SurfaceInset,
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "${calls.size} / $targetCalls calls logged",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = CrmColors.TextPrimary,
                                    )
                                    Text(
                                        text = "$connectedCount connected",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CrmColors.SuccessText,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    StaggeredSpringItem(index = 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MetricTile(
                                label = "Total CDR Logs",
                                value = calls.size.toString(),
                                icon = Icons.Rounded.PhoneInTalk,
                                tone = SemanticTone.PRIMARY,
                                modifier = Modifier.weight(1f),
                            )
                            MetricTile(
                                label = "Connected",
                                value = connectedCount.toString(),
                                icon = Icons.Rounded.Call,
                                tone = SemanticTone.SUCCESS,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Quick masked dialer list from active leads
                item {
                    Text(
                        text = "Quick Masked Click-to-Call",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = CrmColors.TextPrimary,
                    )
                }

                itemsIndexed(leads.take(4), key = { _, dto -> "dial_${dto.summary.id}" }) { index, dto ->
                    val s = dto.summary
                    StaggeredSpringItem(index = index + 2) {
                        SpringCard(onClick = { onLeadClick(s.id) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.studentName,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = CrmColors.TextPrimary,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = CrmColors.TextTertiary)
                                        Text(
                                            text = "${s.leadNumber} • Masked bridge • ${s.courseName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrmColors.TextTertiary,
                                        )
                                    }
                                }
                                SpringIconButton(
                                    icon = Icons.Rounded.Call,
                                    contentDescription = "Start masked call",
                                    onClick = { viewModel.initiateCall(s.id) },
                                    tint = CrmColors.Success,
                                    containerColor = CrmColors.SuccessContainer,
                                    borderColor = CrmColors.SuccessBorder,
                                    shape = CircleShape,
                                )
                            }
                        }
                    }
                }

                // Recent CDR call log
                item {
                    Text(
                        text = "Recent CDR Call Log",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = CrmColors.TextPrimary,
                    )
                }

                if (calls.isEmpty()) {
                    item {
                        EmptyState(
                            title = "No calls yet",
                            subtitle = "Initiate a masked click-to-call above to begin logging CDR records.",
                            icon = Icons.Rounded.Call,
                        )
                    }
                } else {
                    itemsIndexed(calls, key = { _, c -> c.id }) { index, call ->
                        val outcomeTone = when (call.status) {
                            CallStatus.COMPLETED -> SemanticTone.SUCCESS
                            CallStatus.BUSY, CallStatus.NO_ANSWER -> SemanticTone.WARNING
                            CallStatus.FAILED, CallStatus.CANCELLED -> SemanticTone.DANGER
                            else -> SemanticTone.INFO
                        }
                        StaggeredSpringItem(index = index + 6) {
                            SpringCard(onClick = { onLeadClick(call.leadId) }) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${call.studentName} (${call.leadNumber})",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = CrmColors.TextPrimary,
                                        )
                                        StatusBadge(label = call.status.displayName, tone = outcomeTone)
                                    }
                                    Text(
                                        text = "${call.courseName} • Duration: ${call.durationSeconds}s • ${call.startedAt}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                    call.disposition?.let {
                                        Text(
                                            text = "Disposition: $it",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = CrmColors.Primary,
                                        )
                                    }
                                    call.remarks?.let {
                                        Text(
                                            text = it,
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

        ActiveCallOverlay(
            activeCall = activeCall,
            onEndCall = viewModel::endActiveCall,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}
