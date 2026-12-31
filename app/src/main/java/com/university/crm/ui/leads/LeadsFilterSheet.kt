package com.university.crm.ui.leads

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.CallSubStatus
import com.university.crm.core.model.ContactGroup
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.PipelineStage
import com.university.crm.core.model.PipelineSubStatus
import com.university.crm.core.model.TriStateFilter
import com.university.crm.core.model.UserRole
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmShapes
import com.university.crm.ui.theme.SemanticTone
import com.university.crm.ui.theme.springPress

/**
 * Full web-parity mobile Leads Filter Sheet mirroring `MobileLeadsFilterDrawer.tsx`,
 * `TriStateFilterGroup.tsx`, and `CallCountsFilterCard.tsx` from `docs/map/02` §8.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LeadsFilterSheet(
    state: LeadsFilterState,
    role: UserRole?,
    matchedCount: Int,
    availableSources: List<String>,
    availableUniversities: List<String>,
    availableCourses: List<String>,
    availableTeams: List<String>,
    availableCounsellors: List<String>,
    onCycleStage: (PipelineStage) -> Unit,
    onCycleSubStatus: (PipelineSubStatus) -> Unit,
    onCycleCallSubStatus: (CallSubStatus) -> Unit,
    onSetContactGroup: (ContactGroup?) -> Unit,
    onCycleCategory: (LeadCategory) -> Unit,
    onCycleNewTag: () -> Unit,
    onSetDayOutcome: (DayCallOutcomeFilter) -> Unit,
    onSetCallDatePreset: (DateRangePreset) -> Unit,
    onSetAttemptsPreset: (AttemptsCountFilter) -> Unit,
    onSetAttemptsRange: (Int?, Int?) -> Unit,
    onSetAttemptedCallsRange: (Int?, Int?, Boolean) -> Unit,
    onSetConnectedCallsRange: (Int?, Int?, Boolean) -> Unit,
    onToggleSource: (String) -> Unit,
    onToggleUniversity: (String) -> Unit,
    onSetUniversityExcludeMode: (Boolean) -> Unit,
    onToggleCourse: (String) -> Unit,
    onToggleTeam: (String) -> Unit,
    onToggleCounsellor: (String) -> Unit,
    onSetSortOrder: (LeadSortOrder) -> Unit,
    onToggleDeferred: () -> Unit,
    onToggleOnlyEscalated: () -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val activeCount = state.activeCount

    SpringSheet(
        onDismissRequest = onDismiss,
        title = if (activeCount > 0) "Filters ($activeCount active)" else "All Lead Filters",
        subtitle = "Full web-parity controls • Tri-state include & exclude",
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 580.dp)
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Tri-State Legend Banner
                Surface(
                    shape = CrmShapes.medium,
                    color = CrmColors.InfoContainer,
                    border = BorderStroke(1.dp, CrmColors.InfoBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = CrmColors.Info,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Tri-state chips: Tap once to INCLUDE (✓), twice to EXCLUDE (✕), third time to clear.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.InfoText,
                        )
                    }
                }

                // 1. Sort Order
                FilterSection(title = "Sort Order") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LeadSortOrder.entries.forEach { order ->
                            SpringChip(
                                label = order.label,
                                selected = state.sortOrder == order,
                                onClick = { onSetSortOrder(order) },
                                tone = SemanticTone.PRIMARY,
                            )
                        }
                    }
                }

                HorizontalDivider(color = CrmColors.BorderSubtle)

                // 2. Contact Group
                FilterSection(title = "Contact Group") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SpringChip(
                            label = "All",
                            selected = state.contactGroup == null,
                            onClick = { onSetContactGroup(null) },
                            tone = SemanticTone.PRIMARY,
                        )
                        ContactGroup.entries.forEach { group ->
                            SpringChip(
                                label = group.displayName,
                                selected = state.contactGroup == group,
                                onClick = {
                                    onSetContactGroup(if (state.contactGroup == group) null else group)
                                },
                                tone = when (group) {
                                    ContactGroup.FRESH -> SemanticTone.INFO
                                    ContactGroup.NOT_CONTACTED -> SemanticTone.WARNING
                                    ContactGroup.CONTACTED -> SemanticTone.SUCCESS
                                },
                            )
                        }
                    }
                }

                // 3. Tri-State Pipeline Stages
                FilterSection(title = "Pipeline Stages (Tri-State)") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PipelineStage.entries.forEach { stage ->
                            TriStateChip(
                                label = stage.displayName,
                                state = state.stageFilters[stage] ?: TriStateFilter.ANY,
                                onClick = { onCycleStage(stage) },
                            )
                        }
                    }
                }

                // 4. Tri-State Sub-Statuses
                FilterSection(title = "Sub-Statuses (Tri-State)") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PipelineSubStatus.entries.forEach { sub ->
                            TriStateChip(
                                label = sub.displayName,
                                state = state.subStatusFilters[sub] ?: TriStateFilter.ANY,
                                onClick = { onCycleSubStatus(sub) },
                            )
                        }
                    }
                }

                // 5. Tri-State Call Sub-Statuses
                FilterSection(title = "Call Sub-Statuses (Tri-State)") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CallSubStatus.entries.forEach { callSub ->
                            TriStateChip(
                                label = callSub.displayName,
                                state = state.callSubStatusFilters[callSub] ?: TriStateFilter.ANY,
                                onClick = { onCycleCallSubStatus(callSub) },
                            )
                        }
                    }
                }

                HorizontalDivider(color = CrmColors.BorderSubtle)

                // 6. Tri-State Category & NEW Tag
                FilterSection(title = "Lead Category & Flags (Tri-State)") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LeadCategory.entries.forEach { cat ->
                            TriStateChip(
                                label = cat.displayName,
                                state = state.categoryFilters[cat] ?: TriStateFilter.ANY,
                                onClick = { onCycleCategory(cat) },
                            )
                        }
                        TriStateChip(
                            label = "NEW Tag",
                            state = state.onlyNewTag,
                            onClick = onCycleNewTag,
                        )
                    }
                }

                HorizontalDivider(color = CrmColors.BorderSubtle)

                // 7. Day Call Outcome & IST Date Preset
                FilterSection(title = "Day Call Outcome & Date Range (IST)") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DayCallOutcomeFilter.entries.forEach { outcome ->
                            SpringChip(
                                label = outcome.label,
                                selected = state.dayOutcomeFilter == outcome,
                                onClick = { onSetDayOutcome(outcome) },
                                tone = SemanticTone.ACCENT,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DateRangePreset.entries.forEach { preset ->
                            SpringChip(
                                label = preset.label,
                                selected = state.callDatePreset == preset,
                                onClick = { onSetCallDatePreset(preset) },
                                tone = SemanticTone.INFO,
                            )
                        }
                    }
                }

                // 8. Attempts Count Filter (00063)
                FilterSection(title = "Attempts Count") {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AttemptsCountFilter.entries.forEach { preset ->
                            SpringChip(
                                label = preset.label,
                                selected = state.attemptsFilter == preset && state.attemptMin == null && state.attemptMax == null,
                                onClick = {
                                    onSetAttemptsPreset(preset)
                                    onSetAttemptsRange(null, null)
                                },
                                tone = SemanticTone.WARNING,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    MinMaxRow(
                        minLabel = "Min Attempts",
                        maxLabel = "Max Attempts",
                        minValue = state.attemptMin,
                        maxValue = state.attemptMax,
                        onMinChange = { onSetAttemptsRange(it, state.attemptMax) },
                        onMaxChange = { onSetAttemptsRange(state.attemptMin, it) },
                    )
                }

                // 9. Call Counts Filter Card (00064 — Exact vs Range)
                Surface(
                    shape = CrmShapes.medium,
                    color = CrmColors.SurfaceInset,
                    border = BorderStroke(1.dp, CrmColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Call Counts Filter",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.TextPrimary,
                        )
                        // Attempted Calls
                        CallCountControl(
                            label = "Attempted Calls",
                            exactMode = state.attemptedCallsExactMode,
                            minValue = state.attemptedCallsMin,
                            maxValue = state.attemptedCallsMax,
                            onToggleMode = { exact ->
                                onSetAttemptedCallsRange(
                                    state.attemptedCallsMin,
                                    if (exact) state.attemptedCallsMin else state.attemptedCallsMax,
                                    exact,
                                )
                            },
                            onChange = { min, max -> onSetAttemptedCallsRange(min, max, state.attemptedCallsExactMode) },
                        )
                        HorizontalDivider(color = CrmColors.Border)
                        // Connected Calls
                        CallCountControl(
                            label = "Connected Calls",
                            exactMode = state.connectedCallsExactMode,
                            minValue = state.connectedCallsMin,
                            maxValue = state.connectedCallsMax,
                            onToggleMode = { exact ->
                                onSetConnectedCallsRange(
                                    state.connectedCallsMin,
                                    if (exact) state.connectedCallsMin else state.connectedCallsMax,
                                    exact,
                                )
                            },
                            onChange = { min, max -> onSetConnectedCallsRange(min, max, state.connectedCallsExactMode) },
                        )
                    }
                }

                HorizontalDivider(color = CrmColors.BorderSubtle)

                // 10. Source
                if (availableSources.isNotEmpty()) {
                    FilterSection(title = "Lead Source") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            availableSources.forEach { source ->
                                SpringChip(
                                    label = source,
                                    selected = source in state.selectedSources,
                                    onClick = { onToggleSource(source) },
                                    tone = SemanticTone.PRIMARY,
                                )
                            }
                        }
                    }
                }

                // 11. University (with Include / Exclude mode toggle)
                if (availableUniversities.isNotEmpty()) {
                    FilterSection(title = "University") {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SpringChip(
                                label = "Include",
                                selected = !state.universityExcludeMode,
                                onClick = { onSetUniversityExcludeMode(false) },
                                tone = SemanticTone.SUCCESS,
                            )
                            SpringChip(
                                label = "Exclude",
                                selected = state.universityExcludeMode,
                                onClick = { onSetUniversityExcludeMode(true) },
                                tone = SemanticTone.DANGER,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            availableUniversities.forEach { uni ->
                                SpringChip(
                                    label = uni,
                                    selected = uni in state.selectedUniversities,
                                    onClick = { onToggleUniversity(uni) },
                                    tone = if (state.universityExcludeMode) SemanticTone.DANGER else SemanticTone.INFO,
                                )
                            }
                        }
                    }
                }

                // 12. Course
                if (availableCourses.isNotEmpty()) {
                    FilterSection(title = "Course / Program") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            availableCourses.forEach { course ->
                                SpringChip(
                                    label = course,
                                    selected = course in state.selectedCourses,
                                    onClick = { onToggleCourse(course) },
                                    tone = SemanticTone.ACCENT,
                                )
                            }
                        }
                    }
                }

                // 13. Ownership: Team & Counsellor (Manager / Admin)
                if (role == UserRole.SUPER_ADMIN || role == UserRole.MANAGER) {
                    HorizontalDivider(color = CrmColors.BorderSubtle)
                    if (role == UserRole.SUPER_ADMIN && availableTeams.isNotEmpty()) {
                        FilterSection(title = "Team") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                availableTeams.forEach { team ->
                                    SpringChip(
                                        label = team,
                                        selected = team in state.selectedTeams,
                                        onClick = { onToggleTeam(team) },
                                        tone = SemanticTone.PRIMARY,
                                    )
                                }
                            }
                        }
                    }

                    FilterSection(title = "Assigned Counsellor") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SpringChip(
                                label = "UNASSIGNED",
                                selected = UNASSIGNED_FILTER_KEY in state.selectedCounsellors,
                                onClick = { onToggleCounsellor(UNASSIGNED_FILTER_KEY) },
                                tone = SemanticTone.WARNING,
                            )
                            availableCounsellors.forEach { rep ->
                                SpringChip(
                                    label = rep,
                                    selected = rep in state.selectedCounsellors,
                                    onClick = { onToggleCounsellor(rep) },
                                    tone = SemanticTone.PRIMARY,
                                )
                            }
                        }
                    }
                }

                // 14. Queue toggles
                Surface(
                    shape = CrmShapes.medium,
                    color = CrmColors.Surface,
                    border = BorderStroke(1.dp, CrmColors.Border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        ToggleRow(
                            label = "Include Deferred Leads",
                            checked = state.showDeferred,
                            onCheckedChange = { onToggleDeferred() },
                        )
                        HorizontalDivider(color = CrmColors.BorderSubtle)
                        ToggleRow(
                            label = "Only Escalated Leads",
                            checked = state.onlyEscalated,
                            onCheckedChange = { onToggleOnlyEscalated() },
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Sticky footer actions
            HorizontalDivider(color = CrmColors.Border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SpringOutlinedButton(
                    text = "Reset All",
                    onClick = onClearAll,
                    leadingIcon = Icons.Rounded.FilterListOff,
                    contentColor = CrmColors.TextSecondary,
                    modifier = Modifier.weight(1f),
                )
                SpringButton(
                    text = "Show $matchedCount Leads",
                    onClick = onDismiss,
                    leadingIcon = Icons.Rounded.Check,
                    modifier = Modifier.weight(1.4f),
                )
            }
        }
    }
}

@Composable
private fun FilterSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = CrmColors.TextPrimary,
        )
        content()
    }
}

@Composable
fun TriStateChip(
    label: String,
    state: TriStateFilter,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = when (state) {
        TriStateFilter.ANY -> CrmColors.Surface
        TriStateFilter.INCLUDE -> CrmColors.SuccessContainer
        TriStateFilter.EXCLUDE -> CrmColors.DangerContainer
    }
    val borderColor = when (state) {
        TriStateFilter.ANY -> CrmColors.Border
        TriStateFilter.INCLUDE -> CrmColors.SuccessBorder
        TriStateFilter.EXCLUDE -> CrmColors.DangerBorder
    }
    val textColor = when (state) {
        TriStateFilter.ANY -> CrmColors.TextSecondary
        TriStateFilter.INCLUDE -> CrmColors.SuccessText
        TriStateFilter.EXCLUDE -> CrmColors.DangerText
    }
    Surface(
        modifier = modifier.springPress(pressedScale = 0.94f, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (state == TriStateFilter.INCLUDE) {
                Icon(Icons.Rounded.Check, contentDescription = "Included", tint = textColor, modifier = Modifier.size(14.dp))
            } else if (state == TriStateFilter.EXCLUDE) {
                Icon(Icons.Rounded.Close, contentDescription = "Excluded", tint = textColor, modifier = Modifier.size(14.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (state == TriStateFilter.ANY) FontWeight.Medium else FontWeight.SemiBold,
                color = textColor,
            )
        }
    }
}

@Composable
private fun CallCountControl(
    label: String,
    exactMode: Boolean,
    minValue: Int?,
    maxValue: Int?,
    onToggleMode: (Boolean) -> Unit,
    onChange: (Int?, Int?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge, color = CrmColors.TextPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SpringChip(
                    label = "Range",
                    selected = !exactMode,
                    onClick = { onToggleMode(false) },
                    tone = SemanticTone.PRIMARY,
                )
                SpringChip(
                    label = "Exact",
                    selected = exactMode,
                    onClick = { onToggleMode(true) },
                    tone = SemanticTone.PRIMARY,
                )
            }
        }
        if (exactMode) {
            OutlinedTextField(
                value = minValue?.toString().orEmpty(),
                onValueChange = { txt ->
                    val v = txt.filter(Char::isDigit).toIntOrNull()
                    onChange(v, v)
                },
                label = { Text("Exact count", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = CrmShapes.small,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CrmColors.Primary,
                    unfocusedBorderColor = CrmColors.Border,
                    focusedContainerColor = CrmColors.Surface,
                    unfocusedContainerColor = CrmColors.Surface,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            MinMaxRow(
                minLabel = "Min",
                maxLabel = "Max",
                minValue = minValue,
                maxValue = maxValue,
                onMinChange = { onChange(it, maxValue) },
                onMaxChange = { onChange(minValue, it) },
            )
        }
    }
}

@Composable
private fun MinMaxRow(
    minLabel: String,
    maxLabel: String,
    minValue: Int?,
    maxValue: Int?,
    onMinChange: (Int?) -> Unit,
    onMaxChange: (Int?) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = minValue?.toString().orEmpty(),
            onValueChange = { onMinChange(it.filter(Char::isDigit).toIntOrNull()) },
            label = { Text(minLabel, style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = CrmShapes.small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CrmColors.Primary,
                unfocusedBorderColor = CrmColors.Border,
                focusedContainerColor = CrmColors.Surface,
                unfocusedContainerColor = CrmColors.Surface,
            ),
            modifier = Modifier.weight(1f),
        )
        OutlinedTextField(
            value = maxValue?.toString().orEmpty(),
            onValueChange = { onMaxChange(it.filter(Char::isDigit).toIntOrNull()) },
            label = { Text(maxLabel, style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = CrmShapes.small,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CrmColors.Primary,
                unfocusedBorderColor = CrmColors.Border,
                focusedContainerColor = CrmColors.Surface,
                unfocusedContainerColor = CrmColors.Surface,
            ),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = CrmColors.TextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CrmColors.Surface,
                checkedTrackColor = CrmColors.Primary,
                uncheckedTrackColor = CrmColors.Border,
            ),
        )
    }
}
