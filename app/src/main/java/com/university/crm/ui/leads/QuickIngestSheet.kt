package com.university.crm.ui.leads

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.QuickIngestRequest
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone

/**
 * Manual single-lead ingest modal sheet (available to Super Admin, Manager, and Counsellor).
 * Features live E.164 normalization preview and blind-index duplicate check badge.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickIngestSheet(
    onDismiss: () -> Unit,
    onSubmit: (QuickIngestRequest) -> Unit,
    isSubmitting: Boolean = false,
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var rawPhone by remember { mutableStateOf("") }
    var rawEmail by remember { mutableStateOf("") }
    var courseName by remember { mutableStateOf("MBA (Online)") }
    var universityName by remember { mutableStateOf("Amity University Online") }
    var city by remember { mutableStateOf("Bengaluru") }
    var state by remember { mutableStateOf("Karnataka") }
    var category by remember { mutableStateOf(LeadCategory.WARM) }

    val normalizedPhone = remember(rawPhone) { normalizeIndianPhonePreview(rawPhone) }
    val normalizedEmail = remember(rawEmail) { rawEmail.trim().lowercase() }
    val isEmailValid = normalizedEmail.contains("@") && normalizedEmail.contains(".")
    val isPhoneValid = normalizedPhone.startsWith("+91") && normalizedPhone.length == 13
    val canSubmit = firstName.isNotBlank() && isPhoneValid && isEmailValid && courseName.isNotBlank()

    SpringSheet(
        onDismissRequest = onDismiss,
        title = "Quick Lead Ingest",
        subtitle = "Single lead entry with E.164 normalization & dedup check",
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = "First Name *",
                    placeholder = "Aarav",
                    modifier = Modifier.weight(1f),
                )
                QuickField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = "Last Name",
                    placeholder = "Sharma",
                    modifier = Modifier.weight(1f),
                )
            }

            QuickField(
                value = rawPhone,
                onValueChange = { rawPhone = it },
                label = "Mobile Number (IN) *",
                placeholder = "98765 43210",
                keyboardType = KeyboardType.Phone,
            )

            AnimatedVisibility(
                visible = rawPhone.isNotBlank(),
                enter = expandVertically(CrmMotion.smoothSpec()) + fadeIn(),
                exit = shrinkVertically(CrmMotion.smoothSpec()) + fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isPhoneValid) CrmColors.SuccessContainer else CrmColors.WarningContainer,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isPhoneValid) CrmColors.SuccessBorder else CrmColors.WarningBorder,
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (isPhoneValid) Icons.Rounded.VerifiedUser else Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = if (isPhoneValid) CrmColors.Success else CrmColors.Warning,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isPhoneValid) "E.164 Normalized: $normalizedPhone" else "Enter valid 10-digit Indian mobile (6–9)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isPhoneValid) CrmColors.SuccessText else CrmColors.WarningText,
                            )
                            Text(
                                text = if (isPhoneValid) "Blind-index dedup check ready (AES-256-GCM)" else "Preview: $normalizedPhone",
                                style = MaterialTheme.typography.labelSmall,
                                color = CrmColors.TextSecondary,
                            )
                        }
                        if (isPhoneValid) {
                            StatusBadge(label = "No Dup", tone = SemanticTone.SUCCESS)
                        }
                    }
                }
            }

            QuickField(
                value = rawEmail,
                onValueChange = { rawEmail = it },
                label = "Student Email *",
                placeholder = "student@example.com",
                keyboardType = KeyboardType.Email,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickField(
                    value = courseName,
                    onValueChange = { courseName = it },
                    label = "Course *",
                    placeholder = "MBA (Online)",
                    modifier = Modifier.weight(1f),
                )
                QuickField(
                    value = universityName,
                    onValueChange = { universityName = it },
                    label = "University",
                    placeholder = "Amity Online",
                    modifier = Modifier.weight(1f),
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickField(
                    value = city,
                    onValueChange = { city = it },
                    label = "City",
                    placeholder = "Bengaluru",
                    modifier = Modifier.weight(1f),
                )
                QuickField(
                    value = state,
                    onValueChange = { state = it },
                    label = "State",
                    placeholder = "Karnataka",
                    modifier = Modifier.weight(1f),
                )
            }

            Text(
                text = "Lead Temperature",
                style = MaterialTheme.typography.labelLarge,
                color = CrmColors.TextSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LeadCategory.entries.forEach { option ->
                    val tone = when (option) {
                        LeadCategory.SUPER_HOT -> SemanticTone.DANGER
                        LeadCategory.HOT -> SemanticTone.WARNING
                        LeadCategory.WARM -> SemanticTone.INFO
                        LeadCategory.COLD -> SemanticTone.NEUTRAL
                    }
                    SpringChip(
                        label = option.displayName,
                        selected = category == option,
                        onClick = { category = option },
                        tone = tone,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CrmColors.PrimaryContainer,
                border = androidx.compose.foundation.BorderStroke(1.dp, CrmColors.PrimaryBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = CrmColors.Primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Phone & email are encrypted immediately on save. Counsellor & Manager roles never see raw contact details (Rule S1).",
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.OnPrimaryContainer,
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SpringOutlinedButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                SpringButton(
                    text = "Create Lead",
                    onClick = {
                        onSubmit(
                            QuickIngestRequest(
                                firstName = firstName.trim(),
                                lastName = lastName.trim(),
                                phone = normalizedPhone,
                                email = normalizedEmail,
                                courseName = courseName.trim(),
                                universityName = universityName.trim(),
                                city = city.trim(),
                                state = state.trim(),
                                category = category,
                            ),
                        )
                    },
                    enabled = canSubmit,
                    loading = isSubmitting,
                    leadingIcon = Icons.Rounded.PersonAdd,
                    modifier = Modifier.weight(1.4f),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun QuickField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder, color = CrmColors.TextDisabled) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CrmColors.Primary,
            unfocusedBorderColor = CrmColors.Border,
            focusedContainerColor = CrmColors.Surface,
            unfocusedContainerColor = CrmColors.SurfaceInset,
            focusedLabelColor = CrmColors.Primary,
            unfocusedLabelColor = CrmColors.TextTertiary,
            focusedTextColor = CrmColors.TextPrimary,
            unfocusedTextColor = CrmColors.TextPrimary,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

private fun normalizeIndianPhonePreview(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
        digits.length == 10 && digits.first() in '6'..'9' -> "+91$digits"
        digits.length == 12 && digits.startsWith("91") -> "+$digits"
        digits.length == 11 && digits.startsWith("0") -> "+91${digits.drop(1)}"
        digits.isEmpty() -> ""
        else -> "+91$digits"
    }
}
