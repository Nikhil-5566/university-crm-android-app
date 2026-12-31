package com.university.crm.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.ui.components.MetricTile
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringListItem
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone

/**
 * Super Admin dashboard widgets: org-wide revenue & admissions, webhook/DLQ health,
 * active users & shifts, pending referral requests, and platform entitlements summary.
 */
@Composable
fun AdminDashboardWidgets(
    state: DashboardUiState,
    onOpenAnalytics: () -> Unit,
    onOpenIntegrations: () -> Unit,
    onOpenUsersTeams: () -> Unit,
    onOpenOrganizations: () -> Unit,
    onOpenAttendance: () -> Unit,
    onOpenBulkImport: () -> Unit,
) {
    val overview = state.overview
    val revenueLakhs = (overview?.totalRevenueInr ?: 0L) / 100_000.0

    // Row 1: Org-wide Revenue & Admissions
    StaggeredSpringItem(index = 1) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CrmSpacing.md),
        ) {
            MetricTile(
                label = "Total Revenue",
                value = "₹${"%.1f".format(revenueLakhs)}L",
                icon = Icons.Outlined.CurrencyRupee,
                tone = SemanticTone.SUCCESS,
                trendText = "${overview?.admissionsClosedWeek ?: 0} admissions/wk",
                trendTone = SemanticTone.SUCCESS,
                modifier = Modifier.weight(1f),
                onClick = onOpenAnalytics,
            )
            MetricTile(
                label = "Total Leads",
                value = "${overview?.totalLeads ?: 0}",
                icon = Icons.Outlined.School,
                tone = SemanticTone.PRIMARY,
                trendText = "${overview?.freshLeads ?: 0} fresh",
                trendTone = SemanticTone.INFO,
                modifier = Modifier.weight(1f),
                onClick = onOpenBulkImport,
            )
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.md))

    // Row 2: Active Users & Webhook/DLQ Health
    StaggeredSpringItem(index = 2) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(CrmSpacing.md),
        ) {
            MetricTile(
                label = "Active Users",
                value = "${state.activeUsersCount}",
                icon = Icons.Outlined.PeopleOutline,
                tone = SemanticTone.ACCENT,
                trendText = "View live shifts",
                trendTone = SemanticTone.INFO,
                modifier = Modifier.weight(1f),
                onClick = onOpenAttendance,
            )
            MetricTile(
                label = "Webhook / DLQ",
                value = "${state.healthyWebhooks}/${state.totalWebhooks}",
                icon = Icons.Outlined.CloudSync,
                tone = if (state.dlqCount > 0) SemanticTone.WARNING else SemanticTone.SUCCESS,
                trendText = if (state.dlqCount > 0) "${state.dlqCount} in DLQ" else "Healthy",
                trendTone = if (state.dlqCount > 0) SemanticTone.DANGER else SemanticTone.SUCCESS,
                modifier = Modifier.weight(1f),
                onClick = onOpenIntegrations,
            )
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.xl))

    // Platform Entitlements Summary
    StaggeredSpringItem(index = 3) {
        SpringCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenOrganizations,
            containerColor = CrmColors.AccentSurface,
            borderColor = CrmColors.AccentBorder,
            elevation = 0.dp,
            contentPadding = CrmSpacing.lg,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = CrmColors.Accent,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(CrmSpacing.md))
                    Column {
                        Text(
                            text = "Platform Entitlements & Orgs",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "${state.organizations.size} orgs • ${state.enabledEntitlementsCount}/${state.totalEntitlementsCount} features active",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.TextSecondary,
                        )
                    }
                }
                StatusBadge(
                    label = "${state.pendingReferrals.size} pending",
                    tone = if (state.pendingReferrals.isNotEmpty()) SemanticTone.WARNING else SemanticTone.SUCCESS,
                    showDot = false,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.xl))

    // Pending Referral Requests
    StaggeredSpringItem(index = 4) {
        DashboardSectionHeader(
            title = "Pending Referral Requests",
            actionLabel = "Review",
            onActionClick = onOpenOrganizations,
        )
        Spacer(modifier = Modifier.height(CrmSpacing.sm))
        if (state.pendingReferrals.isEmpty()) {
            SpringCard(modifier = Modifier.fillMaxWidth(), elevation = 0.dp) {
                Text(
                    text = "No pending organization referral requests.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CrmColors.TextSecondary,
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(CrmSpacing.sm)) {
                state.pendingReferrals.take(3).forEach { req ->
                    SpringListItem(
                        title = req.applicantOrgName,
                        subtitle = "${req.contactName} • Code: ${req.referredByCode}",
                        leadingIcon = Icons.Outlined.GroupAdd,
                        leadingTone = SemanticTone.WARNING,
                        trailingContent = {
                            StatusBadge(
                                label = "Pending",
                                tone = SemanticTone.WARNING,
                            )
                        },
                        onClick = onOpenOrganizations,
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.xl))

    // Organization Directory Snapshot
    StaggeredSpringItem(index = 5) {
        DashboardSectionHeader(
            title = "Organizations",
            actionLabel = "Manage all",
            onActionClick = onOpenOrganizations,
        )
        Spacer(modifier = Modifier.height(CrmSpacing.sm))
        Column(verticalArrangement = Arrangement.spacedBy(CrmSpacing.sm)) {
            state.organizations.take(3).forEach { org ->
                SpringListItem(
                    title = org.name,
                    subtitle = "${org.code} • ${org.userCount} users • ${org.activeFeaturesCount} features",
                    leadingIcon = Icons.Outlined.Business,
                    leadingTone = if (org.isPlatformOwner) SemanticTone.ACCENT else SemanticTone.PRIMARY,
                    trailingContent = {
                        StatusBadge(
                            label = if (org.isPlatformOwner) "Owner" else org.orgType.replace("_", " "),
                            tone = if (org.isPlatformOwner) SemanticTone.ACCENT else SemanticTone.INFO,
                            showDot = false,
                        )
                    },
                    onClick = onOpenOrganizations,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(CrmSpacing.md))

    StaggeredSpringItem(index = 6) {
        SpringListItem(
            title = "Users & Teams Directory",
            subtitle = "Manage roles, teams, and temporary password invites",
            leadingIcon = Icons.Outlined.PeopleOutline,
            leadingTone = SemanticTone.PRIMARY,
            onClick = onOpenUsersTeams,
        )
    }
}
