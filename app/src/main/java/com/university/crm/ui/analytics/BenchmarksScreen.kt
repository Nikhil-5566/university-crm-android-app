package com.university.crm.ui.analytics

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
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
import com.university.crm.core.model.BenchmarkTarget
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BenchmarksScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AnalyticsViewModel = viewModel(factory = AnalyticsViewModel.factory(container.repository))
    val role by vm.currentRole.collectAsState()
    val benchmarks by vm.benchmarks.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val error by vm.errorMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var editingTarget by remember { mutableStateOf<BenchmarkTarget?>(null) }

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
                title = "Performance Benchmarks",
                subtitle = if (role.canEditBenchmarks) {
                    "7 versioned KPI targets • Tap edit to publish v+1"
                } else {
                    "7 versioned KPI targets • Read-only"
                },
                onBackClick = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!role.canEditBenchmarks) {
                item {
                    SpringCard(
                        containerColor = CrmColors.InfoTint,
                        elevation = 0.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StatusBadge(
                            label = "Editable by Super Admin Only",
                            tone = SemanticTone.INFO,
                            icon = Icons.Rounded.Lock,
                            showDot = false,
                        )
                    }
                }
            }

            itemsIndexed(benchmarks, key = { _, b -> b.type.code }) { idx, bm ->
                val animatedFraction by animateFloatAsState(
                    targetValue = bm.progressFraction.coerceIn(0f, 1f),
                    animationSpec = CrmMotion.gentleSpec(),
                    label = "bm_prog_${bm.type.code}",
                )
                StaggeredSpringItem(index = idx) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bm.type.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${bm.type.group} • v${bm.version}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextMuted,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "${bm.currentValue} / ${bm.targetValue}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.Primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (role.canEditBenchmarks) {
                                    SpringIconButton(
                                        icon = Icons.Rounded.Edit,
                                        contentDescription = "Edit benchmark",
                                        onClick = { editingTarget = bm },
                                        size = 40.dp,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(CrmColors.SurfaceSubtle),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animatedFraction.coerceAtLeast(0.02f))
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when {
                                            bm.progressFraction >= 1f -> CrmColors.Success
                                            bm.progressFraction >= 0.5f -> CrmColors.Primary
                                            else -> CrmColors.Warning
                                        },
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }

    editingTarget?.let { bm ->
        var textVal by remember(bm.type) { mutableStateOf(bm.targetValue.toString()) }
        SpringSheet(
            onDismissRequest = { editingTarget = null },
            title = "Edit ${bm.type.displayName}",
            subtitle = "Saves immutable Version v${bm.version + 1}",
        ) {
            OutlinedTextField(
                value = textVal,
                onValueChange = { s -> textVal = s.filter { it.isDigit() } },
                label = { Text("New Target Value") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(14.dp))
            SpringButton(
                text = "Publish Version v${bm.version + 1}",
                onClick = {
                    val parsed = textVal.toIntOrNull()
                    if (parsed != null && parsed >= 0) {
                        vm.updateBenchmark(bm.type, parsed)
                        editingTarget = null
                    }
                },
                enabled = textVal.toIntOrNull() != null,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
