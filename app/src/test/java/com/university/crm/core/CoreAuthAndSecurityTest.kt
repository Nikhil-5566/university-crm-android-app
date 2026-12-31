package com.university.crm.core

import com.university.crm.core.data.DefaultCrmRepository
import com.university.crm.core.data.InMemorySessionStore
import com.university.crm.core.model.AttemptPolicy
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.LoginOutcome
import com.university.crm.core.model.PipelineHierarchy
import com.university.crm.core.model.PipelineStage
import com.university.crm.core.model.PipelineSubStatus
import com.university.crm.core.model.UserRole
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreAuthAndSecurityTest {

    @Test
    fun detectRoleFromDemoCredentials() {
        assertEquals(UserRole.SUPER_ADMIN, UserRole.detectFromEmail("admin@university.edu"))
        assertEquals(UserRole.MANAGER, UserRole.detectFromEmail("manager@university.edu"))
        assertEquals(UserRole.COUNSELLOR, UserRole.detectFromEmail("counsellor@university.edu"))
    }

    @Test
    fun unrecognizedDeviceTriggersOtpAndTrustsAfterVerification() = runTest {
        val store = InMemorySessionStore(initialDeviceId = "dev-new-01")
        val repo = DefaultCrmRepository(sessionStore = store)

        val firstLogin = repo.login("counsellor@university.edu", "Counsellor@123")
        assertTrue("Expected OtpRequired on new device", firstLogin is LoginOutcome.OtpRequired)

        val challenge = firstLogin as LoginOutcome.OtpRequired
        assertEquals(UserRole.COUNSELLOR, challenge.detectedRole)

        val badOtp = repo.verifyOtp(challenge.challengeId, "999999", trustDevice = true)
        assertTrue(badOtp is LoginOutcome.Error)

        val verified = repo.verifyOtp(challenge.challengeId, "123456", trustDevice = true)
        assertTrue("Expected Authenticated after valid OTP", verified is LoginOutcome.Authenticated)
        assertTrue(store.isDeviceTrusted("dev-new-01"))

        repo.logout()
        val secondLogin = repo.login("counsellor@university.edu", "Counsellor@123")
        assertTrue("Trusted device should skip OTP", secondLogin is LoginOutcome.Authenticated)
    }

    @Test
    fun ruleS1LowerRoleDtosContainNoRawPhoneOrEmailFields() {
        val managerFields = LeadDto.LeadForManager::class.java.declaredFields.map { it.name.lowercase() }
        val counsellorFields = LeadDto.LeadForCounsellor::class.java.declaredFields.map { it.name.lowercase() }
        val adminFields = LeadDto.LeadForSuperAdmin::class.java.declaredFields.map { it.name.lowercase() }

        assertTrue(adminFields.contains("phone"))
        assertTrue(adminFields.contains("email"))

        assertFalse("Manager DTO must not contain phone", managerFields.any { it.contains("phone") })
        assertFalse("Manager DTO must not contain email", managerFields.any { it.contains("email") })

        assertFalse("Counsellor DTO must not contain phone", counsellorFields.any { it.contains("phone") })
        assertFalse("Counsellor DTO must not contain email", counsellorFields.any { it.contains("email") })
    }

    @Test
    fun pipelineTransitionsRespectReopenableAndTerminalStates() {
        assertTrue(
            PipelineHierarchy.isTransitionAllowed(
                from = PipelineStage.LOST_NOT_INTERESTED,
                fromSub = null,
                to = PipelineStage.INTERESTED,
            ),
        )
        assertTrue(
            PipelineHierarchy.isTransitionAllowed(
                from = PipelineStage.NOT_ELIGIBLE,
                fromSub = null,
                to = PipelineStage.CALL_BACK_BUSY,
            ),
        )
        assertFalse(
            "Enrolled is terminal",
            PipelineHierarchy.isTransitionAllowed(
                from = PipelineStage.ENROLLED_ADMITTED,
                fromSub = null,
                to = PipelineStage.INTERESTED,
            ),
        )
        assertFalse(
            "Not Reachable sub-status is terminal",
            PipelineHierarchy.isTransitionAllowed(
                from = PipelineStage.NOT_CONTACTED,
                fromSub = PipelineSubStatus.NOT_REACHABLE,
                to = PipelineStage.INTERESTED,
            ),
        )
        assertFalse(
            "Cannot transition from Contacted back to Fresh",
            PipelineHierarchy.isTransitionAllowed(
                from = PipelineStage.INTERESTED,
                fromSub = null,
                to = PipelineStage.ASSIGNED_FRESH,
            ),
        )
    }

    @Test
    fun attemptPolicyMathEnforcesThreeDailyThirtyMaxTenDayWindow() {
        // Day-0 exhaustion is strictly forbidden even with 30+ attempts
        assertFalse(AttemptPolicy.isExhausted(totalAttempts = 35, daysElapsed = 0))

        // 30 attempts in fewer than 10 days is not exhausted yet
        assertFalse(AttemptPolicy.isExhausted(totalAttempts = 30, daysElapsed = 9))

        // 29 attempts after 10 days is not exhausted yet
        assertFalse(AttemptPolicy.isExhausted(totalAttempts = 29, daysElapsed = 10))

        // 30 attempts over 10+ days IS exhausted
        assertTrue(AttemptPolicy.isExhausted(totalAttempts = 30, daysElapsed = 10))

        val eval = AttemptPolicy.evaluateEligibility(
            leadId = "lead-1",
            stage = PipelineStage.NOT_CONTACTED,
            subStatus = PipelineSubStatus.RINGING,
            dailyAttempts = 2,
            totalAttempts = 6,
            daysElapsed = 3,
        )
        assertTrue(eval.eligible)
        assertFalse(eval.isExhausted)
        assertEquals(3, eval.dailyTarget)
        assertEquals(30, eval.maxTotal)
        assertEquals(10, eval.windowDays)
    }
}
