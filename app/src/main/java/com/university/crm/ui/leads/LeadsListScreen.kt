package com.university.crm.ui.leads

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.PipelineStage
import com.university.crm.core.model.TriStateFilter
import com.university.crm.core.model.UserRole
import com.university.crm.ui.components.AvatarBadge
import com.university.crm.ui.components.CrmSearchBar
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmElevation
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone
import com.university.crm.ui.theme.springPress

/**
 * Role-scoped Leads List screen (ZERO raw phone/email for Counsellor/Manager — Rule S1).
 * Features progressive search, tri-state stage filter chips, attempts-count filter,
 * day call-outcome filter, `NEW` tag pill, and FAB for Quick Ingest.
 */
@Composable
fun LeadsListScreen(
    viewModel: LeadsViewModel,
    onLeadClick: (String) -> Unit,
    onOpenBulkImport: () -> Unit = {},
    onOpenEscalations: () -> Unit = {},
    onOpenMasterAssigner: () -> Unit = {},
    onCallStarted: () -> Unit = {},
) {
    val leads by viewModel.filteredLeads.collectAsState()
    val role by viewModel.currentRole.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val availableSources by viewModel.availableSources.collectAsState()
    val availableUniversities by viewModel.availableUniversities.collectAsState()
    val availableCourses by viewModel.availableCourses.collectAsState()
    val availableTeams by viewModel.availableTeams.collectAsState()
    val availableCounsellors by viewModel.availableCounsellors.collectAsState()
    val searchQuery = filterState.searchQuery
    val stageFilters = filterState.stageFilters
    val onlyNewTag = filterState.onlyNewTag
    val attemptsFilter = filterState.attemptsFilter
    val dayOutcomeFilter = filterState.dayOutcomeFilter
    val showDeferred = filterState.showDeferred
    val uiMessage by viewModel.uiMessage.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()

    var showQuickIngest by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it.text)
            viewModel.clearMessage()
        }
    }

    val activeFilterCount = filterState.activeCount

    Scaffold(
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Leads Pipeline",
                subtitle = when (role) {
                    UserRole.SUPER_ADMIN -> "All org leads • Contact view audited"
                    UserRole.MANAGER -> "Team scope • Contacts masked (S1)"
                    else -> "My assigned leads • Contacts masked (S1)"
                },
                actions = {
                    if (role?.canAssignLeads == true) {
                        SpringIconButton(
                            icon = Icons.Rounded.Groups,
                            contentDescription = "Assignment Table",
                            onClick = onOpenMasterAssigner,
                            size = 40.dp,
                            iconSize = 20.dp,
                            tint = CrmColors.Primary,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    if (role == UserRole.SUPER_ADMIN) {
                        SpringIconButton(
                            icon = Icons.Rounded.UploadFile,
                            contentDescription = "Bulk Import",
                            onClick = onOpenBulkImport,
                            size = 40.dp,
                            iconSize = 20.dp,
                        )
                    }
                    if (activeFilterCount > 0) {
                        Spacer(modifier = Modifier.width(4.dp))
                        SpringIconButton(
                            icon = Icons.Rounded.FilterListOff,
                            contentDescription = "Clear Filters",
                            onClick = { viewModel.clearAllFilters() },
                            size = 40.dp,
                            iconSize = 20.dp,
                            tint = CrmColors.Danger,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showQuickIngest = true },
                containerColor = CrmColors.Primary,
                contentColor = CrmColors.OnPrimary,
                shape = RoundedCornerShape(18.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .padding(bottom = 84.dp)
                    .springPress(onClick = { showQuickIngest = true }),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Quick Ingest")
                    Text("Ingest", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                }
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // Search & Privacy Guard strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CrmColors.Surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CrmSearchBar(
                        query = searchQuery,
                        onQueryChange = viewModel::updateSearchQuery,
                        placeholder = if (role == UserRole.SUPER_ADMIN) {
                            "Search name, LD#, course, city, phone, email…"
                        } else {
                            "Search name, LD#, course, university, city…"
                        },
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (activeFilterCount > 0) CrmColors.Primary else CrmColors.SurfaceInset,
                        border = BorderStroke(
                            1.dp,
                            if (activeFilterCount > 0) CrmColors.Primary else CrmColors.Border,
                        ),
                        modifier = Modifier.springPress(onClick = { showFilterSheet = true }),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "All Filters",
                                tint = if (activeFilterCount > 0) CrmColors.OnPrimary else CrmColors.TextPrimary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (activeFilterCount > 0) "($activeFilterCount)" else "Filter",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (activeFilterCount > 0) CrmColors.OnPrimary else CrmColors.TextPrimary,
                            )
                        }
                    }
                }

                // Tri-state Stage filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // NEW tag tri-state pill
                    val newTagLabel = when (onlyNewTag) {
                        TriStateFilter.ANY -> "NEW Tag"
                        TriStateFilter.INCLUDE -> "+ NEW Only"
                        TriStateFilter.EXCLUDE -> "− Exclude NEW"
                    }
                    SpringChip(
                        label = newTagLabel,
                        selected = onlyNewTag != TriStateFilter.ANY,
                        onClick = { viewModel.cycleNewTagFilter() },
                        leadingIcon = Icons.Rounded.NewReleases,
                        tone = if (onlyNewTag == TriStateFilter.EXCLUDE) SemanticTone.DANGER else SemanticTone.SUCCESS,
                    )

                    listOf(
                        PipelineStage.ASSIGNED_FRESH,
                        PipelineStage.NOT_CONTACTED,
                        PipelineStage.CALL_BACK_BUSY,
                        PipelineStage.VC_BOOKED,
                        PipelineStage.INTERESTED,
                        PipelineStage.FEE_PAID,
                        PipelineStage.LOST_NOT_INTERESTED,
                    ).forEach { stage ->
                        val state = stageFilters[stage] ?: TriStateFilter.ANY
                        val prefix = when (state) {
                            TriStateFilter.INCLUDE -> "+ "
                            TriStateFilter.EXCLUDE -> "− "
                            TriStateFilter.ANY -> ""
                        }
                        val tone = when (state) {
                            TriStateFilter.EXCLUDE -> SemanticTone.DANGER
                            TriStateFilter.INCLUDE -> SemanticTone.PRIMARY
                            TriStateFilter.ANY -> SemanticTone.NEUTRAL
                        }
                        SpringChip(
                            label = "$prefix${stage.displayName}",
                            selected = state != TriStateFilter.ANY,
                            onClick = { viewModel.cycleStageFilter(stage) },
                            tone = tone,
                        )
                    }
                }

                // Category, Attempts count, Day call-outcome filter row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AttemptsCountFilter.entries.forEach { filter ->
                        SpringChip(
                            label = filter.label,
                            selected = attemptsFilter == filter,
                            onClick = { viewModel.setAttemptsFilter(filter) },
                            tone = SemanticTone.ACCENT,
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    DayCallOutcomeFilter.entries.forEach { outcome ->
                        SpringChip(
                            label = outcome.label,
                            selected = dayOutcomeFilter == outcome,
                            onClick = { viewModel.setDayOutcomeFilter(outcome) },
                            tone = SemanticTone.INFO,
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    LeadCategory.entries.forEach { cat ->
                        val catState = filterState.categoryFilters[cat] ?: TriStateFilter.ANY
                        val catPrefix = when (catState) {
                            TriStateFilter.INCLUDE -> "+ "
                            TriStateFilter.EXCLUDE -> "− "
                            TriStateFilter.ANY -> ""
                        }
                        SpringChip(
                            label = "$catPrefix${cat.displayName}",
                            selected = catState != TriStateFilter.ANY,
                            onClick = { viewModel.cycleCategoryFilter(cat) },
                            tone = when {
                                catState == TriStateFilter.EXCLUDE -> SemanticTone.DANGER
                                cat == LeadCategory.SUPER_HOT -> SemanticTone.DANGER
                                cat == LeadCategory.HOT -> SemanticTone.WARNING
                                cat == LeadCategory.WARM -> SemanticTone.INFO
                                else -> SemanticTone.NEUTRAL
                            },
                        )
                    }
                    SpringChip(
                        label = if (showDeferred) "Showing Deferred" else "Hide Deferred",
                        selected = showDeferred,
                        onClick = { viewModel.toggleShowDeferred() },
                        tone = SemanticTone.NEUTRAL,
                    )
                }

                // Result count + Role/Ops quick bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${leads.size} lead(s) • Tap stage chips to cycle + / − / Any",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrmColors.TextTertiary,
                    )
                    if (role?.canViewEscalations == true) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = CrmColors.PrimaryContainer,
                                modifier = Modifier.springPress(onClick = onOpenMasterAssigner),
                            ) {
                                Text(
                                    text = "Assigner",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.Primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = CrmColors.DangerContainer,
                                modifier = Modifier.springPress(onClick = onOpenEscalations),
                            ) {
                                Text(
                                    text = "Escalations",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.DangerText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (leads.isEmpty()) {
                EmptyState(
                    title = "No matching leads",
                    subtitle = "Try adjusting your search or tri-state filter chips, or ingest a new lead.",
                    icon = Icons.Rounded.PersonSearch,
                    actionLabel = if (activeFilterCount > 0 || searchQuery.isNotBlank()) "Clear Filters" else "Quick Ingest",
                    onActionClick = {
                        if (activeFilterCount > 0 || searchQuery.isNotBlank()) {
                            viewModel.clearAllFilters()
                        } else {
                            showQuickIngest = true
                        }
                    },
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(leads, key = { _, item -> item.summary.id }) { index, dto ->
                        StaggeredSpringItem(index = index) {
                            LeadPipelineCard(
                                dto = dto,
                                onClick = { onLeadClick(dto.summary.id) },
                                onCallClick = { viewModel.initiateCall(dto.summary.id, onCallStarted) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        LeadsFilterSheet(
            state = filterState,
            role = role,
            matchedCount = leads.size,
            availableSources = availableSources,
            availableUniversities = availableUniversities,
            availableCourses = availableCourses,
            availableTeams = availableTeams,
            availableCounsellors = availableCounsellors,
            onCycleStage = viewModel::cycleStageFilter,
            onCycleSubStatus = viewModel::cycleSubStatusFilter,
            onCycleCallSubStatus = viewModel::cycleCallSubStatusFilter,
            onSetContactGroup = viewModel::setContactGroup,
            onCycleCategory = viewModel::cycleCategoryFilter,
            onCycleNewTag = viewModel::cycleNewTagFilter,
            onSetDayOutcome = viewModel::setDayOutcomeFilter,
            onSetCallDatePreset = viewModel::setCallDatePreset,
            onSetAttemptsPreset = viewModel::setAttemptsFilter,
            onSetAttemptsRange = viewModel::setAttemptsRange,
            onSetAttemptedCallsRange = viewModel::setAttemptedCallsRange,
            onSetConnectedCallsRange = viewModel::setConnectedCallsRange,
            onToggleSource = viewModel::toggleSource,
            onToggleUniversity = viewModel::toggleUniversity,
            onSetUniversityExcludeMode = viewModel::setUniversityExcludeMode,
            onToggleCourse = viewModel::toggleCourse,
            onToggleTeam = viewModel::toggleTeam,
            onToggleCounsellor = viewModel::toggleCounsellor,
            onSetSortOrder = viewModel::setSortOrder,
            onToggleDeferred = viewModel::toggleShowDeferred,
            onToggleOnlyEscalated = viewModel::toggleOnlyEscalated,
            onClearAll = viewModel::clearAllFilters,
            onDismiss = { showFilterSheet = false },
        )
    }

    if (showQuickIngest) {
        QuickIngestSheet(
            onDismiss = { showQuickIngest = false },
            isSubmitting = isBusy,
            onSubmit = { req ->
                viewModel.ingestLead(req) {
                    showQuickIngest = false
                }
            },
        )
    }
}

@Composable
private fun LeadPipelineCard(
    dto: LeadDto,
    onClick: () -> Unit,
    onCallClick: () -> Unit,
) {
    val s = dto.summary
    val categoryTone = when (s.category) {
        LeadCategory.SUPER_HOT -> SemanticTone.DANGER
        LeadCategory.HOT -> SemanticTone.WARNING
        LeadCategory.WARM -> SemanticTone.INFO
        LeadCategory.COLD -> SemanticTone.NEUTRAL
    }
    val stageTone = when (s.status) {
        PipelineStage.ENROLLED_ADMITTED, PipelineStage.FEE_PAID -> SemanticTone.SUCCESS
        PipelineStage.LOST_NOT_INTERESTED, PipelineStage.NOT_ELIGIBLE -> SemanticTone.DANGER
        PipelineStage.VC_BOOKED, PipelineStage.INTERESTED -> SemanticTone.PRIMARY
        PipelineStage.NOT_CONTACTED -> SemanticTone.WARNING
        else -> SemanticTone.NEUTRAL
    }

    SpringCard(
        onClick = onClick,
        elevation = CrmElevation.Card,
        contentPadding = 14.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AvatarBadge(name = s.studentName, size = 44.dp, tone = categoryTone)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = s.studentName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = CrmColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (s.isNewTag) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = CrmColors.Success,
                            ) {
                                Text(
                                    text = "NEW",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = "${s.leadNumber} • ${s.city}, ${s.state}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextTertiary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Rule S1: Masked Click-to-Call action (no phone number rendered)
                SpringIconButton(
                    icon = Icons.Rounded.Call,
                    contentDescription = "Masked Click to Call",
                    onClick = onCallClick,
                    size = 42.dp,
                    iconSize = 20.dp,
                    tint = CrmColors.Success,
                    containerColor = CrmColors.SuccessContainer,
                    borderColor = CrmColors.SuccessBorder,
                    shape = CircleShape,
                )
            }

            // Course & University line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = CrmColors.Primary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "${s.courseName} • ${s.universityName}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = CrmColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Rule S1 contact row: ZERO raw phone/email for Counsellor/Manager
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (dto is LeadDto.LeadForSuperAdmin) Icons.Rounded.Shield else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (dto is LeadDto.LeadForSuperAdmin) CrmColors.Accent else CrmColors.TextTertiary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = if (dto is LeadDto.LeadForSuperAdmin) {
                        "${dto.phone} • ${dto.email}"
                    } else {
                        "Contact protected • Masked Click-to-Call enabled"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (dto is LeadDto.LeadForSuperAdmin) CrmColors.Accent else CrmColors.TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Status pills row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusBadge(label = s.status.displayName, tone = stageTone, showDot = true)
                s.subStatus?.let { sub ->
                    StatusBadge(label = sub.displayName, tone = SemanticTone.ACCENT)
                }
                StatusBadge(label = s.category.displayName, tone = categoryTone)
                if (s.isEscalated) {
                    StatusBadge(label = "Escalated", tone = SemanticTone.DANGER)
                }
                if (s.isDeferred) {
                    StatusBadge(label = "Deferred", tone = SemanticTone.NEUTRAL)
                }
            }

            // Attempt meter & follow-up footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Attempts: ${s.dailyAttempts}/3 today • ${s.totalAttempts}/30 total • ${s.connectedCalls} connected",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = if (s.dailyAttempts >= 3) CrmColors.SuccessText else CrmColors.WarningText,
                )
                s.nextFollowUpAt?.let { fu ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = CrmColors.Info,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = fu.take(10),
                            style = MaterialTheme.typography.labelSmall,
                            color = CrmColors.InfoText,
                        )
                    }
                }
            }
        }
    }
}
