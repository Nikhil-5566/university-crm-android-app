package com.university.crm.ui.comms

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.CallRecord
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmElevation
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone
import kotlinx.coroutines.delay

private val CallDispositions = listOf(
    "Connected - Interested",
    "Connected - Not Interested",
    "Call Back Requested",
    "Busy",
    "No Answer",
    "Wrong Number",
    "Disconnected",
)

/**
 * Animated spring floating active-call sheet (Rule S1: zero raw phone numbers shown).
 * Includes live call timer, mute/hold controls, disposition selector, and mandatory remarks.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ActiveCallOverlay(
    activeCall: CallRecord?,
    onEndCall: (disposition: String, remarks: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = activeCall != null,
        enter = slideInVertically(CrmMotion.smoothSpec()) { it } + fadeIn(),
        exit = slideOutVertically(CrmMotion.smoothSpec()) { it } + fadeOut(),
        modifier = modifier,
    ) {
        activeCall?.let { call ->
            var elapsedSeconds by remember(call.id) { mutableIntStateOf(0) }
            var isMuted by remember(call.id) { mutableStateOf(false) }
            var isOnHold by remember(call.id) { mutableStateOf(false) }
            var selectedDisposition by remember(call.id) { mutableStateOf(CallDispositions.first()) }
            var remarks by remember(call.id) { mutableStateOf("") }

            LaunchedEffect(call.id, isOnHold) {
                while (!isOnHold) {
                    delay(1000L)
                    elapsedSeconds++
                }
            }

            val mins = elapsedSeconds / 60
            val secs = elapsedSeconds % 60
            val timerLabel = "%02d:%02d".format(mins, secs)

            Surface(
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = CrmColors.Surface,
                border = BorderStroke(1.dp, CrmColors.Border),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = CrmElevation.Modal,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        ambientColor = CrmColors.ShadowAmbient,
                        spotColor = CrmColors.ShadowSpot,
                    ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                StatusBadge(
                                    label = if (isOnHold) "ON HOLD" else "LIVE CALL",
                                    tone = if (isOnHold) SemanticTone.WARNING else SemanticTone.SUCCESS,
                                    showDot = true,
                                )
                                Text(
                                    text = timerLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CrmColors.TextPrimary,
                                )
                            }
                            Text(
                                text = "${call.studentName} • ${call.leadNumber}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = CrmColors.TextPrimary,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = CrmColors.TextTertiary,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "Masked click-to-call bridge • ${call.courseName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextTertiary,
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SpringIconButton(
                                icon = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                contentDescription = "Toggle Mute",
                                onClick = { isMuted = !isMuted },
                                tint = if (isMuted) CrmColors.Danger else CrmColors.TextPrimary,
                                containerColor = if (isMuted) CrmColors.DangerContainer else CrmColors.SurfaceInset,
                                shape = CircleShape,
                            )
                            SpringIconButton(
                                icon = if (isOnHold) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = "Toggle Hold",
                                onClick = { isOnHold = !isOnHold },
                                tint = if (isOnHold) CrmColors.Warning else CrmColors.TextPrimary,
                                containerColor = if (isOnHold) CrmColors.WarningContainer else CrmColors.SurfaceInset,
                                shape = CircleShape,
                            )
                        }
                    }

                    Text(
                        text = "Call Disposition",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = CrmColors.TextSecondary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CallDispositions.forEach { disp ->
                            SpringChip(
                                label = disp,
                                selected = selectedDisposition == disp,
                                onClick = { selectedDisposition = disp },
                                tone = when {
                                    disp.startsWith("Connected - Interested") -> SemanticTone.SUCCESS
                                    disp.startsWith("Connected - Not") || disp == "Wrong Number" -> SemanticTone.DANGER
                                    else -> SemanticTone.PRIMARY
                                },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = remarks,
                        onValueChange = { remarks = it },
                        label = { Text("Mandatory Call Remarks *") },
                        placeholder = { Text("Brief summary of conversation…", color = CrmColors.TextDisabled) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CrmColors.Primary,
                            unfocusedBorderColor = CrmColors.Border,
                            focusedContainerColor = CrmColors.Surface,
                            unfocusedContainerColor = CrmColors.SurfaceInset,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    SpringButton(
                        text = "End Call & Save Disposition",
                        onClick = { onEndCall(selectedDisposition, remarks.trim().ifEmpty { selectedDisposition }) },
                        containerColor = CrmColors.Danger,
                        leadingIcon = Icons.Rounded.CallEnd,
                        enabled = remarks.trim().length >= 3,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
            }
        }
    }
}
