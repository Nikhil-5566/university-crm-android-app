package com.university.crm.ui.comms

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.CompletionVerification
import com.university.crm.core.model.VideoSessionItem
import com.university.crm.core.model.VideoSessionStatus
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone
import kotlinx.coroutines.launch

/**
 * Video Counselling (Google Meet) screen enforcing the anti-auto-complete lifecycle:
 * Newly scheduled sessions remain `scheduled` & `unverified` until explicitly completed
 * by the counsellor or verified via Google Meet API reconciliation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoCounsellingScreen(
    viewModel: CommsViewModel,
    onBack: () -> Unit,
) {
    val sessions by viewModel.videoSessions.collectAsState()
    val leads by viewModel.leads.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showScheduleSheet by remember { mutableStateOf(false) }
    var completeTarget by remember { mutableStateOf<VideoSessionItem?>(null) }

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
                title = "Video Counselling",
                subtitle = "Google Meet • Anti-auto-complete lifecycle",
                onBackClick = onBack,
                actions = {
                    SpringIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Schedule Meet",
                        onClick = { showScheduleSheet = true },
                        size = 40.dp,
                        iconSize = 20.dp,
                        tint = CrmColors.Primary,
                        containerColor = CrmColors.PrimaryContainer,
                    )
                },
            )
        },
    ) { padding ->
        if (sessions.isEmpty()) {
            EmptyState(
                title = "No video sessions",
                subtitle = "Schedule a Google Meet session to counsel students face-to-face.",
                icon = Icons.Rounded.Videocam,
                actionLabel = "Schedule Google Meet",
                onActionClick = { showScheduleSheet = true },
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CrmColors.InfoContainer,
                        border = BorderStroke(1.dp, CrmColors.InfoBorder),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = CrmColors.Info)
                            Text(
                                text = "Creating a Meet link leaves status as Scheduled / Unverified until duration & remarks are confirmed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.InfoText,
                            )
                        }
                    }
                }

                itemsIndexed(sessions, key = { _, s -> s.id }) { index, session ->
                    val statusTone = when (session.status) {
                        VideoSessionStatus.SCHEDULED -> SemanticTone.PRIMARY
                        VideoSessionStatus.STARTED -> SemanticTone.INFO
                        VideoSessionStatus.COMPLETED -> SemanticTone.SUCCESS
                        VideoSessionStatus.NO_SHOW, VideoSessionStatus.CANCELLED -> SemanticTone.DANGER
                    }
                    val verifyTone = when (session.verification) {
                        CompletionVerification.API_VERIFIED -> SemanticTone.SUCCESS
                        CompletionVerification.COUNSELLOR_CONFIRMED -> SemanticTone.INFO
                        CompletionVerification.UNVERIFIED -> SemanticTone.WARNING
                    }
                    StaggeredSpringItem(index = index) {
                        SpringCard {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${session.studentName} (${session.leadNumber})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = CrmColors.TextPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    StatusBadge(label = session.status.displayName, tone = statusTone, showDot = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(label = session.verification.displayName, tone = verifyTone)
                                    StatusBadge(label = session.meetingLink.removePrefix("https://"), tone = SemanticTone.NEUTRAL)
                                }
                                Text(
                                    text = "${session.scheduledStartTime} – ${session.scheduledEndTime}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                                if (session.notes.isNotBlank()) {
                                    Text(
                                        text = session.notes,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrmColors.TextTertiary,
                                    )
                                }
                                if (session.status == VideoSessionStatus.SCHEDULED || session.status == VideoSessionStatus.STARTED) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        SpringButton(
                                            text = "Join Meet",
                                            onClick = {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Launching ${session.meetingLink}")
                                                }
                                            },
                                            leadingIcon = Icons.Rounded.VideoCall,
                                            height = 42.dp,
                                            modifier = Modifier.weight(1f),
                                        )
                                        SpringOutlinedButton(
                                            text = "Complete",
                                            onClick = { completeTarget = session },
                                            leadingIcon = Icons.Rounded.CheckCircle,
                                            height = 42.dp,
                                            modifier = Modifier.weight(1f),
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

    if (showScheduleSheet) {
        val defaultLeadId = leads.firstOrNull()?.summary?.id ?: ""
        var start by remember { mutableStateOf("Tomorrow, 11:00 AM IST") }
        var end by remember { mutableStateOf("Tomorrow, 11:30 AM IST") }
        var notes by remember { mutableStateOf("MBA course walkthrough & EMI options") }
        SpringSheet(
            onDismissRequest = { showScheduleSheet = false },
            title = "Schedule Google Meet",
            subtitle = "Generates Meet link; leaves status Unverified",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = start,
                    onValueChange = { start = it },
                    label = { Text("Start Time (IST)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = end,
                    onValueChange = { end = it },
                    label = { Text("End Time (IST)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Session Agenda") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                SpringButton(
                    text = "Create Meet Session",
                    onClick = {
                        if (defaultLeadId.isNotEmpty()) {
                            viewModel.scheduleVideoSession(defaultLeadId, start.trim(), end.trim(), notes.trim())
                        }
                        showScheduleSheet = false
                    },
                    enabled = defaultLeadId.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    completeTarget?.let { target ->
        var duration by remember(target.id) { mutableStateOf("25") }
        var remarks by remember(target.id) { mutableStateOf("") }
        SpringSheet(
            onDismissRequest = { completeTarget = null },
            title = "Confirm Session Completed",
            subtitle = "${target.studentName} • Anti-auto-complete verification",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter(Char::isDigit) },
                    label = { Text("Actual Duration (Minutes) *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Mandatory Counselling Summary *") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                SpringButton(
                    text = "Confirm Completed",
                    onClick = {
                        val mins = duration.toIntOrNull()?.coerceAtLeast(1) ?: 15
                        viewModel.completeVideoSession(target.id, mins, remarks.trim())
                        completeTarget = null
                    },
                    enabled = remarks.trim().length >= 3 && (duration.toIntOrNull() ?: 0) > 0,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
