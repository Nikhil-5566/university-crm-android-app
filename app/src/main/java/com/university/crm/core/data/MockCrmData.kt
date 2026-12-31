package com.university.crm.core.data

import com.university.crm.core.model.AccreditationBadge
import com.university.crm.core.model.AnalyticsOverview
import com.university.crm.core.model.ApplicationStatus
import com.university.crm.core.model.AssignmentLedgerEntry
import com.university.crm.core.model.AttendanceShift
import com.university.crm.core.model.AttendanceState
import com.university.crm.core.model.AuditLogEntry
import com.university.crm.core.model.AutoAssignMonitorSnapshot
import com.university.crm.core.model.AutoAssignRules
import com.university.crm.core.model.BenchmarkTarget
import com.university.crm.core.model.BenchmarkTargetType
import com.university.crm.core.model.BulkImportJob
import com.university.crm.core.model.CallRecord
import com.university.crm.core.model.CallStatus
import com.university.crm.core.model.CallSubStatus
import com.university.crm.core.model.CircuitBreakerState
import com.university.crm.core.model.CompletionVerification
import com.university.crm.core.model.CounsellorMonitorRow
import com.university.crm.core.model.Course
import com.university.crm.core.model.CourseBrochure
import com.university.crm.core.model.DlqEvent
import com.university.crm.core.model.DocumentStatus
import com.university.crm.core.model.DocumentType
import com.university.crm.core.model.EmailDirection
import com.university.crm.core.model.EmailMessage
import com.university.crm.core.model.EmailTemplate
import com.university.crm.core.model.EmailThread
import com.university.crm.core.model.EmiLoanPolicy
import com.university.crm.core.model.EmiPolicyType
import com.university.crm.core.model.EscalatedLead
import com.university.crm.core.model.ExportFormat
import com.university.crm.core.model.ExportJob
import com.university.crm.core.model.FeatureEntitlement
import com.university.crm.core.model.FeePaymentRecord
import com.university.crm.core.model.FeeStructure
import com.university.crm.core.model.FollowUpItem
import com.university.crm.core.model.FollowUpStatus
import com.university.crm.core.model.FunnelStage
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.LeadTimelineEvent
import com.university.crm.core.model.LoanPartnerRule
import com.university.crm.core.model.NotificationItem
import com.university.crm.core.model.NotificationType
import com.university.crm.core.model.OfficeLocation
import com.university.crm.core.model.OrganizationDetail
import com.university.crm.core.model.OrganizationSummary
import com.university.crm.core.model.PipelineStage
import com.university.crm.core.model.PipelineSubStatus
import com.university.crm.core.model.ReferralRequest
import com.university.crm.core.model.SampleCertificate
import com.university.crm.core.model.SavedFeePitch
import com.university.crm.core.model.SettingEntry
import com.university.crm.core.model.StatusDistributionItem
import com.university.crm.core.model.StudentApplication
import com.university.crm.core.model.StudentDocument
import com.university.crm.core.model.TeamDistributionRow
import com.university.crm.core.model.TeamInfo
import com.university.crm.core.model.TelephonyConfig
import com.university.crm.core.model.TimeSeriesPoint
import com.university.crm.core.model.University
import com.university.crm.core.model.UniversityPushConfig
import com.university.crm.core.model.UserProfile
import com.university.crm.core.model.UserRole
import com.university.crm.core.model.VideoSessionItem
import com.university.crm.core.model.VideoSessionStatus
import com.university.crm.core.model.WalkInItem
import com.university.crm.core.model.WalkInPurpose
import com.university.crm.core.model.WalkInStatus
import com.university.crm.core.model.WebhookIntegration
import com.university.crm.core.model.WebhookProvider

internal object MockCrmData {
    val defaultOrg = OrganizationSummary(
        id = "org-001",
        name = "Global Admissions Hub",
        code = "GAH-IN",
        isPlatformOwner = true,
        isActive = true,
        referralCode = "REF-GAH00100",
        orgType = "in_house",
    )

    val demoUsers = listOf(
        UserProfile(
            id = "usr-admin-1",
            email = "admin@university.edu",
            firstName = "Vikram",
            lastName = "Malhotra",
            role = UserRole.SUPER_ADMIN,
            organizationId = defaultOrg.id,
            organizationName = defaultOrg.name,
            agentPhone = "+919800011100",
            agentExtension = "101",
            isPlatformOwner = true,
            lastLoginAt = "Today, 09:15 IST",
        ),
        UserProfile(
            id = "usr-mgr-1",
            email = "manager@university.edu",
            firstName = "Ananya",
            lastName = "Deshmukh",
            role = UserRole.MANAGER,
            organizationId = defaultOrg.id,
            organizationName = defaultOrg.name,
            teamId = "team-north",
            teamName = "North MBA Squad",
            agentPhone = "+919800011200",
            agentExtension = "204",
            lastLoginAt = "Today, 09:30 IST",
        ),
        UserProfile(
            id = "usr-coun-1",
            email = "counsellor@university.edu",
            firstName = "Rohan",
            lastName = "Kulkarni",
            role = UserRole.COUNSELLOR,
            organizationId = defaultOrg.id,
            organizationName = defaultOrg.name,
            teamId = "team-north",
            teamName = "North MBA Squad",
            agentPhone = "+919800011300",
            agentExtension = "312",
            autoAssignDailyCap = 25,
            lastLoginAt = "Today, 09:45 IST",
        ),
        UserProfile(
            id = "usr-coun-2",
            email = "priya.nair@university.edu",
            firstName = "Priya",
            lastName = "Nair",
            role = UserRole.COUNSELLOR,
            organizationId = defaultOrg.id,
            organizationName = defaultOrg.name,
            teamId = "team-north",
            teamName = "North MBA Squad",
            agentExtension = "315",
            autoAssignDailyCap = 25,
        ),
        UserProfile(
            id = "usr-coun-3",
            email = "arjun.mehta@university.edu",
            firstName = "Arjun",
            lastName = "Mehta",
            role = UserRole.COUNSELLOR,
            organizationId = defaultOrg.id,
            organizationName = defaultOrg.name,
            teamId = "team-tech",
            teamName = "Tech & UG Pod",
            agentExtension = "402",
            autoAssignDailyCap = 20,
        ),
    )

    val masterLeads: List<LeadDto.LeadForSuperAdmin> = listOf(
        LeadDto.LeadForSuperAdmin(
            id = "lead-101",
            leadNumber = "LD-2025-100101",
            studentName = "Aarav Sharma",
            phone = "+91 98201 44512",
            email = "aarav.sharma@gmail.com",
            courseName = "Online MBA",
            universityName = "Amity University Online",
            sessionName = "July 2025",
            sourceName = "Meta Lead Ads",
            campaignName = "MBA_July25_WorkingPros",
            city = "Pune",
            state = "Maharashtra",
            status = PipelineStage.INTERESTED,
            subStatus = PipelineSubStatus.PROSPECT,
            callSubStatus = CallSubStatus.CONNECTED,
            category = LeadCategory.SUPER_HOT,
            dailyAttempts = 2,
            totalAttempts = 6,
            attemptedCalls = 6,
            connectedCalls = 4,
            nextFollowUpAt = "Today, 15:30 IST",
            lastContactedAt = "Today, 11:10 IST",
            assignedCounsellorName = "Rohan Kulkarni",
            assignedCounsellorId = "usr-coun-1",
            assignedTeamName = "North MBA Squad",
            assignedTeamId = "team-north",
            latestRemark = "Asked for 12-month no-cost EMI sheet before paying registration fee.",
            createdAt = "2 days ago",
        ),
        LeadDto.LeadForSuperAdmin(
            id = "lead-102",
            leadNumber = "LD-2025-100102",
            studentName = "Sneha Iyer",
            phone = "+91 97400 88219",
            email = "sneha.iyer@outlook.com",
            courseName = "MBA in Finance",
            universityName = "NMIMS Online",
            sessionName = "July 2025",
            sourceName = "Shiksha",
            city = "Bengaluru",
            state = "Karnataka",
            status = PipelineStage.VC_BOOKED,
            subStatus = PipelineSubStatus.FOLLOW_UP,
            callSubStatus = CallSubStatus.CONNECTED,
            category = LeadCategory.HOT,
            dailyAttempts = 1,
            totalAttempts = 4,
            attemptedCalls = 4,
            connectedCalls = 3,
            nextFollowUpAt = "Today, 16:45 IST",
            lastContactedAt = "Yesterday, 17:20 IST",
            assignedCounsellorName = "Rohan Kulkarni",
            assignedCounsellorId = "usr-coun-1",
            assignedTeamName = "North MBA Squad",
            assignedTeamId = "team-north",
            latestRemark = "Google Meet booked with parent to review UGC-DEB accreditation.",
            createdAt = "3 days ago",
        ),
        LeadDto.LeadForSuperAdmin(
            id = "lead-103",
            leadNumber = "LD-2025-100103",
            studentName = "Kabir Verma",
            phone = "+91 98112 33094",
            email = "kabir.verma@yahoo.com",
            courseName = "Online MCA",
            universityName = "Manipal University Jaipur",
            sessionName = "July 2025",
            sourceName = "IndiaMART",
            city = "Noida",
            state = "Uttar Pradesh",
            status = PipelineStage.ASSIGNED_FRESH,
            category = LeadCategory.WARM,
            isNewTag = true,
            dailyAttempts = 0,
            totalAttempts = 0,
            assignedCounsellorName = "Rohan Kulkarni",
            assignedCounsellorId = "usr-coun-1",
            assignedTeamName = "North MBA Squad",
            assignedTeamId = "team-north",
            latestRemark = "Freshly auto-assigned via Equal Team Round-Robin.",
            createdAt = "18 mins ago",
        ),
        LeadDto.LeadForSuperAdmin(
            id = "lead-104",
            leadNumber = "LD-2025-100104",
            studentName = "Meera Patel",
            phone = "+91 99044 71203",
            email = "meera.patel@gmail.com",
            courseName = "Online BBA",
            universityName = "Lovely Professional University",
            sessionName = "July 2025",
            sourceName = "Google Ads",
            city = "Ahmedabad",
            state = "Gujarat",
            status = PipelineStage.FEE_PAID,
            category = LeadCategory.SUPER_HOT,
            dailyAttempts = 1,
            totalAttempts = 9,
            attemptedCalls = 9,
            connectedCalls = 6,
            feePaidAmountInr = 28500L,
            assignedCounsellorName = "Priya Nair",
            assignedCounsellorId = "usr-coun-2",
            assignedTeamName = "North MBA Squad",
            assignedTeamId = "team-north",
            latestRemark = "Registration screenshot uploaded; pending offer letter generation.",
            createdAt = "5 days ago",
        ),
        LeadDto.LeadForSuperAdmin(
            id = "lead-105",
            leadNumber = "LD-2025-100105",
            studentName = "Devansh Joshi",
            phone = "+91 98930 55411",
            email = "devansh.j@gmail.com",
            courseName = "Online B.Com",
            universityName = "UPES Online",
            sessionName = "July 2025",
            sourceName = "Meta Lead Ads",
            city = "Indore",
            state = "Madhya Pradesh",
            status = PipelineStage.NOT_CONTACTED,
            subStatus = PipelineSubStatus.RINGING,
            category = LeadCategory.COLD,
            dailyAttempts = 3,
            totalAttempts = 12,
            attemptedCalls = 12,
            connectedCalls = 0,
            assignedCounsellorName = "Rohan Kulkarni",
            assignedCounsellorId = "usr-coun-1",
            assignedTeamName = "North MBA Squad",
            assignedTeamId = "team-north",
            latestRemark = "Ringing full duration on all 3 attempts today.",
            createdAt = "4 days ago",
        ),
        LeadDto.LeadForSuperAdmin(
            id = "lead-106",
            leadNumber = "LD-2025-100106",
            studentName = "Ritika Bansal",
            phone = "+91 98765 20194",
            email = "ritika.b@gmail.com",
            courseName = "MBA Data Science",
            universityName = "Sharda University Online",
            sessionName = "July 2025",
            sourceName = "Shiksha",
            city = "Chandigarh",
            state = "Punjab",
            status = PipelineStage.ENROLLED_ADMITTED,
            category = LeadCategory.SUPER_HOT,
            dailyAttempts = 0,
            totalAttempts = 11,
            attemptedCalls = 11,
            connectedCalls = 7,
            feePaidAmountInr = 65000L,
            assignedCounsellorName = "Rohan Kulkarni",
            assignedCounsellorId = "usr-coun-1",
            assignedTeamName = "North MBA Squad",
            assignedTeamId = "team-north",
            latestRemark = "Admission confirmed! Enrollment ID generated in university ERP.",
            createdAt = "12 days ago",
        ),
        LeadDto.LeadForSuperAdmin(
            id = "lead-107",
            leadNumber = "LD-2025-100107",
            studentName = "Siddharth Rao",
            phone = "+91 90001 66742",
            email = "siddharth.rao@gmail.com",
            courseName = "Online MBA",
            universityName = "D.Y. Patil Pune Online",
            sessionName = "July 2025",
            sourceName = "Generic / n8n Webhook",
            city = "Hyderabad",
            state = "Telangana",
            status = PipelineStage.CALL_BACK_BUSY,
            category = LeadCategory.WARM,
            isEscalated = true,
            escalationReason = "Follow-up overdue by 45 minutes",
            dailyAttempts = 2,
            totalAttempts = 7,
            attemptedCalls = 7,
            connectedCalls = 3,
            nextFollowUpAt = "Overdue (10:15 IST)",
            assignedCounsellorName = "Arjun Mehta",
            assignedCounsellorId = "usr-coun-3",
            assignedTeamName = "Tech & UG Pod",
            assignedTeamId = "team-tech",
            latestRemark = "In office standup; requested callback post lunch.",
            createdAt = "6 days ago",
        ),
        LeadDto.LeadForSuperAdmin(
            id = "lead-108",
            leadNumber = "LD-2025-100108",
            studentName = "Neha Kapoor",
            phone = "+91 98109 77320",
            email = "neha.kapoor@gmail.com",
            courseName = "Online M.Com",
            universityName = "GLA University Online",
            sessionName = "July 2025",
            sourceName = "Meta Lead Ads",
            city = "Jaipur",
            state = "Rajasthan",
            status = PipelineStage.LOST_NOT_INTERESTED,
            category = LeadCategory.COLD,
            isDeferred = true,
            dailyAttempts = 0,
            totalAttempts = 5,
            attemptedCalls = 5,
            connectedCalls = 2,
            assignedCounsellorName = "Priya Nair",
            assignedCounsellorId = "usr-coun-2",
            assignedTeamName = "North MBA Squad",
            assignedTeamId = "team-north",
            latestRemark = "Opted to defer studies to January session. Reopenable.",
            createdAt = "9 days ago",
        ),
    )

    val calls: List<CallRecord> = listOf(
        CallRecord(
            id = "call-1",
            leadId = "lead-101",
            leadNumber = "LD-2025-100101",
            studentName = "Aarav Sharma",
            courseName = "Online MBA",
            counsellorName = "Rohan Kulkarni",
            status = CallStatus.COMPLETED,
            durationSeconds = 342,
            talkTimeSeconds = 318,
            disposition = "Connected - Interested",
            remarks = "Discussed fee breakup and Propelld 12-month EMI.",
            hasRecording = true,
            recordingExpiresAt = "In 28 days",
            recordingDaysRemaining = 28,
            startedAt = "Today, 11:10 IST",
        ),
        CallRecord(
            id = "call-2",
            leadId = "lead-105",
            leadNumber = "LD-2025-100105",
            studentName = "Devansh Joshi",
            courseName = "Online B.Com",
            counsellorName = "Rohan Kulkarni",
            status = CallStatus.NO_ANSWER,
            durationSeconds = 42,
            talkTimeSeconds = 0,
            disposition = "No Answer",
            remarks = "Ringing full duration — attempt 3/3 for today.",
            hasRecording = false,
            startedAt = "Today, 10:48 IST",
        ),
        CallRecord(
            id = "call-3",
            leadId = "lead-102",
            leadNumber = "LD-2025-100102",
            studentName = "Sneha Iyer",
            courseName = "MBA in Finance",
            counsellorName = "Rohan Kulkarni",
            status = CallStatus.COMPLETED,
            durationSeconds = 495,
            talkTimeSeconds = 460,
            disposition = "Call Back Requested",
            remarks = "Video counselling confirmed with parent for 16:45 IST.",
            hasRecording = true,
            recordingExpiresAt = "In 29 days",
            recordingDaysRemaining = 29,
            startedAt = "Yesterday, 17:20 IST",
        ),
        CallRecord(
            id = "call-4",
            leadId = "lead-104",
            leadNumber = "LD-2025-100104",
            studentName = "Meera Patel",
            courseName = "Online BBA",
            counsellorName = "Priya Nair",
            status = CallStatus.COMPLETED,
            durationSeconds = 280,
            talkTimeSeconds = 250,
            disposition = "Connected - Interested",
            remarks = "Fee payment link confirmed.",
            hasRecording = true,
            recordingExpiresAt = "In 25 days",
            recordingDaysRemaining = 25,
            startedAt = "Yesterday, 14:15 IST",
        ),
    )

    val notifications: List<NotificationItem> = listOf(
        NotificationItem(
            id = "notif-1",
            type = NotificationType.HOT_LEAD_REMINDER,
            title = "Super Hot Follow-Up in 15 min",
            body = "Aarav Sharma (Online MBA) is scheduled for 15:30 IST.",
            leadNumber = "LD-2025-100101",
            studentName = "Aarav Sharma",
            isRead = false,
            createdAt = "5 min ago",
        ),
        NotificationItem(
            id = "notif-2",
            type = NotificationType.LEAD_ASSIGNED,
            title = "Fresh Lead Auto-Assigned",
            body = "Kabir Verma (Online MCA) assigned via Equal Team Round-Robin.",
            leadNumber = "LD-2025-100103",
            studentName = "Kabir Verma",
            isRead = false,
            createdAt = "18 min ago",
        ),
        NotificationItem(
            id = "notif-3",
            type = NotificationType.FOLLOWUP_OVERDUE,
            title = "Overdue Follow-Up Escalation",
            body = "Siddharth Rao (LD-2025-100107) crossed the 30-minute SLA cutoff.",
            leadNumber = "LD-2025-100107",
            studentName = "Siddharth Rao",
            isRead = false,
            createdAt = "45 min ago",
        ),
        NotificationItem(
            id = "notif-4",
            type = NotificationType.MEETING_REMINDER,
            title = "Google Meet Starting Soon",
            body = "Video counselling with Sneha Iyer at 16:45 IST.",
            leadNumber = "LD-2025-100102",
            studentName = "Sneha Iyer",
            isRead = true,
            createdAt = "2 hours ago",
        ),
    )

    val followUps: List<FollowUpItem> = listOf(
        FollowUpItem(
            id = "fu-1",
            leadId = "lead-101",
            leadNumber = "LD-2025-100101",
            studentName = "Aarav Sharma",
            courseName = "Online MBA",
            counsellorName = "Rohan Kulkarni",
            scheduledAt = "2025-05-12T15:30:00+05:30",
            istTimeLabel = "Today, 15:30 IST",
            status = FollowUpStatus.SCHEDULED,
            notes = "Share 12-month no-cost EMI calculation and brochure PDF.",
            category = LeadCategory.SUPER_HOT,
        ),
        FollowUpItem(
            id = "fu-2",
            leadId = "lead-102",
            leadNumber = "LD-2025-100102",
            studentName = "Sneha Iyer",
            courseName = "MBA in Finance",
            counsellorName = "Rohan Kulkarni",
            scheduledAt = "2025-05-12T16:45:00+05:30",
            istTimeLabel = "Today, 16:45 IST",
            status = FollowUpStatus.SCHEDULED,
            notes = "Parent joining video meet to confirm UGC-DEB status.",
            category = LeadCategory.HOT,
        ),
        FollowUpItem(
            id = "fu-3",
            leadId = "lead-107",
            leadNumber = "LD-2025-100107",
            studentName = "Siddharth Rao",
            courseName = "Online MBA",
            counsellorName = "Arjun Mehta",
            scheduledAt = "2025-05-12T10:15:00+05:30",
            istTimeLabel = "Today, 10:15 IST",
            status = FollowUpStatus.OVERDUE,
            notes = "Callback promised after morning office standup.",
            category = LeadCategory.WARM,
            isOverdue = true,
        ),
        FollowUpItem(
            id = "fu-4",
            leadId = "lead-104",
            leadNumber = "LD-2025-100104",
            studentName = "Meera Patel",
            courseName = "Online BBA",
            counsellorName = "Priya Nair",
            scheduledAt = "2025-05-13T11:00:00+05:30",
            istTimeLabel = "Tomorrow, 11:00 IST",
            status = FollowUpStatus.SCHEDULED,
            notes = "Confirm document verification status.",
            category = LeadCategory.SUPER_HOT,
        ),
    )

    val walkIns: List<WalkInItem> = listOf(
        WalkInItem(
            id = "wi-1",
            leadId = "lead-101",
            leadNumber = "LD-2025-100101",
            studentName = "Aarav Sharma",
            tokenNumber = "WI-20250512-0001",
            purpose = WalkInPurpose.IN_PERSON_COUNSELLING,
            status = WalkInStatus.WAITING,
            counsellorName = "Rohan Kulkarni",
            checkInTime = "11:20 IST",
        ),
        WalkInItem(
            id = "wi-2",
            leadId = "lead-104",
            leadNumber = "LD-2025-100104",
            studentName = "Meera Patel",
            tokenNumber = "WI-20250512-0002",
            purpose = WalkInPurpose.DOCUMENT_SUBMISSION,
            status = WalkInStatus.IN_SESSION,
            counsellorName = "Priya Nair",
            checkInTime = "11:45 IST",
            remarks = "Submitting original 12th marksheet copy.",
        ),
        WalkInItem(
            id = "wi-3",
            leadId = "lead-106",
            leadNumber = "LD-2025-100106",
            studentName = "Ritika Bansal",
            tokenNumber = "WI-20250511-0007",
            purpose = WalkInPurpose.SPOT_ADMISSION,
            status = WalkInStatus.COMPLETED,
            counsellorName = "Rohan Kulkarni",
            checkInTime = "Yesterday, 16:00 IST",
            remarks = "Enrollment completed on campus desk.",
        ),
    )

    val videoSessions: List<VideoSessionItem> = listOf(
        VideoSessionItem(
            id = "vs-1",
            leadId = "lead-102",
            leadNumber = "LD-2025-100102",
            studentName = "Sneha Iyer",
            counsellorName = "Rohan Kulkarni",
            meetingLink = "https://meet.google.com/abc-defg-hij",
            scheduledStartTime = "Today, 16:45 IST",
            scheduledEndTime = "Today, 17:15 IST",
            status = VideoSessionStatus.SCHEDULED,
            verification = CompletionVerification.UNVERIFIED,
            notes = "Fee structure & NMIMS Finance specialization walkthrough.",
        ),
        VideoSessionItem(
            id = "vs-2",
            leadId = "lead-101",
            leadNumber = "LD-2025-100101",
            studentName = "Aarav Sharma",
            counsellorName = "Rohan Kulkarni",
            meetingLink = "https://meet.google.com/kmn-pqrs-tuv",
            scheduledStartTime = "Yesterday, 15:00 IST",
            scheduledEndTime = "Yesterday, 15:30 IST",
            durationSeconds = 1620,
            status = VideoSessionStatus.COMPLETED,
            verification = CompletionVerification.COUNSELLOR_CONFIRMED,
            notes = "Walked through LMS portal demo.",
        ),
    )

    val emailThreads: List<EmailThread> = listOf(
        EmailThread(
            id = "em-th-1",
            leadId = "lead-101",
            leadNumber = "LD-2025-100101",
            studentName = "Aarav Sharma",
            subject = "Amity Online MBA — Brochure & 12-Month EMI Sheet",
            preview = "Hi Rohan, can you confirm whether the exam fee is included in the EMI?",
            unreadCount = 1,
            lastMessageAt = "22 min ago",
            messages = listOf(
                EmailMessage(
                    id = "msg-1",
                    threadId = "em-th-1",
                    direction = EmailDirection.OUTBOUND,
                    senderName = "Rohan Kulkarni",
                    subject = "Amity Online MBA — Brochure & 12-Month EMI Sheet",
                    body = "Hi Aarav, please find attached the Amity Online MBA brochure for July 2025 and the 12-month no-cost EMI plan summary.",
                    sentAt = "Yesterday, 18:10 IST",
                ),
                EmailMessage(
                    id = "msg-2",
                    threadId = "em-th-1",
                    direction = EmailDirection.INBOUND,
                    senderName = "Aarav Sharma",
                    subject = "Re: Amity Online MBA — Brochure & 12-Month EMI Sheet",
                    body = "Hi Rohan, can you confirm whether the exam fee is included in the EMI?",
                    sentAt = "Today, 12:15 IST",
                ),
            ),
        ),
        EmailThread(
            id = "em-th-2",
            leadId = "lead-102",
            leadNumber = "LD-2025-100102",
            studentName = "Sneha Iyer",
            subject = "Google Meet Confirmation — NMIMS Online MBA",
            preview = "Thanks! Looking forward to joining with my father at 4:45 PM.",
            unreadCount = 0,
            lastMessageAt = "2 hours ago",
            messages = listOf(
                EmailMessage(
                    id = "msg-3",
                    threadId = "em-th-2",
                    direction = EmailDirection.INBOUND,
                    senderName = "Sneha Iyer",
                    subject = "Re: Google Meet Confirmation — NMIMS Online MBA",
                    body = "Thanks! Looking forward to joining with my father at 4:45 PM.",
                    sentAt = "Today, 10:30 IST",
                ),
            ),
        ),
    )

    val emailTemplates: List<EmailTemplate> = listOf(
        EmailTemplate(
            id = "tpl-1",
            name = "Brochure & Fee Pitch",
            subject = "Your Program Brochure & Fee Summary",
            body = "Hi, thanks for speaking with me today! I have shared the detailed brochure and flexible EMI options for your chosen specialization.",
            category = "Follow-Up",
        ),
        EmailTemplate(
            id = "tpl-2",
            name = "No-Answer Nudge",
            subject = "We tried reaching you regarding your Admission",
            body = "Hi, I tried calling you earlier regarding your university program inquiry. Please reply with a convenient time slot for a quick 5-minute call.",
            category = "Outreach",
        ),
        EmailTemplate(
            id = "tpl-3",
            name = "Document Checklist",
            subject = "Next Step: Documents Required for Offer Letter",
            body = "Please share clear scans of your 10th, 12th marksheets, graduation transcript, Aadhaar/PAN, and passport photograph.",
            category = "Application",
        ),
    )

    val bulkImports: List<BulkImportJob> = listOf(
        BulkImportJob(
            id = "imp-1",
            fileName = "Meta_MBA_July25_BatchA.xlsx",
            status = "completed",
            totalRows = 420,
            successCount = 388,
            duplicateCount = 24,
            errorCount = 8,
            createdAt = "Today, 08:30 IST",
            completedAt = "Today, 08:32 IST",
        ),
        BulkImportJob(
            id = "imp-2",
            fileName = "Shiksha_BCA_Leads_May.csv",
            status = "completed",
            totalRows = 185,
            successCount = 171,
            duplicateCount = 11,
            errorCount = 3,
            createdAt = "Yesterday, 19:05 IST",
            completedAt = "Yesterday, 19:06 IST",
        ),
    )

    val assignmentLedger: List<AssignmentLedgerEntry> = listOf(
        AssignmentLedgerEntry(
            id = "led-1",
            leadNumber = "LD-2025-100103",
            studentName = "Kabir Verma",
            fromCounsellorName = null,
            toCounsellorName = "Rohan Kulkarni",
            teamName = "North MBA Squad",
            assignedByName = "Auto-Assign Engine",
            reason = "Equal Team Round-Robin",
            createdAt = "Today, 12:18 IST",
        ),
        AssignmentLedgerEntry(
            id = "led-2",
            leadNumber = "LD-2025-100107",
            studentName = "Siddharth Rao",
            fromCounsellorName = "Priya Nair",
            toCounsellorName = "Arjun Mehta",
            teamName = "Tech & UG Pod",
            assignedByName = "Vikram Malhotra",
            reason = "Manual Rebalance",
            createdAt = "Yesterday, 16:40 IST",
        ),
    )

    val autoAssignMonitor = AutoAssignMonitorSnapshot(
        rules = AutoAssignRules(
            strategy = "equal_team_round_robin",
            enabled = true,
            respectWorkingHours = true,
            respectAttendance = false,
            applyToReassignment = true,
            dailyCapPerCounsellor = 25,
            version = 3,
        ),
        unassignedLeadsCount = 4,
        nextTeamName = "North MBA Squad",
        nextCounsellorName = "Priya Nair",
        teams = listOf(
            TeamDistributionRow(
                teamId = "team-north",
                teamName = "North MBA Squad",
                managerName = "Ananya Deshmukh",
                activeCounsellors = 6,
                onlineCounsellors = 5,
                unassignedCount = 2,
                assignedTodayCount = 34,
                autoAssignEnabled = true,
                isNextInQueue = true,
            ),
            TeamDistributionRow(
                teamId = "team-tech",
                teamName = "Tech & UG Pod",
                managerName = "Saurabh Jain",
                activeCounsellors = 5,
                onlineCounsellors = 4,
                unassignedCount = 2,
                assignedTodayCount = 29,
                autoAssignEnabled = true,
                isNextInQueue = false,
            ),
        ),
    )

    val escalations: List<EscalatedLead> = listOf(
        EscalatedLead(
            id = "lead-107",
            leadNumber = "LD-2025-100107",
            studentName = "Siddharth Rao",
            courseName = "Online MBA",
            assignedCounsellorName = "Arjun Mehta",
            teamName = "Tech & UG Pod",
            escalationReason = "Overdue follow-up > 30 mins SLA",
            totalAttempts = 7,
            reassignmentCount = 1,
            escalatedAt = "Today, 10:45 IST",
        ),
        EscalatedLead(
            id = "lead-105",
            leadNumber = "LD-2025-100105",
            studentName = "Devansh Joshi",
            courseName = "Online B.Com",
            assignedCounsellorName = "Rohan Kulkarni",
            teamName = "North MBA Squad",
            escalationReason = "High NR count (12/30 attempts, 0 connected)",
            totalAttempts = 12,
            reassignmentCount = 0,
            escalatedAt = "Today, 11:02 IST",
        ),
    )

    private val defaultPartners = listOf(
        LoanPartnerRule("Propelld", roiPercent = 0.0, zeroCostMaxTenureMonths = 12, availableTenures = listOf(6, 9, 12, 18, 24), processingFeePercent = 1.5, stampDutyInr = 250),
        LoanPartnerRule("Fibe (EarlySalary)", roiPercent = 8.5, zeroCostMaxTenureMonths = 9, availableTenures = listOf(6, 9, 12, 18), processingFeePercent = 1.0, stampDutyInr = 200),
        LoanPartnerRule("Eduvanz", roiPercent = 9.0, zeroCostMaxTenureMonths = 6, availableTenures = listOf(6, 12, 18, 24), processingFeePercent = 2.0, stampDutyInr = 300),
    )

    val universities: List<University> = listOf(
        University(
            id = "uni-amity",
            name = "Amity University Online",
            code = "AMITY",
            location = "Noida, UP",
            accreditations = listOf(
                AccreditationBadge("acc-1", "uni-amity", "UGC-DEB", "UGC"),
                AccreditationBadge("acc-2", "uni-amity", "NAAC A+", "NAAC A+"),
                AccreditationBadge("acc-3", "uni-amity", "AICTE", "AICTE"),
                AccreditationBadge("acc-4", "uni-amity", "WES", "WES"),
            ),
            sampleCertificate = SampleCertificate("cert-1", "uni-amity", "Amity_Online_MBA_Degree_Sample.pdf", 4.2, "application/pdf", "Apr 2025"),
            emiPolicy = EmiLoanPolicy("uni-amity", "Amity University Online", EmiPolicyType.STANDARD, "Up to 12m No-Cost EMI available on Full & Annual plans.", defaultPartners),
            courses = listOf(
                Course(
                    id = "crs-amity-mba",
                    universityId = "uni-amity",
                    universityName = "Amity University Online",
                    name = "Online MBA",
                    code = "AMITY-MBA",
                    specialization = "Marketing, Finance, HR, Business Analytics",
                    level = "PG",
                    durationYears = "2 Years",
                    eligibility = "Graduation in any discipline (40%+ aggregate)",
                    feeStructure = FeeStructure(5000, 12000, 44500, 4, 94000, 199000, 15000),
                    brochures = listOf(
                        CourseBrochure("br-1", "crs-amity-mba", "Amity_Online_MBA_2025_Brochure.pdf", 18.4, 500, "May 2025"),
                    ),
                ),
                Course(
                    id = "crs-amity-bca",
                    universityId = "uni-amity",
                    universityName = "Amity University Online",
                    name = "Online BCA",
                    code = "AMITY-BCA",
                    specialization = "Cloud & Security, Data Analytics",
                    level = "UG",
                    durationYears = "3 Years",
                    eligibility = "10+2 pass from recognized board",
                    feeStructure = FeeStructure(3000, 8000, 23000, 6, 48000, 150000, 10000),
                    brochures = listOf(
                        CourseBrochure("br-2", "crs-amity-bca", "Amity_Online_BCA_2025.pdf", 12.1, 500, "May 2025"),
                    ),
                ),
            ),
        ),
        University(
            id = "uni-nmims",
            name = "NMIMS Online",
            code = "NMIMS",
            location = "Mumbai, MH",
            accreditations = listOf(
                AccreditationBadge("acc-5", "uni-nmims", "UGC-DEB", "UGC"),
                AccreditationBadge("acc-6", "uni-nmims", "NAAC A+", "NAAC A+"),
            ),
            sampleCertificate = SampleCertificate("cert-2", "uni-nmims", "NMIMS_MBA_Sample_Certificate.pdf", 3.8, "application/pdf", "Apr 2025"),
            emiPolicy = EmiLoanPolicy("uni-nmims", "NMIMS Online", EmiPolicyType.STANDARD, "Flexible Propelld/Fibe loans with 6–24m tenure.", defaultPartners),
            courses = listOf(
                Course(
                    id = "crs-nmims-mba",
                    universityId = "uni-nmims",
                    universityName = "NMIMS Online",
                    name = "MBA in Finance",
                    code = "NMIMS-MBA-FIN",
                    specialization = "Financial Management & Strategy",
                    level = "PG",
                    durationYears = "2 Years",
                    eligibility = "Bachelor's degree with 50% (45% for SC/ST/OBC)",
                    feeStructure = FeeStructure(6000, 14000, 49500, 4, 106000, 210000, 12000),
                    brochures = listOf(CourseBrochure("br-3", "crs-nmims-mba", "NMIMS_Online_MBA_Guide.pdf", 22.7, 500, "May 2025")),
                ),
            ),
        ),
        University(
            id = "uni-muj",
            name = "Manipal University Jaipur",
            code = "MUJ",
            location = "Jaipur, RJ",
            accreditations = listOf(
                AccreditationBadge("acc-7", "uni-muj", "UGC-DEB", "UGC"),
                AccreditationBadge("acc-8", "uni-muj", "NAAC A+", "NAAC A+"),
                AccreditationBadge("acc-9", "uni-muj", "AICTE", "AICTE"),
            ),
            emiPolicy = EmiLoanPolicy("uni-muj", "Manipal University Jaipur", EmiPolicyType.MATRIX, "Program-group discount matrix applies on Full/Annual plans.", defaultPartners),
            courses = listOf(
                Course(
                    id = "crs-muj-mca",
                    universityId = "uni-muj",
                    universityName = "Manipal University Jaipur",
                    name = "Online MCA",
                    code = "MUJ-MCA",
                    specialization = "AI/ML, Full-Stack Development",
                    level = "PG",
                    durationYears = "2 Years",
                    eligibility = "BCA / B.Sc IT / Graduation with Maths",
                    feeStructure = FeeStructure(4500, 10000, 39500, 4, 82000, 158000, 10000),
                    brochures = listOf(CourseBrochure("br-4", "crs-muj-mca", "MUJ_Online_MCA_Brochure.pdf", 15.6, 500, "Apr 2025")),
                ),
            ),
        ),
        University(
            id = "uni-lpu",
            name = "Lovely Professional University",
            code = "LPU",
            location = "Phagwara, PB",
            accreditations = listOf(
                AccreditationBadge("acc-10", "uni-lpu", "UGC-DEB", "UGC"),
                AccreditationBadge("acc-11", "uni-lpu", "NAAC A++", "NAAC A++"),
            ),
            emiPolicy = EmiLoanPolicy("uni-lpu", "Lovely Professional University", EmiPolicyType.STANDARD, "Zero-cost EMI up to 9 months.", defaultPartners),
            courses = listOf(
                Course(
                    id = "crs-lpu-bba",
                    universityId = "uni-lpu",
                    universityName = "Lovely Professional University",
                    name = "Online BBA",
                    code = "LPU-BBA",
                    specialization = "General Management, Digital Marketing",
                    level = "UG",
                    durationYears = "3 Years",
                    eligibility = "10+2 in any stream",
                    feeStructure = FeeStructure(3000, 7500, 21000, 6, 44000, 132000, 8000),
                ),
            ),
        ),
        // Remaining universities represented for 19-university EMI policy catalog
        University("uni-kuk", "Kurukshetra University Online", "KUK", "Kurukshetra, HR", emiPolicy = EmiLoanPolicy("uni-kuk", "Kurukshetra University Online", EmiPolicyType.NO_LOAN, "Self-pay only; semester installment available.")),
        University("uni-smu", "Sikkim Manipal University", "SMU", "Gangtok, SK", emiPolicy = EmiLoanPolicy("uni-smu", "Sikkim Manipal University", EmiPolicyType.MATRIX, "Program-group matrix discount applies.", defaultPartners)),
        University("uni-upes", "UPES Online", "UPES", "Dehradun, UK", emiPolicy = EmiLoanPolicy("uni-upes", "UPES Online", EmiPolicyType.STANDARD, "Standard education loan tie-ups.", defaultPartners)),
        University("uni-sharda", "Sharda University Online", "SHARDA", "Greater Noida, UP", emiPolicy = EmiLoanPolicy("uni-sharda", "Sharda University Online", EmiPolicyType.STANDARD, "Standard 12m EMI.", defaultPartners)),
        University("uni-amrita", "Amrita Ahead Online", "AMRITA", "Coimbatore, TN", emiPolicy = EmiLoanPolicy("uni-amrita", "Amrita Ahead Online", EmiPolicyType.STANDARD, "Standard EMI.", defaultPartners)),
        University("uni-cuol", "Chandigarh University Online", "CUOL", "Mohali, PB", emiPolicy = EmiLoanPolicy("uni-cuol", "Chandigarh University Online", EmiPolicyType.STANDARD, "Standard EMI.", defaultPartners)),
        University("uni-dyp-pune", "D.Y. Patil Pune Online", "DYP-PN", "Pune, MH", emiPolicy = EmiLoanPolicy("uni-dyp-pune", "D.Y. Patil Pune Online", EmiPolicyType.STANDARD, "Standard EMI.", defaultPartners)),
        University("uni-dyp-mum", "D.Y. Patil Mumbai Online", "DYP-MU", "Navi Mumbai, MH", emiPolicy = EmiLoanPolicy("uni-dyp-mum", "D.Y. Patil Mumbai Online", EmiPolicyType.STANDARD, "Standard EMI.", defaultPartners)),
        University("uni-shoolini", "Shoolini University Online", "SHOOLINI", "Solan, HP", emiPolicy = EmiLoanPolicy("uni-shoolini", "Shoolini University Online", EmiPolicyType.STANDARD, "Standard EMI.", defaultPartners)),
        University("uni-uu", "Uttaranchal University Online", "UU", "Dehradun, UK", emiPolicy = EmiLoanPolicy("uni-uu", "Uttaranchal University Online", EmiPolicyType.STANDARD, "Standard EMI.", defaultPartners)),
        University("uni-gla", "GLA University Online", "GLA", "Mathura, UP", emiPolicy = EmiLoanPolicy("uni-gla", "GLA University Online", EmiPolicyType.STANDARD, "Standard EMI.", defaultPartners)),
        University("uni-vgu", "Vivekananda Global University", "VGU", "Jaipur, RJ", emiPolicy = EmiLoanPolicy("uni-vgu", "Vivekananda Global University", EmiPolicyType.STANDARD, "Standard EMI.", defaultPartners)),
        University("uni-galgotias", "Galgotias University Online", "GALG", "Greater Noida, UP", emiPolicy = EmiLoanPolicy("uni-galgotias", "Galgotias University Online", EmiPolicyType.STANDARD, "Standard EMI.", defaultPartners)),
        University("uni-andhra", "Andhra University Online", "AU", "Visakhapatnam, AP", emiPolicy = EmiLoanPolicy("uni-andhra", "Andhra University Online", EmiPolicyType.NO_LOAN, "No loan tie-up; direct payment.")),
        University("uni-parul", "Parul University Online", "PARUL", "Vadodara, GJ", emiPolicy = EmiLoanPolicy("uni-parul", "Parul University Online", EmiPolicyType.NO_LOAN, "No loan tie-up; semester payment.")),
    )

    val feePayments: List<FeePaymentRecord> = listOf(
        FeePaymentRecord("fp-1", "lead-104", "LD-2025-100104", "Meera Patel", "Online BBA", "LPU Online", 28500, "Confirmed", "RCPT-2025-8812", true, "https://pay.university.edu/fp-1", "Yesterday, 16:40 IST"),
        FeePaymentRecord("fp-2", "lead-106", "LD-2025-100106", "Ritika Bansal", "MBA Data Science", "Sharda Online", 65000, "Confirmed", "RCPT-2025-8749", true, "https://pay.university.edu/fp-2", "3 days ago"),
        FeePaymentRecord("fp-3", "lead-101", "LD-2025-100101", "Aarav Sharma", "Online MBA", "Amity Online", 5000, "Link Sent", null, false, "https://pay.university.edu/fp-3", "Today, 11:30 IST"),
    )

    val applications: List<StudentApplication> = listOf(
        StudentApplication(
            id = "app-1",
            applicationNumber = "APP-20250512-0014",
            leadId = "lead-104",
            studentName = "Meera Patel",
            universityName = "Lovely Professional University",
            programName = "Online BBA",
            intakeTerm = "July 2025",
            status = ApplicationStatus.VERIFIED,
            syncStatus = "synced",
            externalApplicationId = "LPU-EXT-99284",
            offerLetterUrl = null,
            feePaidAmountInr = 28500,
            counsellorName = "Priya Nair",
            updatedAt = "Today, 10:15 IST",
        ),
        StudentApplication(
            id = "app-2",
            applicationNumber = "APP-20250510-0008",
            leadId = "lead-106",
            studentName = "Ritika Bansal",
            universityName = "Sharda University Online",
            programName = "MBA Data Science",
            intakeTerm = "July 2025",
            status = ApplicationStatus.ENROLLED,
            syncStatus = "synced",
            externalApplicationId = "SHD-ERP-44102",
            offerLetterUrl = "https://cdn.university.edu/offers/APP-20250510-0008.pdf",
            offerIssuedAt = "5 days ago",
            offerAcceptedAt = "3 days ago",
            feePaidAmountInr = 65000,
            counsellorName = "Rohan Kulkarni",
            updatedAt = "2 days ago",
        ),
        StudentApplication(
            id = "app-3",
            applicationNumber = "APP-20250512-0019",
            leadId = "lead-101",
            studentName = "Aarav Sharma",
            universityName = "Amity University Online",
            programName = "Online MBA",
            intakeTerm = "July 2025",
            status = ApplicationStatus.DOCUMENTS_PENDING,
            syncStatus = "pending",
            counsellorName = "Rohan Kulkarni",
            updatedAt = "Today, 11:42 IST",
        ),
    )

    val documents: List<StudentDocument> = listOf(
        StudentDocument("doc-1", "app-1", "Meera Patel", DocumentType.TWELFTH_MARKSHEET, "Meera_12th_Marksheet.pdf", 1.8, "application/pdf", DocumentStatus.VERIFIED, verifiedByName = "Ananya Deshmukh", uploadedAt = "Yesterday"),
        StudentDocument("doc-2", "app-1", "Meera Patel", DocumentType.ID_PROOF, "Meera_Aadhaar_Masked.jpg", 0.9, "image/jpeg", DocumentStatus.PENDING, uploadedAt = "Today, 09:50 IST"),
        StudentDocument("doc-3", "app-3", "Aarav Sharma", DocumentType.UG_TRANSCRIPT, "Aarav_BCom_Transcript.pdf", 2.4, "application/pdf", DocumentStatus.PENDING, uploadedAt = "Today, 11:20 IST"),
        StudentDocument("doc-4", "app-2", "Ritika Bansal", DocumentType.OFFER_LETTER, "Sharda_Offer_Letter.pdf", 0.6, "application/pdf", DocumentStatus.VERIFIED, verifiedByName = "Vikram Malhotra", uploadedAt = "5 days ago"),
    )

    val officeLocation = OfficeLocation(
        id = "loc-hq",
        name = "Mumbai HQ — Andheri West",
        formattedAddress = "Tower B, 5th Floor, Infinity Park, Andheri West, Mumbai 400053",
        latitude = 19.1364,
        longitude = 72.8296,
        radiusMeters = 200,
    )

    val teamAttendance: List<AttendanceShift> = listOf(
        AttendanceShift("sh-1", "usr-coun-1", "Rohan Kulkarni", "Counsellor", "2025-05-12", AttendanceState.ON_SHIFT, "09:52 IST", distanceMeters = 45, isWithinGeofence = true, netWorkMinutes = 148, totalBreakMinutes = 15, heartbeatActive = true),
        AttendanceShift("sh-2", "usr-coun-2", "Priya Nair", "Counsellor", "2025-05-12", AttendanceState.ON_BREAK, "09:58 IST", distanceMeters = 62, isWithinGeofence = true, netWorkMinutes = 132, totalBreakMinutes = 12, heartbeatActive = true),
        AttendanceShift("sh-3", "usr-coun-3", "Arjun Mehta", "Counsellor", "2025-05-12", AttendanceState.ON_SHIFT, "10:14 IST", distanceMeters = 118, isWithinGeofence = true, netWorkMinutes = 126, totalBreakMinutes = 0, isLate = true, heartbeatActive = true),
    )

    val analyticsOverview = AnalyticsOverview(
        totalLeads = 1482,
        freshLeads = 64,
        callsToday = 192,
        connectedToday = 84,
        followUpsDueToday = 27,
        overdueFollowUps = 4,
        walkInsToday = 9,
        videoSessionsToday = 6,
        admissionsClosedWeek = 14,
        totalRevenueInr = 2845000L,
        avgConversionPercent = 18.4,
        attemptCompliancePercent = 91.2,
        nrTargetMetPercent = 86.5,
    )

    val funnelStages = listOf(
        FunnelStage("Ingested Leads", 1482, 100.0, 0.0),
        FunnelStage("Contacted", 1120, 75.6, 24.4),
        FunnelStage("Engaged / Interested", 548, 48.9, 51.1),
        FunnelStage("Application Submitted", 214, 39.1, 60.9),
        FunnelStage("Enrolled / Admitted", 94, 43.9, 56.1),
    )

    val timeSeries = listOf(
        TimeSeriesPoint("Mon", 42, 18),
        TimeSeriesPoint("Tue", 56, 24),
        TimeSeriesPoint("Wed", 49, 21),
        TimeSeriesPoint("Thu", 68, 31),
        TimeSeriesPoint("Fri", 62, 29),
        TimeSeriesPoint("Sat", 45, 22),
    )

    val statusDistribution = listOf(
        StatusDistributionItem("Fresh", 64, 0xFF0284C7),
        StatusDistributionItem("Not Contacted", 285, 0xFF64748B),
        StatusDistributionItem("Call Back", 190, 0xFFD97706),
        StatusDistributionItem("VC Booked", 112, 0xFF7C3AED),
        StatusDistributionItem("Interested", 436, 0xFF0F766E),
        StatusDistributionItem("Fee Paid / Enrolled", 148, 0xFF16A34A),
    )

    val counsellorMonitor = listOf(
        CounsellorMonitorRow("usr-coun-1", "Rohan Kulkarni", "North MBA Squad", "on_call", 44, 21, 3, "met", 645000),
        CounsellorMonitorRow("usr-coun-2", "Priya Nair", "North MBA Squad", "on_break", 38, 17, 3, "met", 512000),
        CounsellorMonitorRow("usr-coun-3", "Arjun Mehta", "Tech & UG Pod", "idle", 22, 9, 2, "partial", 295000),
    )

    val benchmarks: List<BenchmarkTarget> = listOf(
        BenchmarkTarget(BenchmarkTargetType.DAILY_CALLS, 50, 44, version = 2, updatedAt = "May 2025"),
        BenchmarkTarget(BenchmarkTargetType.CONNECTED_CALLS, 20, 18, version = 2, updatedAt = "May 2025"),
        BenchmarkTarget(BenchmarkTargetType.WALK_INS, 5, 3, version = 1, updatedAt = "Apr 2025"),
        BenchmarkTarget(BenchmarkTargetType.VIDEO_SESSIONS, 3, 2, version = 1, updatedAt = "Apr 2025"),
        BenchmarkTarget(BenchmarkTargetType.LEADS_ASSIGNED, 25, 21, version = 2, updatedAt = "May 2025"),
        BenchmarkTarget(BenchmarkTargetType.REGISTRATIONS, 5, 4, version = 1, updatedAt = "Apr 2025"),
        BenchmarkTarget(BenchmarkTargetType.ADMISSIONS, 2, 1, version = 1, updatedAt = "Apr 2025"),
    )

    val exports: List<ExportJob> = listOf(
        ExportJob("exp-1", "leads_full_20250512.xlsx", ExportFormat.XLSX, "Full DB (with contacts)", true, 1482, "Vikram Malhotra", "Completed", "Expires in 14 min", "Today, 10:20 IST"),
        ExportJob("exp-2", "north_squad_leads_no_pii.csv", ExportFormat.CSV, "Team Scope (no phone/email)", false, 412, "Ananya Deshmukh", "Completed", "Expired", "Yesterday, 18:10 IST"),
    )

    val organizations: List<OrganizationDetail> = listOf(
        OrganizationDetail("org-001", "Global Admissions Hub", "GAH-IN", "in_house", "REF-GAH00100", true, true, 24, 66),
        OrganizationDetail("org-002", "EduSpark Partners Pune", "ESP-PN", "referred", "REF-ESP00210", false, true, 11, 42),
    )

    val entitlements: List<FeatureEntitlement> = listOf(
        FeatureEntitlement("tab.leads", "Leads Pipeline", "Core CRM", true),
        FeatureEntitlement("tab.analytics", "Analytics & Reports", "Insights", true),
        FeatureEntitlement("action.manager_assign_leads", "Manager Can Assign Leads", "Permissions", false),
        FeatureEntitlement("action.manager_export_leads", "Manager Can Export (No PII)", "Permissions", true),
        FeatureEntitlement("tab.email_inbox", "Email Inbox", "Comms", true),
        FeatureEntitlement("tab.integrations", "Webhooks & ERP Sync", "Platform", true),
    )

    val referralRequests: List<ReferralRequest> = listOf(
        ReferralRequest("ref-1", "Deccan Career Consultants", "Prashant Rao", "REF-GAH00100", "pending", "Today, 09:12 IST"),
    )

    val teams: List<TeamInfo> = listOf(
        TeamInfo("team-north", "North MBA Squad", "Ananya Deshmukh", 6, true),
        TeamInfo("team-tech", "Tech & UG Pod", "Saurabh Jain", 5, true),
    )

    val auditLogs: List<AuditLogEntry> = listOf(
        AuditLogEntry("aud-3", "Vikram Malhotra", "super_admin", "settings.updated", "settings", "attempts.daily_target", "7d4a8e9f2c1b0a3e...", "9f82c1d4b5a7e3f0...", "Today, 12:04 IST"),
        AuditLogEntry("aud-2", "Rohan Kulkarni", "counsellor", "lead.status_changed", "lead", "LD-2025-100101", "3c1e7b2a9d4f6e80...", "7d4a8e9f2c1b0a3e...", "Today, 11:12 IST"),
        AuditLogEntry("aud-1", "Ananya Deshmukh", "manager", "recording.accessed", "call_recording", "call-1", "0000000000000000...", "3c1e7b2a9d4f6e80...", "Today, 10:55 IST"),
    )

    val settings: List<SettingEntry> = listOf(
        SettingEntry("organization.timezone", "Organization Timezone", "General", "Asia/Kolkata", 1, "May 2025"),
        SettingEntry("attendance.working_hours", "Working Hours (IST)", "Attendance", "10:00 – 19:00 (Mon–Sat)", 2, "May 2025"),
        SettingEntry("attempts.daily_target", "Daily Attempt Target", "Attempt Policy", "3", 1, "Apr 2025"),
        SettingEntry("attempts.max_total", "Max Total Attempts", "Attempt Policy", "30", 1, "Apr 2025"),
        SettingEntry("attempts.window_days", "Attempt Window (Days)", "Attempt Policy", "10", 1, "Apr 2025"),
        SettingEntry("recordings.retention_days", "Recording Retention (Days)", "Telephony", "30", 1, "Apr 2025"),
        SettingEntry("permissions.manager_can_assign_leads", "Manager Can Assign Leads", "Permissions", "false", 1, "Apr 2025"),
        SettingEntry("permissions.manager_can_export_leads", "Manager Can Export Leads (No PII)", "Permissions", "true", 1, "Apr 2025"),
    )

    val telephonyConfig = TelephonyConfig(
        provider = "smartflo",
        baseUrl = "https://api-smartflo.tatateleservices.com/v1",
        callerId = "+918047123456",
        hasApiKey = true,
        maskedApiKey = "••••••••9F4A",
        webhookUrl = "/api/v1/telephony/smartflo/webhook",
        webhookHealthy = true,
    )

    val webhookIntegrations: List<WebhookIntegration> = listOf(
        WebhookIntegration("wh-1", "Meta Lead Ads — MBA", WebhookProvider.META, "/api/v1/webhooks/meta", true, 142, "4 min ago", true),
        WebhookIntegration("wh-2", "IndiaMART Marketplace", WebhookProvider.INDIAMART, "/api/v1/webhooks/indiamart", true, 38, "19 min ago", true),
        WebhookIntegration("wh-3", "Shiksha Inquiry Feed", WebhookProvider.SHIKSHA, "/api/v1/webhooks/shiksha", true, 24, "35 min ago", true),
        WebhookIntegration("wh-4", "n8n Generic Intake", WebhookProvider.GENERIC, "/api/v1/webhooks/generic", true, 11, "1 hour ago", true),
    )

    val universityPushConfigs: List<UniversityPushConfig> = listOf(
        UniversityPushConfig("up-1", "Amity University Online", "https://api.amityonline.example/v2/leads", "POST", "bearer", true, true, CircuitBreakerState.CLOSED, 0),
        UniversityPushConfig("up-2", "NMIMS Online", "https://erp.nmims.example/hooks/crm", "POST", "api_key_header", true, true, CircuitBreakerState.HALF_OPEN, 3),
        UniversityPushConfig("up-3", "Manipal University Jaipur", "https://admissions.muj.example/api/push", "POST", "bearer", true, true, CircuitBreakerState.OPEN, 5),
    )

    val dlqEvents: List<DlqEvent> = listOf(
        DlqEvent("dlq-1", WebhookProvider.INDIAMART, "IM-99284712", "Transient 503 from ERP downstream sync", 3, "Today, 11:05 IST"),
        DlqEvent("dlq-2", WebhookProvider.META, "META-77319024", "Invalid phone format (missing digits)", 1, "Today, 09:41 IST"),
    )
}
