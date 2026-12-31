package com.university.crm.ui.leads

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.CallSubStatus
import com.university.crm.core.model.LeadSummary
import com.university.crm.core.model.PipelineHierarchy
import com.university.crm.core.model.PipelineStage
import com.university.crm.core.model.PipelineSubStatus
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone

/**
 * Pipeline Hierarchy v2 transition modal sheet.
 * Enforces mandatory remarks on EVERY transition and supports reopening Lost / Not Eligible leads.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PipelineTransitionSheet(
    lead: LeadSummary,
    onDismiss: () -> Unit,
    onConfirm: (PipelineStage, PipelineSubStatus?, CallSubStatus?, String) -> Unit,
    isSubmitting: Boolean = false,
) {
    val allowedStages = remember(lead.status, lead.subStatus, lead.feePaidAmountInr) {
        PipelineStage.entries.filter { target ->
            target == lead.status || PipelineHierarchy.isTransitionAllowed(
                from = lead.status,
                fromSub = lead.subStatus,
                to = target,
                hasFeePaid = (lead.feePaidAmountInr ?: 0L) > 0L,
            )
        }
    }

    var selectedStage by remember(lead.id) { mutableStateOf(lead.status) }
    var selectedSubStatus by remember(lead.id) { mutableStateOf(lead.subStatus) }
    var selectedCallSubStatus by remember(lead.id) { mutableStateOf(lead.callSubStatus) }
    var remarks by remember(lead.id) { mutableStateOf("") }

    val validSubStatuses = remember(selectedStage) {
        PipelineHierarchy.validSubStatusesFor(selectedStage)
    }
    val validCallSubStatuses = remember(selectedStage, selectedSubStatus) {
        PipelineHierarchy.validCallSubStatusesFor(selectedStage, selectedSubStatus)
    }
    val requiresLossReason = PipelineHierarchy.requiresLossReason(selectedStage, selectedSubStatus)
    val isReopening = lead.status.isReopenable && !selectedStage.isReopenable && selectedStage != lead.status
    val canSubmit = remarks.trim().length >= 3 &&
        (validSubStatuses.isEmpty() || selectedSubStatus != null)

    SpringSheet(
        onDismissRequest = onDismiss,
        title = if (lead.status.isReopenable) "Update or Reopen Stage" else "Update Pipeline Stage",
        subtitle = "${lead.leadNumber} • Current: ${lead.status.displayName}",
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (lead.status.isReopenable) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CrmColors.InfoContainer,
                    border = BorderStroke(1.dp, CrmColors.InfoBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = null,
                            tint = CrmColors.Info,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "${lead.status.displayName} is reopenable (v1.1). Select any active stage to bring this lead back into pipeline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.InfoText,
                        )
                    }
                }
            }

            Text(
                text = "1. Primary Stage",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = CrmColors.TextPrimary,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                allowedStages.forEach { stage ->
                    val tone = when (stage) {
                        PipelineStage.ENROLLED_ADMITTED, PipelineStage.FEE_PAID -> SemanticTone.SUCCESS
                        PipelineStage.LOST_NOT_INTERESTED, PipelineStage.NOT_ELIGIBLE -> SemanticTone.DANGER
                        PipelineStage.VC_BOOKED, PipelineStage.INTERESTED -> SemanticTone.PRIMARY
                        PipelineStage.NOT_CONTACTED -> SemanticTone.WARNING
                        else -> SemanticTone.NEUTRAL
                    }
                    SpringChip(
                        label = stage.displayName,
                        selected = selectedStage == stage,
                        onClick = {
                            selectedStage = stage
                            val nextSubs = PipelineHierarchy.validSubStatusesFor(stage)
                            selectedSubStatus = nextSubs.firstOrNull()
                            selectedCallSubStatus = null
                        },
                        tone = tone,
                    )
                }
            }

            AnimatedVisibility(
                visible = validSubStatuses.isNotEmpty(),
                enter = expandVertically(CrmMotion.smoothSpec()) + fadeIn(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "2. Sub-Status (Required)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = CrmColors.TextPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        validSubStatuses.forEach { sub ->
                            SpringChip(
                                label = sub.displayName,
                                selected = selectedSubStatus == sub,
                                onClick = {
                                    selectedSubStatus = sub
                                    val nextCalls = PipelineHierarchy.validCallSubStatusesFor(selectedStage, sub)
                                    selectedCallSubStatus = if (selectedCallSubStatus in nextCalls) selectedCallSubStatus else nextCalls.firstOrNull()
                                },
                                tone = if (sub == PipelineSubStatus.LOST || sub == PipelineSubStatus.NOT_REACHABLE) {
                                    SemanticTone.DANGER
                                } else {
                                    SemanticTone.ACCENT
                                },
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = validCallSubStatuses.isNotEmpty(),
                enter = expandVertically(CrmMotion.smoothSpec()) + fadeIn(),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "3. Call Reachability Sub-Status",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = CrmColors.TextPrimary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        validCallSubStatuses.forEach { callSub ->
                            SpringChip(
                                label = callSub.displayName,
                                selected = selectedCallSubStatus == callSub,
                                onClick = { selectedCallSubStatus = callSub },
                                tone = if (callSub == CallSubStatus.CONNECTED) SemanticTone.SUCCESS else SemanticTone.WARNING,
                            )
                        }
                    }
                }
            }

            if (requiresLossReason) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CrmColors.DangerContainer,
                    border = BorderStroke(1.dp, CrmColors.DangerBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = CrmColors.Danger,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Loss reason required — include clear justification in remarks below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.DangerText,
                        )
                    }
                }
            }

            if (isReopening) {
                StatusBadge(label = "Reopening lead into ${selectedStage.displayName}", tone = SemanticTone.SUCCESS)
            }

            OutlinedTextField(
                value = remarks,
                onValueChange = { remarks = it },
                label = { Text("Mandatory Remarks *") },
                placeholder = { Text("Summarize call outcome, fee discussion, or reason…", color = CrmColors.TextDisabled) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CrmColors.Primary,
                    unfocusedBorderColor = CrmColors.Border,
                    focusedContainerColor = CrmColors.Surface,
                    unfocusedContainerColor = CrmColors.SurfaceInset,
                    focusedTextColor = CrmColors.TextPrimary,
                    unfocusedTextColor = CrmColors.TextPrimary,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SpringOutlinedButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                SpringButton(
                    text = if (isReopening) "Reopen & Save" else "Save Transition",
                    onClick = { onConfirm(selectedStage, selectedSubStatus, selectedCallSubStatus, remarks.trim()) },
                    enabled = canSubmit,
                    loading = isSubmitting,
                    leadingIcon = Icons.Rounded.SwapHoriz,
                    modifier = Modifier.weight(1.4f),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
