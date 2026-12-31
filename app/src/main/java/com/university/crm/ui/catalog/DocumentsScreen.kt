package com.university.crm.ui.catalog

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.core.model.DocumentStatus
import com.university.crm.core.model.StudentDocument
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.FilterChipRow
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    initialApplicationId: String? = null,
    modifier: Modifier = Modifier,
) {
    val vm: CatalogViewModel = viewModel(factory = CatalogViewModel.factory(container.repository))
    val allDocs by vm.documents.collectAsState()
    val role by vm.currentRole.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val error by vm.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback, error) {
        (feedback ?: error)?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessages()
        }
    }

    val docs = remember(allDocs, initialApplicationId) {
        if (initialApplicationId.isNullOrBlank()) allDocs
        else allDocs.filter { it.applicationId == initialApplicationId }
    }

    var filterIdx by remember { mutableIntStateOf(0) }
    var rejectTarget by remember { mutableStateOf<StudentDocument?>(null) }

    val filtered = remember(docs, filterIdx) {
        when (filterIdx) {
            1 -> docs.filter { it.status == DocumentStatus.PENDING }
            2 -> docs.filter { it.status == DocumentStatus.VERIFIED }
            3 -> docs.filter { it.status == DocumentStatus.REJECTED }
            else -> docs
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Documents & Verification",
                subtitle = "15-min presigned URLs • Max 10 MB PDF/Images",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            FilterChipRow(
                items = listOf("All", "Pending", "Verified", "Rejected"),
                selectedIndex = filterIdx,
                onSelect = { filterIdx = it },
                counts = mapOf(
                    0 to docs.size,
                    1 to documentStatusCount(docs, DocumentStatus.PENDING),
                    2 to documentStatusCount(docs, DocumentStatus.VERIFIED),
                    3 to documentStatusCount(docs, DocumentStatus.REJECTED),
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            )

            if (filtered.isEmpty()) {
                EmptyState(
                    title = "No documents in queue",
                    subtitle = "Uploaded student marksheets, ID proofs, and receipts appear here.",
                    icon = Icons.Rounded.Description,
                    modifier = Modifier.padding(24.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(filtered, key = { _, d -> d.id }) { idx, doc ->
                        StaggeredSpringItem(index = idx) {
                            SpringCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = doc.docType.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = CrmColors.TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "${doc.studentName} • ${doc.fileName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrmColors.TextSecondary,
                                        )
                                    }
                                    StatusBadge(
                                        label = doc.status.displayName,
                                        tone = when (doc.status) {
                                            DocumentStatus.VERIFIED -> SemanticTone.SUCCESS
                                            DocumentStatus.REJECTED -> SemanticTone.DANGER
                                            DocumentStatus.PENDING -> SemanticTone.WARNING
                                        },
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusBadge(
                                        label = "${doc.presignedExpiryMinutes}-min Presigned Preview",
                                        tone = SemanticTone.INFO,
                                        showDot = false,
                                        icon = Icons.Rounded.LockClock,
                                    )
                                    StatusBadge(
                                        label = "${String.format("%.1f", doc.fileSizeMb)} MB",
                                        tone = SemanticTone.NEUTRAL,
                                        showDot = false,
                                    )
                                }

                                doc.rejectionReason?.let { reason ->
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Rejection reason: $reason",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.Danger,
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                if (role.canVerifyDocuments && doc.status == DocumentStatus.PENDING) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        SpringOutlinedButton(
                                            text = "Reject",
                                            onClick = { rejectTarget = doc },
                                            leadingIcon = Icons.Rounded.Close,
                                            contentColor = CrmColors.Danger,
                                            borderColor = CrmColors.Danger.copy(alpha = 0.4f),
                                            modifier = Modifier.weight(1f),
                                        )
                                        SpringButton(
                                            text = "Verify",
                                            onClick = { vm.verifyDocument(doc) },
                                            leadingIcon = Icons.Rounded.CheckCircle,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                } else {
                                    SpringOutlinedButton(
                                        text = "Preview (${doc.presignedExpiryMinutes}m URL)",
                                        onClick = {
                                            vm.showMessage("Opening 15-min presigned preview for ${doc.fileName}")
                                        },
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

    rejectTarget?.let { doc ->
        var reason by remember(doc.id) { mutableStateOf("") }
        SpringSheet(
            onDismissRequest = { rejectTarget = null },
            title = "Reject ${doc.docType.displayName}",
            subtitle = "A rejection reason is mandatory and audited.",
        ) {
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Rejection Reason") },
                placeholder = { Text("e.g. Blurry scan, missing signature...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
            )
            Spacer(modifier = Modifier.height(14.dp))
            SpringButton(
                text = "Confirm Rejection",
                onClick = {
                    vm.rejectDocument(doc, reason)
                    rejectTarget = null
                },
                enabled = reason.isNotBlank(),
                containerColor = CrmColors.Danger,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
