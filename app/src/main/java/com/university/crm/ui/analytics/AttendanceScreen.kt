package com.university.crm.ui.analytics

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.core.model.AttendanceState
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone
import com.university.crm.ui.theme.springPress

@Composable
fun AttendanceScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AnalyticsViewModel = viewModel(factory = AnalyticsViewModel.factory(container.repository))
    val role by vm.currentRole.collectAsState()
    val office by vm.officeLocation.collectAsState()
    val current by vm.currentAttendance.collectAsState()
    val teamShifts by vm.teamAttendance.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessages()
        }
    }

    val state = current?.status ?: AttendanceState.OFF_SHIFT
    val isActive = state == AttendanceState.ON_SHIFT
    val isOnBreak = state == AttendanceState.ON_BREAK

    val buttonBg by animateColorAsState(
        targetValue = when {
            isActive -> CrmColors.Danger
            isOnBreak -> CrmColors.Warning
            else -> CrmColors.Primary
        },
        animationSpec = CrmMotion.smoothSpec(),
        label = "shift_btn_bg",
    )

    val pulseTransition = rememberInfiniteTransition(label = "heartbeat")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heartbeat_scale",
    )
    val ringScale by animateFloatAsState(
        targetValue = if (isActive) 1.06f else 1f,
        animationSpec = CrmMotion.bouncySpec(),
        label = "shift_ring",
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Attendance & Geofence",
                subtitle = "IST shift tracking • Haversine geofence (${office.radiusMeters}m)",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                StaggeredSpringItem(index = 0) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StatusBadge(
                                    label = state.displayName,
                                    tone = when (state) {
                                        AttendanceState.ON_SHIFT -> SemanticTone.SUCCESS
                                        AttendanceState.ON_BREAK -> SemanticTone.WARNING
                                        else -> SemanticTone.NEUTRAL
                                    },
                                )
                                if (current?.heartbeatActive == true || isActive) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .scale(pulseScale)
                                                .clip(CircleShape)
                                                .background(CrmColors.Success),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Live Heartbeat",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrmColors.Success,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Box(
                                modifier = Modifier
                                    .size(144.dp)
                                    .scale(ringScale)
                                    .clip(CircleShape)
                                    .background(buttonBg.copy(alpha = 0.12f))
                                    .border(2.dp, buttonBg.copy(alpha = 0.35f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(118.dp)
                                        .clip(CircleShape)
                                        .background(buttonBg)
                                        .springPress(
                                            pressedScale = 0.92f,
                                            onClick = {
                                                when (state) {
                                                    AttendanceState.ON_SHIFT -> vm.endShift()
                                                    AttendanceState.ON_BREAK -> vm.endBreak()
                                                    else -> vm.startShift()
                                                }
                                            },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = when (state) {
                                                AttendanceState.ON_SHIFT -> Icons.Rounded.Stop
                                                AttendanceState.ON_BREAK -> Icons.Rounded.PlayArrow
                                                else -> Icons.Rounded.PlayArrow
                                            },
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(34.dp),
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = when (state) {
                                                AttendanceState.ON_SHIFT -> "Check Out"
                                                AttendanceState.ON_BREAK -> "End Break"
                                                else -> "Check In"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Net work today: ${current?.netWorkMinutes ?: 0} min • Break: ${current?.totalBreakMinutes ?: 0} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )

                            if (isActive) {
                                Spacer(modifier = Modifier.height(12.dp))
                                SpringOutlinedButton(
                                    text = "Start Break",
                                    onClick = { vm.startBreak() },
                                    leadingIcon = Icons.Rounded.Coffee,
                                )
                            }
                        }
                    }
                }
            }

            item {
                StaggeredSpringItem(index = 1) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = CrmColors.Primary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = office.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrmColors.TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = office.formattedAddress,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                }
                            }
                            StatusBadge(
                                label = if (current?.isWithinGeofence != false) "In Range" else "Outside",
                                tone = if (current?.isWithinGeofence != false) SemanticTone.SUCCESS else SemanticTone.DANGER,
                                icon = Icons.Rounded.VerifiedUser,
                                showDot = false,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Allowed radius: ${office.radiusMeters} m",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                            Text(
                                text = "Distance: ${current?.distanceMeters ?: 42} m",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.Success,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Working hours: 10:00–19:00 IST • Auto-close after 60m inactivity",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrmColors.TextMuted,
                        )
                    }
                }
            }

            if (role.canViewTeamAttendance && teamShifts.isNotEmpty()) {
                item {
                    Text(
                        text = "Team Attendance Monitor (${teamShifts.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrmColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                itemsIndexed(teamShifts, key = { _, s -> s.id }) { idx, shift ->
                    StaggeredSpringItem(index = idx) {
                        SpringCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = shift.userName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrmColors.TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${shift.roleName} • ${shift.workDate}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                }
                                StatusBadge(
                                    label = shift.status.displayName,
                                    tone = when (shift.status) {
                                        AttendanceState.ON_SHIFT -> SemanticTone.SUCCESS
                                        AttendanceState.ON_BREAK -> SemanticTone.WARNING
                                        AttendanceState.AUTO_CLOSED -> SemanticTone.DANGER
                                        else -> SemanticTone.NEUTRAL
                                    },
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "In: ${shift.startedAt ?: "—"} • Net: ${shift.netWorkMinutes}m • Distance: ${shift.distanceMeters ?: 0}m" +
                                    if (shift.isLate) " • LATE" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (shift.isLate) CrmColors.Warning else CrmColors.TextMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}
