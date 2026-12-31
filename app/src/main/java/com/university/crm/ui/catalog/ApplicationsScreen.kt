package com.university.crm.ui.catalog

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.core.model.ApplicationStatus
import com.university.crm.core.model.StudentApplication
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.FilterChipRow
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenDocuments: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val vm: CatalogViewModel = viewModel(factory = CatalogViewModel.factory(container.repository))
    val applications by vm.applications.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val error by vm.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback, error) {
        (feedback ?: error)?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessages()
        }
    }

    val filterLabels = listOf("All", "In Progress", "Offer / Accepted", "Enrolled")
    var selectedFilter by remember { mutableIntStateOf(0) }
    var transitionTarget by remember { mutableStateOf<StudentApplication?>(null) }

    val filtered = remember(applications, selectedFilter) {
        when (selectedFilter) {
            1 -> applications.filter {
                it.status in listOf(
                    ApplicationStatus.DRAFT,
                    ApplicationStatus.SUBMITTED,
                    ApplicationStatus.UNDER_REVIEW,
                    ApplicationStatus.DOCUMENTS_PENDING,
                    ApplicationStatus.VERIFIED,
                )
            }
            2 -> applications.filter {
                it.status == ApplicationStatus.OFFER_ISSUED || it.status == ApplicationStatus.ACCEPTED
            }
            3 -> applications.filter { it.status == ApplicationStatus.ENROLLED }
            else -> applications
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Applications & Offers",
                subtitle = "10-state admission lifecycle & ERP sync",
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
                items = filterLabels,
                selectedIndex = selectedFilter,
                onSelect = { selectedFilter = it },
                counts = mapOf(
                    0 to applications.size,
                    1 to applications.count { it.status.stepIndex in 0..4 },
                    2 to applications.count { it.status.stepIndex in 5..6 },
                    3 to applicationStatusCount(applications, ApplicationStatus.ENROLLED),
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            )

            if (filtered.isEmpty()) {
                EmptyState(
                    title = "No applications found",
                    subtitle = "Student applications in this pipeline bucket appear here.",
                    icon = Icons.Rounded.Assignment,
                    modifier = Modifier.padding(24.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(filtered, key = { _, a -> a.id }) { idx, app ->
                        StaggeredSpringItem(index = idx) {
                            ApplicationCard(
                                app = app,
                                onAdvance = { transitionTarget = app },
                                onOpenDocs = { onOpenDocuments(app.id) },
                                onDownloadOffer = {
                                    vm.showMessage("Downloading offer letter for ${app.applicationNumber}")
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    transitionTarget?.let { app ->
        val nextStates = app.status.validNextStates()
        var chosen by remember(app.id) { mutableStateOf(nextStates.firstOrNull()) }
        var remarks by remember(app.id) { mutableStateOf("") }

        SpringSheet(
            onDismissRequest = { transitionTarget = null },
            title = "Transition ${app.applicationNumber}",
            subtitle = "Current: ${app.status.displayName} • Remarks mandatory",
        ) {
            if (nextStates.isEmpty()) {
                Text(
                    text = "This application is in a terminal state (${app.status.displayName}).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrmColors.TextSecondary,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    nextStates.take(3).forEach { state ->
                        SpringChip(
                            label = state.displayName,
                            selected = chosen == state,
                            onClick = { chosen = state },
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Mandatory Remarks") },
                    placeholder = { Text("Reason for stage change...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
                Spacer(modifier = Modifier.height(14.dp))
                SpringButton(
                    text = "Confirm Transition",
                    onClick = {
                        chosen?.let { next ->
                            vm.updateApplicationStatus(app.id, next, remarks)
                            transitionTarget = null
                        }
                    },
                    enabled = chosen != null && remarks.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ApplicationCard(
    app: StudentApplication,
    onAdvance: () -> Unit,
    onOpenDocs: () -> Unit,
    onDownloadOffer: () -> Unit,
) {
    SpringCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.studentName,
                    style = MaterialTheme.typography.titleMedium,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${app.applicationNumber} • ${app.universityName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrmColors.TextSecondary,
                )
                Text(
                    text = "${app.programName} • ${app.intakeTerm}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CrmColors.TextMuted,
                )
            }
            StatusBadge(
                label = app.status.displayName,
                tone = when {
                    app.status == ApplicationStatus.ENROLLED -> SemanticTone.SUCCESS
                    app.status == ApplicationStatus.REJECTED || app.status == ApplicationStatus.WITHDRAWN -> SemanticTone.DANGER
                    app.status == ApplicationStatus.OFFER_ISSUED || app.status == ApplicationStatus.ACCEPTED -> SemanticTone.ACCENT
                    else -> SemanticTone.INFO
                },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        ApplicationStageStepper(currentStep = app.status.stepIndex)

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusBadge(
                label = "ERP: ${app.syncStatus.uppercase()}",
                tone = when (app.syncStatus.lowercase()) {
                    "synced" -> SemanticTone.SUCCESS
                    "circuit_open", "failed" -> SemanticTone.DANGER
                    else -> SemanticTone.WARNING
                },
                showDot = false,
            )
            Text(
                text = "Updated ${app.updatedAt}",
                style = MaterialTheme.typography.labelSmall,
                color = CrmColors.TextMuted,
            )
        }

        if (app.offerLetterUrl != null) {
            Spacer(modifier = Modifier.height(10.dp))
            SpringCard(
                containerColor = CrmColors.AccentTint,
                borderColor = CrmColors.Accent.copy(alpha = 0.25f),
                elevation = 0.dp,
                contentPadding = 12.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = CrmColors.Accent,
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Column {
                            Text(
                                text = "Offer Letter Issued",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.Accent,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = app.offerIssuedAt ?: "Available for download",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrmColors.TextSecondary,
                            )
                        }
                    }
                    SpringOutlinedButton(
                        text = "PDF",
                        onClick = onDownloadOffer,
                        leadingIcon = Icons.Rounded.Download,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SpringOutlinedButton(
                text = "Documents",
                onClick = onOpenDocs,
                leadingIcon = Icons.Rounded.Description,
                modifier = Modifier.weight(1f),
            )
            if (!app.status.isTerminal) {
                SpringButton(
                    text = "Advance Stage",
                    onClick = onAdvance,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ApplicationStageStepper(currentStep: Int) {
    val totalSteps = 8
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until totalSteps) {
            val active = currentStep >= i
            val barColor by animateColorAsState(
                targetValue = when {
                    currentStep < 0 -> CrmColors.DangerTint
                    active -> CrmColors.Primary
                    else -> CrmColors.Border
                },
                animationSpec = CrmMotion.snappySpec(),
                label = "stepper_$i",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(barColor),
            )
        }
    }
}
