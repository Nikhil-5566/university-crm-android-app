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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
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
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

@Composable
fun SecurityDevicesScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AdminViewModel = viewModel(factory = AdminViewModel.factory(container.repository))
    val session by vm.currentSession.collectAsState()
    val devices by vm.trustedDevices.collectAsState()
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
                title = "Security & Trusted Devices",
                subtitle = "MFA/TOTP status & recognized device sessions",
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
                            label = "MFA / TOTP Enabled",
                            tone = SemanticTone.SUCCESS,
                            icon = Icons.Rounded.VerifiedUser,
                            showDot = false,
                        )
                        StatusBadge(
                            label = "This Device Trusted",
                            tone = SemanticTone.PRIMARY,
                            icon = Icons.Rounded.Security,
                            showDot = false,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "New or unrecognized devices must verify a 6-digit OTP challenge before a session token is issued.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextPrimary,
                    )
                    session?.deviceId?.let { id ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Current Device ID: ${id.take(18)}…",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrmColors.TextSecondary,
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Recognized Devices (${devices.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            itemsIndexed(devices, key = { _, d -> d.deviceId }) { idx, dev ->
                StaggeredSpringItem(index = idx) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dev.deviceName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${dev.platform} • IP: ${dev.lastIp}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                                Text(
                                    text = "Verified: ${dev.lastVerifiedAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextMuted,
                                )
                            }
                            StatusBadge(
                                label = if (dev.isCurrent) "Current" else "Trusted",
                                tone = if (dev.isCurrent) SemanticTone.PRIMARY else SemanticTone.SUCCESS,
                                icon = Icons.Rounded.Devices,
                                showDot = false,
                            )
                        }
                        if (!dev.isCurrent) {
                            Spacer(modifier = Modifier.height(10.dp))
                            SpringOutlinedButton(
                                text = "Revoke Device Trust",
                                onClick = { vm.revokeTrustedDevice(dev.deviceId) },
                                leadingIcon = Icons.Rounded.DeleteOutline,
                                contentColor = CrmColors.Danger,
                                borderColor = CrmColors.Danger.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}
