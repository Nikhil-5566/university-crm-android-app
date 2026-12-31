package com.university.crm.ui.leads

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LowPriority
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.university.crm.core.model.FollowUpItem
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.PipelineStage
import com.university.crm.core.model.SavedFeePitch
import com.university.crm.ui.components.AvatarBadge
import com.university.crm.ui.components.EmptyState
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
 * Full Lead Detail screen adhering strictly to Rule S1:
 * - Counsellor / Manager: ZERO raw phone or email displayed — only masked click-to-call.
 * - Super Admin: Raw contact shown inside an explicitly audited security box.
 */
@Composable
fun LeadDetailScreen(
    leadId: String,
    viewModel: LeadsViewModel,
    onBack: () -> Unit,
    onOpenFollowUps: () -> Unit = {},
    onOpenEmail: () -> Unit = {},
    onOpenVideoMeet: () -> Unit = {},
    onOpenEmiCalculator: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    onOpenAssignmentLedger: () -> Unit = {},
    onCallStarted: () -> Unit = {},
) {
    val leads by viewModel.allLeads.collectAsState()
    val timeline by viewModel.selectedTimeline.collectAsState()
    val eligibility by viewModel.selectedEligibility.collectAsState()
    val ledger by viewModel.assignmentLedger.collectAsState()
    val allFeePitches by viewModel.savedFeePitches.collectAsState()
    val allFollowUps by viewModel.followUps.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val isBusy by viewModel.isBusy.collectAsState()

    val dto = leads.firstOrNull { it.summary.id == leadId }
    var showTransitionSheet by remember { mutableStateOf(false) }
    var showSavedFeesSheet by remember { mutableStateOf(false) }
    var showFollowUpsSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(leadId) {
        viewModel.loadLeadDetails(leadId)
    }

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
                title = dto?.summary?.studentName ?: "Lead Detail",
                subtitle = dto?.summary?.leadNumber ?: "Loading…",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (dto == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                EmptyState(
                    title = "Lead not found",
                    subtitle = "This lead may be outside your role scope or removed.",
                    actionLabel = "Go Back",
                    onActionClick = onBack,
                )
            }
            return@Scaffold
        }

        val s = dto.summary
        val dailyProgress by animateFloatAsState(
            targetValue = (s.dailyAttempts / 3f).coerceIn(0f, 1f),
            animationSpec = CrmMotion.smoothSpec(),
            label = "dailyAttemptProgress",
        )
        val totalProgress by animateFloatAsState(
            targetValue = (s.totalAttempts / 30f).coerceIn(0f, 1f),
            animationSpec = CrmMotion.smoothSpec(),
            label = "totalAttemptProgress",
        )
        val leadLedger = remember(ledger, s.leadNumber) {
            ledger.filter { it.leadNumber == s.leadNumber }.take(3)
        }
        val leadFeePitches = remember(allFeePitches, s.id) {
            allFeePitches.filter { it.leadId == s.id }
        }
        val leadFollowUps = remember(allFollowUps, s.id) {
            allFollowUps.filter { it.leadId == s.id }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 44.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
            // Hero overview card
            item {
                StaggeredSpringItem(index = 0) {
                    SpringCard {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                AvatarBadge(name = s.studentName, size = 54.dp, tone = SemanticTone.PRIMARY)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.studentName,
                                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                        color = CrmColors.TextPrimary,
                                    )
                                    Text(
                                        text = "${s.courseName} • ${s.universityName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = CrmColors.TextSecondary,
                                    )
                                    Text(
                                        text = "${s.city}, ${s.state} • Source: ${s.sourceName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextTertiary,
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                StatusBadge(
                                    label = s.status.displayName,
                                    tone = when (s.status) {
                                        PipelineStage.ENROLLED_ADMITTED, PipelineStage.FEE_PAID -> SemanticTone.SUCCESS
                                        PipelineStage.LOST_NOT_INTERESTED, PipelineStage.NOT_ELIGIBLE -> SemanticTone.DANGER
                                        else -> SemanticTone.PRIMARY
                                    },
                                    showDot = true,
                                )
                                s.subStatus?.let { StatusBadge(label = it.displayName, tone = SemanticTone.ACCENT) }
                                s.callSubStatus?.let { StatusBadge(label = it.displayName, tone = SemanticTone.INFO) }
                                if (s.isNewTag) StatusBadge(label = "NEW", tone = SemanticTone.SUCCESS)
                            }

                            // Category selector strip
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                LeadCategory.entries.forEach { cat ->
                                    SpringChip(
                                        label = cat.displayName,
                                        selected = s.category == cat,
                                        onClick = { viewModel.updateCategory(s.id, cat) },
                                        tone = when (cat) {
                                            LeadCategory.SUPER_HOT -> SemanticTone.DANGER
                                            LeadCategory.HOT -> SemanticTone.WARNING
                                            LeadCategory.WARM -> SemanticTone.INFO
                                            LeadCategory.COLD -> SemanticTone.NEUTRAL
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3 Vibrant Action Tiles (Calculate Fee / Saved Fees / Follow Ups — full width, zero dead space)
            item {
                StaggeredSpringItem(index = 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        GradientActionTile(
                            icon = Icons.Rounded.Calculate,
                            label = "Calculate Fee",
                            gradientColors = listOf(Color(0xFF6366F1), Color(0xFF4F46E5)),
                            onClick = onOpenEmiCalculator,
                            modifier = Modifier.weight(1f),
                        )
                        GradientActionTile(
                            icon = Icons.Rounded.BookmarkAdded,
                            label = if (leadFeePitches.isNotEmpty()) "Saved Fees (${leadFeePitches.size})" else "Saved Fees",
                            gradientColors = listOf(Color(0xFF059669), Color(0xFF10B981)),
                            onClick = { showSavedFeesSheet = true },
                            modifier = Modifier.weight(1f),
                        )
                        GradientActionTile(
                            icon = Icons.Rounded.EventAvailable,
                            label = if (leadFollowUps.isNotEmpty()) "Follow Ups (${leadFollowUps.size})" else "Follow Ups",
                            gradientColors = listOf(Color(0xFF9333EA), Color(0xFFA855F7)),
                            onClick = { showFollowUpsSheet = true },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Full Lead Info Tiles Grid (equal-height Course/University & Source/Counsellor)
            item {
                StaggeredSpringItem(index = 2) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LeadInfoTile(
                                icon = Icons.Rounded.MenuBook,
                                label = "Course",
                                value = s.courseName.ifBlank { "Not sure, need guidance" },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            LeadInfoTile(
                                icon = Icons.Rounded.School,
                                label = "University",
                                value = s.universityName.ifBlank { "Not Assigned" },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            LeadInfoTile(
                                icon = Icons.Rounded.Groups,
                                label = "Source",
                                value = s.sourceName.ifBlank { "Direct" },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                            LeadInfoTile(
                                icon = Icons.Rounded.Person,
                                label = "Assigned Counsellor",
                                value = s.assignedCounsellorName ?: "Unassigned",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                        LeadInfoTile(
                            icon = Icons.Rounded.Schedule,
                            label = "Assigned Date & Time (IST)",
                            value = s.createdAt.ifBlank { "—" } + if (!s.assignedTeamName.isNullOrBlank()) " • ${s.assignedTeamName}" else "",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Rule S1 Contact Section
            item {
                StaggeredSpringItem(index = 1) {
                    SpringCard(
                        containerColor = if (dto is LeadDto.LeadForSuperAdmin) CrmColors.AccentContainer else CrmColors.Surface,
                        borderColor = if (dto is LeadDto.LeadForSuperAdmin) CrmColors.AccentBorder else CrmColors.Border,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = if (dto is LeadDto.LeadForSuperAdmin) Icons.Rounded.Shield else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (dto is LeadDto.LeadForSuperAdmin) CrmColors.Accent else CrmColors.Primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = if (dto is LeadDto.LeadForSuperAdmin) {
                                        "Direct Contact (Super Admin — Audited)"
                                    } else {
                                        "Protected Contact (Rule S1 Zero-Exposure)"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.TextPrimary,
                                )
                            }
                            if (dto is LeadDto.LeadForSuperAdmin) {
                                Text(
                                    text = "Phone: ${dto.phone}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = CrmColors.OnAccentContainer,
                                )
                                Text(
                                    text = "Email: ${dto.email}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = CrmColors.OnAccentContainer,
                                )
                                Text(
                                    text = "Every raw contact reveal is recorded in the SHA-256 tamper-evident audit log.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextSecondary,
                                )
                            } else {
                                Text(
                                    text = "Raw student phone numbers and email addresses are never transmitted to Counsellor or Manager devices. Use masked click-to-call or in-app email.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Quick Action Bar
            item {
                StaggeredSpringItem(index = 2) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionPill(
                            icon = Icons.Rounded.Call,
                            label = "Call",
                            tone = SemanticTone.SUCCESS,
                            onClick = { viewModel.initiateCall(s.id, onCallStarted) },
                        )
                        QuickActionPill(
                            icon = Icons.Rounded.Event,
                            label = "Follow-Up",
                            tone = SemanticTone.PRIMARY,
                            onClick = onOpenFollowUps,
                        )
                        QuickActionPill(
                            icon = Icons.Rounded.Email,
                            label = "Email",
                            tone = SemanticTone.INFO,
                            onClick = onOpenEmail,
                        )
                        QuickActionPill(
                            icon = Icons.Rounded.Videocam,
                            label = "Video Meet",
                            tone = SemanticTone.ACCENT,
                            onClick = onOpenVideoMeet,
                        )
                        QuickActionPill(
                            icon = Icons.Rounded.Calculate,
                            label = "Fee Pitch",
                            tone = SemanticTone.WARNING,
                            onClick = onOpenEmiCalculator,
                        )
                        QuickActionPill(
                            icon = Icons.Rounded.NoteAdd,
                            label = "Add Remark",
                            tone = SemanticTone.NEUTRAL,
                            onClick = { showTransitionSheet = true },
                        )
                    }
                }
            }

            // Primary Controls: Update Stage + Call (defer is automatic on lead updates)
            item {
                StaggeredSpringItem(index = 3) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SpringButton(
                            text = if (s.status.isReopenable) "Reopen / Transition" else "Update Stage",
                            onClick = { showTransitionSheet = true },
                            leadingIcon = Icons.Rounded.SwapHoriz,
                            modifier = Modifier.weight(1.4f),
                        )
                        SpringButton(
                            text = "Call",
                            onClick = { viewModel.initiateCall(s.id, onCallStarted) },
                            leadingIcon = Icons.Rounded.Call,
                            containerColor = CrmColors.Success,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Contact-Attempt Policy Meter (3/day, 30 total, 10-day window)
            item {
                StaggeredSpringItem(index = 4) {
                    SpringCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Contact-Attempt Policy",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.TextPrimary,
                                )
                                StatusBadge(
                                    label = "10-Day Window",
                                    tone = SemanticTone.INFO,
                                )
                            }

                            AttemptMeterBar(
                                label = "Daily Target",
                                valueLabel = "${s.dailyAttempts} / ${eligibility?.dailyTarget ?: 3}",
                                progress = dailyProgress,
                                color = if (s.dailyAttempts >= 3) CrmColors.Success else CrmColors.Primary,
                            )
                            AttemptMeterBar(
                                label = "Total Cycle",
                                valueLabel = "${s.totalAttempts} / ${eligibility?.maxTotal ?: 30}",
                                progress = totalProgress,
                                color = if (s.totalAttempts >= 30) CrmColors.Danger else CrmColors.Accent,
                            )
                            Text(
                                text = eligibility?.reason
                                    ?: "Targets (3/day, 30 total in 10 days) are productivity goals — Day-0 exhaustion is disabled.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextTertiary,
                            )

                            // Manual quick increment buttons (matching TempCallIncrementButtons)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SpringOutlinedButton(
                                    text = "+1 Not Answered",
                                    onClick = { viewModel.markManualAttempt(s.id, connected = false) },
                                    borderColor = CrmColors.WarningBorder,
                                    contentColor = CrmColors.WarningText,
                                    containerColor = CrmColors.WarningContainer,
                                    height = 42.dp,
                                    modifier = Modifier.weight(1f),
                                )
                                SpringOutlinedButton(
                                    text = "+1 Connected",
                                    onClick = { viewModel.markManualAttempt(s.id, connected = true) },
                                    borderColor = CrmColors.SuccessBorder,
                                    contentColor = CrmColors.SuccessText,
                                    containerColor = CrmColors.SuccessContainer,
                                    height = 42.dp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // Documents / Application Summary
            item {
                StaggeredSpringItem(index = 5) {
                    SpringCard(onClick = onOpenDocuments) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CrmColors.PrimaryContainer,
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = CrmColors.Primary,
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Documents & Application",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.TextPrimary,
                                )
                                Text(
                                    text = if ((s.feePaidAmountInr ?: 0L) > 0L) {
                                        "Fee Paid: ₹${s.feePaidAmountInr} • Open verification checklist"
                                    } else {
                                        "Review KYC, mark sheets & offer letter status"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextTertiary,
                                )
                            }
                            StatusBadge(label = "Open", tone = SemanticTone.PRIMARY)
                        }
                    }
                }
            }

            // Assignment History Snippet
            item {
                StaggeredSpringItem(index = 6) {
                    SpringCard(onClick = onOpenAssignmentLedger) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = CrmColors.Accent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = "Assignment History",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = CrmColors.TextPrimary,
                                    )
                                }
                                Text(
                                    text = "View Ledger",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.Primary,
                                )
                            }
                            Text(
                                text = "Owner: ${s.assignedCounsellorName ?: "Unassigned"} • Team: ${s.assignedTeamName ?: "—"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                            leadLedger.forEach { entry ->
                                HorizontalDivider(color = CrmColors.BorderSubtle)
                                Text(
                                    text = "${entry.toCounsellorName} (${entry.reason}) • ${entry.createdAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextTertiary,
                                )
                            }
                        }
                    }
                }
            }

            // Pipeline Hierarchy v2 Stage Timeline
            item {
                StaggeredSpringItem(index = 7) {
                    SpringCard {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Pipeline & Activity Timeline",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = CrmColors.TextPrimary,
                            )
                            if (timeline.isEmpty()) {
                                Text(
                                    text = s.latestRemark ?: "No timeline events recorded yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextTertiary,
                                )
                            } else {
                                timeline.forEachIndexed { idx, event ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(CrmColors.Primary),
                                            )
                                            if (idx < timeline.lastIndex) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(2.dp)
                                                        .height(36.dp)
                                                        .background(CrmColors.Border),
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = event.title,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = CrmColors.TextPrimary,
                                            )
                                            Text(
                                                text = event.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = CrmColors.TextSecondary,
                                            )
                                            Text(
                                                text = "${event.actorName} (${event.actorRole}) • ${event.createdAt}",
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
            }
        }
        }
    }

    if (showSavedFeesSheet && dto != null) {
        val leadFeePitches = allFeePitches.filter { it.leadId == dto.summary.id }
        SavedFeesSheet(
            studentName = dto.summary.studentName,
            pitches = leadFeePitches,
            onCalculateNew = {
                showSavedFeesSheet = false
                onOpenEmiCalculator()
            },
            onDismiss = { showSavedFeesSheet = false },
        )
    }

    if (showFollowUpsSheet && dto != null) {
        val leadFollowUps = allFollowUps.filter { it.leadId == dto.summary.id }
        LeadFollowUpsSheet(
            studentName = dto.summary.studentName,
            followUps = leadFollowUps,
            onOpenCalendar = {
                showFollowUpsSheet = false
                onOpenFollowUps()
            },
            onDismiss = { showFollowUpsSheet = false },
        )
    }

    if (showTransitionSheet && dto != null) {
        PipelineTransitionSheet(
            lead = dto.summary,
            onDismiss = { showTransitionSheet = false },
            isSubmitting = isBusy,
            onConfirm = { stage, sub, callSub, remarks ->
                viewModel.transitionPipeline(
                    leadId = dto.summary.id,
                    toStage = stage,
                    subStatus = sub,
                    callSubStatus = callSub,
                    remarks = remarks,
                ) {
                    showTransitionSheet = false
                }
            },
        )
    }
}

@Composable
private fun LeadInfoTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CrmColors.Surface,
        border = BorderStroke(1.dp, CrmColors.BorderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CrmColors.TextTertiary,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = CrmColors.TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CrmColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GradientActionTile(
    icon: ImageVector,
    label: String,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tileShape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = tileShape,
                ambientColor = gradientColors.first().copy(alpha = 0.25f),
                spotColor = gradientColors.last().copy(alpha = 0.3f),
            )
            .clip(tileShape)
            .background(Brush.horizontalGradient(gradientColors))
            .springPress(pressedScale = 0.94f, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                ),
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedFeesSheet(
    studentName: String,
    pitches: List<SavedFeePitch>,
    onCalculateNew: () -> Unit,
    onDismiss: () -> Unit,
) {
    SpringSheet(
        onDismissRequest = onDismiss,
        title = "Saved Fee Pitches",
        subtitle = "$studentName • ${pitches.size} saved calculation(s)",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (pitches.isEmpty()) {
                EmptyState(
                    title = "No saved fee pitches yet",
                    subtitle = "Calculate a university fee + EMI plan and save it directly for this lead.",
                    icon = Icons.Rounded.Calculate,
                    tone = SemanticTone.SUCCESS,
                    actionLabel = "Calculate Fee Now",
                    onActionClick = onCalculateNew,
                )
            } else {
                pitches.forEach { pitch ->
                    SpringCard(contentPadding = 12.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${pitch.universityName} • ${pitch.courseName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                StatusBadge(label = pitch.paymentTerm, tone = SemanticTone.SUCCESS)
                            }
                            Text(
                                text = "Base ₹${pitch.baseFeeInr} • Cashback ₹${pitch.cashbackInr} • Net ₹${pitch.netPayableInr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                            if (pitch.emiEnabled && pitch.emiMonthlyInr != null) {
                                Text(
                                    text = "EMI: ₹${pitch.emiMonthlyInr}/mo × ${pitch.emiTenureMonths ?: 12}m (${pitch.emiPartnerName ?: "Partner"})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrmColors.Primary,
                                )
                            }
                        }
                    }
                }
                SpringButton(
                    text = "Calculate New Fee Pitch",
                    onClick = onCalculateNew,
                    leadingIcon = Icons.Rounded.Calculate,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeadFollowUpsSheet(
    studentName: String,
    followUps: List<FollowUpItem>,
    onOpenCalendar: () -> Unit,
    onDismiss: () -> Unit,
) {
    SpringSheet(
        onDismissRequest = onDismiss,
        title = "Lead Follow-Ups",
        subtitle = "$studentName • ${followUps.size} scheduled / logged",
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (followUps.isEmpty()) {
                EmptyState(
                    title = "No follow-ups scheduled",
                    subtitle = "Schedule a reminder or callback so this lead never slips.",
                    icon = Icons.Rounded.EventAvailable,
                    tone = SemanticTone.ACCENT,
                    actionLabel = "Open Follow-Ups Calendar",
                    onActionClick = onOpenCalendar,
                )
            } else {
                followUps.forEach { fu ->
                    SpringCard(contentPadding = 12.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = fu.istTimeLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                )
                                StatusBadge(
                                    label = if (fu.isOverdue) "OVERDUE" else fu.status.name,
                                    tone = if (fu.isOverdue) SemanticTone.DANGER else SemanticTone.INFO,
                                )
                            }
                            Text(
                                text = fu.notes,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                        }
                    }
                }
                SpringButton(
                    text = "Open Full Follow-Ups Calendar",
                    onClick = onOpenCalendar,
                    leadingIcon = Icons.Rounded.Event,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    tone: SemanticTone,
    onClick: () -> Unit,
) {
    val colors = tone.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.container,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.springPress(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.solid,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.content,
            )
        }
    }
}

@Composable
private fun AttemptMeterBar(
    label: String,
    valueLabel: String,
    progress: Float,
    color: androidx.compose.ui.graphics.Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = CrmColors.TextSecondary,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CrmColors.TextPrimary,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = CrmColors.SurfaceInset,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp)),
        )
    }
}
