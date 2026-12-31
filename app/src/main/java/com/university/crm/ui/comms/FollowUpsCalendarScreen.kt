package com.university.crm.ui.comms

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.university.crm.core.model.FollowUpItem
import com.university.crm.core.model.FollowUpStatus
import com.university.crm.core.model.LeadCategory
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.FilterChipRow
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

/**
 * Follow-Ups & IST Calendar screen with Today / Overdue / Upcoming tabs,
 * mark-complete with mandatory remarks, reschedule sheet, and hot follow-up reminder badge.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowUpsCalendarScreen(
    viewModel: CommsViewModel,
    onLeadClick: (String) -> Unit = {},
) {
    val followUps by viewModel.followUps.collectAsState()
    val leads by viewModel.leads.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val tabs = listOf("Today", "Overdue", "Upcoming", "Completed")
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableStateOf("Today") }
    var completeTarget by remember { mutableStateOf<FollowUpItem?>(null) }
    var showScheduleSheet by remember { mutableStateOf(false) }

    val istDays = listOf("Mon 29", "Tue 30", "Today", "Thu 1", "Fri 2", "Sat 3")

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it.text)
            viewModel.clearMessage()
        }
    }

    val filtered = remember(followUps, selectedTab) {
        when (selectedTab) {
            0 -> followUps.filter { it.status == FollowUpStatus.SCHEDULED && !it.isOverdue }
            1 -> followUps.filter { it.isOverdue || it.status == FollowUpStatus.OVERDUE }
            2 -> followUps.filter { it.status == FollowUpStatus.SCHEDULED }
            else -> followUps.filter { it.status == FollowUpStatus.COMPLETED }
        }
    }

    val counts = mapOf(
        0 to followUps.count { it.status == FollowUpStatus.SCHEDULED && !it.isOverdue },
        1 to followUps.count { it.isOverdue || it.status == FollowUpStatus.OVERDUE },
        2 to followUps.count { it.status == FollowUpStatus.SCHEDULED },
        3 to followUps.count { it.status == FollowUpStatus.COMPLETED },
    )

    Scaffold(
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Follow-Ups & Calendar",
                subtitle = "IST (Asia/Kolkata) • Hot reminders active",
                actions = {
                    SpringIconButton(
                        icon = Icons.Rounded.Add,
                        contentDescription = "Schedule Follow-up",
                        onClick = { showScheduleSheet = true },
                        size = 40.dp,
                        iconSize = 20.dp,
                        tint = CrmColors.Primary,
                        containerColor = CrmColors.PrimaryContainer,
                    )
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            // IST Calendar strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                istDays.forEach { day ->
                    SpringChip(
                        label = day,
                        selected = selectedDay == day,
                        onClick = { selectedDay = day },
                        tone = if (day == "Today") SemanticTone.PRIMARY else SemanticTone.NEUTRAL,
                    )
                }
            }

            FilterChipRow(
                items = tabs,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                counts = counts,
                contentPadding = PaddingValues(horizontal = 16.dp),
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (filtered.isEmpty()) {
                EmptyState(
                    title = "No ${tabs[selectedTab].lowercase()} follow-ups",
                    subtitle = "Schedule a new follow-up to stay on top of your student pipeline.",
                    icon = Icons.Rounded.Event,
                    actionLabel = "Schedule Follow-Up",
                    onActionClick = { showScheduleSheet = true },
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 148.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(filtered, key = { _, fu -> fu.id }) { index, fu ->
                        val isHot = fu.category == LeadCategory.HOT || fu.category == LeadCategory.SUPER_HOT
                        StaggeredSpringItem(index = index) {
                            SpringCard(onClick = { onLeadClick(fu.leadId) }) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${fu.studentName} (${fu.leadNumber})",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = CrmColors.TextPrimary,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (isHot) {
                                            StatusBadge(
                                                label = fu.category.displayName,
                                                tone = SemanticTone.DANGER,
                                                icon = Icons.Rounded.LocalFireDepartment,
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        StatusBadge(
                                            label = fu.istTimeLabel,
                                            tone = if (fu.isOverdue) SemanticTone.DANGER else SemanticTone.INFO,
                                            icon = Icons.Rounded.Schedule,
                                        )
                                        StatusBadge(
                                            label = fu.status.displayName,
                                            tone = if (fu.status == FollowUpStatus.COMPLETED) SemanticTone.SUCCESS else SemanticTone.PRIMARY,
                                        )
                                    }
                                    Text(
                                        text = fu.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                    if (fu.status != FollowUpStatus.COMPLETED) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            SpringOutlinedButton(
                                                text = "Complete",
                                                onClick = { completeTarget = fu },
                                                leadingIcon = Icons.Rounded.CheckCircle,
                                                height = 40.dp,
                                                modifier = Modifier.weight(1f),
                                            )
                                            SpringOutlinedButton(
                                                text = "Reschedule",
                                                onClick = { showScheduleSheet = true },
                                                height = 40.dp,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    completeTarget?.let { target ->
        var remarks by remember(target.id) { mutableStateOf("") }
        SpringSheet(
            onDismissRequest = { completeTarget = null },
            title = "Complete Follow-Up",
            subtitle = "${target.studentName} • Mandatory completion remarks",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Completion Remarks *") },
                    placeholder = { Text("Outcome of the follow-up call/discussion…", color = CrmColors.TextDisabled) },
                    minLines = 3,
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
                    text = "Mark Completed",
                    onClick = {
                        viewModel.completeFollowUp(target.id, remarks.trim())
                        completeTarget = null
                    },
                    enabled = remarks.trim().length >= 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    if (showScheduleSheet) {
        val defaultLeadId = leads.firstOrNull()?.summary?.id ?: ""
        var istTime by remember { mutableStateOf("Today, 04:30 PM IST") }
        var notes by remember { mutableStateOf("") }
        SpringSheet(
            onDismissRequest = { showScheduleSheet = false },
            title = "Schedule Follow-Up",
            subtitle = "IST timezone • Collision check enabled (±15 min)",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = istTime,
                    onValueChange = { istTime = it },
                    label = { Text("Date & Time (IST) *") },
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
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Mandatory Agenda / Notes *") },
                    minLines = 2,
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
                    text = "Schedule Follow-Up",
                    onClick = {
                        if (defaultLeadId.isNotEmpty()) {
                            viewModel.scheduleFollowUp(defaultLeadId, notes.trim(), istTime.trim())
                        }
                        showScheduleSheet = false
                    },
                    enabled = defaultLeadId.isNotEmpty() && notes.trim().length >= 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
