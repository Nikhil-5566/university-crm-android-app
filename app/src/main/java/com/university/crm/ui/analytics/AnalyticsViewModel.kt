package com.university.crm.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.university.crm.core.data.CrmRepository
import com.university.crm.core.model.AnalyticsOverview
import com.university.crm.core.model.AttendanceShift
import com.university.crm.core.model.BenchmarkTarget
import com.university.crm.core.model.BenchmarkTargetType
import com.university.crm.core.model.CounsellorMonitorRow
import com.university.crm.core.model.ExportFormat
import com.university.crm.core.model.ExportJob
import com.university.crm.core.model.FunnelStage
import com.university.crm.core.model.OfficeLocation
import com.university.crm.core.model.StatusDistributionItem
import com.university.crm.core.model.TimeSeriesPoint
import com.university.crm.core.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class AnalyticsViewModel(private val repository: CrmRepository) : ViewModel() {

    val currentRole: StateFlow<UserRole> = repository.currentRole
        .map { it ?: UserRole.COUNSELLOR }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserRole.COUNSELLOR)

    val officeLocation: StateFlow<OfficeLocation> = repository.officeLocation
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            OfficeLocation("office-1", "Campus HQ", "New Delhi", 28.6139, 77.2090, 200),
        )

    val currentAttendance: StateFlow<AttendanceShift?> = repository.currentAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val teamAttendance: StateFlow<List<AttendanceShift>> = repository.teamAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val analyticsOverview: StateFlow<AnalyticsOverview> = repository.analyticsOverview
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            AnalyticsOverview(0, 0, 0, 0, 0, 0, 0, 0, 0, 0L, 0.0, 0.0, 0.0),
        )

    val funnelStages: StateFlow<List<FunnelStage>> = repository.funnelStages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val timeSeries: StateFlow<List<TimeSeriesPoint>> = repository.timeSeries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val statusDistribution: StateFlow<List<StatusDistributionItem>> = repository.statusDistribution
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val counsellorMonitor: StateFlow<List<CounsellorMonitorRow>> = repository.counsellorMonitor
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val benchmarks: StateFlow<List<BenchmarkTarget>> = repository.benchmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val exports: StateFlow<List<ExportJob>> = repository.exports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearMessages() {
        _feedbackMessage.value = null
        _errorMessage.value = null
    }

    fun showMessage(msg: String) {
        _feedbackMessage.value = msg
    }

    fun startShift() {
        viewModelScope.launch {
            repository.startShift()
            _feedbackMessage.value = "Shift started • Geofence verified & heartbeat active"
        }
    }

    fun startBreak() {
        viewModelScope.launch {
            repository.startBreak()
            _feedbackMessage.value = "Break started"
        }
    }

    fun endBreak() {
        viewModelScope.launch {
            repository.endBreak()
            _feedbackMessage.value = "Break ended • Back on shift"
        }
    }

    fun endShift() {
        viewModelScope.launch {
            repository.endShift()
            _feedbackMessage.value = "Shift ended • Work duration recorded"
        }
    }

    fun updateBenchmark(type: BenchmarkTargetType, newTarget: Int) {
        if (!currentRole.value.canEditBenchmarks) {
            _errorMessage.value = "Only Super Admin can edit performance benchmarks."
            return
        }
        viewModelScope.launch {
            repository.updateBenchmark(type, newTarget.coerceAtLeast(0))
            _feedbackMessage.value = "${type.displayName} updated to $newTarget (new version created)"
        }
    }

    fun createExport(format: ExportFormat) {
        if (!currentRole.value.canExportLeads) {
            _errorMessage.value = "403 Forbidden: Counsellors cannot export lead records."
            return
        }
        viewModelScope.launch {
            val result = repository.createExportJob(format)
            result.onSuccess { job ->
                _feedbackMessage.value = "Export ready: ${job.fileName} (${job.rowCount} rows)"
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Export failed."
            }
        }
    }

    companion object {
        fun factory(repository: CrmRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AnalyticsViewModel(repository) as T
                }
            }
    }
}

internal fun formatAnalyticsInr(amount: Long): String {
    val formatter = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}
