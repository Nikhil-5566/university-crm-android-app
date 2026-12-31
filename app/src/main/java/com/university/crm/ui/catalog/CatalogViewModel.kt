package com.university.crm.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.university.crm.core.data.CrmRepository
import com.university.crm.core.model.ApplicationStatus
import com.university.crm.core.model.Course
import com.university.crm.core.model.DocumentStatus
import com.university.crm.core.model.EmiPolicyType
import com.university.crm.core.model.FeePaymentRecord
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.LoanPartnerRule
import com.university.crm.core.model.SavedFeePitch
import com.university.crm.core.model.StudentApplication
import com.university.crm.core.model.StudentDocument
import com.university.crm.core.model.University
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
import java.util.UUID
import kotlin.math.pow
import kotlin.math.roundToLong

data class EmiCalculation(
    val baseFeeInr: Long,
    val downPaymentInr: Long,
    val cashbackInr: Long,
    val principalInr: Long,
    val tenureMonths: Int,
    val monthlyInstallmentInr: Long,
    val processingFeeInr: Long,
    val stampDutyInr: Long,
    val totalInterestInr: Long,
    val netPayableInr: Long,
    val isZeroCost: Boolean,
)

class CatalogViewModel(private val repository: CrmRepository) : ViewModel() {

    val currentRole: StateFlow<UserRole> = repository.currentRole
        .map { it ?: UserRole.COUNSELLOR }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserRole.COUNSELLOR)

    val universities: StateFlow<List<University>> = repository.universities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val savedFeePitches: StateFlow<List<SavedFeePitch>> = repository.savedFeePitches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val feePayments: StateFlow<List<FeePaymentRecord>> = repository.feePayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val applications: StateFlow<List<StudentApplication>> = repository.applications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val documents: StateFlow<List<StudentDocument>> = repository.documents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val leads: StateFlow<List<LeadDto>> = repository.leads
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

    fun saveFeePitch(
        leadId: String,
        university: University,
        course: Course?,
        paymentTerm: String,
        calc: EmiCalculation,
        partner: LoanPartnerRule?,
    ) {
        viewModelScope.launch {
            val emiEnabled = university.emiPolicy?.policyType != EmiPolicyType.NO_LOAN && partner != null
            val pitch = SavedFeePitch(
                id = "pitch-${UUID.randomUUID().toString().take(8)}",
                leadId = leadId.ifBlank { "lead-demo" },
                universityName = university.name,
                courseName = course?.name ?: "Program Selection",
                paymentTerm = paymentTerm,
                baseFeeInr = calc.baseFeeInr,
                cashbackInr = calc.cashbackInr,
                netPayableInr = calc.netPayableInr,
                emiEnabled = emiEnabled,
                emiPartnerName = if (emiEnabled) partner?.partnerName else null,
                emiTenureMonths = if (emiEnabled) calc.tenureMonths else null,
                emiMonthlyInr = if (emiEnabled) calc.monthlyInstallmentInr else null,
                createdAt = "Just now (IST)",
            )
            repository.saveFeePitch(pitch)
            _feedbackMessage.value = "Fee pitch saved for ${university.name}"
        }
    }

    fun updateApplicationStatus(
        applicationId: String,
        nextStatus: ApplicationStatus,
        remarks: String,
    ) {
        val trimmed = remarks.trim()
        if (trimmed.isEmpty()) {
            _errorMessage.value = "Remarks are mandatory for every application transition."
            return
        }
        viewModelScope.launch {
            val result = repository.updateApplicationStatus(applicationId, nextStatus, trimmed)
            result.onSuccess {
                _feedbackMessage.value = "Application moved to ${nextStatus.displayName}"
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Unable to update application status."
            }
        }
    }

    fun verifyDocument(doc: StudentDocument) {
        if (!currentRole.value.canVerifyDocuments) {
            _errorMessage.value = "Only Manager or Super Admin can verify documents."
            return
        }
        viewModelScope.launch {
            repository.verifyDocument(doc.id)
            _feedbackMessage.value = "${doc.docType.displayName} verified"
        }
    }

    fun rejectDocument(doc: StudentDocument, reason: String) {
        if (!currentRole.value.canVerifyDocuments) {
            _errorMessage.value = "Only Manager or Super Admin can reject documents."
            return
        }
        val trimmed = reason.trim()
        if (trimmed.isEmpty()) {
            _errorMessage.value = "A rejection reason is mandatory."
            return
        }
        viewModelScope.launch {
            val result = repository.rejectDocument(doc.id, trimmed)
            result.onSuccess {
                _feedbackMessage.value = "${doc.docType.displayName} marked rejected"
            }.onFailure { err ->
                _errorMessage.value = err.message ?: "Could not reject document."
            }
        }
    }

    companion object {
        fun factory(repository: CrmRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CatalogViewModel(repository) as T
                }
            }

        fun calculateEmi(
            baseFeeInr: Long,
            downPaymentInr: Long,
            cashbackInr: Long,
            tenureMonths: Int,
            partner: LoanPartnerRule?,
        ): EmiCalculation {
            val safeCashback = cashbackInr.coerceIn(0L, baseFeeInr)
            val netPayable = (baseFeeInr - safeCashback).coerceAtLeast(0L)
            val safeDown = downPaymentInr.coerceIn(0L, netPayable)
            val principal = (netPayable - safeDown).coerceAtLeast(0L)
            val months = tenureMonths.coerceAtLeast(1)

            if (partner == null) {
                return EmiCalculation(
                    baseFeeInr = baseFeeInr,
                    downPaymentInr = safeDown,
                    cashbackInr = safeCashback,
                    principalInr = principal,
                    tenureMonths = months,
                    monthlyInstallmentInr = principal,
                    processingFeeInr = 0L,
                    stampDutyInr = 0L,
                    totalInterestInr = 0L,
                    netPayableInr = netPayable,
                    isZeroCost = false,
                )
            }

            val isZeroCost = months <= partner.zeroCostMaxTenureMonths || partner.roiPercent <= 0.0
            val monthly = if (isZeroCost || principal == 0L) {
                (principal.toDouble() / months.toDouble()).roundToLong()
            } else {
                val r = (partner.roiPercent / 100.0) / 12.0
                val factor = (1.0 + r).pow(months.toDouble())
                ((principal * r * factor) / (factor - 1.0)).roundToLong()
            }
            val totalInstallments = monthly * months
            val totalInterest = (totalInstallments - principal).coerceAtLeast(0L)
            val processingFee = (principal * partner.processingFeePercent / 100.0).roundToLong()

            return EmiCalculation(
                baseFeeInr = baseFeeInr,
                downPaymentInr = safeDown,
                cashbackInr = safeCashback,
                principalInr = principal,
                tenureMonths = months,
                monthlyInstallmentInr = monthly,
                processingFeeInr = processingFee,
                stampDutyInr = partner.stampDutyInr,
                totalInterestInr = totalInterest,
                netPayableInr = netPayable,
                isZeroCost = isZeroCost,
            )
        }
    }
}

internal fun formatCatalogInr(amount: Long): String {
    val formatter = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

internal fun applicationStatusCount(apps: List<StudentApplication>, status: ApplicationStatus): Int =
    apps.count { it.status == status }

internal fun documentStatusCount(docs: List<StudentDocument>, status: DocumentStatus): Int =
    docs.count { it.status == status }
