package com.university.crm.ui.comms

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.EmailDirection
import com.university.crm.core.model.EmailThread
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

/**
 * Threaded Email Inbox (Resend / IMAP sync) with compose/reply sheet,
 * AI Draft Generator button, reusable templates picker, and PII-sanitized notice (Rule S1).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailInboxScreen(
    viewModel: CommsViewModel,
    onBack: () -> Unit,
) {
    val threads by viewModel.emailThreads.collectAsState()
    val templates by viewModel.emailTemplates.collectAsState()
    val uiMessage by viewModel.uiMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeThread by remember { mutableStateOf<EmailThread?>(null) }

    LaunchedEffect(uiMessage) {
        uiMessage?.let {
            snackbarHostState.showSnackbar(it.text)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Email Inbox",
                subtitle = "Resend / IMAP threaded sync • Rule S1 PII-sanitized",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        if (threads.isEmpty()) {
            EmptyState(
                title = "Inbox is empty",
                subtitle = "Student email threads and replies will sync here automatically.",
                icon = Icons.Rounded.Email,
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CrmColors.AccentContainer,
                        border = BorderStroke(1.dp, CrmColors.AccentBorder),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = CrmColors.Accent)
                            Text(
                                text = "AI drafts strip emails & phone numbers ([EMAIL]/[PHONE]) before sending context to Gemini.",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrmColors.OnAccentContainer,
                            )
                        }
                    }
                }

                itemsIndexed(threads, key = { _, t -> t.id }) { index, thread ->
                    StaggeredSpringItem(index = index) {
                        SpringCard(onClick = { activeThread = thread }) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${thread.studentName} (${thread.leadNumber})",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = CrmColors.TextPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (thread.unreadCount > 0) {
                                        StatusBadge(label = "${thread.unreadCount} new", tone = SemanticTone.PRIMARY)
                                    }
                                }
                                Text(
                                    text = thread.subject,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = CrmColors.TextPrimary,
                                )
                                Text(
                                    text = thread.preview,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                    maxLines = 2,
                                )
                                Text(
                                    text = "${thread.messages.size} message(s) • ${thread.lastMessageAt}",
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

    activeThread?.let { thread ->
        var replyText by remember(thread.id) { mutableStateOf("") }
        var usedAi by remember(thread.id) { mutableStateOf(false) }

        SpringSheet(
            onDismissRequest = { activeThread = null },
            title = thread.subject,
            subtitle = "${thread.studentName} • ${thread.leadNumber}",
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                thread.messages.takeLast(3).forEach { msg ->
                    val isInbound = msg.direction == EmailDirection.INBOUND
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isInbound) CrmColors.SurfaceInset else CrmColors.PrimaryContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isInbound) CrmColors.Border else CrmColors.PrimaryBorder,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = msg.senderName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CrmColors.TextPrimary,
                                )
                                if (msg.isAiDraft) {
                                    StatusBadge(label = "AI Draft", tone = SemanticTone.ACCENT)
                                }
                            }
                            Text(
                                text = msg.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                        }
                    }
                }

                // Reusable Templates picker
                if (templates.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        templates.forEach { tpl ->
                            SpringChip(
                                label = tpl.name,
                                selected = false,
                                onClick = {
                                    replyText = tpl.body
                                    usedAi = false
                                },
                                tone = SemanticTone.INFO,
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    label = { Text("Reply Body") },
                    placeholder = { Text("Write reply or use AI draft generator…", color = CrmColors.TextDisabled) },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrmColors.Primary,
                        unfocusedBorderColor = CrmColors.Border,
                        focusedContainerColor = CrmColors.Surface,
                        unfocusedContainerColor = CrmColors.SurfaceInset,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SpringOutlinedButton(
                        text = "AI Draft",
                        onClick = {
                            replyText = "Dear ${thread.studentName},\n\nThank you for your interest! I have attached the updated fee structure and flexible EMI schedule. Let me know a convenient time for a quick call or Google Meet walkthrough.\n\nWarm regards,\nAdmissions Desk"
                            usedAi = true
                        },
                        leadingIcon = Icons.Rounded.AutoAwesome,
                        modifier = Modifier.weight(1f),
                    )
                    SpringButton(
                        text = "Send Reply",
                        onClick = {
                            viewModel.sendEmailReply(thread.id, replyText.trim(), isAiDraft = usedAi)
                            activeThread = null
                        },
                        leadingIcon = Icons.Rounded.Reply,
                        enabled = replyText.trim().length >= 5,
                        modifier = Modifier.weight(1.3f),
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
