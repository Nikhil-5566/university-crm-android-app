package com.university.crm.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

@Composable
fun OrganizationsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: AdminViewModel = viewModel(factory = AdminViewModel.factory(container.repository))
    val role by vm.currentRole.collectAsState()
    val orgs by vm.organizations.collectAsState()
    val entitlements by vm.entitlements.collectAsState()
    val referrals by vm.referralRequests.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Organizations & Referrals",
                subtitle = "Multi-org entitlements & partner approvals",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (!role.canManageOrganizations) {
            EmptyState(
                title = "Platform Super Admin Only",
                subtitle = "Multi-org switcher, feature entitlements, and referral approvals are restricted.",
                icon = Icons.Rounded.Lock,
                tone = SemanticTone.DANGER,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = "Organizations (${orgs.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            itemsIndexed(orgs, key = { _, o -> o.id }) { idx, org ->
                StaggeredSpringItem(index = idx) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = org.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Code: ${org.code} • Referral: ${org.referralCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                                Text(
                                    text = "${org.userCount} users • ${org.activeFeaturesCount} features active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextMuted,
                                )
                            }
                            StatusBadge(
                                label = if (org.isPlatformOwner) "Platform Owner" else org.orgType.uppercase(),
                                tone = if (org.isPlatformOwner) SemanticTone.ACCENT else SemanticTone.INFO,
                                icon = Icons.Rounded.Business,
                                showDot = false,
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Feature Entitlements Matrix",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            itemsIndexed(entitlements, key = { _, e -> e.key }) { _, ent ->
                SpringCard(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ent.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = "${ent.category} • ${ent.key}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrmColors.TextMuted,
                            )
                        }
                        Switch(
                            checked = ent.enabled,
                            onCheckedChange = { vm.toggleEntitlement(ent.key) },
                        )
                    }
                }
            }

            if (referrals.isNotEmpty()) {
                item {
                    Text(
                        text = "Pending Referral Join Requests (${referrals.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrmColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                itemsIndexed(referrals, key = { _, r -> r.id }) { _, req ->
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = req.applicantOrgName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CrmColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "${req.contactName} • Code: ${req.referredByCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                            }
                            StatusBadge(
                                label = req.status.uppercase(),
                                tone = SemanticTone.WARNING,
                                showDot = false,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        SpringButton(
                            text = "Approve Join Request",
                            onClick = { vm.showFeedback("Approved referral request: ${req.applicantOrgName}") },
                            leadingIcon = Icons.Rounded.Check,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}
