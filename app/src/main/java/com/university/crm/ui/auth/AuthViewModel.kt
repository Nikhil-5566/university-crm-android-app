package com.university.crm.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.university.crm.core.data.CrmRepository
import com.university.crm.core.model.LoginOutcome
import com.university.crm.core.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Shared UI state for login, unrecognized-device OTP verification,
 * forced permanent password change, and organization referral join.
 */
data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val detectedRoleHint: UserRole? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isAccountLocked: Boolean = false,
    // Pending OTP challenge for unrecognized / first-time device
    val pendingOtp: LoginOutcome.OtpRequired? = null,
    val otpCode: String = "",
    val otpError: String? = null,
    val otpSuccess: Boolean = false,
    val trustDevice: Boolean = true,
    val resendSecondsRemaining: Int = 30,
    // Forced temporary password change
    val pendingPasswordChange: LoginOutcome.PasswordChangeRequired? = null,
    val newPassword: String = "",
    val confirmPassword: String = "",
    val passwordChangeError: String? = null,
    val passwordChangeSuccess: Boolean = false,
    // Referral join request
    val referralCode: String = "REF-UNIV0001",
    val referralOrgName: String = "",
    val referralContactName: String = "",
    val referralEmail: String = "",
    val referralPhone: String = "",
    val referralNotes: String = "",
    val referralSubmitting: Boolean = false,
    val referralSubmitted: Boolean = false,
    val referralError: String? = null,
)

class AuthViewModel(
    private val repository: CrmRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var timerRunning = false

    fun onEmailChange(value: String) {
        val roleHint = UserRole.detectFromEmail(value)
        _uiState.update {
            it.copy(
                email = value,
                detectedRoleHint = roleHint,
                errorMessage = null,
                isAccountLocked = false,
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                errorMessage = null,
                isAccountLocked = false,
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun fillDemoAccount(role: UserRole) {
        val (demoEmail, demoPassword) = when (role) {
            UserRole.SUPER_ADMIN -> "admin@university.edu" to "Admin@123"
            UserRole.MANAGER -> "manager@university.edu" to "Manager@123"
            UserRole.COUNSELLOR -> "counsellor@university.edu" to "Counsellor@123"
        }
        _uiState.update {
            it.copy(
                email = demoEmail,
                password = demoPassword,
                detectedRoleHint = role,
                errorMessage = null,
                isAccountLocked = false,
            )
        }
    }

    fun submitLogin(
        onAuthenticated: () -> Unit,
        onOtpRequired: () -> Unit,
        onPasswordChangeRequired: () -> Unit,
    ) {
        val current = _uiState.value
        val email = current.email.trim()
        val password = current.password

        if (email.isBlank() || !email.contains("@")) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid work email address.") }
            return
        }
        if (password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter your password.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isAccountLocked = false) }
            when (val outcome = repository.login(email, password)) {
                is LoginOutcome.Authenticated -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onAuthenticated()
                }
                is LoginOutcome.OtpRequired -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pendingOtp = outcome,
                            otpCode = "",
                            otpError = null,
                            otpSuccess = false,
                            trustDevice = true,
                            resendSecondsRemaining = 30,
                        )
                    }
                    startResendCountdown()
                    onOtpRequired()
                }
                is LoginOutcome.PasswordChangeRequired -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pendingPasswordChange = outcome,
                            newPassword = "",
                            confirmPassword = "",
                            passwordChangeError = null,
                            passwordChangeSuccess = false,
                        )
                    }
                    onPasswordChangeRequired()
                }
                is LoginOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = outcome.message,
                            isAccountLocked = outcome.isAccountLocked,
                        )
                    }
                }
            }
        }
    }

    fun onOtpChange(value: String) {
        val filtered = value.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(otpCode = filtered, otpError = null) }
    }

    fun fillDemoOtp() {
        _uiState.update { it.copy(otpCode = "123456", otpError = null) }
    }

    fun onTrustDeviceChange(trusted: Boolean) {
        _uiState.update { it.copy(trustDevice = trusted) }
    }

    fun resendOtp() {
        if (_uiState.value.resendSecondsRemaining > 0) return
        _uiState.update {
            it.copy(
                resendSecondsRemaining = 30,
                otpError = null,
            )
        }
        startResendCountdown()
    }

    fun verifyOtp(
        onAuthenticated: () -> Unit,
        onPasswordChangeRequired: () -> Unit,
    ) {
        val current = _uiState.value
        val challenge = current.pendingOtp ?: return
        if (current.otpCode.length != 6) {
            _uiState.update { it.copy(otpError = "Enter all 6 digits of the verification code.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, otpError = null) }
            when (val outcome = repository.verifyOtp(challenge.challengeId, current.otpCode, current.trustDevice)) {
                is LoginOutcome.Authenticated -> {
                    _uiState.update { it.copy(isLoading = false, otpSuccess = true, otpError = null) }
                    delay(550)
                    _uiState.update { it.copy(pendingOtp = null, otpCode = "", otpSuccess = false) }
                    onAuthenticated()
                }
                is LoginOutcome.PasswordChangeRequired -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            otpSuccess = true,
                            pendingOtp = null,
                            pendingPasswordChange = outcome,
                        )
                    }
                    delay(450)
                    onPasswordChangeRequired()
                }
                is LoginOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            otpError = outcome.message,
                            otpSuccess = false,
                        )
                    }
                }
                is LoginOutcome.OtpRequired -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pendingOtp = outcome,
                        )
                    }
                }
            }
        }
    }

    fun clearPendingOtp() {
        _uiState.update { it.copy(pendingOtp = null, otpCode = "", otpError = null, otpSuccess = false) }
    }

    fun onNewPasswordChange(value: String) {
        _uiState.update { it.copy(newPassword = value, passwordChangeError = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, passwordChangeError = null) }
    }

    fun submitPermanentPassword(onAuthenticated: () -> Unit) {
        val current = _uiState.value
        val pending = current.pendingPasswordChange ?: return
        val newPwd = current.newPassword
        val confirmPwd = current.confirmPassword

        if (newPwd.length < 8) {
            _uiState.update { it.copy(passwordChangeError = "Password must be at least 8 characters.") }
            return
        }
        if (!newPwd.any { it.isUpperCase() } || !newPwd.any { it.isDigit() }) {
            _uiState.update {
                it.copy(passwordChangeError = "Include at least one uppercase letter and one number.")
            }
            return
        }
        if (newPwd != confirmPwd) {
            _uiState.update { it.copy(passwordChangeError = "Passwords do not match.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, passwordChangeError = null) }
            when (val outcome = repository.setPermanentPassword(pending.resetToken, newPwd)) {
                is LoginOutcome.Authenticated -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            passwordChangeSuccess = true,
                            pendingPasswordChange = null,
                        )
                    }
                    delay(450)
                    onAuthenticated()
                }
                is LoginOutcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            passwordChangeError = outcome.message,
                        )
                    }
                }
                else -> {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun onReferralCodeChange(value: String) {
        _uiState.update { it.copy(referralCode = value.uppercase(), referralError = null) }
    }

    fun onReferralOrgNameChange(value: String) {
        _uiState.update { it.copy(referralOrgName = value, referralError = null) }
    }

    fun onReferralContactNameChange(value: String) {
        _uiState.update { it.copy(referralContactName = value, referralError = null) }
    }

    fun onReferralEmailChange(value: String) {
        _uiState.update { it.copy(referralEmail = value, referralError = null) }
    }

    fun onReferralPhoneChange(value: String) {
        _uiState.update { it.copy(referralPhone = value, referralError = null) }
    }

    fun onReferralNotesChange(value: String) {
        _uiState.update { it.copy(referralNotes = value) }
    }

    fun submitReferralJoin() {
        val current = _uiState.value
        if (current.referralCode.isBlank()) {
            _uiState.update { it.copy(referralError = "Referral code is required.") }
            return
        }
        if (current.referralOrgName.isBlank()) {
            _uiState.update { it.copy(referralError = "Organization name is required.") }
            return
        }
        if (current.referralContactName.isBlank()) {
            _uiState.update { it.copy(referralError = "Contact person name is required.") }
            return
        }
        if (current.referralEmail.isBlank() || !current.referralEmail.contains("@")) {
            _uiState.update { it.copy(referralError = "Enter a valid email address.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(referralSubmitting = true, referralError = null) }
            delay(500)
            _uiState.update {
                it.copy(
                    referralSubmitting = false,
                    referralSubmitted = true,
                )
            }
        }
    }

    fun resetReferralForm() {
        _uiState.update {
            it.copy(
                referralOrgName = "",
                referralContactName = "",
                referralEmail = "",
                referralPhone = "",
                referralNotes = "",
                referralSubmitted = false,
                referralError = null,
            )
        }
    }

    private fun startResendCountdown() {
        if (timerRunning) return
        timerRunning = true
        viewModelScope.launch {
            while (_uiState.value.resendSecondsRemaining > 0) {
                delay(1000)
                _uiState.update {
                    it.copy(resendSecondsRemaining = (it.resendSecondsRemaining - 1).coerceAtLeast(0))
                }
            }
            timerRunning = false
        }
    }

    class Factory(
        private val repository: CrmRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(repository) as T
        }
    }
}
