package com.university.crm.ui.catalog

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
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import com.university.crm.ui.components.MetricTile
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

@Composable
fun FeePaymentsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: CatalogViewModel = viewModel(factory = CatalogViewModel.factory(container.repository))
    val payments by vm.feePayments.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessages()
        }
    }

    val totalConfirmed = payments.filter { it.webhookConfirmed }.sumOf { it.amountInr }
    val pendingCount = payments.count { !it.webhookConfirmed }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Fee Payments",
                subtitle = "Ledger, payment links & HMAC webhook status",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricTile(
                        label = "Confirmed",
                        value = formatCatalogInr(totalConfirmed),
                        icon = Icons.Rounded.Verified,
                        tone = SemanticTone.SUCCESS,
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "Awaiting Hook",
                        value = "$pendingCount",
                        icon = Icons.Rounded.Payments,
                        tone = SemanticTone.WARNING,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            if (payments.isEmpty()) {
                item {
                    EmptyState(
                        title = "No fee payments yet",
                        subtitle = "Generated payment links and verified receipts appear here.",
                        icon = Icons.Rounded.Payments,
                    )
                }
            } else {
                itemsIndexed(payments, key = { _, p -> p.id }) { idx, payment ->
                    StaggeredSpringItem(index = idx) {
                        SpringCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = payment.studentName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrmColors.TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${payment.leadNumber} • ${payment.universityName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                    Text(
                                        text = payment.courseName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrmColors.TextMuted,
                                    )
                                }
                                Text(
                                    text = formatCatalogInr(payment.amountInr),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CrmColors.Primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusBadge(
                                    label = payment.status.replace('_', ' ').uppercase(),
                                    tone = when {
                                        payment.webhookConfirmed -> SemanticTone.SUCCESS
                                        payment.status.equals("pending", true) -> SemanticTone.WARNING
                                        else -> SemanticTone.INFO
                                    },
                                )
                                StatusBadge(
                                    label = if (payment.webhookConfirmed) "Webhook Confirmed" else "Pending Webhook",
                                    tone = if (payment.webhookConfirmed) SemanticTone.SUCCESS else SemanticTone.WARNING,
                                    showDot = false,
                                )
                            }

                            payment.receiptNumber?.let { receipt ->
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Receipt: $receipt • ${payment.submittedAt}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                SpringOutlinedButton(
                                    text = "Copy Payment Link",
                                    onClick = {
                                        vm.showMessage("Payment link copied for ${payment.studentName}")
                                    },
                                    leadingIcon = Icons.Rounded.Link,
                                    modifier = Modifier.weight(1f),
                                )
                                if (!payment.webhookConfirmed) {
                                    SpringButton(
                                        text = "Generate Link",
                                        onClick = {
                                            vm.showMessage("New payment link generated for ${payment.leadNumber}")
                                        },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
