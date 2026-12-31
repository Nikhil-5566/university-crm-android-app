package com.university.crm.ui.leads

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.ui.components.CrmSearchBar
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

/**
 * Immutable Assignment Ledger screen (append-only, survives lead deletion).
 * Contains zero phone/email columns (Rule S1 compliant).
 */
@Composable
fun AssignmentLedgerScreen(
    viewModel: LeadsViewModel,
    onBack: () -> Unit,
) {
    val entries by viewModel.assignmentLedger.collectAsState()
    var query by remember { mutableStateOf("") }

    val filtered = remember(entries, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) entries
        else entries.filter {
            it.leadNumber.lowercase().contains(q) ||
                it.studentName.lowercase().contains(q) ||
                it.toCounsellorName.lowercase().contains(q) ||
                it.teamName.lowercase().contains(q) ||
                it.reason.lowercase().contains(q)
        }
    }

    Scaffold(
        containerColor = CrmColors.Canvas,
        topBar = {
            SpringTopBar(
                title = "Assignment Ledger",
                subtitle = "Immutable append-only history • Rule S1 safe",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CrmColors.InfoContainer,
                    border = BorderStroke(1.dp, CrmColors.InfoBorder),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = CrmColors.Info)
                        Text(
                            text = "Protected by PostgreSQL trigger — UPDATE/DELETE revoked. Entries persist even if a lead is removed.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrmColors.InfoText,
                        )
                    }
                }
                CrmSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Search LD#, student, counsellor, team, reason…",
                )
            }

            if (filtered.isEmpty()) {
                EmptyState(
                    title = "No ledger entries",
                    subtitle = "Assignment events will appear here automatically.",
                    icon = Icons.Rounded.History,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    itemsIndexed(filtered, key = { _, e -> e.id }) { index, entry ->
                        StaggeredSpringItem(index = index) {
                            SpringCard {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${entry.leadNumber} • ${entry.studentName}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = CrmColors.TextPrimary,
                                        )
                                        StatusBadge(label = entry.reason, tone = SemanticTone.ACCENT)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = entry.fromCounsellorName ?: "Unassigned",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrmColors.TextTertiary,
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = CrmColors.Primary,
                                        )
                                        Text(
                                            text = "${entry.toCounsellorName} (${entry.teamName})",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = CrmColors.TextPrimary,
                                        )
                                    }
                                    Text(
                                        text = "By ${entry.assignedByName} • ${entry.createdAt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrmColors.TextTertiary,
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
