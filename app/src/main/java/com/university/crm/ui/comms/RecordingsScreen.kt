package com.university.crm.ui.comms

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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.UserRole
import com.university.crm.ui.components.AudioMiniPlayer
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Audited call recordings screen:
 * - Super Admin: ALL org recordings + audited delete action.
 * - TL / Manager: Own team recordings only (audited playback).
 * - Counsellor: Clean 403 Restricted state (Spec v1.1 & RLS).
 */
@Composable
fun RecordingsScreen(
    viewModel: CommsViewModel,
    onBack: () -> Unit,
) {
    val role by viewModel.currentRole.collectAsState()
    val calls by viewModel.calls.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val recordings = remember(calls) { calls.filter { it.hasRecording } }
    var playingId by remember { mutableStateOf<String?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0.25f) }

    LaunchedEffect(playingId) {
        if (playingId != null) {
            while (playingId != null && playbackProgress < 1f) {
                delay(400L)
                playbackProgress = (playbackProgress + 0.04f).coerceAtMost(1f)
            }
            if (playbackProgress >= 1f) {
                playingId = null
                playbackProgress = 0f
            }
        }
    }

    Scaffold(
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Call Recordings",
                subtitle = "Audited playback • 30-day retention policy",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (role?.canListenRecordings != true) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    title = "403 • Access Restricted",
                    subtitle = "Counsellors do not have permission to view, play, or download call recordings (Spec v1.1 & RLS enforced).",
                    icon = Icons.Rounded.Block,
                    tone = SemanticTone.DANGER,
                    actionLabel = "Go Back",
                    onActionClick = onBack,
                )
            }
            return@Scaffold
        }

        if (recordings.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    title = "No recordings available",
                    subtitle = "Completed calls with archived audio appear here for 30 days.",
                    icon = Icons.Rounded.GraphicEq,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = if (role == UserRole.SUPER_ADMIN) {
                            "Showing all organization recordings (${recordings.size}) — presigned 60s URLs audited."
                        } else {
                            "Showing your team's recordings (${recordings.size}) — playback audited."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextSecondary,
                    )
                }

                itemsIndexed(recordings, key = { _, c -> c.id }) { index, rec ->
                    val isPlaying = playingId == rec.id
                    val daysLeft = rec.recordingDaysRemaining ?: 24
                    StaggeredSpringItem(index = index) {
                        SpringCard {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${rec.studentName} (${rec.leadNumber})",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = CrmColors.TextPrimary,
                                        )
                                        Text(
                                            text = "Counsellor: ${rec.counsellorName} • ${rec.startedAt}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrmColors.TextTertiary,
                                        )
                                    }
                                    StatusBadge(
                                        label = "$daysLeft d left",
                                        tone = if (daysLeft <= 5) SemanticTone.DANGER else SemanticTone.WARNING,
                                    )
                                    if (role == UserRole.SUPER_ADMIN) {
                                        SpringIconButton(
                                            icon = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete recording",
                                            onClick = {
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Recording delete queued (audited Super Admin action)")
                                                }
                                            },
                                            size = 38.dp,
                                            iconSize = 18.dp,
                                            tint = CrmColors.Danger,
                                            containerColor = CrmColors.DangerContainer,
                                        )
                                    }
                                }

                                AudioMiniPlayer(
                                    title = "${rec.courseName} Call Recording",
                                    subtitle = rec.disposition ?: "Completed Call",
                                    isPlaying = isPlaying,
                                    progress = if (isPlaying) playbackProgress else 0f,
                                    durationLabel = "${rec.durationSeconds}s",
                                    expiryLabel = "Expires in $daysLeft days",
                                    onTogglePlay = {
                                        if (isPlaying) {
                                            playingId = null
                                        } else {
                                            playingId = rec.id
                                            playbackProgress = 0.05f
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
