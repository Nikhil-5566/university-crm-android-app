package com.university.crm.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.university.crm.core.data.AppContainer
import com.university.crm.ui.admin.AuditLogScreen
import com.university.crm.ui.admin.IntegrationsScreen
import com.university.crm.ui.admin.MoreHubScreen
import com.university.crm.ui.admin.OrganizationsScreen
import com.university.crm.ui.admin.SecurityDevicesScreen
import com.university.crm.ui.admin.SettingsScreen
import com.university.crm.ui.admin.TelephonyConfigScreen
import com.university.crm.ui.admin.UsersTeamsScreen
import com.university.crm.ui.analytics.AnalyticsScreen
import com.university.crm.ui.analytics.AttendanceScreen
import com.university.crm.ui.analytics.BenchmarksScreen
import com.university.crm.ui.analytics.ExportsScreen
import com.university.crm.ui.auth.AuthViewModel
import com.university.crm.ui.auth.DeviceOtpScreen
import com.university.crm.ui.auth.ForcePasswordChangeScreen
import com.university.crm.ui.auth.LoginScreen
import com.university.crm.ui.auth.ReferralJoinScreen
import com.university.crm.ui.catalog.ApplicationsScreen
import com.university.crm.ui.catalog.CatalogScreen
import com.university.crm.ui.catalog.DocumentsScreen
import com.university.crm.ui.catalog.EmiCalculatorScreen
import com.university.crm.ui.catalog.FeePaymentsScreen
import com.university.crm.ui.comms.ActiveCallOverlay
import com.university.crm.ui.comms.CallsScreen
import com.university.crm.ui.comms.CommsViewModel
import com.university.crm.ui.comms.EmailInboxScreen
import com.university.crm.ui.comms.FollowUpsCalendarScreen
import com.university.crm.ui.comms.NotificationsScreen
import com.university.crm.ui.comms.RecordingsScreen
import com.university.crm.ui.comms.VideoCounsellingScreen
import com.university.crm.ui.comms.WalkInsScreen
import com.university.crm.ui.components.SpringBottomNavBar
import com.university.crm.ui.dashboard.DashboardScreen
import com.university.crm.ui.dashboard.DashboardViewModel
import com.university.crm.ui.leads.AssignmentLedgerScreen
import com.university.crm.ui.leads.BulkImportScreen
import com.university.crm.ui.leads.EscalationsScreen
import com.university.crm.ui.leads.LeadDetailScreen
import com.university.crm.ui.leads.LeadsListScreen
import com.university.crm.ui.leads.LeadsViewModel
import com.university.crm.ui.leads.MasterAssignerScreen
import com.university.crm.ui.theme.CrmMotion
import kotlinx.coroutines.launch

/**
 * Root navigation host wiring every CRM screen with spring-physics transitions,
 * Counsellor-first floating bottom navigation bar, and global active-call overlay.
 */
@Composable
fun CrmNavHost(
    container: AppContainer,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val repository = container.repository

    val session by repository.currentSession.collectAsStateWithLifecycle()
    val followUps by repository.followUps.collectAsStateWithLifecycle()
    val notifications by repository.notifications.collectAsStateWithLifecycle()
    val activeCall by repository.activeCall.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val showBottomBar = session != null && currentRoute in BottomNavDestination.topLevelRoutes

    val overdueFollowUpsCount = followUps.count {
        it.isOverdue || it.status.code == "overdue" || it.status.code == "scheduled"
    }
    val unreadNotificationsCount = notifications.count { !it.isRead }

    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory(repository))
    val dashboardViewModel: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory(repository))
    val leadsViewModel: LeadsViewModel = viewModel(factory = LeadsViewModel.Factory(repository))
    val commsViewModel: CommsViewModel = viewModel(factory = CommsViewModel.Factory(repository))

    LaunchedEffect(Unit) {
        container.initialize()
    }

    val navigateToTab: (String) -> Unit = { tabRoute ->
        navController.navigate(tabRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val enterMainApp: () -> Unit = {
        navController.navigate(Routes.DASHBOARD) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val signOutToLogin: () -> Unit = {
        scope.launch {
            repository.logout()
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val mapMoreHubRoute: (String) -> String? = { key ->
        when (key) {
            "bulk_import" -> Routes.BULK_IMPORT
            "master_assigner" -> Routes.MASTER_ASSIGNER
            "assignment_ledger" -> Routes.ASSIGNMENT_LEDGER
            "escalations" -> Routes.ESCALATIONS
            "recordings" -> Routes.RECORDINGS
            "walk_ins" -> Routes.WALK_INS
            "video_meet" -> Routes.VIDEO_MEET
            "email_inbox" -> Routes.EMAIL_INBOX
            "notifications" -> Routes.NOTIFICATIONS
            "catalog" -> Routes.CATALOG
            "emi_calculator" -> Routes.EMI_CALCULATOR
            "fee_payments" -> Routes.FEE_PAYMENTS
            "applications" -> Routes.APPLICATIONS
            "documents" -> Routes.DOCUMENTS
            "attendance" -> Routes.ATTENDANCE
            "analytics" -> Routes.ANALYTICS
            "benchmarks" -> Routes.BENCHMARKS
            "exports" -> Routes.EXPORTS
            "users_teams" -> Routes.USERS_TEAMS
            "audit_logs" -> Routes.AUDIT_LOGS
            "integrations" -> Routes.INTEGRATIONS
            "telephony_config" -> Routes.TELEPHONY_CONFIG
            "organizations" -> Routes.ORGANIZATIONS
            "settings" -> Routes.SETTINGS
            "security_devices" -> Routes.SECURITY_DEVICES
            else -> null
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = if (session != null) Routes.DASHBOARD else Routes.LOGIN,
            enterTransition = {
                slideInHorizontally(animationSpec = CrmMotion.IntOffsetSmooth) { it / 5 } +
                    fadeIn(animationSpec = CrmMotion.smoothSpec())
            },
            exitTransition = {
                slideOutHorizontally(animationSpec = CrmMotion.IntOffsetSmooth) { -it / 8 } +
                    fadeOut(animationSpec = CrmMotion.snappySpec())
            },
            popEnterTransition = {
                slideInHorizontally(animationSpec = CrmMotion.IntOffsetSmooth) { -it / 8 } +
                    fadeIn(animationSpec = CrmMotion.smoothSpec())
            },
            popExitTransition = {
                slideOutHorizontally(animationSpec = CrmMotion.IntOffsetSmooth) { it / 5 } +
                    fadeOut(animationSpec = CrmMotion.snappySpec())
            },
        ) {
            // ---------------- Auth & Onboarding ----------------
            composable(Routes.LOGIN) {
                LoginScreen(
                    viewModel = authViewModel,
                    onAuthenticated = enterMainApp,
                    onOtpRequired = { navController.navigate(Routes.DEVICE_OTP) },
                    onPasswordChangeRequired = { navController.navigate(Routes.FORCE_PASSWORD_CHANGE) },
                    onNavigateToReferralJoin = { navController.navigate(Routes.REFERRAL_JOIN) },
                )
            }

            composable(Routes.DEVICE_OTP) {
                DeviceOtpScreen(
                    viewModel = authViewModel,
                    onAuthenticated = enterMainApp,
                    onPasswordChangeRequired = {
                        navController.navigate(Routes.FORCE_PASSWORD_CHANGE) {
                            popUpTo(Routes.DEVICE_OTP) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.FORCE_PASSWORD_CHANGE) {
                ForcePasswordChangeScreen(
                    viewModel = authViewModel,
                    onAuthenticated = enterMainApp,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.REFERRAL_JOIN) {
                ReferralJoinScreen(
                    viewModel = authViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            // ---------------- 5 Primary Bottom Tabs ----------------
            composable(
                route = Routes.DASHBOARD,
                enterTransition = { fadeIn(CrmMotion.snappySpec()) },
                exitTransition = { fadeOut(CrmMotion.snappySpec()) },
            ) {
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                    onOpenLeads = { navigateToTab(Routes.LEADS) },
                    onOpenLeadDetail = { leadId -> navController.navigate(Routes.leadDetail(leadId)) },
                    onOpenCalls = { navigateToTab(Routes.CALLS) },
                    onOpenFollowUps = { navigateToTab(Routes.FOLLOW_UPS) },
                    onOpenAttendance = { navController.navigate(Routes.ATTENDANCE) },
                    onOpenEscalations = { navController.navigate(Routes.ESCALATIONS) },
                    onOpenRecordings = { navController.navigate(Routes.RECORDINGS) },
                    onOpenMasterAssigner = { navController.navigate(Routes.MASTER_ASSIGNER) },
                    onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) },
                    onOpenIntegrations = { navController.navigate(Routes.INTEGRATIONS) },
                    onOpenOrganizations = { navController.navigate(Routes.ORGANIZATIONS) },
                    onOpenUsersTeams = { navController.navigate(Routes.USERS_TEAMS) },
                    onOpenBulkImport = { navController.navigate(Routes.BULK_IMPORT) },
                )
            }

            composable(
                route = Routes.LEADS,
                enterTransition = { fadeIn(CrmMotion.snappySpec()) },
                exitTransition = { fadeOut(CrmMotion.snappySpec()) },
            ) {
                LeadsListScreen(
                    viewModel = leadsViewModel,
                    onLeadClick = { leadId -> navController.navigate(Routes.leadDetail(leadId)) },
                    onOpenBulkImport = { navController.navigate(Routes.BULK_IMPORT) },
                    onOpenEscalations = { navController.navigate(Routes.ESCALATIONS) },
                    onOpenMasterAssigner = { navController.navigate(Routes.MASTER_ASSIGNER) },
                    onCallStarted = { navigateToTab(Routes.CALLS) },
                )
            }

            composable(
                route = Routes.CALLS,
                enterTransition = { fadeIn(CrmMotion.snappySpec()) },
                exitTransition = { fadeOut(CrmMotion.snappySpec()) },
            ) {
                CallsScreen(
                    viewModel = commsViewModel,
                    onOpenRecordings = { navController.navigate(Routes.RECORDINGS) },
                    onLeadClick = { leadId -> navController.navigate(Routes.leadDetail(leadId)) },
                )
            }

            composable(
                route = Routes.FOLLOW_UPS,
                enterTransition = { fadeIn(CrmMotion.snappySpec()) },
                exitTransition = { fadeOut(CrmMotion.snappySpec()) },
            ) {
                FollowUpsCalendarScreen(
                    viewModel = commsViewModel,
                    onLeadClick = { leadId -> navController.navigate(Routes.leadDetail(leadId)) },
                )
            }

            composable(
                route = Routes.MORE,
                enterTransition = { fadeIn(CrmMotion.snappySpec()) },
                exitTransition = { fadeOut(CrmMotion.snappySpec()) },
            ) {
                MoreHubScreen(
                    container = container,
                    onNavigateRoute = { key ->
                        mapMoreHubRoute(key)?.let { targetRoute ->
                            navController.navigate(targetRoute)
                        }
                    },
                    onSignOut = signOutToLogin,
                )
            }

            // ---------------- Leads Operations ----------------
            composable(
                route = Routes.LEAD_DETAIL,
                arguments = listOf(navArgument("leadId") { type = NavType.StringType }),
            ) { entry ->
                val leadId = entry.arguments?.getString("leadId").orEmpty()
                LeadDetailScreen(
                    leadId = leadId,
                    viewModel = leadsViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenFollowUps = { navigateToTab(Routes.FOLLOW_UPS) },
                    onOpenEmail = { navController.navigate(Routes.EMAIL_INBOX) },
                    onOpenVideoMeet = { navController.navigate(Routes.VIDEO_MEET) },
                    onOpenEmiCalculator = { navController.navigate(Routes.EMI_CALCULATOR) },
                    onOpenDocuments = { navController.navigate(Routes.DOCUMENTS) },
                    onOpenAssignmentLedger = { navController.navigate(Routes.ASSIGNMENT_LEDGER) },
                    onCallStarted = { navigateToTab(Routes.CALLS) },
                )
            }

            composable(Routes.BULK_IMPORT) {
                BulkImportScreen(
                    viewModel = leadsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.MASTER_ASSIGNER) {
                MasterAssignerScreen(
                    viewModel = leadsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.ASSIGNMENT_LEDGER) {
                AssignmentLedgerScreen(
                    viewModel = leadsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.ESCALATIONS) {
                EscalationsScreen(
                    viewModel = leadsViewModel,
                    onLeadClick = { leadId -> navController.navigate(Routes.leadDetail(leadId)) },
                    onBack = { navController.popBackStack() },
                )
            }

            // ---------------- Communications ----------------
            composable(Routes.RECORDINGS) {
                RecordingsScreen(
                    viewModel = commsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.WALK_INS) {
                WalkInsScreen(
                    viewModel = commsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.VIDEO_MEET) {
                VideoCounsellingScreen(
                    viewModel = commsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.EMAIL_INBOX) {
                EmailInboxScreen(
                    viewModel = commsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.NOTIFICATIONS) {
                NotificationsScreen(
                    viewModel = commsViewModel,
                    onBack = { navController.popBackStack() },
                )
            }

            // ---------------- Catalog, Fees & Applications ----------------
            composable(Routes.CATALOG) {
                CatalogScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onOpenEmiCalculator = { _ -> navController.navigate(Routes.EMI_CALCULATOR) },
                )
            }

            composable(Routes.EMI_CALCULATOR) {
                EmiCalculatorScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.FEE_PAYMENTS) {
                FeePaymentsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.APPLICATIONS) {
                ApplicationsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onOpenDocuments = { _ -> navController.navigate(Routes.DOCUMENTS) },
                )
            }

            composable(Routes.DOCUMENTS) {
                DocumentsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            // ---------------- Attendance, Analytics & Exports ----------------
            composable(Routes.ATTENDANCE) {
                AttendanceScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.ANALYTICS) {
                AnalyticsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onOpenBenchmarks = { navController.navigate(Routes.BENCHMARKS) },
                    onOpenExports = { navController.navigate(Routes.EXPORTS) },
                )
            }

            composable(Routes.BENCHMARKS) {
                BenchmarksScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.EXPORTS) {
                ExportsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            // ---------------- Administration & Platform ----------------
            composable(Routes.AUDIT_LOGS) {
                AuditLogScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.ORGANIZATIONS) {
                OrganizationsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.INTEGRATIONS) {
                IntegrationsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.TELEPHONY_CONFIG) {
                TelephonyConfigScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.USERS_TEAMS) {
                UsersTeamsScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }

            composable(Routes.SECURITY_DEVICES) {
                SecurityDevicesScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                )
            }
        }

        // Global Floating Active Call Overlay (spring animated)
        if (session != null) {
            ActiveCallOverlay(
                activeCall = activeCall,
                onEndCall = { disposition, remarks ->
                    commsViewModel.endActiveCall(disposition, remarks)
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (showBottomBar) 88.dp else 16.dp),
            )
        }

        // Counsellor-First Floating Spring Bottom Navigation Bar
        AnimatedVisibility(
            visible = showBottomBar,
            enter = slideInVertically(animationSpec = CrmMotion.IntOffsetSmooth) { it } +
                fadeIn(animationSpec = CrmMotion.snappySpec()),
            exit = slideOutVertically(animationSpec = CrmMotion.IntOffsetSmooth) { it } +
                fadeOut(animationSpec = CrmMotion.snappySpec()),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding(),
        ) {
            SpringBottomNavBar(
                items = BottomNavDestination.toNavItems(
                    followUpsBadge = overdueFollowUpsCount,
                    moreBadge = unreadNotificationsCount,
                ),
                selectedRoute = currentRoute ?: Routes.DASHBOARD,
                onSelectRoute = navigateToTab,
            )
        }
    }
}
