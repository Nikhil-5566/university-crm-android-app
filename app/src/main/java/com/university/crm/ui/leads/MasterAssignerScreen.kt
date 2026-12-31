package com.university.crm.ui.leads

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.QueuePlayNext
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.UserProfile
import com.university.crm.core.model.UserRole
import com.university.crm.ui.components.AvatarBadge
import com.university.crm.ui.components.CrmSearchBar
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.FilterChipRow
import com.university.crm.ui.components.MetricTile
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmElevation
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmShapes
import com.university.crm.ui.theme.SemanticTone
import com.university.crm.ui.theme.springPress

/**
 * Master Assigner & Assignment Table screen for BOTH TL/Manager and Super Admin.
 *
 * Tab 0 — Assignment Table: full web-parity filters (`LeadsFilterSheet`),
 *   All / Unassigned / Assigned scope pills, multi-select checkboxes,
 *   single-row Assign, and floating sticky Bulk Assign bar (specific counsellor
 *   OR round-robin distribute, plus "Assign All Matching" filter mode parity).
 * Tab 1 — Round-Robin Pools: auto-assign engine monitor & team pointer toggles.
 */
@Composable
fun MasterAssignerScreen(
    viewModel: LeadsViewModel,
    onBack: () -> Unit,
) {
    val role by viewModel.currentRole.collectAsState()
    val monitor by viewModel.autoAssignMonitor.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val assignmentScope by viewModel.assignmentScope.collectAsState()
    val tableLeads by viewModel.assignmentTableLeads.collectAsState()
    val selectedIds by viewModel.selectedLeadIds.collectAsState()
    val allUsers by viewModel.users.collectAsState()
    val availableSources by viewModel.availableSources.collectAsState()
    val availableUniversities by viewModel.availableUniversities.collectAsState()
    val availableCourses by viewModel.availableCourses.collectAsState()
    val availableTeams by viewModel.availableTeams.collectAsState()
    val availableCounsellors by viewModel.availableCounsellors.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var showBulkAssignSheet by remember { mutableStateOf(false) }
    var singleAssignLead by remember { mutableStateOf<LeadDto?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it.text)
            viewModel.clearMessage()
        }
    }

    val eligibleCounsellors = remember(allUsers, role) {
        allUsers.filter { u ->
            u.isActive && u.role == UserRole.COUNSELLOR && (role == UserRole.SUPER_ADMIN || !u.teamName.isNullOrBlank())
        }.ifEmpty { allUsers.filter { it.isActive } }
    }

    val unassignedCount = remember(tableLeads) {
        tableLeads.count { it.summary.assignedCounsellorName.isNullOrBlank() }
    }
    val allVisibleSelected = tableLeads.isNotEmpty() && tableLeads.all { it.summary.id in selectedIds }

    Scaffold(
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Assignment Table",
                subtitle = if (role == UserRole.SUPER_ADMIN) {
                    "Admin • Filter, bulk assign & round-robin"
                } else {
                    "TL / Manager • Team assignment & bulk ops"
                },
                onBackClick = onBack,
                actions = {
                    if (selectedTab == 0 && filterState.activeCount > 0) {
                        SpringOutlinedButton(
                            text = "Reset",
                            onClick = { viewModel.clearAllFilters() },
                            leadingIcon = Icons.Rounded.FilterListOff,
                            contentColor = CrmColors.Danger,
                            height = 36.dp,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (role?.canAssignLeads != true) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                EmptyState(
                    title = "403 • Access Restricted",
                    subtitle = "Only Super Admin or authorized TL / Managers can access the lead assignment table and bulk assigner.",
                    icon = Icons.Rounded.Block,
                    tone = SemanticTone.DANGER,
                    actionLabel = "Go Back",
                    onActionClick = onBack,
                )
            }
            return@Scaffold
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Tab Selector
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CrmColors.Surface)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    FilterChipRow(
                        items = listOf("Assignment Table", "Round-Robin Pools"),
                        selectedIndex = selectedTab,
                        onSelect = { selectedTab = it },
                        counts = mapOf(0 to tableLeads.size, 1 to monitor.teams.size),
                        contentPadding = PaddingValues(0.dp),
                    )
                }
                HorizontalDivider(color = CrmColors.Border)

                if (selectedTab == 0) {
                    // ASSIGNMENT TABLE TAB
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CrmColors.Surface)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        // Search + Full Filter Sheet trigger
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CrmSearchBar(
                                query = filterState.searchQuery,
                                onQueryChange = viewModel::updateSearchQuery,
                                placeholder = "Search lead, name, counsellor, source…",
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (filterState.activeCount > 0) CrmColors.Primary else CrmColors.SurfaceInset,
                                border = BorderStroke(
                                    1.dp,
                                    if (filterState.activeCount > 0) CrmColors.Primary else CrmColors.Border,
                                ),
                                modifier = Modifier.springPress(onClick = { showFilterSheet = true }),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "All Filters",
                                        tint = if (filterState.activeCount > 0) CrmColors.OnPrimary else CrmColors.TextPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = if (filterState.activeCount > 0) "(${filterState.activeCount})" else "Filter",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (filterState.activeCount > 0) CrmColors.OnPrimary else CrmColors.TextPrimary,
                                    )
                                }
                            }
                        }

                        // Scope filter strip (All / Unassigned / Assigned)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AssignmentScopeFilter.entries.forEach { scope ->
                                SpringChip(
                                    label = scope.label,
                                    selected = assignmentScope == scope,
                                    onClick = { viewModel.setAssignmentScope(scope) },
                                    tone = when (scope) {
                                        AssignmentScopeFilter.UNASSIGNED -> SemanticTone.WARNING
                                        AssignmentScopeFilter.ASSIGNED -> SemanticTone.SUCCESS
                                        AssignmentScopeFilter.ALL -> SemanticTone.PRIMARY
                                    },
                                )
                            }
                        }

                        // KPI summary strip + Select All bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.springPress(
                                    onClick = {
                                        if (allVisibleSelected) {
                                            viewModel.clearLeadSelection()
                                        } else {
                                            viewModel.selectAllVisibleLeads(tableLeads)
                                        }
                                    },
                                ),
                            ) {
                                Checkbox(
                                    checked = allVisibleSelected,
                                    onCheckedChange = { checked ->
                                        if (checked) viewModel.selectAllVisibleLeads(tableLeads) else viewModel.clearLeadSelection()
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = CrmColors.Primary,
                                        uncheckedColor = CrmColors.BorderStrong,
                                    ),
                                )
                                Text(
                                    text = "Select All (${tableLeads.size})",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.TextPrimary,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(label = "Unassigned: $unassignedCount", tone = if (unassignedCount > 0) SemanticTone.WARNING else SemanticTone.SUCCESS)
                                if (selectedIds.isNotEmpty()) {
                                    StatusBadge(label = "${selectedIds.size} selected", tone = SemanticTone.PRIMARY)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = CrmColors.BorderSubtle)

                    if (tableLeads.isEmpty()) {
                        EmptyState(
                            title = "No leads match filters",
                            subtitle = "Adjust your search or open All Filters to widen the assignment table.",
                            icon = Icons.Rounded.Groups,
                            actionLabel = "Reset Filters",
                            onActionClick = {
                                viewModel.clearAllFilters()
                                viewModel.setAssignmentScope(AssignmentScopeFilter.ALL)
                            },
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 12.dp,
                                bottom = if (selectedIds.isNotEmpty()) 136.dp else 40.dp,
                            ),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            itemsIndexed(tableLeads, key = { _, dto -> dto.summary.id }) { index, dto ->
                                val s = dto.summary
                                val isSelected = s.id in selectedIds
                                val isUnassigned = s.assignedCounsellorName.isNullOrBlank()

                                StaggeredSpringItem(index = index.coerceAtMost(12)) {
                                    SpringCard(
                                        onClick = { viewModel.toggleLeadSelection(s.id) },
                                        borderColor = if (isSelected) CrmColors.Primary else CrmColors.Border,
                                        containerColor = if (isSelected) CrmColors.PrimaryContainer.copy(alpha = 0.35f) else CrmColors.Surface,
                                        contentPadding = 14.dp,
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            // Row 1: Checkbox + Student Name + Category
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Icon(
                                                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                    contentDescription = if (isSelected) "Selected" else "Not selected",
                                                    tint = if (isSelected) CrmColors.Primary else CrmColors.BorderStrong,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                                ) {
                                                    Text(
                                                        text = s.studentName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = CrmColors.TextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Text(
                                                        text = "${s.leadNumber} • ${s.courseName}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = CrmColors.TextSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                                StatusBadge(
                                                    label = s.category.displayName,
                                                    tone = when (s.category) {
                                                        LeadCategory.SUPER_HOT -> SemanticTone.DANGER
                                                        LeadCategory.HOT -> SemanticTone.WARNING
                                                        LeadCategory.WARM -> SemanticTone.INFO
                                                        LeadCategory.COLD -> SemanticTone.NEUTRAL
                                                    },
                                                )
                                            }

                                            // University / Stage line
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 32.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = "${s.universityName} • ${s.sourceName}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CrmColors.TextTertiary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "${s.dailyAttempts}/${s.totalAttempts} att.",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = CrmColors.TextSecondary,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                )
                                            }

                                            HorizontalDivider(color = CrmColors.BorderSubtle)

                                            // Row 3: Assignee Badge + Crisp non-wrapping Assign/Reassign button
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    StatusBadge(
                                                        label = if (isUnassigned) "UNASSIGNED" else s.assignedCounsellorName.orEmpty(),
                                                        tone = if (isUnassigned) SemanticTone.WARNING else SemanticTone.SUCCESS,
                                                        showDot = true,
                                                    )
                                                    if (!s.assignedTeamName.isNullOrBlank() && !isUnassigned) {
                                                        Text(
                                                            text = s.assignedTeamName.orEmpty(),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = CrmColors.TextTertiary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (isUnassigned) CrmColors.Primary else CrmColors.PrimaryContainer,
                                                    border = if (isUnassigned) null else BorderStroke(1.dp, CrmColors.PrimaryBorder),
                                                    modifier = Modifier.springPress(onClick = { singleAssignLead = dto }),
                                                ) {
                                                    Text(
                                                        text = if (isUnassigned) "Assign" else "Reassign",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                                        color = if (isUnassigned) CrmColors.OnPrimary else CrmColors.Primary,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // ROUND-ROBIN POOLS TAB
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 40.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item {
                            StaggeredSpringItem(index = 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    MetricTile(
                                        label = "Unassigned Pool",
                                        value = monitor.unassignedLeadsCount.toString(),
                                        icon = Icons.Rounded.QueuePlayNext,
                                        tone = if (monitor.unassignedLeadsCount > 0) SemanticTone.WARNING else SemanticTone.SUCCESS,
                                        modifier = Modifier.weight(1f),
                                    )
                                    MetricTile(
                                        label = "Daily Cap / Rep",
                                        value = if (monitor.rules.dailyCapPerCounsellor == 0) "∞" else monitor.rules.dailyCapPerCounsellor.toString(),
                                        icon = Icons.Rounded.Loop,
                                        tone = SemanticTone.PRIMARY,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }

                        item {
                            StaggeredSpringItem(index = 1) {
                                SpringCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Auto-Assign Engine v${monitor.rules.version}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = CrmColors.TextPrimary,
                                            )
                                            StatusBadge(
                                                label = if (monitor.rules.enabled) "ACTIVE" else "PAUSED",
                                                tone = if (monitor.rules.enabled) SemanticTone.SUCCESS else SemanticTone.WARNING,
                                                showDot = true,
                                            )
                                        }
                                        Text(
                                            text = "Strategy: ${monitor.rules.strategy.replace("_", " ").uppercase()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrmColors.TextSecondary,
                                        )
                                        Text(
                                            text = "Next Team: ${monitor.nextTeamName ?: "—"} • Next Rep: ${monitor.nextCounsellorName ?: "—"}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CrmColors.Primary,
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            StatusBadge(
                                                label = if (monitor.rules.respectWorkingHours) "Working Hrs ON" else "24×7 Pool",
                                                tone = SemanticTone.INFO,
                                            )
                                            StatusBadge(
                                                label = if (monitor.rules.respectAttendance) "Attendance ON" else "All Active Reps",
                                                tone = SemanticTone.ACCENT,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = CrmColors.Primary)
                                Text(
                                    text = "Team Round-Robin Pools (${monitor.teams.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrmColors.TextPrimary,
                                )
                            }
                        }

                        itemsIndexed(monitor.teams, key = { _, row -> row.teamId }) { index, row ->
                            StaggeredSpringItem(index = index + 2) {
                                SpringCard {
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    Text(
                                                        text = row.teamName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = CrmColors.TextPrimary,
                                                    )
                                                    if (row.isNextInQueue) {
                                                        StatusBadge(label = "NEXT", tone = SemanticTone.SUCCESS)
                                                    }
                                                }
                                                Text(
                                                    text = "Manager: ${row.managerName}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = CrmColors.TextTertiary,
                                                )
                                            }
                                            Switch(
                                                checked = row.autoAssignEnabled,
                                                onCheckedChange = { viewModel.toggleTeamAutoAssign(row.teamId) },
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = CrmColors.Surface,
                                                    checkedTrackColor = CrmColors.Primary,
                                                    uncheckedTrackColor = CrmColors.Border,
                                                ),
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text("Online: ${row.onlineCounsellors}/${row.activeCounsellors}", style = MaterialTheme.typography.labelSmall, color = CrmColors.SuccessText)
                                            Text("Assigned Today: ${row.assignedTodayCount}", style = MaterialTheme.typography.labelSmall, color = CrmColors.Primary)
                                            Text("Pending: ${row.unassignedCount}", style = MaterialTheme.typography.labelSmall, color = CrmColors.WarningText)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating Sticky Bulk Assign Bar
            AnimatedVisibility(
                visible = selectedTab == 0 && selectedIds.isNotEmpty(),
                enter = slideInVertically(animationSpec = CrmMotion.IntOffsetSmooth) { it } + fadeIn(),
                exit = slideOutVertically(animationSpec = CrmMotion.IntOffsetSmooth) { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CrmColors.TextPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(CrmElevation.Floating, RoundedCornerShape(18.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CrmColors.Surface.copy(alpha = 0.16f),
                                modifier = Modifier.springPress(onClick = { viewModel.clearLeadSelection() }),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "Clear selection",
                                    tint = CrmColors.Surface,
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .size(16.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "${selectedIds.size} lead(s) selected",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrmColors.Surface,
                                )
                                Text(
                                    text = "Ready for bulk assign",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.Surface.copy(alpha = 0.72f),
                                )
                            }
                        }
                        SpringButton(
                            text = "Bulk Assign",
                            onClick = { showBulkAssignSheet = true },
                            leadingIcon = Icons.Rounded.GroupAdd,
                            containerColor = CrmColors.Primary,
                            height = 42.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        LeadsFilterSheet(
            state = filterState,
            role = role,
            matchedCount = tableLeads.size,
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

    if (showBulkAssignSheet || singleAssignLead != null) {
        val targetIds = singleAssignLead?.let { listOf(it.summary.id) } ?: selectedIds.toList()
        val allMatchedIds = tableLeads.map { it.summary.id }
        BulkAssignSheet(
            selectedIds = targetIds,
            allMatchedIds = allMatchedIds,
            isSingle = singleAssignLead != null,
            singleLeadName = singleAssignLead?.summary?.studentName,
            counsellors = eligibleCounsellors,
            onAssignToCounsellor = { ids, rep, reason ->
                if (singleAssignLead != null && ids.size == 1) {
                    viewModel.assignLead(ids.first(), rep.id, rep.fullName, rep.teamName ?: "Admissions Team")
                } else {
                    viewModel.bulkAssignLeads(ids, rep.id, rep.fullName, rep.teamName ?: "Admissions Team", reason)
                }
                singleAssignLead = null
                showBulkAssignSheet = false
            },
            onAssignRoundRobin = { ids, reps, reason ->
                viewModel.bulkAssignRoundRobin(ids, reps, reason)
                singleAssignLead = null
                showBulkAssignSheet = false
            },
            onDismiss = {
                singleAssignLead = null
                showBulkAssignSheet = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BulkAssignSheet(
    selectedIds: List<String>,
    allMatchedIds: List<String>,
    isSingle: Boolean,
    singleLeadName: String?,
    counsellors: List<UserProfile>,
    onAssignToCounsellor: (List<String>, UserProfile, String) -> Unit,
    onAssignRoundRobin: (List<String>, List<UserProfile>, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var roundRobinMode by remember { mutableStateOf(false) }
    var assignAllMatched by remember { mutableStateOf(false) }
    var selectedRep by remember { mutableStateOf(counsellors.firstOrNull()) }
    val reasons = listOf("Manual Bulk Assign", "Workload Balance", "Escalation Override", "Shift Handover")
    var selectedReason by remember { mutableStateOf(reasons.first()) }

    val effectiveIds = if (!isSingle && assignAllMatched) allMatchedIds else selectedIds

    SpringSheet(
        onDismissRequest = onDismiss,
        title = if (isSingle) "Assign Lead" else "Bulk Assign (${effectiveIds.size} Leads)",
        subtitle = singleLeadName ?: "Assign selected or all filtered leads cleanly",
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!isSingle) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SpringChip(
                        label = "Specific Rep",
                        selected = !roundRobinMode,
                        onClick = { roundRobinMode = false },
                        tone = SemanticTone.PRIMARY,
                    )
                    SpringChip(
                        label = "Round-Robin",
                        selected = roundRobinMode,
                        onClick = { roundRobinMode = true },
                        tone = SemanticTone.ACCENT,
                    )
                }

                // Filter-mode parity toggle (`mode: "filters"`)
                if (allMatchedIds.size > selectedIds.size) {
                    Surface(
                        shape = CrmShapes.medium,
                        color = CrmColors.WarningContainer,
                        border = BorderStroke(1.dp, CrmColors.WarningBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Assign ALL ${allMatchedIds.size} matching leads",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrmColors.WarningText,
                                )
                                Text(
                                    text = "Matches web bulk-assign filter mode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextSecondary,
                                )
                            }
                            Switch(
                                checked = assignAllMatched,
                                onCheckedChange = { assignAllMatched = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CrmColors.Surface,
                                    checkedTrackColor = CrmColors.Warning,
                                ),
                            )
                        }
                    }
                }
            }

            // Reason picker
            Text("Assignment Reason", style = MaterialTheme.typography.titleSmall, color = CrmColors.TextPrimary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                reasons.forEach { reason ->
                    SpringChip(
                        label = reason,
                        selected = selectedReason == reason,
                        onClick = { selectedReason = reason },
                        tone = SemanticTone.INFO,
                    )
                }
            }

            if (roundRobinMode) {
                Surface(
                    shape = CrmShapes.medium,
                    color = CrmColors.AccentContainer,
                    border = BorderStroke(1.dp, CrmColors.AccentBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Dry-Run Preview",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.OnAccentContainer,
                        )
                        Text(
                            text = "Will evenly distribute ${effectiveIds.size} lead(s) across ${counsellors.size} active counsellor(s) (~${(effectiveIds.size + counsellors.size - 1) / counsellors.size.coerceAtLeast(1)} each).",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.TextSecondary,
                        )
                    }
                }
            } else {
                Text("Select Counsellor", style = MaterialTheme.typography.titleSmall, color = CrmColors.TextPrimary)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    counsellors.forEach { rep ->
                        val active = selectedRep?.id == rep.id
                        SpringCard(
                            onClick = { selectedRep = rep },
                            borderColor = if (active) CrmColors.Primary else CrmColors.Border,
                            containerColor = if (active) CrmColors.PrimaryContainer else CrmColors.Surface,
                            contentPadding = 12.dp,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                AvatarBadge(name = rep.fullName, size = 38.dp, tone = SemanticTone.PRIMARY)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rep.fullName, style = MaterialTheme.typography.titleSmall, color = CrmColors.TextPrimary)
                                    Text(
                                        text = "${rep.teamName ?: "Admissions Team"} • ${rep.role.displayName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                }
                                if (active) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CrmColors.Primary)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            SpringButton(
                text = if (roundRobinMode) {
                    "Distribute ${effectiveIds.size} Leads"
                } else {
                    "Assign ${effectiveIds.size} Lead(s)"
                },
                onClick = {
                    if (roundRobinMode) {
                        onAssignRoundRobin(effectiveIds, counsellors, selectedReason)
                    } else {
                        selectedRep?.let { rep ->
                            onAssignToCounsellor(effectiveIds, rep, selectedReason)
                        }
                    }
                },
                enabled = if (roundRobinMode) counsellors.isNotEmpty() else selectedRep != null,
                leadingIcon = if (roundRobinMode) Icons.Rounded.Loop else Icons.Rounded.PersonAdd,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
