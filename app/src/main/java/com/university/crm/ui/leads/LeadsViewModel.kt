package com.university.crm.ui.leads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.university.crm.core.data.CrmRepository
import com.university.crm.core.model.AssignmentLedgerEntry
import com.university.crm.core.model.AttemptEligibility
import com.university.crm.core.model.AutoAssignMonitorSnapshot
import com.university.crm.core.model.BulkImportJob
import com.university.crm.core.model.CallRecord
import com.university.crm.core.model.CallSubStatus
import com.university.crm.core.model.ContactGroup
import com.university.crm.core.model.EscalatedLead
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.LeadTimelineEvent
import com.university.crm.core.model.PipelineStage
import com.university.crm.core.model.PipelineSubStatus
import com.university.crm.core.model.QuickIngestRequest
import com.university.crm.core.model.TeamInfo
import com.university.crm.core.model.TriStateFilter
import com.university.crm.core.model.UserProfile
import com.university.crm.core.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val UNASSIGNED_FILTER_KEY = "__UNASSIGNED__"

enum class DayCallOutcomeFilter(val label: String) {
    ALL("All Outcomes"),
    ATTEMPTED("Attempted"),
    CONNECTED("Connected"),
    NOT_ANSWERED("Not Answered"),
    NOT_ATTEMPTED("Not Attempted"),
}

enum class AttemptsCountFilter(val label: String) {
    ALL("Any Attempts"),
    ZERO("0 Attempts"),
    UNDER_TARGET("1–2 / day"),
    TARGET_MET("3+ / day"),
    HIGH_TOUCH("10+ Total"),
}

enum class DateRangePreset(val label: String) {
    ALL("All Dates"),
    TODAY("Today (IST)"),
    YESTERDAY("Yesterday"),
    LAST_7_DAYS("Last 7 Days"),
}

enum class LeadSortOrder(val label: String) {
    PRIORITY_NEW("Priority / New"),
    NEWEST("Newest First"),
    OLDEST("Oldest First"),
    MOST_ATTEMPTS("Most Attempts"),
    LEAST_ATTEMPTS("Least Attempts"),
    NAME_ASC("Name A–Z"),
    HOTTEST("Hottest First"),
}

enum class AssignmentScopeFilter(val label: String) {
    ALL("All Leads"),
    UNASSIGNED("Unassigned"),
    ASSIGNED("Assigned"),
}

/**
 * Full web-parity filter state mirroring `GET /api/v1/leads` (`docs/map/02` §8).
 */
data class LeadsFilterState(
    val searchQuery: String = "",
    val contactGroup: ContactGroup? = null,
    val stageFilters: Map<PipelineStage, TriStateFilter> = emptyMap(),
    val subStatusFilters: Map<PipelineSubStatus, TriStateFilter> = emptyMap(),
    val callSubStatusFilters: Map<CallSubStatus, TriStateFilter> = emptyMap(),
    val categoryFilters: Map<LeadCategory, TriStateFilter> = emptyMap(),
    val onlyNewTag: TriStateFilter = TriStateFilter.ANY,
    val dayOutcomeFilter: DayCallOutcomeFilter = DayCallOutcomeFilter.ALL,
    val callDatePreset: DateRangePreset = DateRangePreset.ALL,
    val attemptsFilter: AttemptsCountFilter = AttemptsCountFilter.ALL,
    val attemptMin: Int? = null,
    val attemptMax: Int? = null,
    val attemptedCallsMin: Int? = null,
    val attemptedCallsMax: Int? = null,
    val attemptedCallsExactMode: Boolean = false,
    val connectedCallsMin: Int? = null,
    val connectedCallsMax: Int? = null,
    val connectedCallsExactMode: Boolean = false,
    val selectedSources: Set<String> = emptySet(),
    val selectedUniversities: Set<String> = emptySet(),
    val universityExcludeMode: Boolean = false,
    val selectedCourses: Set<String> = emptySet(),
    val selectedTeams: Set<String> = emptySet(),
    val selectedCounsellors: Set<String> = emptySet(),
    val sortOrder: LeadSortOrder = LeadSortOrder.PRIORITY_NEW,
    val showDeferred: Boolean = false,
    val onlyEscalated: Boolean = false,
) {
    val activeCount: Int
        get() = stageFilters.size +
            subStatusFilters.size +
            callSubStatusFilters.size +
            categoryFilters.size +
            (if (contactGroup != null) 1 else 0) +
            (if (onlyNewTag != TriStateFilter.ANY) 1 else 0) +
            (if (dayOutcomeFilter != DayCallOutcomeFilter.ALL) 1 else 0) +
            (if (callDatePreset != DateRangePreset.ALL) 1 else 0) +
            (if (attemptsFilter != AttemptsCountFilter.ALL || attemptMin != null || attemptMax != null) 1 else 0) +
            (if (attemptedCallsMin != null || attemptedCallsMax != null) 1 else 0) +
            (if (connectedCallsMin != null || connectedCallsMax != null) 1 else 0) +
            selectedSources.size +
            selectedUniversities.size +
            selectedCourses.size +
            selectedTeams.size +
            selectedCounsellors.size +
            (if (showDeferred) 1 else 0) +
            (if (onlyEscalated) 1 else 0)
}

data class LeadUiMessage(
    val text: String,
    val isError: Boolean = false,
)

class LeadsViewModel(
    private val repository: CrmRepository,
) : ViewModel() {

    val currentRole: StateFlow<UserRole?> = repository.currentRole
    val allLeads: StateFlow<List<LeadDto>> = repository.leads
    val bulkImports: StateFlow<List<BulkImportJob>> = repository.bulkImports
    val autoAssignMonitor: StateFlow<AutoAssignMonitorSnapshot> = repository.autoAssignMonitor
    val assignmentLedger: StateFlow<List<AssignmentLedgerEntry>> = repository.assignmentLedger
    val escalations: StateFlow<List<EscalatedLead>> = repository.escalations
    val teams: StateFlow<List<TeamInfo>> = repository.teams
    val users: StateFlow<List<UserProfile>> = repository.users
    val calls: StateFlow<List<CallRecord>> = repository.calls
    val savedFeePitches = repository.savedFeePitches
    val followUps = repository.followUps

    private val _filterState = MutableStateFlow(LeadsFilterState())
    val filterState: StateFlow<LeadsFilterState> = _filterState.asStateFlow()

    // Convenience slices kept for existing callers
    val searchQuery: StateFlow<String> = _filterState.map { it.searchQuery }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    val stageFilters: StateFlow<Map<PipelineStage, TriStateFilter>> = _filterState.map { it.stageFilters }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    val onlyNewTag: StateFlow<TriStateFilter> = _filterState.map { it.onlyNewTag }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TriStateFilter.ANY)
    val attemptsFilter: StateFlow<AttemptsCountFilter> = _filterState.map { it.attemptsFilter }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AttemptsCountFilter.ALL)
    val dayOutcomeFilter: StateFlow<DayCallOutcomeFilter> = _filterState.map { it.dayOutcomeFilter }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DayCallOutcomeFilter.ALL)
    val showDeferred: StateFlow<Boolean> = _filterState.map { it.showDeferred }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // Assignment Table & Bulk Assignment state
    private val _assignmentScope = MutableStateFlow(AssignmentScopeFilter.ALL)
    val assignmentScope: StateFlow<AssignmentScopeFilter> = _assignmentScope.asStateFlow()

    private val _selectedLeadIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedLeadIds: StateFlow<Set<String>> = _selectedLeadIds.asStateFlow()

    private val _selectedTimeline = MutableStateFlow<List<LeadTimelineEvent>>(emptyList())
    val selectedTimeline: StateFlow<List<LeadTimelineEvent>> = _selectedTimeline.asStateFlow()

    private val _selectedEligibility = MutableStateFlow<AttemptEligibility?>(null)
    val selectedEligibility: StateFlow<AttemptEligibility?> = _selectedEligibility.asStateFlow()

    private val _uiMessage = MutableStateFlow<LeadUiMessage?>(null)
    val uiMessage: StateFlow<LeadUiMessage?> = _uiMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    // Dynamic facet options derived from live leads
    val availableSources: StateFlow<List<String>> = repository.leads.map { list ->
        list.map { it.summary.sourceName }.filter { it.isNotBlank() }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableUniversities: StateFlow<List<String>> = repository.leads.map { list ->
        list.map { it.summary.universityName }.filter { it.isNotBlank() }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableCourses: StateFlow<List<String>> = repository.leads.map { list ->
        list.map { it.summary.courseName }.filter { it.isNotBlank() }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableTeams: StateFlow<List<String>> = repository.leads.map { list ->
        list.mapNotNull { it.summary.assignedTeamName }.filter { it.isNotBlank() }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableCounsellors: StateFlow<List<String>> = repository.leads.map { list ->
        list.mapNotNull { it.summary.assignedCounsellorName }.filter { it.isNotBlank() }.distinct().sorted()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredLeads: StateFlow<List<LeadDto>> = combine(
        repository.leads,
        _filterState,
    ) { leads, f ->
        applyFilters(leads, f)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val assignmentTableLeads: StateFlow<List<LeadDto>> = combine(
        filteredLeads,
        _assignmentScope,
    ) { leads, scope ->
        when (scope) {
            AssignmentScopeFilter.ALL -> leads
            AssignmentScopeFilter.UNASSIGNED -> leads.filter { it.summary.assignedCounsellorName.isNullOrBlank() }
            AssignmentScopeFilter.ASSIGNED -> leads.filter { !it.summary.assignedCounsellorName.isNullOrBlank() }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun applyFilters(leads: List<LeadDto>, f: LeadsFilterState): List<LeadDto> {
        val query = f.searchQuery.trim().lowercase()
        val includedStages = f.stageFilters.filterValues { it == TriStateFilter.INCLUDE }.keys
        val excludedStages = f.stageFilters.filterValues { it == TriStateFilter.EXCLUDE }.keys
        val includedSubs = f.subStatusFilters.filterValues { it == TriStateFilter.INCLUDE }.keys
        val excludedSubs = f.subStatusFilters.filterValues { it == TriStateFilter.EXCLUDE }.keys
        val includedCallSubs = f.callSubStatusFilters.filterValues { it == TriStateFilter.INCLUDE }.keys
        val excludedCallSubs = f.callSubStatusFilters.filterValues { it == TriStateFilter.EXCLUDE }.keys
        val includedCats = f.categoryFilters.filterValues { it == TriStateFilter.INCLUDE }.keys
        val excludedCats = f.categoryFilters.filterValues { it == TriStateFilter.EXCLUDE }.keys

        val filtered = leads.filter { dto ->
            val s = dto.summary
            val matchesDeferred = f.showDeferred || !s.isDeferred
            val matchesEscalated = !f.onlyEscalated || s.isEscalated
            val matchesContactGroup = f.contactGroup == null || s.status.contactGroup == f.contactGroup

            val matchesQuery = query.isEmpty() ||
                s.studentName.lowercase().contains(query) ||
                s.leadNumber.lowercase().contains(query) ||
                s.courseName.lowercase().contains(query) ||
                s.universityName.lowercase().contains(query) ||
                s.city.lowercase().contains(query) ||
                s.state.lowercase().contains(query) ||
                s.sourceName.lowercase().contains(query) ||
                s.assignedCounsellorName.orEmpty().lowercase().contains(query) ||
                s.assignedTeamName.orEmpty().lowercase().contains(query) ||
                // Rule S1: progressive raw contact search ONLY for Super Admin DTO
                (dto is LeadDto.LeadForSuperAdmin && (
                    dto.phone.lowercase().contains(query) ||
                        dto.email.lowercase().contains(query)
                    ))

            val matchesStages = (includedStages.isEmpty() || s.status in includedStages) &&
                (s.status !in excludedStages)
            val matchesSubs = (includedSubs.isEmpty() || (s.subStatus != null && s.subStatus in includedSubs)) &&
                (s.subStatus == null || s.subStatus !in excludedSubs)
            val matchesCallSubs = (includedCallSubs.isEmpty() || (s.callSubStatus != null && s.callSubStatus in includedCallSubs)) &&
                (s.callSubStatus == null || s.callSubStatus !in excludedCallSubs)
            val matchesCats = (includedCats.isEmpty() || s.category in includedCats) &&
                (s.category !in excludedCats)

            val matchesNewTag = when (f.onlyNewTag) {
                TriStateFilter.ANY -> true
                TriStateFilter.INCLUDE -> s.isNewTag
                TriStateFilter.EXCLUDE -> !s.isNewTag
            }

            val matchesAttemptsPreset = when (f.attemptsFilter) {
                AttemptsCountFilter.ALL -> true
                AttemptsCountFilter.ZERO -> s.totalAttempts == 0
                AttemptsCountFilter.UNDER_TARGET -> s.dailyAttempts in 1..2
                AttemptsCountFilter.TARGET_MET -> s.dailyAttempts >= 3
                AttemptsCountFilter.HIGH_TOUCH -> s.totalAttempts >= 10
            }
            val matchesAttemptsMin = f.attemptMin == null || s.totalAttempts >= f.attemptMin
            val matchesAttemptsMax = f.attemptMax == null || s.totalAttempts <= f.attemptMax

            val matchesAttemptedCallsMin = f.attemptedCallsMin == null || s.attemptedCalls >= f.attemptedCallsMin
            val matchesAttemptedCallsMax = f.attemptedCallsMax == null || s.attemptedCalls <= f.attemptedCallsMax
            val matchesConnectedCallsMin = f.connectedCallsMin == null || s.connectedCalls >= f.connectedCallsMin
            val matchesConnectedCallsMax = f.connectedCallsMax == null || s.connectedCalls <= f.connectedCallsMax

            val matchesOutcome = when (f.dayOutcomeFilter) {
                DayCallOutcomeFilter.ALL -> true
                DayCallOutcomeFilter.ATTEMPTED -> s.attemptedCalls > 0
                DayCallOutcomeFilter.CONNECTED -> s.connectedCalls > 0
                DayCallOutcomeFilter.NOT_ANSWERED -> s.attemptedCalls > 0 && s.connectedCalls == 0
                DayCallOutcomeFilter.NOT_ATTEMPTED -> s.attemptedCalls == 0
            }

            val matchesSource = f.selectedSources.isEmpty() || s.sourceName in f.selectedSources
            val matchesUniversity = f.selectedUniversities.isEmpty() || if (f.universityExcludeMode) {
                s.universityName !in f.selectedUniversities
            } else {
                s.universityName in f.selectedUniversities
            }
            val matchesCourse = f.selectedCourses.isEmpty() || s.courseName in f.selectedCourses
            val matchesTeam = f.selectedTeams.isEmpty() || s.assignedTeamName in f.selectedTeams
            val matchesCounsellor = if (f.selectedCounsellors.isEmpty()) {
                true
            } else {
                val wantUnassigned = UNASSIGNED_FILTER_KEY in f.selectedCounsellors
                val isUnassigned = s.assignedCounsellorName.isNullOrBlank()
                (wantUnassigned && isUnassigned) || (!isUnassigned && s.assignedCounsellorName in f.selectedCounsellors)
            }

            matchesDeferred && matchesEscalated && matchesContactGroup && matchesQuery &&
                matchesStages && matchesSubs && matchesCallSubs && matchesCats &&
                matchesNewTag && matchesAttemptsPreset && matchesAttemptsMin && matchesAttemptsMax &&
                matchesAttemptedCallsMin && matchesAttemptedCallsMax &&
                matchesConnectedCallsMin && matchesConnectedCallsMax &&
                matchesOutcome && matchesSource && matchesUniversity &&
                matchesCourse && matchesTeam && matchesCounsellor
        }

        return when (f.sortOrder) {
            LeadSortOrder.PRIORITY_NEW -> filtered.sortedWith(
                compareBy<LeadDto> { it.summary.isDeferred }.thenByDescending { it.summary.isNewTag },
            )
            LeadSortOrder.NEWEST -> filtered.sortedByDescending { it.summary.createdAt }
            LeadSortOrder.OLDEST -> filtered.sortedBy { it.summary.createdAt }
            LeadSortOrder.MOST_ATTEMPTS -> filtered.sortedByDescending { it.summary.totalAttempts }
            LeadSortOrder.LEAST_ATTEMPTS -> filtered.sortedBy { it.summary.totalAttempts }
            LeadSortOrder.NAME_ASC -> filtered.sortedBy { it.summary.studentName.lowercase() }
            LeadSortOrder.HOTTEST -> filtered.sortedBy { it.summary.category.ordinal }
        }
    }

    // Filter mutators
    private fun cycleTriState(current: TriStateFilter): TriStateFilter = when (current) {
        TriStateFilter.ANY -> TriStateFilter.INCLUDE
        TriStateFilter.INCLUDE -> TriStateFilter.EXCLUDE
        TriStateFilter.EXCLUDE -> TriStateFilter.ANY
    }

    fun updateSearchQuery(value: String) = _filterState.update { it.copy(searchQuery = value) }

    fun setContactGroup(group: ContactGroup?) = _filterState.update { it.copy(contactGroup = group) }

    fun cycleStageFilter(stage: PipelineStage) = _filterState.update { state ->
        val next = cycleTriState(state.stageFilters[stage] ?: TriStateFilter.ANY)
        val map = state.stageFilters.toMutableMap()
        if (next == TriStateFilter.ANY) map.remove(stage) else map[stage] = next
        state.copy(stageFilters = map)
    }

    fun cycleSubStatusFilter(sub: PipelineSubStatus) = _filterState.update { state ->
        val next = cycleTriState(state.subStatusFilters[sub] ?: TriStateFilter.ANY)
        val map = state.subStatusFilters.toMutableMap()
        if (next == TriStateFilter.ANY) map.remove(sub) else map[sub] = next
        state.copy(subStatusFilters = map)
    }

    fun cycleCallSubStatusFilter(sub: CallSubStatus) = _filterState.update { state ->
        val next = cycleTriState(state.callSubStatusFilters[sub] ?: TriStateFilter.ANY)
        val map = state.callSubStatusFilters.toMutableMap()
        if (next == TriStateFilter.ANY) map.remove(sub) else map[sub] = next
        state.copy(callSubStatusFilters = map)
    }

    fun cycleCategoryFilter(category: LeadCategory) = _filterState.update { state ->
        val next = cycleTriState(state.categoryFilters[category] ?: TriStateFilter.ANY)
        val map = state.categoryFilters.toMutableMap()
        if (next == TriStateFilter.ANY) map.remove(category) else map[category] = next
        state.copy(categoryFilters = map)
    }

    fun cycleNewTagFilter() = _filterState.update { it.copy(onlyNewTag = cycleTriState(it.onlyNewTag)) }

    fun setDayOutcomeFilter(filter: DayCallOutcomeFilter) = _filterState.update { it.copy(dayOutcomeFilter = filter) }

    fun setCallDatePreset(preset: DateRangePreset) = _filterState.update { it.copy(callDatePreset = preset) }

    fun setAttemptsFilter(filter: AttemptsCountFilter) = _filterState.update { it.copy(attemptsFilter = filter) }

    fun setAttemptsRange(min: Int?, max: Int?) = _filterState.update {
        it.copy(
            attemptMin = min,
            attemptMax = max,
            attemptsFilter = if (min != null || max != null) AttemptsCountFilter.ALL else it.attemptsFilter,
        )
    }

    fun setAttemptedCallsRange(min: Int?, max: Int?, exactMode: Boolean) = _filterState.update {
        it.copy(attemptedCallsMin = min, attemptedCallsMax = max, attemptedCallsExactMode = exactMode)
    }

    fun setConnectedCallsRange(min: Int?, max: Int?, exactMode: Boolean) = _filterState.update {
        it.copy(connectedCallsMin = min, connectedCallsMax = max, connectedCallsExactMode = exactMode)
    }

    fun toggleSource(source: String) = _filterState.update { state ->
        val next = state.selectedSources.toMutableSet()
        if (!next.add(source)) next.remove(source)
        state.copy(selectedSources = next)
    }

    fun toggleUniversity(uni: String) = _filterState.update { state ->
        val next = state.selectedUniversities.toMutableSet()
        if (!next.add(uni)) next.remove(uni)
        state.copy(selectedUniversities = next)
    }

    fun setUniversityExcludeMode(exclude: Boolean) = _filterState.update {
        it.copy(universityExcludeMode = exclude)
    }

    fun toggleCourse(course: String) = _filterState.update { state ->
        val next = state.selectedCourses.toMutableSet()
        if (!next.add(course)) next.remove(course)
        state.copy(selectedCourses = next)
    }

    fun toggleTeam(team: String) = _filterState.update { state ->
        val next = state.selectedTeams.toMutableSet()
        if (!next.add(team)) next.remove(team)
        state.copy(selectedTeams = next)
    }

    fun toggleCounsellor(counsellor: String) = _filterState.update { state ->
        val next = state.selectedCounsellors.toMutableSet()
        if (!next.add(counsellor)) next.remove(counsellor)
        state.copy(selectedCounsellors = next)
    }

    fun setSortOrder(order: LeadSortOrder) = _filterState.update { it.copy(sortOrder = order) }

    fun toggleShowDeferred() = _filterState.update { it.copy(showDeferred = !it.showDeferred) }

    fun toggleOnlyEscalated() = _filterState.update { it.copy(onlyEscalated = !it.onlyEscalated) }

    fun clearAllFilters() {
        _filterState.value = LeadsFilterState()
    }

    // Assignment Table mutators
    fun setAssignmentScope(scope: AssignmentScopeFilter) {
        _assignmentScope.value = scope
    }

    fun toggleLeadSelection(leadId: String) = _selectedLeadIds.update { current ->
        val next = current.toMutableSet()
        if (!next.add(leadId)) next.remove(leadId)
        next
    }

    fun selectAllVisibleLeads(leads: List<LeadDto>) {
        _selectedLeadIds.value = leads.map { it.summary.id }.toSet()
    }

    fun clearLeadSelection() {
        _selectedLeadIds.value = emptySet()
    }

    fun bulkAssignLeads(
        leadIds: List<String>,
        counsellorId: String,
        counsellorName: String,
        teamName: String,
        reason: String,
    ) {
        if (leadIds.isEmpty()) return
        viewModelScope.launch {
            _isBusy.value = true
            leadIds.forEach { id ->
                repository.assignLead(id, counsellorId, counsellorName, teamName)
            }
            _isBusy.value = false
            _selectedLeadIds.value = emptySet()
            _uiMessage.value = LeadUiMessage("Bulk assigned ${leadIds.size} lead(s) to $counsellorName ($reason)")
        }
    }

    fun bulkAssignRoundRobin(
        leadIds: List<String>,
        counsellors: List<UserProfile>,
        reason: String,
    ) {
        if (leadIds.isEmpty() || counsellors.isEmpty()) return
        viewModelScope.launch {
            _isBusy.value = true
            leadIds.forEachIndexed { idx, leadId ->
                val rep = counsellors[idx % counsellors.size]
                repository.assignLead(leadId, rep.id, rep.fullName, rep.teamName ?: "Admissions Team")
            }
            _isBusy.value = false
            _selectedLeadIds.value = emptySet()
            _uiMessage.value = LeadUiMessage(
                "Round-robin distributed ${leadIds.size} lead(s) across ${counsellors.size} counsellors ($reason)",
            )
        }
    }

    fun loadLeadDetails(leadId: String) {
        viewModelScope.launch {
            _selectedTimeline.value = repository.getLeadTimeline(leadId)
            _selectedEligibility.value = repository.getAttemptEligibility(leadId)
        }
    }

    fun clearMessage() {
        _uiMessage.value = null
    }

    fun ingestLead(request: QuickIngestRequest, onSuccess: (LeadDto) -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.ingestLead(request)
            _isBusy.value = false
            result.onSuccess { lead ->
                _uiMessage.value = LeadUiMessage("Lead ${lead.summary.leadNumber} created and assigned")
                onSuccess(lead)
            }.onFailure { err ->
                _uiMessage.value = LeadUiMessage(err.message ?: "Failed to ingest lead", isError = true)
            }
        }
    }

    fun transitionPipeline(
        leadId: String,
        toStage: PipelineStage,
        subStatus: PipelineSubStatus?,
        callSubStatus: CallSubStatus?,
        remarks: String,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.transitionLeadPipeline(
                leadId = leadId,
                toStage = toStage,
                subStatus = subStatus,
                callSubStatus = callSubStatus,
                remarks = remarks,
            )
            _isBusy.value = false
            result.onSuccess {
                _selectedTimeline.value = repository.getLeadTimeline(leadId)
                _selectedEligibility.value = repository.getAttemptEligibility(leadId)
                _uiMessage.value = LeadUiMessage("Pipeline updated to ${toStage.displayName}")
                onSuccess()
            }.onFailure { err ->
                _uiMessage.value = LeadUiMessage(err.message ?: "Transition failed", isError = true)
            }
        }
    }

    fun updateCategory(leadId: String, category: LeadCategory) {
        viewModelScope.launch {
            repository.updateLeadCategory(leadId, category)
            _selectedTimeline.value = repository.getLeadTimeline(leadId)
            _uiMessage.value = LeadUiMessage("Category set to ${category.displayName}")
        }
    }

    fun deferLead(leadId: String) {
        viewModelScope.launch {
            repository.deferLead(leadId)
            _uiMessage.value = LeadUiMessage("Lead deferred to bottom of queue")
        }
    }

    fun initiateCall(leadId: String, onCallStarted: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.initiateCall(leadId)
            result.onSuccess {
                _selectedEligibility.value = repository.getAttemptEligibility(leadId)
                _uiMessage.value = LeadUiMessage("Masked click-to-call initiated via Smartflo")
                onCallStarted()
            }.onFailure { err ->
                _uiMessage.value = LeadUiMessage(err.message ?: "Call initiation failed", isError = true)
            }
        }
    }

    fun markManualAttempt(leadId: String, connected: Boolean) {
        viewModelScope.launch {
            repository.markManualCallAttempt(leadId, connected)
            _selectedEligibility.value = repository.getAttemptEligibility(leadId)
            _uiMessage.value = LeadUiMessage(
                if (connected) "Logged +1 connected call attempt" else "Logged +1 not-answered attempt",
            )
        }
    }

    fun assignLead(leadId: String, counsellorId: String, counsellorName: String, teamName: String) {
        viewModelScope.launch {
            repository.assignLead(leadId, counsellorId, counsellorName, teamName)
            _uiMessage.value = LeadUiMessage("Assigned to $counsellorName ($teamName)")
        }
    }

    fun triggerBulkImport(fileName: String, estimatedRows: Int) {
        viewModelScope.launch {
            _isBusy.value = true
            val job = repository.triggerBulkImport(fileName, estimatedRows)
            _isBusy.value = false
            _uiMessage.value = LeadUiMessage("Import '${job.fileName}' processed (${job.successCount} created, ${job.duplicateCount} duplicates)")
        }
    }

    fun toggleTeamAutoAssign(teamId: String) {
        viewModelScope.launch {
            repository.toggleTeamAutoAssign(teamId)
            _uiMessage.value = LeadUiMessage("Team auto-assign rule updated")
        }
    }

    class Factory(private val repository: CrmRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LeadsViewModel(repository) as T
        }
    }
}
