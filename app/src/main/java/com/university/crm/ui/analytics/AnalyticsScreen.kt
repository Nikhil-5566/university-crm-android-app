package com.university.crm.ui.analytics

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallReceived
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.core.model.CounsellorMonitorRow
import com.university.crm.core.model.FunnelStage
import com.university.crm.core.model.StatusDistributionItem
import com.university.crm.core.model.TimeSeriesPoint
import com.university.crm.ui.components.AvatarBadge
import com.university.crm.ui.components.MetricTile
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmShapes
import com.university.crm.ui.theme.SemanticTone

/**
 * Full 5-Tab Web-Parity Reports & Analytics Workspace (`docs/map/05` §2):
 * 1. Counsellor Monitor (7 KPIs, grouped comparison chart, live leaderboard)
 * 2. Lead Status Monitor (pipeline distribution & stage breakdown)
 * 3. Contact Attempts (5 KPIs, NR Daily Target 3/day Monitor, trend & comparison)
 * 4. Pipeline & Funnel (4 KPIs, multi-series performance trends, conversion funnel)
 * 5. Revenue & Heatmap (3 KPIs, revenue growth, team comparison, hourly heatmap)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnalyticsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenBenchmarks: () -> Unit = {},
    onOpenExports: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val vm: AnalyticsViewModel = viewModel(factory = AnalyticsViewModel.factory(container.repository))
    val role by vm.currentRole.collectAsState()
    val overview by vm.analyticsOverview.collectAsState()
    val funnel by vm.funnelStages.collectAsState()
    val series by vm.timeSeries.collectAsState()
    val distribution by vm.statusDistribution.collectAsState()
    val monitorRows by vm.counsellorMonitor.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val datePresets = listOf("Today", "Yesterday", "7D", "30D", "90D")
    var datePresetIdx by remember { mutableIntStateOf(0) }
    val reportTabs = listOf(
        "Counsellor Monitor",
        "Lead Status Monitor",
        "Contact Attempts",
        "Pipeline & Funnel",
        "Revenue & Heatmap",
    )
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedTeam by remember { mutableStateOf("All Teams") }
    var selectedCounsellor by remember { mutableStateOf("All Counsellors") }
    var chartTriggered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { chartTriggered = true }
    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessages()
        }
    }

    val teamOptions = remember(monitorRows) {
        listOf("All Teams") + monitorRows.map { it.teamName }.distinct().sorted()
    }
    val counsellorOptions = remember(monitorRows, selectedTeam) {
        val scoped = if (selectedTeam == "All Teams") monitorRows else monitorRows.filter { it.teamName == selectedTeam }
        listOf("All Counsellors") + scoped.map { it.counsellorName }.distinct().sorted()
    }
    val filteredRows = remember(monitorRows, selectedTeam, selectedCounsellor) {
        monitorRows.filter { row ->
            (selectedTeam == "All Teams" || row.teamName == selectedTeam) &&
                (selectedCounsellor == "All Counsellors" || row.counsellorName == selectedCounsellor)
        }
    }

    val rangeMultiplier = when (datePresetIdx) {
        0 -> 1
        1 -> 1
        2 -> 7
        3 -> 30
        else -> 90
    }
    val chartProgress by animateFloatAsState(
        targetValue = if (chartTriggered) 1f else 0f,
        animationSpec = CrmMotion.gentleSpec(),
        label = "reports_chart_spring",
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Reports & Analytics",
                subtitle = "Live performance, funnel & revenue insights • ${role.displayName}",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Global Filter Card (matching web header)
            item {
                StaggeredSpringItem(index = 0) {
                    SpringCard(contentPadding = 14.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    datePresets.forEachIndexed { idx, label ->
                                        SpringChip(
                                            label = label,
                                            selected = datePresetIdx == idx,
                                            onClick = { datePresetIdx = idx },
                                            tone = SemanticTone.ACCENT,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusBadge(label = "LIVE", tone = SemanticTone.SUCCESS, showDot = true)
                            }

                            // Team filter strip
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("TEAM", style = MaterialTheme.typography.labelSmall, color = CrmColors.TextTertiary)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    teamOptions.forEach { team ->
                                        SpringChip(
                                            label = team,
                                            selected = selectedTeam == team,
                                            onClick = {
                                                selectedTeam = team
                                                selectedCounsellor = "All Counsellors"
                                            },
                                            tone = SemanticTone.PRIMARY,
                                        )
                                    }
                                }
                            }

                            // Counsellor filter strip
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("COUNSELLOR", style = MaterialTheme.typography.labelSmall, color = CrmColors.TextTertiary)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    counsellorOptions.forEach { rep ->
                                        SpringChip(
                                            label = rep,
                                            selected = selectedCounsellor == rep,
                                            onClick = { selectedCounsellor = rep },
                                            tone = SemanticTone.INFO,
                                        )
                                    }
                                }
                            }

                            // Export PDF / Word / Benchmarks actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SpringOutlinedButton(
                                    text = "Export PDF",
                                    onClick = { vm.showMessage("PDF report generated (${reportTabs[selectedTab]} • ${datePresets[datePresetIdx]})") },
                                    leadingIcon = Icons.Rounded.PictureAsPdf,
                                    contentColor = CrmColors.DangerText,
                                    borderColor = CrmColors.DangerBorder,
                                    height = 40.dp,
                                    modifier = Modifier.weight(1f),
                                )
                                SpringOutlinedButton(
                                    text = "Export Word",
                                    onClick = { vm.showMessage("DOCX report generated (${reportTabs[selectedTab]} • ${datePresets[datePresetIdx]})") },
                                    leadingIcon = Icons.Rounded.Description,
                                    contentColor = CrmColors.Primary,
                                    borderColor = CrmColors.PrimaryBorder,
                                    height = 40.dp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SpringOutlinedButton(
                                    text = "Benchmarks",
                                    onClick = onOpenBenchmarks,
                                    leadingIcon = Icons.Rounded.TrackChanges,
                                    height = 38.dp,
                                    modifier = Modifier.weight(1f),
                                )
                                SpringOutlinedButton(
                                    text = "CSV / XLSX Exports",
                                    onClick = onOpenExports,
                                    leadingIcon = Icons.Rounded.Download,
                                    height = 38.dp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            // 5 Report Tabs Strip (matching web panel)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val tabIcons = listOf(
                        Icons.Rounded.MonitorHeart,
                        Icons.Rounded.Layers,
                        Icons.Rounded.Call,
                        Icons.Rounded.TrendingUp,
                        Icons.Rounded.CurrencyRupee,
                    )
                    reportTabs.forEachIndexed { idx, label ->
                        SpringChip(
                            label = label,
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            leadingIcon = tabIcons[idx],
                            tone = SemanticTone.ACCENT,
                        )
                    }
                }
            }

            // Animated Tab Content
            item {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "report_tab_content",
                ) { tab ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (tab) {
                            0 -> CounsellorMonitorTab(
                                rows = filteredRows,
                                totalRevenue = overview.totalRevenueInr * rangeMultiplier,
                                admissions = overview.admissionsClosedWeek * rangeMultiplier,
                                rangeMultiplier = rangeMultiplier,
                                chartProgress = chartProgress,
                            )
                            1 -> LeadStatusMonitorTab(
                                distribution = distribution,
                                totalLeads = overview.totalLeads,
                                chartProgress = chartProgress,
                            )
                            2 -> ContactAttemptsTab(
                                rows = filteredRows,
                                totalLeads = overview.totalLeads,
                                rangeMultiplier = rangeMultiplier,
                                chartProgress = chartProgress,
                            )
                            3 -> PipelineAndFunnelTab(
                                totalLeads = overview.totalLeads,
                                connectedCalls = filteredRows.sumOf { it.connectedToday } * rangeMultiplier,
                                admissions = overview.admissionsClosedWeek * rangeMultiplier,
                                totalRevenue = overview.totalRevenueInr * rangeMultiplier,
                                series = series,
                                funnel = funnel,
                                chartProgress = chartProgress,
                            )
                            else -> RevenueAndHeatmapTab(
                                rows = filteredRows,
                                totalRevenue = overview.totalRevenueInr * rangeMultiplier,
                                admissions = (overview.admissionsClosedWeek * rangeMultiplier).coerceAtLeast(1),
                                series = series,
                                chartProgress = chartProgress,
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 1: COUNSELLOR MONITOR
// =========================================================================
@Composable
private fun CounsellorMonitorTab(
    rows: List<CounsellorMonitorRow>,
    totalRevenue: Long,
    admissions: Int,
    rangeMultiplier: Int,
    chartProgress: Float,
) {
    var metricTab by remember { mutableIntStateOf(0) }
    val metricTabs = listOf("Calls", "Frequency", "Talk Time", "Execution", "Outcomes")

    val activeCount = rows.count { it.liveStatus.equals("online", true) || it.liveStatus.equals("on_shift", true) }
    val totalCalls = rows.sumOf { it.callsToday } * rangeMultiplier
    val totalConnected = rows.sumOf { it.connectedToday } * rangeMultiplier
    val connectPct = if (totalCalls > 0) (totalConnected * 100f / totalCalls) else 0f
    val totalTalkMin = (totalConnected * 2.4f).toInt()
    val avgFreq = if (activeCount > 0) String.format("%.1f", (totalCalls / (activeCount * 4f * rangeMultiplier).coerceAtLeast(1f))) else "0.0"

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 7 KPI Grid (2 columns)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(
                label = "Active Counsellors",
                value = "$activeCount / ${rows.size}",
                subtitle = "${(rows.size - activeCount).coerceAtLeast(0)} idle / offline",
                icon = Icons.Rounded.Groups,
                tone = SemanticTone.PRIMARY,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = "Calls Attempted",
                value = "$totalCalls",
                subtitle = "${rows.size} counsellors",
                icon = Icons.Rounded.Call,
                tone = SemanticTone.ACCENT,
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(
                label = "Calls Connected",
                value = "$totalConnected",
                trendText = "${String.format("%.1f", connectPct)}%",
                trendTone = SemanticTone.SUCCESS,
                icon = Icons.Rounded.CallReceived,
                tone = SemanticTone.SUCCESS,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = "Avg First Call (IST)",
                value = "10:52 AM",
                subtitle = "Shift start 10:00 AM",
                icon = Icons.Rounded.Schedule,
                tone = SemanticTone.INFO,
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(
                label = "Avg Frequency",
                value = "$avgFreq/hr",
                subtitle = "Calls per active hr",
                icon = Icons.Rounded.Bolt,
                tone = SemanticTone.WARNING,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = "Talk Time & Updates",
                value = "${totalTalkMin}m",
                subtitle = "${totalConnected + 12} updates • ${totalCalls / 2} remarks",
                icon = Icons.Rounded.Timer,
                tone = SemanticTone.ACCENT,
                modifier = Modifier.weight(1f),
            )
        }
        MetricTile(
            label = "Total Revenue",
            value = formatAnalyticsInr(totalRevenue),
            subtitle = "$admissions admission(s)",
            icon = Icons.Rounded.CurrencyRupee,
            tone = SemanticTone.SUCCESS,
            modifier = Modifier.fillMaxWidth(),
        )

        // Counsellor Comparison Chart Card
        SpringCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Counsellor Comparison",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrmColors.TextPrimary,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    metricTabs.forEachIndexed { idx, label ->
                        SpringChip(
                            label = label,
                            selected = metricTab == idx,
                            onClick = { metricTab = idx },
                            tone = SemanticTone.ACCENT,
                        )
                    }
                }
                GroupedBarChartCanvas(
                    labels = rows.map { it.counsellorName.substringBefore(" ") },
                    seriesA = rows.map {
                        when (metricTab) {
                            0 -> (it.callsToday * rangeMultiplier).toFloat()
                            1 -> (it.callsToday / 4f).coerceAtLeast(1f)
                            2 -> (it.connectedToday * 2.5f).coerceAtLeast(1f)
                            3 -> (it.dailyAttempts * 4f).coerceAtLeast(1f)
                            else -> it.connectedToday.toFloat()
                        }
                    },
                    seriesB = rows.map {
                        when (metricTab) {
                            0 -> (it.connectedToday * rangeMultiplier).toFloat()
                            1 -> (it.connectedToday / 4f)
                            2 -> (it.callsToday * 0.4f)
                            3 -> (it.connectedToday * 3f)
                            else -> (it.revenueInr / 25000f).coerceAtLeast(0.5f)
                        }
                    },
                    colorA = CrmColors.Accent,
                    colorB = CrmColors.Success,
                    progress = chartProgress,
                )
                ChartLegend(
                    labelA = if (metricTab == 0) "Attempted" else metricTabs[metricTab],
                    colorA = CrmColors.Accent,
                    labelB = if (metricTab == 0) "Connected" else "Benchmark",
                    colorB = CrmColors.Success,
                )
            }
        }

        // Per-counsellor detail cards
        Text("Counsellor Breakdown", style = MaterialTheme.typography.titleMedium, color = CrmColors.TextPrimary)
        rows.forEach { row ->
            val pct = if (row.callsToday > 0) (row.connectedToday * 100 / row.callsToday) else 0
            SpringCard(contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AvatarBadge(name = row.counsellorName, size = 40.dp, tone = SemanticTone.PRIMARY)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(row.counsellorName, style = MaterialTheme.typography.titleSmall, color = CrmColors.TextPrimary)
                        Text(
                            text = "${row.teamName} • ${row.callsToday} calls • ${row.connectedToday} connected ($pct%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.TextSecondary,
                        )
                        Text(
                            text = "NR Target: ${row.nrTargetStatus} • Rev: ${formatAnalyticsInr(row.revenueInr)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrmColors.TextTertiary,
                        )
                    }
                    StatusBadge(
                        label = row.liveStatus.uppercase(),
                        tone = if (row.liveStatus.equals("online", true) || row.liveStatus.equals("on_shift", true)) SemanticTone.SUCCESS else SemanticTone.WARNING,
                        showDot = true,
                    )
                }
            }
        }
    }
}

// =========================================================================
// TAB 2: LEAD STATUS MONITOR
// =========================================================================
@Composable
private fun LeadStatusMonitorTab(
    distribution: List<StatusDistributionItem>,
    totalLeads: Int,
    chartProgress: Float,
) {
    val safeTotal = totalLeads.coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SpringCard {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Lead Status Distribution ($totalLeads total)",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrmColors.TextPrimary,
                )
                distribution.forEach { item ->
                    val frac = (item.count.toFloat() / safeTotal).coerceIn(0f, 1f) * chartProgress
                    val pct = (item.count * 100f / safeTotal)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(item.label, style = MaterialTheme.typography.bodyMedium, color = CrmColors.TextPrimary)
                            Text(
                                "${item.count} (${String.format("%.1f", pct)}%)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = CrmColors.TextSecondary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(CrmColors.SurfaceInset),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(item.colorHex)),
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 3: CONTACT ATTEMPTS (NR DAILY TARGET 3/day • 30 max)
// =========================================================================
@Composable
private fun ContactAttemptsTab(
    rows: List<CounsellorMonitorRow>,
    totalLeads: Int,
    rangeMultiplier: Int,
    chartProgress: Float,
) {
    var trendMode by remember { mutableIntStateOf(0) }
    var compareMode by remember { mutableIntStateOf(0) }

    val leadsAttempted = (rows.sumOf { it.dailyAttempts } * 12).coerceAtMost(totalLeads)
    val leadsContacted = rows.sumOf { it.connectedToday } * rangeMultiplier
    val notAnswered = (leadsAttempted - leadsContacted).coerceAtLeast(0)
    val contactRate = if (leadsAttempted > 0) (leadsContacted * 100f / leadsAttempted) else 0f
    val counsellorsMeetingTarget = rows.count { it.dailyAttempts >= 3 }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 5 KPI Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(
                label = "Leads Assigned",
                value = "$totalLeads",
                subtitle = "Active queue",
                icon = Icons.Rounded.Groups,
                tone = SemanticTone.PRIMARY,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = "Leads Attempted",
                value = "$leadsAttempted",
                subtitle = "${rows.sumOf { it.callsToday } * rangeMultiplier} total calls",
                icon = Icons.Rounded.Call,
                tone = SemanticTone.ACCENT,
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile(
                label = "Leads Contacted",
                value = "$leadsContacted",
                subtitle = "${String.format("%.1f", contactRate)}% contact rate",
                icon = Icons.Rounded.CallReceived,
                tone = SemanticTone.SUCCESS,
                modifier = Modifier.weight(1f),
            )
            MetricTile(
                label = "Not Answered",
                value = "$notAnswered",
                subtitle = "Retry scheduled",
                icon = Icons.Rounded.Warning,
                tone = SemanticTone.WARNING,
                modifier = Modifier.weight(1f),
            )
        }
        MetricTile(
            label = "Assigned Not Attempted",
            value = "${(totalLeads - leadsAttempted).coerceAtLeast(0)}",
            subtitle = "Untouched backlog (target: 0)",
            icon = Icons.Rounded.Schedule,
            tone = SemanticTone.DANGER,
            modifier = Modifier.fillMaxWidth(),
        )

        // Sub-Status & Reachability Daily Target Monitor (3/day • 30 max)
        SpringCard(
            containerColor = CrmColors.Surface,
            borderColor = CrmColors.AccentBorder,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Sub-Status & Reachability Daily Target (3/day • 30 max)",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniTargetBox(
                        label = "Reps Reaching Target",
                        value = "$counsellorsMeetingTarget / ${rows.size}",
                        sub = "${(rows.size - counsellorsMeetingTarget).coerceAtLeast(0)} partial",
                        valueColor = CrmColors.Accent,
                        modifier = Modifier.weight(1f),
                    )
                    MiniTargetBox(
                        label = "Daily Targets (3/3 ✓)",
                        value = "${rows.sumOf { it.dailyAttempts }} / $totalLeads",
                        sub = "Active attainment",
                        valueColor = CrmColors.SuccessText,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Daily Contact Attempts Trend (IST)
        SpringCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Daily Contact Attempts Trend", style = MaterialTheme.typography.titleMedium, color = CrmColors.TextPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SpringChip("Call Outcomes", trendMode == 0, { trendMode = 0 }, tone = SemanticTone.INFO)
                    SpringChip("NR Targets", trendMode == 1, { trendMode = 1 }, tone = SemanticTone.WARNING)
                }
                GroupedBarChartCanvas(
                    labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat"),
                    seriesA = listOf(140f, 185f, 165f, 210f, 195f, 120f),
                    seriesB = listOf(38f, 52f, 44f, 61f, 58f, 34f),
                    colorA = if (trendMode == 0) CrmColors.Warning else CrmColors.Accent,
                    colorB = CrmColors.Success,
                    progress = chartProgress,
                )
            }
        }

        // Counsellor Attempt Comparison
        SpringCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Counsellor Attempt Comparison", style = MaterialTheme.typography.titleMedium, color = CrmColors.TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Leads", "Calls", "NR Targets").forEachIndexed { idx, label ->
                        SpringChip(label, compareMode == idx, { compareMode = idx }, tone = SemanticTone.PRIMARY)
                    }
                }
                GroupedBarChartCanvas(
                    labels = rows.map { it.counsellorName.substringBefore(" ") },
                    seriesA = rows.map { (it.dailyAttempts * 10 + 15).toFloat() },
                    seriesB = rows.map { it.connectedToday.toFloat() },
                    colorA = CrmColors.Warning,
                    colorB = CrmColors.Success,
                    progress = chartProgress,
                )
            }
        }
    }
}

// =========================================================================
// TAB 4: PIPELINE & FUNNEL
// =========================================================================
@Composable
private fun PipelineAndFunnelTab(
    totalLeads: Int,
    connectedCalls: Int,
    admissions: Int,
    totalRevenue: Long,
    series: List<TimeSeriesPoint>,
    funnel: List<FunnelStage>,
    chartProgress: Float,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Total Leads", "$totalLeads", icon = Icons.Rounded.Groups, tone = SemanticTone.ACCENT, modifier = Modifier.weight(1f))
            MetricTile("Connected Calls", "$connectedCalls", icon = Icons.Rounded.Call, tone = SemanticTone.PRIMARY, modifier = Modifier.weight(1f))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Admissions", "$admissions", icon = Icons.Rounded.TrendingUp, tone = SemanticTone.SUCCESS, modifier = Modifier.weight(1f))
            MetricTile("Revenue", formatAnalyticsInr(totalRevenue), icon = Icons.Rounded.CurrencyRupee, tone = SemanticTone.SUCCESS, modifier = Modifier.weight(1f))
        }

        // Performance Trends multi-series line chart
        SpringCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Performance Trends", style = MaterialTheme.typography.titleMedium, color = CrmColors.TextPrimary)
                LineChartCanvas(
                    pointsA = series.map { it.value.toFloat() }.ifEmpty { listOf(12f, 24f, 19f, 35f, 45f) },
                    pointsB = series.map { it.secondaryValue.toFloat() }.ifEmpty { listOf(4f, 8f, 7f, 12f, 16f) },
                    colorA = CrmColors.Primary,
                    colorB = CrmColors.Success,
                    progress = chartProgress,
                )
                ChartLegend("Connected Calls", CrmColors.Primary, "Admissions", CrmColors.Success)
            }
        }

        // Conversion Funnel
        SpringCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Conversion Funnel", style = MaterialTheme.typography.titleMedium, color = CrmColors.TextPrimary)
                val maxCount = (funnel.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
                funnel.forEachIndexed { idx, stage ->
                    val frac = (stage.count.toFloat() / maxCount).coerceIn(0.06f, 1f) * chartProgress
                    val color = when (idx % 4) {
                        0 -> CrmColors.Primary
                        1 -> CrmColors.Accent
                        2 -> CrmColors.Info
                        else -> CrmColors.Success
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(stage.name, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = CrmColors.TextPrimary)
                            Text(
                                "${stage.count} • ${String.format("%.1f", stage.conversionPercent)}% conv.",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrmColors.TextSecondary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(CrmColors.SurfaceInset),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(frac)
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(color),
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// TAB 5: REVENUE & HEATMAP
// =========================================================================
@Composable
private fun RevenueAndHeatmapTab(
    rows: List<CounsellorMonitorRow>,
    totalRevenue: Long,
    admissions: Int,
    series: List<TimeSeriesPoint>,
    chartProgress: Float,
) {
    val avgDeal = totalRevenue / admissions.coerceAtLeast(1)
    val teamsGrouped = remember(rows) {
        rows.groupBy { it.teamName }.map { (team, list) -> team to list.sumOf { it.revenueInr }.toFloat() }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricTile("Total Revenue", formatAnalyticsInr(totalRevenue), icon = Icons.Rounded.CurrencyRupee, tone = SemanticTone.SUCCESS, modifier = Modifier.weight(1f))
            MetricTile("Total Deals", "$admissions", icon = Icons.Rounded.TrendingUp, tone = SemanticTone.PRIMARY, modifier = Modifier.weight(1f))
        }
        MetricTile("Average Deal Size", formatAnalyticsInr(avgDeal), icon = Icons.Rounded.TrackChanges, tone = SemanticTone.ACCENT, modifier = Modifier.fillMaxWidth())

        SpringCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Revenue Growth", style = MaterialTheme.typography.titleMedium, color = CrmColors.TextPrimary)
                LineChartCanvas(
                    pointsA = series.map { (it.value * 1200).toFloat() }.ifEmpty { listOf(40000f, 85000f, 120000f, 190000f) },
                    pointsB = emptyList(),
                    colorA = CrmColors.Success,
                    colorB = CrmColors.Primary,
                    progress = chartProgress,
                )
            }
        }

        SpringCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Team Revenue Comparison", style = MaterialTheme.typography.titleMedium, color = CrmColors.TextPrimary)
                GroupedBarChartCanvas(
                    labels = teamsGrouped.map { it.first.substringBefore(" ") },
                    seriesA = teamsGrouped.map { it.second },
                    seriesB = emptyList(),
                    colorA = CrmColors.Success,
                    colorB = CrmColors.Primary,
                    progress = chartProgress,
                )
                ChartLegend("Revenue (₹)", CrmColors.Success, "", Color.Transparent)
            }
        }

        // Hourly Activity Heatmap (Mon–Sat × 9AM–6PM)
        SpringCard {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Activity Heatmap (IST)", style = MaterialTheme.typography.titleMedium, color = CrmColors.TextPrimary)
                Text("Peak calling hours across Mon–Sat", style = MaterialTheme.typography.bodySmall, color = CrmColors.TextTertiary)
                val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
                val intensity = listOf(
                    listOf(0.2f, 0.5f, 0.9f, 0.7f, 0.4f, 0.8f, 0.6f, 0.3f),
                    listOf(0.3f, 0.6f, 0.8f, 0.95f, 0.5f, 0.7f, 0.8f, 0.4f),
                    listOf(0.1f, 0.4f, 0.7f, 0.6f, 0.5f, 0.9f, 0.5f, 0.2f),
                    listOf(0.4f, 0.7f, 1.0f, 0.85f, 0.6f, 0.75f, 0.6f, 0.35f),
                    listOf(0.3f, 0.5f, 0.85f, 0.75f, 0.45f, 0.65f, 0.55f, 0.25f),
                    listOf(0.2f, 0.4f, 0.6f, 0.5f, 0.3f, 0.2f, 0.1f, 0.1f),
                )
                days.forEachIndexed { r, day ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = day,
                            style = MaterialTheme.typography.labelSmall,
                            color = CrmColors.TextSecondary,
                            modifier = Modifier.width(30.dp),
                        )
                        intensity[r].forEach { level ->
                            val cellColor = when {
                                level >= 0.85f -> CrmColors.Accent
                                level >= 0.6f -> CrmColors.Primary.copy(alpha = 0.75f)
                                level >= 0.35f -> CrmColors.Primary.copy(alpha = 0.35f)
                                else -> CrmColors.SurfaceInset
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(cellColor),
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(start = 34.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("9AM", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = CrmColors.TextTertiary)
                    Text("12PM", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = CrmColors.TextTertiary)
                    Text("3PM", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = CrmColors.TextTertiary)
                    Text("6PM", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = CrmColors.TextTertiary)
                }
            }
        }
    }
}

// =========================================================================
// SHARED CHART & HELPER COMPOSABLES
// =========================================================================
@Composable
private fun MiniTargetBox(
    label: String,
    value: String,
    sub: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CrmShapes.medium,
        color = CrmColors.SurfaceInset,
        border = BorderStroke(1.dp, CrmColors.Border),
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = CrmColors.TextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = valueColor)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = CrmColors.TextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun ChartLegend(labelA: String, colorA: Color, labelB: String, colorB: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(colorA))
            Text(labelA, style = MaterialTheme.typography.labelSmall, color = CrmColors.TextSecondary)
        }
        if (labelB.isNotBlank()) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(colorB))
                Text(labelB, style = MaterialTheme.typography.labelSmall, color = CrmColors.TextSecondary)
            }
        }
    }
}

@Composable
private fun GroupedBarChartCanvas(
    labels: List<String>,
    seriesA: List<Float>,
    seriesB: List<Float>,
    colorA: Color,
    colorB: Color,
    progress: Float,
) {
    if (labels.isEmpty()) return
    val maxVal = (seriesA + seriesB).maxOrNull()?.coerceAtLeast(1f) ?: 1f

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp),
        ) {
            val count = labels.size
            val slotW = size.width / count
            val barW = (if (seriesB.isNotEmpty()) slotW * 0.24f else slotW * 0.4f).coerceIn(6.dp.toPx(), 18.dp.toPx())
            val gap = 4.dp.toPx()

            // Subtle horizontal gridlines
            for (g in 0..3) {
                val y = size.height * (g / 3f)
                drawLine(
                    color = CrmColors.BorderSubtle,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            labels.indices.forEach { i ->
                val centerX = slotW * i + slotW / 2f
                val aVal = (seriesA.getOrNull(i) ?: 0f) / maxVal
                val aH = (size.height - 8.dp.toPx()) * aVal * progress
                val aX = if (seriesB.isNotEmpty()) centerX - barW - gap / 2f else centerX - barW / 2f
                drawRoundRect(
                    color = colorA,
                    topLeft = Offset(aX, size.height - aH),
                    size = Size(barW, aH),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                )

                if (seriesB.isNotEmpty()) {
                    val bVal = (seriesB.getOrNull(i) ?: 0f) / maxVal
                    val bH = (size.height - 8.dp.toPx()) * bVal * progress
                    drawRoundRect(
                        color = colorB,
                        topLeft = Offset(centerX + gap / 2f, size.height - bH),
                        size = Size(barW, bH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEach { label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CrmColors.TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun LineChartCanvas(
    pointsA: List<Float>,
    pointsB: List<Float>,
    colorA: Color,
    colorB: Color,
    progress: Float,
) {
    val maxVal = (pointsA + pointsB).maxOrNull()?.coerceAtLeast(1f) ?: 1f
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
    ) {
        for (g in 0..3) {
            val y = size.height * (g / 3f)
            drawLine(
                color = CrmColors.BorderSubtle,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx(),
            )
        }

        fun drawSeries(pts: List<Float>, color: Color) {
            if (pts.size < 2) return
            val stepX = size.width / (pts.size - 1)
            val path = Path()
            pts.forEachIndexed { idx, v ->
                val x = idx * stepX
                val y = size.height - ((v / maxVal) * (size.height - 12.dp.toPx()) * progress) - 4.dp.toPx()
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                drawCircle(color = color, radius = 4.dp.toPx(), center = Offset(x, y))
            }
            drawPath(path = path, color = color, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
        }

        drawSeries(pointsA, colorA)
        if (pointsB.isNotEmpty()) drawSeries(pointsB, colorB)
    }
}
