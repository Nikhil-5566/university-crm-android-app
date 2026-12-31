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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _stageFilters = MutableStateFlow<Map<PipelineStage, TriStateFilter>>(emptyMap())
    val stageFilters: StateFlow<Map<PipelineStage, TriStateFilter>> = _stageFilters.asStateFlow()

    private val _categoryFilter = MutableStateFlow<LeadCategory?>(null)
    val categoryFilter: StateFlow<LeadCategory?> = _categoryFilter.asStateFlow()

    private val _onlyNewTag = MutableStateFlow(TriStateFilter.ANY)
    val onlyNewTag: StateFlow<TriStateFilter> = _onlyNewTag.asStateFlow()

    private val _attemptsFilter = MutableStateFlow(AttemptsCountFilter.ALL)
    val attemptsFilter: StateFlow<AttemptsCountFilter> = _attemptsFilter.asStateFlow()

    private val _dayOutcomeFilter = MutableStateFlow(DayCallOutcomeFilter.ALL)
    val dayOutcomeFilter: StateFlow<DayCallOutcomeFilter> = _dayOutcomeFilter.asStateFlow()

    private val _showDeferred = MutableStateFlow(false)
    val showDeferred: StateFlow<Boolean> = _showDeferred.asStateFlow()

    private val _selectedTimeline = MutableStateFlow<List<LeadTimelineEvent>>(emptyList())
    val selectedTimeline: StateFlow<List<LeadTimelineEvent>> = _selectedTimeline.asStateFlow()

    private val _selectedEligibility = MutableStateFlow<AttemptEligibility?>(null)
    val selectedEligibility: StateFlow<AttemptEligibility?> = _selectedEligibility.asStateFlow()

    private val _uiMessage = MutableStateFlow<LeadUiMessage?>(null)
    val uiMessage: StateFlow<LeadUiMessage?> = _uiMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    val filteredLeads: StateFlow<List<LeadDto>> = combine(
        repository.leads,
        _searchQuery,
        _stageFilters,
        _categoryFilter,
        _onlyNewTag,
        _attemptsFilter,
        _dayOutcomeFilter,
        _showDeferred,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val leads = values[0] as List<LeadDto>
        val query = (values[1] as String).trim().lowercase()
        @Suppress("UNCHECKED_CAST")
        val stageMap = values[2] as Map<PipelineStage, TriStateFilter>
        val category = values[3] as LeadCategory?
        val newTag = values[4] as TriStateFilter
        val attempts = values[5] as AttemptsCountFilter
        val outcome = values[6] as DayCallOutcomeFilter
        val includeDeferred = values[7] as Boolean

        val includedStages = stageMap.filterValues { it == TriStateFilter.INCLUDE }.keys
        val excludedStages = stageMap.filterValues { it == TriStateFilter.EXCLUDE }.keys

        leads.filter { dto ->
            val s = dto.summary
            val matchesDeferred = includeDeferred || !s.isDeferred
            val matchesQuery = query.isEmpty() ||
                s.studentName.lowercase().contains(query) ||
                s.leadNumber.lowercase().contains(query) ||
                s.courseName.lowercase().contains(query) ||
                s.universityName.lowercase().contains(query) ||
                s.city.lowercase().contains(query) ||
                s.state.lowercase().contains(query) ||
                s.sourceName.lowercase().contains(query) ||
                // Rule S1: progressive raw contact search ONLY for Super Admin DTO
                (dto is LeadDto.LeadForSuperAdmin && (
                    dto.phone.lowercase().contains(query) ||
                        dto.email.lowercase().contains(query)
                    ))
            val matchesIncluded = includedStages.isEmpty() || s.status in includedStages
            val matchesExcluded = s.status !in excludedStages
            val matchesCategory = category == null || s.category == category
            val matchesNewTag = when (newTag) {
                TriStateFilter.ANY -> true
                TriStateFilter.INCLUDE -> s.isNewTag
                TriStateFilter.EXCLUDE -> !s.isNewTag
            }
            val matchesAttempts = when (attempts) {
                AttemptsCountFilter.ALL -> true
                AttemptsCountFilter.ZERO -> s.totalAttempts == 0
                AttemptsCountFilter.UNDER_TARGET -> s.dailyAttempts in 1..2
                AttemptsCountFilter.TARGET_MET -> s.dailyAttempts >= 3
                AttemptsCountFilter.HIGH_TOUCH -> s.totalAttempts >= 10
            }
            val matchesOutcome = when (outcome) {
                DayCallOutcomeFilter.ALL -> true
                DayCallOutcomeFilter.ATTEMPTED -> s.attemptedCalls > 0
                DayCallOutcomeFilter.CONNECTED -> s.connectedCalls > 0
                DayCallOutcomeFilter.NOT_ANSWERED -> s.attemptedCalls > 0 && s.connectedCalls == 0
                DayCallOutcomeFilter.NOT_ATTEMPTED -> s.attemptedCalls == 0
            }
            matchesDeferred && matchesQuery && matchesIncluded && matchesExcluded &&
                matchesCategory && matchesNewTag && matchesAttempts && matchesOutcome
        }.sortedWith(compareBy<LeadDto> { it.summary.isDeferred }.thenByDescending { it.summary.isNewTag })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(value: String) {
        _searchQuery.value = value
    }

    fun cycleStageFilter(stage: PipelineStage) {
        val current = _stageFilters.value[stage] ?: TriStateFilter.ANY
        val next = when (current) {
            TriStateFilter.ANY -> TriStateFilter.INCLUDE
            TriStateFilter.INCLUDE -> TriStateFilter.EXCLUDE
            TriStateFilter.EXCLUDE -> TriStateFilter.ANY
        }
        val updated = _stageFilters.value.toMutableMap()
        if (next == TriStateFilter.ANY) updated.remove(stage) else updated[stage] = next
        _stageFilters.value = updated
    }

    fun toggleCategoryFilter(category: LeadCategory?) {
        _categoryFilter.value = if (_categoryFilter.value == category) null else category
    }

    fun cycleNewTagFilter() {
        _onlyNewTag.value = when (_onlyNewTag.value) {
            TriStateFilter.ANY -> TriStateFilter.INCLUDE
            TriStateFilter.INCLUDE -> TriStateFilter.EXCLUDE
            TriStateFilter.EXCLUDE -> TriStateFilter.ANY
        }
    }

    fun setAttemptsFilter(filter: AttemptsCountFilter) {
        _attemptsFilter.value = filter
    }

    fun setDayOutcomeFilter(filter: DayCallOutcomeFilter) {
        _dayOutcomeFilter.value = filter
    }

    fun toggleShowDeferred() {
        _showDeferred.value = !_showDeferred.value
    }

    fun clearAllFilters() {
        _searchQuery.value = ""
        _stageFilters.value = emptyMap()
        _categoryFilter.value = null
        _onlyNewTag.value = TriStateFilter.ANY
        _attemptsFilter.value = AttemptsCountFilter.ALL
        _dayOutcomeFilter.value = DayCallOutcomeFilter.ALL
        _showDeferred.value = false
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
