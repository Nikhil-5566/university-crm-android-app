package com.university.crm.ui.admin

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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.core.model.SettingEntry
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringIconButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AdminViewModel = viewModel(factory = AdminViewModel.factory(container.repository))
    val role by vm.currentRole.collectAsState()
    val settings by vm.settings.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var editing by remember { mutableStateOf<SettingEntry?>(null) }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "System Settings",
                subtitle = "Versioned Appendix F defaults • Audited changes",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (!role.canEditSettings) {
            EmptyState(
                title = "Super Admin Access Only",
                subtitle = "Organization settings and policy thresholds can only be modified by Super Admin.",
                icon = Icons.Rounded.Lock,
                tone = SemanticTone.DANGER,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(settings, key = { _, s -> s.key }) { idx, entry ->
                val isBool = entry.value.equals("true", true) || entry.value.equals("false", true)
                StaggeredSpringItem(index = idx) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${entry.key} • v${entry.version}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextMuted,
                                )
                            }
                            if (isBool) {
                                Switch(
                                    checked = entry.value.equals("true", true),
                                    onCheckedChange = { checked ->
                                        vm.updateSetting(entry.key, checked.toString())
                                    },
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    StatusBadge(
                                        label = entry.value,
                                        tone = SemanticTone.PRIMARY,
                                        showDot = false,
                                    )
                                    SpringIconButton(
                                        icon = Icons.Rounded.Edit,
                                        contentDescription = "Edit setting",
                                        onClick = { editing = entry },
                                        size = 38.dp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { entry ->
        var valueText by remember(entry.key) { mutableStateOf(entry.value) }
        SpringSheet(
            onDismissRequest = { editing = null },
            title = entry.label,
            subtitle = "${entry.key} • Saves Version v${entry.version + 1}",
        ) {
            OutlinedTextField(
                value = valueText,
                onValueChange = { valueText = it },
                label = { Text("Setting Value") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(14.dp))
            SpringButton(
                text = "Save Version v${entry.version + 1}",
                onClick = {
                    vm.updateSetting(entry.key, valueText.trim())
                    editing = null
                },
                enabled = valueText.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
