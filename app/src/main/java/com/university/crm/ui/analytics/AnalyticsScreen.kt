package com.university.crm.ui.analytics

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.ui.components.FilterChipRow
import com.university.crm.ui.components.MetricTile
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone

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

    var timeframeIdx by remember { mutableIntStateOf(1) }
    var chartTriggered by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { chartTriggered = true }
    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessages()
        }
    }

    val chartProgress by animateFloatAsState(
        targetValue = if (chartTriggered) 1f else 0f,
        animationSpec = CrmMotion.gentleSpec(),
        label = "analytics_chart_spring",
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Analytics & Reports",
                subtitle = "${role.displayName} scope • Monitor, Funnel & Revenue",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FilterChipRow(
                    items = listOf("1D", "1W", "1M", "6M", "1Y"),
                    selectedIndex = timeframeIdx,
                    onSelect = {
                        timeframeIdx = it
                        chartTriggered = false
                        chartTriggered = true
                    },
                    contentPadding = PaddingValues(0.dp),
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricTile(
                        label = "Total Leads",
                        value = "${overview.totalLeads}",
                        icon = Icons.Rounded.Assessment,
                        tone = SemanticTone.PRIMARY,
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "Attempt Compliance",
                        value = "${overview.attemptCompliancePercent.toInt()}%",
                        icon = Icons.Rounded.TrendingUp,
                        tone = SemanticTone.SUCCESS,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricTile(
                        label = "NR Target Met",
                        value = "${overview.nrTargetMetPercent.toInt()}%",
                        tone = SemanticTone.WARNING,
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = if (role.canViewOrgRevenue) "Org Revenue" else "Admissions",
                        value = if (role.canViewOrgRevenue) {
                            formatAnalyticsInr(overview.totalRevenueInr)
                        } else {
                            "${overview.admissionsClosedWeek}"
                        },
                        tone = SemanticTone.ACCENT,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                StaggeredSpringItem(index = 0) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Calls & Engagement Trend",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val maxVal = (series.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                        ) {
                            if (series.isNotEmpty()) {
                                val slotWidth = size.width / series.size
                                val barWidth = slotWidth * 0.56f
                                series.forEachIndexed { idx, pt ->
                                    val barHeight = (pt.value.toFloat() / maxVal) * size.height * chartProgress
                                    val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                                    drawRoundRect(
                                        color = CrmColors.Primary,
                                        topLeft = Offset(left, size.height - barHeight),
                                        size = Size(barWidth, barHeight),
                                        cornerRadius = CornerRadius(10f, 10f),
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            series.take(7).forEach { pt ->
                                Text(
                                    text = pt.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextMuted,
                                )
                            }
                        }
                    }
                }
            }

            item {
                StaggeredSpringItem(index = 1) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "5-Stage Cohort Conversion Funnel",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        val maxCount = (funnel.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)
                        funnel.forEach { stage ->
                            val frac = (stage.count.toFloat() / maxCount) * chartProgress
                            Column(modifier = Modifier.padding(vertical = 5.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stage.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextPrimary,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = "${stage.count} (${stage.conversionPercent.toInt()}%)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.Primary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(CrmColors.SurfaceSubtle),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(frac.coerceIn(0.02f, 1f))
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(CrmColors.Accent),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (distribution.isNotEmpty()) {
                item {
                    StaggeredSpringItem(index = 2) {
                        SpringCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Lead Status Distribution",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            distribution.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(Color(item.colorHex)),
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrmColors.TextPrimary,
                                        )
                                    }
                                    Text(
                                        text = "${item.count}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextSecondary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (monitorRows.isNotEmpty() && role.canViewTeamAttendance) {
                item {
                    StaggeredSpringItem(index = 3) {
                        SpringCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Counsellor Monitor Snapshot",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            monitorRows.forEach { row ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = row.counsellorName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CrmColors.TextPrimary,
                                            fontWeight = FontWeight.Medium,
                                        )
                                        Text(
                                            text = "${row.callsToday} calls • ${row.dailyAttempts} attempts • NR: ${row.nrTargetStatus}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrmColors.TextSecondary,
                                        )
                                    }
                                    StatusBadge(
                                        label = row.liveStatus.uppercase(),
                                        tone = if (row.liveStatus.equals("active", true)) SemanticTone.SUCCESS else SemanticTone.WARNING,
                                        showDot = false,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SpringOutlinedButton(
                        text = "Export PDF",
                        onClick = { vm.showMessage("Generating analytics PDF report...") },
                        leadingIcon = Icons.Rounded.PictureAsPdf,
                        modifier = Modifier.weight(1f),
                    )
                    SpringOutlinedButton(
                        text = "Export DOCX",
                        onClick = { vm.showMessage("Generating analytics DOCX report...") },
                        leadingIcon = Icons.Rounded.Download,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SpringButton(
                        text = "Benchmarks",
                        onClick = onOpenBenchmarks,
                        leadingIcon = Icons.Rounded.TrackChanges,
                        modifier = Modifier.weight(1f),
                    )
                    SpringButton(
                        text = "Lead Exports",
                        onClick = onOpenExports,
                        leadingIcon = Icons.Rounded.Download,
                        containerColor = CrmColors.Accent,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
