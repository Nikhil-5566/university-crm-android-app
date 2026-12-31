package com.university.crm.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.ui.components.AvatarBadge
import com.university.crm.ui.components.RoleBadge
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone

private data class HubTile(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val tone: SemanticTone,
    val allowed: Boolean = true,
)

private data class HubCategory(
    val title: String,
    val tiles: List<HubTile>,
)

@Composable
fun MoreHubScreen(
    container: AppContainer,
    onNavigateRoute: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AdminViewModel = viewModel(factory = AdminViewModel.factory(container.repository))
    val session by vm.currentSession.collectAsState()
    val role by vm.currentRole.collectAsState()

    val categories = listOf(
        HubCategory(
            title = "Leads Operations",
            tiles = listOf(
                HubTile("bulk_import", "Bulk Import", Icons.Rounded.UploadFile, SemanticTone.PRIMARY, role.canBulkImport),
                HubTile("master_assigner", "Master Assigner", Icons.Rounded.AutoAwesome, SemanticTone.ACCENT, role.canAssignLeads),
                HubTile("assignment_ledger", "Assign Ledger", Icons.Rounded.History, SemanticTone.INFO, true),
                HubTile("escalations", "Escalations", Icons.Rounded.Warning, SemanticTone.WARNING, role.canViewEscalations),
            ),
        ),
        HubCategory(
            title = "Communications",
            tiles = listOf(
                HubTile("recordings", "Recordings", Icons.Rounded.GraphicEq, SemanticTone.ACCENT, role.canListenRecordings),
                HubTile("walk_ins", "Walk-ins", Icons.Rounded.Storefront, SemanticTone.SUCCESS, true),
                HubTile("video_meet", "Video Meet", Icons.Rounded.VideoCall, SemanticTone.INFO, true),
                HubTile("email_inbox", "Email Inbox", Icons.Rounded.Email, SemanticTone.PRIMARY, true),
                HubTile("notifications", "Notifications", Icons.Rounded.Notifications, SemanticTone.WARNING, true),
            ),
        ),
        HubCategory(
            title = "Catalog & Applications",
            tiles = listOf(
                HubTile("catalog", "Academic Catalog", Icons.Rounded.School, SemanticTone.PRIMARY, true),
                HubTile("emi_calculator", "EMI Calculator", Icons.Rounded.Calculate, SemanticTone.SUCCESS, true),
                HubTile("fee_payments", "Fee Payments", Icons.Rounded.Payments, SemanticTone.ACCENT, true),
                HubTile("applications", "Applications", Icons.Rounded.Assignment, SemanticTone.INFO, true),
                HubTile("documents", "Documents", Icons.Rounded.Description, SemanticTone.WARNING, true),
            ),
        ),
        HubCategory(
            title = "Insights & Attendance",
            tiles = listOf(
                HubTile("attendance", "Attendance", Icons.Rounded.Fingerprint, SemanticTone.SUCCESS, true),
                HubTile("analytics", "Reports & Analytics", Icons.Rounded.Assessment, SemanticTone.PRIMARY, true),
                HubTile("benchmarks", "Benchmarks", Icons.Rounded.TrackChanges, SemanticTone.ACCENT, true),
                HubTile("exports", "Exports", Icons.Rounded.Download, SemanticTone.WARNING, role.canExportLeads),
            ),
        ),
        HubCategory(
            title = "Administration & Security",
            tiles = listOf(
                HubTile("users_teams", "Users & Teams", Icons.Rounded.Groups, SemanticTone.PRIMARY, role.canAssignLeads),
                HubTile("audit_logs", "Audit Logs", Icons.Rounded.Security, SemanticTone.SUCCESS, role.canViewAuditLogs),
                HubTile("integrations", "Integrations & DLQ", Icons.Rounded.Hub, SemanticTone.INFO, role.canManageIntegrations),
                HubTile("telephony_config", "Telephony", Icons.Rounded.PhoneInTalk, SemanticTone.ACCENT, role.canManageIntegrations),
                HubTile("organizations", "Organizations", Icons.Rounded.Business, SemanticTone.PRIMARY, role.canManageOrganizations),
                HubTile("settings", "System Settings", Icons.Rounded.Settings, SemanticTone.NEUTRAL, role.canEditSettings),
                HubTile("security_devices", "Trusted Devices", Icons.Rounded.Security, SemanticTone.SUCCESS, true),
            ),
        ),
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        topBar = {
            SpringTopBar(
                title = "More Modules",
                subtitle = "Every University CRM feature in one hub",
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 16.dp,
                bottom = CrmSpacing.BottomNavHeight + 64.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                StaggeredSpringItem(index = 0) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AvatarBadge(
                                name = session?.user?.fullName ?: role.displayName,
                                size = 48.dp,
                                tone = SemanticTone.PRIMARY,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session?.user?.fullName ?: "CRM User",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = session?.organization?.name ?: "University CRM",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                            }
                            RoleBadge(
                                roleLabel = role.displayName,
                                roleKey = role.wireName,
                            )
                        }
                    }
                }
            }

            categories.forEachIndexed { catIdx, category ->
                item(key = category.title) {
                    StaggeredSpringItem(index = catIdx + 1) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = category.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            category.tiles.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    pair.forEach { tile ->
                                        HubTileCard(
                                            tile = tile,
                                            onClick = { onNavigateRoute(tile.route) },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                SpringOutlinedButton(
                    text = "Sign Out",
                    onClick = { vm.logout(onSignOut) },
                    leadingIcon = Icons.Rounded.Logout,
                    contentColor = CrmColors.Danger,
                    borderColor = CrmColors.Danger.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HubTileCard(
    tile: HubTile,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (bgColor, tintColor) = when (tile.tone) {
        SemanticTone.PRIMARY -> CrmColors.PrimaryTint to CrmColors.Primary
        SemanticTone.ACCENT -> CrmColors.AccentTint to CrmColors.Accent
        SemanticTone.SUCCESS -> CrmColors.SuccessTint to CrmColors.Success
        SemanticTone.WARNING -> CrmColors.WarningTint to CrmColors.Warning
        SemanticTone.DANGER -> CrmColors.DangerTint to CrmColors.Danger
        SemanticTone.INFO -> CrmColors.InfoTint to CrmColors.Info
        SemanticTone.NEUTRAL -> CrmColors.SurfaceSubtle to CrmColors.TextSecondary
    }
    SpringCard(
        onClick = onClick,
        containerColor = if (tile.allowed) CrmColors.Surface else CrmColors.SurfaceSubtle,
        contentPadding = 12.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (tile.allowed) bgColor else CrmColors.Border.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = tile.icon,
                    contentDescription = null,
                    tint = if (tile.allowed) tintColor else CrmColors.TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
            if (!tile.allowed) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Restricted",
                    tint = CrmColors.TextMuted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = tile.title,
            style = MaterialTheme.typography.labelLarge,
            color = if (tile.allowed) CrmColors.TextPrimary else CrmColors.TextMuted,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!tile.allowed) {
            Spacer(modifier = Modifier.height(2.dp))
            StatusBadge(
                label = "Restricted",
                tone = SemanticTone.NEUTRAL,
                showDot = false,
            )
        }
    }
}
