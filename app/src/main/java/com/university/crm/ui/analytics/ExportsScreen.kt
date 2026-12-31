package com.university.crm.ui.analytics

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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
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
import com.university.crm.core.model.ExportFormat
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

@Composable
fun ExportsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AnalyticsViewModel = viewModel(factory = AnalyticsViewModel.factory(container.repository))
    val role by vm.currentRole.collectAsState()
    val exports by vm.exports.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val error by vm.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback, error) {
        (feedback ?: error)?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessages()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Data Exports",
                subtitle = "Role-filtered CSV & XLSX with Rule S1 protection",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (!role.canExportLeads) {
            EmptyState(
                title = "403 Restricted — Counsellor Access",
                subtitle = "Bulk lead export is disabled for Counsellors to protect student PII (Rule S1).",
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
                SpringCard(
                    containerColor = if (role.canExportFullDb) CrmColors.SuccessTint else CrmColors.WarningTint,
                    elevation = 0.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    StatusBadge(
                        label = if (role.canExportFullDb) {
                            "Super Admin: Full DB Export (Audited)"
                        } else {
                            "Manager: Limited Export (No Contacts)"
                        },
                        tone = if (role.canExportFullDb) SemanticTone.SUCCESS else SemanticTone.WARNING,
                        icon = Icons.Rounded.Security,
                        showDot = false,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (role.canExportFullDb) {
                            "Includes decrypted phone/email (38 columns). Formula-injection sanitized."
                        } else {
                            "Rule S1 omits Phone, Email, and DOB physically (35 columns: Name, Course, Source, Stage)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextPrimary,
                    )
                }
            }

            item {
                SpringCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Create New Export",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrmColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SpringButton(
                            text = "Export CSV",
                            onClick = { vm.createExport(ExportFormat.CSV) },
                            leadingIcon = Icons.Rounded.Download,
                            modifier = Modifier.weight(1f),
                        )
                        SpringOutlinedButton(
                            text = "Export XLSX",
                            onClick = { vm.createExport(ExportFormat.XLSX) },
                            leadingIcon = Icons.Rounded.Download,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Export History (${exports.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            itemsIndexed(exports, key = { _, e -> e.id }) { idx, job ->
                StaggeredSpringItem(index = idx) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = job.fileName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${job.scopeLabel} • ${job.rowCount} rows • ${job.createdAt}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                            }
                            StatusBadge(
                                label = job.expiresInLabel,
                                tone = SemanticTone.INFO,
                                showDot = false,
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusBadge(
                            label = if (job.includesContacts) "Includes PII (Audited)" else "PII Omitted (Rule S1)",
                            tone = if (job.includesContacts) SemanticTone.DANGER else SemanticTone.SUCCESS,
                            showDot = false,
                        )
                    }
                }
            }
        }
    }
}
