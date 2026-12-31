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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

@Composable
fun TelephonyConfigScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AdminViewModel = viewModel(factory = AdminViewModel.factory(container.repository))
    val role by vm.currentRole.collectAsState()
    val config by vm.telephonyConfig.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var callerId by remember(config.callerId) { mutableStateOf(config.callerId) }
    var writeOnlyKey by remember { mutableStateOf("") }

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
                title = "Telephony Config",
                subtitle = "Tata Smartflo / FakeTelephony & Rule S6 secrets",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (!role.canManageIntegrations) {
            EmptyState(
                title = "Super Admin Access Only",
                subtitle = "Telephony provider credentials and webhook settings are restricted.",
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
                SpringCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Active Provider",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        StatusBadge(
                            label = if (config.webhookHealthy) "Webhook Healthy" else "Degraded",
                            tone = if (config.webhookHealthy) SemanticTone.SUCCESS else SemanticTone.DANGER,
                            icon = Icons.Rounded.PhoneInTalk,
                            showDot = false,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SpringChip(
                            label = "Tata Smartflo",
                            selected = config.provider.equals("smartflo", true),
                            onClick = { vm.updateTelephonyProvider("smartflo", callerId) },
                        )
                        SpringChip(
                            label = "FakeTelephony (Dev)",
                            selected = !config.provider.equals("smartflo", true),
                            onClick = { vm.updateTelephonyProvider("fake", callerId) },
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Webhook URL: ${config.webhookUrl}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextSecondary,
                    )
                }
            }

            item {
                SpringCard(
                    containerColor = CrmColors.InfoTint,
                    elevation = 0.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StatusBadge(
                        label = "Rule S6: Write-Only Secret Storage",
                        tone = SemanticTone.INFO,
                        icon = Icons.Rounded.Security,
                        showDot = false,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "API keys are encrypted with AES-256-GCM at rest and are never returned by any API after saving. Current key: ${config.maskedApiKey}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextPrimary,
                    )
                }
            }

            item {
                SpringCard(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = callerId,
                        onValueChange = { callerId = it },
                        label = { Text("Masked Caller ID (DID)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = writeOnlyKey,
                        onValueChange = { writeOnlyKey = it },
                        label = { Text("Rotate API Key (Write-Only)") },
                        placeholder = { Text("Leave blank to keep existing key") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    SpringButton(
                        text = "Save Telephony Configuration",
                        onClick = {
                            vm.updateTelephonyProvider(config.provider, callerId.trim())
                            writeOnlyKey = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
