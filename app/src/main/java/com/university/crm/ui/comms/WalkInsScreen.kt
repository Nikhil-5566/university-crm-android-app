package com.university.crm.ui.comms

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.WalkInPurpose
import com.university.crm.core.model.WalkInStatus
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

/**
 * Walk-In Registrations screen with daily IST token generation (`WI-YYYYMMDD-XXXX`),
 * add walk-in modal sheet, and lifecycle check-in transitions (`waiting -> in_session -> completed / no_show`).
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WalkInsScreen(
    viewModel: CommsViewModel,
    onBack: () -> Unit,
) {
    val walkIns by viewModel.walkIns.collectAsState()
    val leads by viewModel.leads.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddSheet by remember { mutableStateOf(false) }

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
                title = "Walk-In Registrations",
                subtitle = "Branch tokens & campus check-in",
                onBackClick = onBack,
                actions = {
                    SpringIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Register Walk-in",
                        onClick = { showAddSheet = true },
                        size = 40.dp,
                        iconSize = 20.dp,
                        tint = CrmColors.Primary,
                        containerColor = CrmColors.PrimaryContainer,
                    )
                },
            )
        },
    ) { padding ->
        if (walkIns.isEmpty()) {
            EmptyState(
                title = "No walk-ins today",
                subtitle = "Register an in-person campus visitor to issue a sequential IST token.",
                icon = Icons.Rounded.DirectionsWalk,
                actionLabel = "Register Walk-In",
                onActionClick = { showAddSheet = true },
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(walkIns, key = { _, w -> w.id }) { index, item ->
                    val statusTone = when (item.status) {
                        WalkInStatus.WAITING -> SemanticTone.WARNING
                        WalkInStatus.IN_SESSION -> SemanticTone.INFO
                        WalkInStatus.COMPLETED -> SemanticTone.SUCCESS
                        WalkInStatus.NO_SHOW -> SemanticTone.DANGER
                    }
                    StaggeredSpringItem(index = index) {
                        SpringCard {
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
                                            text = "${item.purpose.displayName} • ${item.checkInTime}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrmColors.TextTertiary,
                                        )
                                    }
                                    StatusBadge(label = item.tokenNumber, tone = SemanticTone.ACCENT, icon = Icons.Rounded.Badge)
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    StatusBadge(label = item.status.displayName, tone = statusTone, showDot = true)
                                    Text(
                                        text = "Counsellor: ${item.counsellorName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                }
                                if (item.status == WalkInStatus.WAITING) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        SpringOutlinedButton(
                                            text = "Start Session",
                                            onClick = { viewModel.updateWalkInStatus(item.id, "in_session") },
                                            leadingIcon = Icons.Rounded.PlayArrow,
                                            height = 40.dp,
                                            modifier = Modifier.weight(1f),
                                        )
                                        SpringOutlinedButton(
                                            text = "No Show",
                                            onClick = { viewModel.updateWalkInStatus(item.id, "no_show") },
                                            borderColor = CrmColors.DangerBorder,
                                            contentColor = CrmColors.DangerText,
                                            height = 40.dp,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                } else if (item.status == WalkInStatus.IN_SESSION) {
                                    SpringButton(
                                        text = "Mark Completed",
                                        onClick = { viewModel.updateWalkInStatus(item.id, "completed", "Counselling completed at campus desk") },
                                        leadingIcon = Icons.Rounded.CheckCircle,
                                        height = 42.dp,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        var selectedPurpose by remember { mutableStateOf(WalkInPurpose.IN_PERSON_COUNSELLING) }
        val defaultLeadId = leads.firstOrNull()?.summary?.id ?: ""
        SpringSheet(
            onDismissRequest = { showAddSheet = false },
            title = "Register Campus Walk-In",
            subtitle = "Issues sequential IST token (WI-YYYYMMDD-XXXX)",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Visit Purpose",
                    style = MaterialTheme.typography.labelLarge,
                    color = CrmColors.TextSecondary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    WalkInPurpose.entries.forEach { purpose ->
                        SpringChip(
                            label = purpose.displayName,
                            selected = selectedPurpose == purpose,
                            onClick = { selectedPurpose = purpose },
                            tone = SemanticTone.PRIMARY,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                SpringButton(
                    text = "Issue Token & Check In",
                    onClick = {
                        if (defaultLeadId.isNotEmpty()) {
                            viewModel.registerWalkIn(defaultLeadId, selectedPurpose)
                        }
                        showAddSheet = false
                    },
                    enabled = defaultLeadId.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
