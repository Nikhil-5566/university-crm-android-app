package com.university.crm.ui.comms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.university.crm.core.data.CrmRepository
import com.university.crm.core.model.CallRecord
import com.university.crm.core.model.EmailTemplate
import com.university.crm.core.model.EmailThread
import com.university.crm.core.model.FollowUpItem
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.NotificationItem
import com.university.crm.core.model.TelephonyConfig
import com.university.crm.core.model.UserRole
import com.university.crm.core.model.VideoSessionItem
import com.university.crm.core.model.WalkInItem
import com.university.crm.core.model.WalkInPurpose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CommsUiMessage(
    val text: String,
    val isError: Boolean = false,
)

class CommsViewModel(
    private val repository: CrmRepository,
) : ViewModel() {

    val currentRole: StateFlow<UserRole?> = repository.currentRole
    val leads: StateFlow<List<LeadDto>> = repository.leads
    val activeCall: StateFlow<CallRecord?> = repository.activeCall
    val calls: StateFlow<List<CallRecord>> = repository.calls
    val telephonyConfig: StateFlow<TelephonyConfig> = repository.telephonyConfig
    val followUps: StateFlow<List<FollowUpItem>> = repository.followUps
    val walkIns: StateFlow<List<WalkInItem>> = repository.walkIns
    val videoSessions: StateFlow<List<VideoSessionItem>> = repository.videoSessions
    val emailThreads: StateFlow<List<EmailThread>> = repository.emailThreads
    val emailTemplates: StateFlow<List<EmailTemplate>> = repository.emailTemplates
    val notifications: StateFlow<List<NotificationItem>> = repository.notifications

    private val _uiMessage = MutableStateFlow<CommsUiMessage?>(null)
    val uiMessage: StateFlow<CommsUiMessage?> = _uiMessage.asStateFlow()

    fun clearMessage() {
        _uiMessage.value = null
    }

    fun initiateCall(leadId: String) {
        viewModelScope.launch {
            val result = repository.initiateCall(leadId)
            result.onSuccess {
                _uiMessage.value = CommsUiMessage("Masked call initiated for ${it.studentName}")
            }.onFailure { err ->
                _uiMessage.value = CommsUiMessage(err.message ?: "Call initiation failed", isError = true)
            }
        }
    }

    fun endActiveCall(disposition: String, remarks: String) {
        viewModelScope.launch {
            repository.endActiveCall(disposition, remarks)
            _uiMessage.value = CommsUiMessage("Call logged: $disposition")
        }
    }

    fun scheduleFollowUp(leadId: String, notes: String, istTimeLabel: String) {
        viewModelScope.launch {
            repository.scheduleFollowUp(leadId, notes, istTimeLabel)
            _uiMessage.value = CommsUiMessage("Follow-up scheduled for $istTimeLabel")
        }
    }

    fun completeFollowUp(followUpId: String, remarks: String) {
        viewModelScope.launch {
            repository.completeFollowUp(followUpId, remarks)
            _uiMessage.value = CommsUiMessage("Follow-up completed")
        }
    }

    fun registerWalkIn(leadId: String, purpose: WalkInPurpose) {
        viewModelScope.launch {
            val item = repository.registerWalkIn(leadId, purpose)
            _uiMessage.value = CommsUiMessage("Walk-in checked in: Token ${item.tokenNumber}")
        }
    }

    fun updateWalkInStatus(walkInId: String, nextStatus: String, remarks: String? = null) {
        viewModelScope.launch {
            repository.updateWalkInStatus(walkInId, nextStatus, remarks)
            _uiMessage.value = CommsUiMessage("Walk-in updated to $nextStatus")
        }
    }

    fun scheduleVideoSession(leadId: String, startTime: String, endTime: String, notes: String) {
        viewModelScope.launch {
            val session = repository.scheduleVideoSession(leadId, startTime, endTime, notes)
            _uiMessage.value = CommsUiMessage("Google Meet scheduled (unverified until completed): ${session.meetingLink}")
        }
    }

    fun completeVideoSession(sessionId: String, durationMinutes: Int, remarks: String) {
        viewModelScope.launch {
            repository.completeVideoSession(sessionId, durationMinutes, remarks)
            _uiMessage.value = CommsUiMessage("Video session marked completed ($durationMinutes min)")
        }
    }

    fun sendEmailReply(threadId: String, body: String, isAiDraft: Boolean = false) {
        viewModelScope.launch {
            repository.sendEmailReply(threadId, body, isAiDraft)
            _uiMessage.value = CommsUiMessage(if (isAiDraft) "AI-drafted reply queued via Resend" else "Reply queued via Resend")
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            _uiMessage.value = CommsUiMessage("All notifications marked as read")
        }
    }

    class Factory(private val repository: CrmRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CommsViewModel(repository) as T
        }
    }
}
