package com.university.crm.core.model

import kotlinx.serialization.Serializable

@Serializable
data class AccreditationBadge(
    val id: String,
    val universityId: String,
    val name: String,
    val shortCode: String,
    val displayOrder: Int = 0,
)

@Serializable
data class SampleCertificate(
    val id: String,
    val universityId: String,
    val fileName: String,
    val fileSizeMb: Double,
    val contentType: String,
    val uploadedAt: String,
)

@Serializable
data class CourseBrochure(
    val id: String,
    val courseId: String,
    val fileName: String,
    val fileSizeMb: Double,
    val maxAllowedMb: Int = 500,
    val uploadedAt: String,
)

@Serializable
data class FeeStructure(
    val registrationFeeInr: Long,
    val examFeeInr: Long,
    val tuitionFeePerSemInr: Long,
    val semesters: Int,
    val annualFeeInr: Long,
    val fullPaymentFeeInr: Long,
    val cashbackAvailableInr: Long = 0,
)

@Serializable
data class Course(
    val id: String,
    val universityId: String,
    val universityName: String,
    val name: String,
    val code: String,
    val specialization: String,
    val level: String,
    val durationYears: String,
    val eligibility: String,
    val feeStructure: FeeStructure,
    val brochures: List<CourseBrochure> = emptyList(),
)

@Serializable
enum class EmiPolicyType(val code: String, val displayName: String) {
    STANDARD("standard", "Standard No-Cost / Low-Cost EMI"),
    MATRIX("matrix", "Program-Group Matrix Policy"),
    NO_LOAN("no_loan", "No Loan / Self-Pay Only"),
}

@Serializable
data class LoanPartnerRule(
    val partnerName: String,
    val roiPercent: Double,
    val zeroCostMaxTenureMonths: Int,
    val availableTenures: List<Int>,
    val processingFeePercent: Double,
    val stampDutyInr: Long,
)

@Serializable
data class EmiLoanPolicy(
    val universityId: String,
    val universityName: String,
    val policyType: EmiPolicyType,
    val notes: String,
    val partners: List<LoanPartnerRule> = emptyList(),
)

@Serializable
data class University(
    val id: String,
    val name: String,
    val code: String,
    val location: String,
    val accreditations: List<AccreditationBadge> = emptyList(),
    val sampleCertificate: SampleCertificate? = null,
    val emiPolicy: EmiLoanPolicy? = null,
    val courses: List<Course> = emptyList(),
)

@Serializable
data class SavedFeePitch(
    val id: String,
    val leadId: String,
    val universityName: String,
    val courseName: String,
    val paymentTerm: String,
    val baseFeeInr: Long,
    val cashbackInr: Long,
    val netPayableInr: Long,
    val emiEnabled: Boolean,
    val emiPartnerName: String? = null,
    val emiTenureMonths: Int? = null,
    val emiMonthlyInr: Long? = null,
    val createdAt: String,
)

@Serializable
data class FeePaymentRecord(
    val id: String,
    val leadId: String,
    val leadNumber: String,
    val studentName: String,
    val courseName: String,
    val universityName: String,
    val amountInr: Long,
    val status: String,
    val receiptNumber: String? = null,
    val webhookConfirmed: Boolean = false,
    val paymentLink: String? = null,
    val submittedAt: String,
)

/**
 * Strict 10-state student application lifecycle (`00015_applications_and_documents.sql`).
 */
@Serializable
enum class ApplicationStatus(val code: String, val displayName: String, val stepIndex: Int, val isTerminal: Boolean = false) {
    DRAFT("draft", "Draft", 0),
    SUBMITTED("submitted", "Submitted", 1),
    UNDER_REVIEW("under_review", "Under Review", 2),
    DOCUMENTS_PENDING("documents_pending", "Docs Pending", 3),
    VERIFIED("verified", "Verified", 4),
    OFFER_ISSUED("offer_issued", "Offer Issued", 5),
    ACCEPTED("accepted", "Accepted", 6),
    ENROLLED("enrolled", "Enrolled", 7, isTerminal = true),
    REJECTED("rejected", "Rejected", -1, isTerminal = true),
    WITHDRAWN("withdrawn", "Withdrawn", -1, isTerminal = true);

    fun validNextStates(): List<ApplicationStatus> = when (this) {
        DRAFT -> listOf(SUBMITTED, WITHDRAWN)
        SUBMITTED -> listOf(UNDER_REVIEW, DOCUMENTS_PENDING, REJECTED, WITHDRAWN)
        UNDER_REVIEW -> listOf(DOCUMENTS_PENDING, VERIFIED, REJECTED, WITHDRAWN)
        DOCUMENTS_PENDING -> listOf(UNDER_REVIEW, VERIFIED, REJECTED, WITHDRAWN)
        VERIFIED -> listOf(OFFER_ISSUED, REJECTED, WITHDRAWN)
        OFFER_ISSUED -> listOf(ACCEPTED, REJECTED, WITHDRAWN)
        ACCEPTED -> listOf(ENROLLED, WITHDRAWN)
        ENROLLED, REJECTED, WITHDRAWN -> emptyList()
    }
}

@Serializable
data class StudentApplication(
    val id: String,
    val applicationNumber: String,
    val leadId: String,
    val studentName: String,
    val universityName: String,
    val programName: String,
    val intakeTerm: String,
    val status: ApplicationStatus,
    val syncStatus: String,
    val externalApplicationId: String? = null,
    val offerLetterUrl: String? = null,
    val offerIssuedAt: String? = null,
    val offerAcceptedAt: String? = null,
    val feePaidAmountInr: Long? = null,
    val counsellorName: String,
    val updatedAt: String,
)

@Serializable
enum class DocumentType(val code: String, val displayName: String) {
    TENTH_MARKSHEET("10th_marksheet", "10th Marksheet"),
    TWELFTH_MARKSHEET("12th_marksheet", "12th Marksheet"),
    UG_TRANSCRIPT("undergrad_transcript", "UG Transcript"),
    ID_PROOF("id_proof", "ID Proof (Aadhaar/PAN)"),
    PHOTO("photo", "Passport Photo"),
    OFFER_LETTER("offer_letter", "Offer Letter"),
    PAYMENT_RECEIPT("payment_receipt", "Payment Receipt"),
    OTHER("other", "Other Document"),
}

@Serializable
enum class DocumentStatus(val code: String, val displayName: String) {
    PENDING("pending", "Pending Review"),
    VERIFIED("verified", "Verified"),
    REJECTED("rejected", "Rejected"),
}

@Serializable
data class StudentDocument(
    val id: String,
    val applicationId: String,
    val studentName: String,
    val docType: DocumentType,
    val fileName: String,
    val fileSizeMb: Double,
    val mimeType: String,
    val status: DocumentStatus,
    val presignedExpiryMinutes: Int = 15,
    val verifiedByName: String? = null,
    val rejectionReason: String? = null,
    val uploadedAt: String,
)

@Serializable
enum class CircuitBreakerState { CLOSED, HALF_OPEN, OPEN }

@Serializable
data class UniversityPushConfig(
    val id: String,
    val universityName: String,
    val endpointUrl: String,
    val httpMethod: String = "POST",
    val authType: String = "bearer",
    val hasApiKey: Boolean = true,
    val isActive: Boolean = true,
    val circuitState: CircuitBreakerState = CircuitBreakerState.CLOSED,
    val failureCount: Int = 0,
)

@Serializable
enum class WebhookProvider(val code: String, val displayName: String) {
    META("meta", "Meta Lead Ads"),
    INDIAMART("indiamart", "IndiaMART"),
    SHIKSHA("shiksha", "Shiksha"),
    GOOGLE_ADS("google_ads", "Google Ads"),
    GENERIC("generic", "Generic / n8n Webhook"),
}

@Serializable
data class WebhookIntegration(
    val id: String,
    val name: String,
    val provider: WebhookProvider,
    val endpointPath: String,
    val isActive: Boolean = true,
    val eventsToday: Int = 0,
    val lastEventAt: String? = null,
    val signatureVerified: Boolean = true,
)

@Serializable
data class DlqEvent(
    val id: String,
    val provider: WebhookProvider,
    val externalEventId: String,
    val errorMessage: String,
    val retryCount: Int,
    val failedAt: String,
)
