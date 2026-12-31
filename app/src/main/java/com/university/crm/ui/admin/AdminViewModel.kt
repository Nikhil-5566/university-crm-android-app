package com.university.crm.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.university.crm.core.data.CrmRepository
import com.university.crm.core.model.AuditLogEntry
import com.university.crm.core.model.AuthSession
import com.university.crm.core.model.DlqEvent
import com.university.crm.core.model.FeatureEntitlement
import com.university.crm.core.model.OrganizationDetail
import com.university.crm.core.model.ReferralRequest
import com.university.crm.core.model.SettingEntry
import com.university.crm.core.model.TeamInfo
import com.university.crm.core.model.TelephonyConfig
import com.university.crm.core.model.TrustedDevice
import com.university.crm.core.model.UniversityPushConfig
import com.university.crm.core.model.UserProfile
import com.university.crm.core.model.UserRole
import com.university.crm.core.model.WebhookIntegration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: CrmRepository) : ViewModel() {

    val currentSession: StateFlow<AuthSession?> = repository.currentSession
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val currentRole: StateFlow<UserRole> = repository.currentRole
        .map { it ?: UserRole.COUNSELLOR }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserRole.COUNSELLOR)

    val auditLogs: StateFlow<List<AuditLogEntry>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val settings: StateFlow<List<SettingEntry>> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val organizations: StateFlow<List<OrganizationDetail>> = repository.organizations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val entitlements: StateFlow<List<FeatureEntitlement>> = repository.entitlements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val referralRequests: StateFlow<List<ReferralRequest>> = repository.referralRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val webhookIntegrations: StateFlow<List<WebhookIntegration>> = repository.webhookIntegrations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val universityPushConfigs: StateFlow<List<UniversityPushConfig>> = repository.universityPushConfigs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val dlqEvents: StateFlow<List<DlqEvent>> = repository.dlqEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val telephonyConfig: StateFlow<TelephonyConfig> = repository.telephonyConfig
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            TelephonyConfig("fake", "https://fake.local", "+91-80-4000-0000", false, "••••", "/api/v1/webhooks/telephony", true),
        )

    val users: StateFlow<List<UserProfile>> = repository.users
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val teams: StateFlow<List<TeamInfo>> = repository.teams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val trustedDevices: StateFlow<List<TrustedDevice>> = repository.trustedDevices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    fun updateSetting(key: String, newValue: String) {
        viewModelScope.launch {
            repository.updateSetting(key, newValue)
            _feedbackMessage.value = "Updated $key (version incremented & audited)"
        }
    }

    fun toggleEntitlement(key: String) {
        viewModelScope.launch {
            repository.toggleEntitlement(key)
            _feedbackMessage.value = "Toggled feature entitlement: $key"
        }
    }

    fun retryDlqEvent(eventId: String) {
        viewModelScope.launch {
            repository.retryDlqEvent(eventId)
            _feedbackMessage.value = "DLQ event re-enqueued for processing"
        }
    }

    fun updateTelephonyProvider(provider: String, callerId: String) {
        viewModelScope.launch {
            repository.updateTelephonyProvider(provider, callerId)
            _feedbackMessage.value = "Telephony provider switched to ${provider.uppercase()}"
        }
    }

    fun revokeTrustedDevice(deviceId: String) {
        viewModelScope.launch {
            repository.revokeTrustedDevice(deviceId)
            _feedbackMessage.value = "Device trust revoked. Next login will require OTP."
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onComplete()
        }
    }

    companion object {
        fun factory(repository: CrmRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AdminViewModel(repository) as T
                }
            }
    }
}
