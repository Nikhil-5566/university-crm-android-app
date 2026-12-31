package com.university.crm.ui.leads

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.UploadFile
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.UserRole
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

/**
 * Super Admin ONLY Bulk CSV/Excel Import Wizard.
 * Shows AI column mapping preview & formula injection sanitization notice.
 * Lower roles see a clean 403 Restricted state.
 */
@Composable
fun BulkImportScreen(
    viewModel: LeadsViewModel,
    onBack: () -> Unit,
) {
    val role by viewModel.currentRole.collectAsState()
    val imports by viewModel.bulkImports.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var fileName by remember { mutableStateOf("meta_campaign_mba_2026.xlsx") }
    var rowEstimate by remember { mutableStateOf("250") }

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
                title = "Bulk Lead Import",
                subtitle = "CSV / Excel Wizard • Super Admin Only",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (role != UserRole.SUPER_ADMIN) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    title = "403 • Access Restricted",
                    subtitle = "Spec v1.1 restricts bulk CSV/Excel lead imports strictly to Super Admin accounts.",
                    icon = Icons.Rounded.Block,
                    tone = SemanticTone.DANGER,
                    actionLabel = "Go Back",
                    onActionClick = onBack,
                )
            }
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
                StaggeredSpringItem(index = 0) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CrmColors.SuccessContainer,
                        border = BorderStroke(1.dp, CrmColors.SuccessBorder),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = CrmColors.Success)
                            Column {
                                Text(
                                    text = "CSV Formula Sanitization Active",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.SuccessText,
                                )
                                Text(
                                    text = "Cells starting with =, +, -, @, \\t or \\r are auto-neutralized. AI header preview masks PII before Gemini analysis.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            item {
                StaggeredSpringItem(index = 1) {
                    SpringCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CrmColors.Accent)
                                Text(
                                    text = "AI Column Mapping Preview",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.TextPrimary,
                                )
                            }
                            listOf(
                                "Full Name" to "first_name + last_name",
                                "Mobile No." to "phone (E.164 IN)",
                                "Email ID" to "email (lowercase)",
                                "Program" to "course_id (fuzzy match)",
                                "Campus/Univ" to "university_id (fallback link)",
                            ).forEach { (source, target) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(source, style = MaterialTheme.typography.bodySmall, color = CrmColors.TextSecondary)
                                    StatusBadge(label = target, tone = SemanticTone.PRIMARY)
                                }
                            }
                        }
                    }
                }
            }

            item {
                StaggeredSpringItem(index = 2) {
                    SpringCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Run Import Batch",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = CrmColors.TextPrimary,
                            )
                            OutlinedTextField(
                                value = fileName,
                                onValueChange = { fileName = it },
                                label = { Text("File Name (.csv / .xlsx)") },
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
                            OutlinedTextField(
                                value = rowEstimate,
                                onValueChange = { rowEstimate = it.filter(Char::isDigit) },
                                label = { Text("Estimated Rows") },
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
                                text = "Start Bulk Import",
                                onClick = {
                                    val count = rowEstimate.toIntOrNull()?.coerceIn(1, 10000) ?: 100
                                    viewModel.triggerBulkImport(fileName.ifBlank { "leads_import.csv" }, count)
                                },
                                loading = isBusy,
                                leadingIcon = Icons.Rounded.UploadFile,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Recent Import Jobs (${imports.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CrmColors.TextPrimary,
                )
            }

            itemsIndexed(imports, key = { _, job -> job.id }) { index, job ->
                StaggeredSpringItem(index = index + 3) {
                    SpringCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = job.fileName,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.TextPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                StatusBadge(
                                    label = job.status.uppercase(),
                                    tone = when (job.status.lowercase()) {
                                        "completed" -> SemanticTone.SUCCESS
                                        "failed" -> SemanticTone.DANGER
                                        else -> SemanticTone.INFO
                                    },
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Total: ${job.totalRows}", style = MaterialTheme.typography.bodySmall, color = CrmColors.TextSecondary)
                                Text("Created: ${job.successCount}", style = MaterialTheme.typography.bodySmall, color = CrmColors.SuccessText)
                                Text("Dup: ${job.duplicateCount}", style = MaterialTheme.typography.bodySmall, color = CrmColors.WarningText)
                                Text("Err: ${job.errorCount}", style = MaterialTheme.typography.bodySmall, color = CrmColors.DangerText)
                            }
                            Text(
                                text = "Started: ${job.createdAt}",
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
