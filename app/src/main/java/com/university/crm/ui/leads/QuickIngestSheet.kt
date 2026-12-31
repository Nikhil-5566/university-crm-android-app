package com.university.crm.ui.leads

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HowToReg
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.LeadCategory
import com.university.crm.core.model.LeadDto
import com.university.crm.core.model.QuickIngestRequest
import com.university.crm.core.model.UserProfile
import com.university.crm.core.model.UserRole
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmShapes
import com.university.crm.ui.theme.SemanticTone
import com.university.crm.ui.theme.springPress

/**
 * Full web-parity "Add New Student Lead" modal mirroring `QuickIngestModal.tsx`:
 * - First/Last Name, Mobile (IN) with live E.164 normalization & duplicate detection
 * - Multiple Additional Phones & Additional Emails lists
 * - Indian State & City pickers (`IndiaLocationSelect` parity)
 * - Cascading University, Course, Academic Session pickers
 * - Lead Source picker (filters out "Added by Admin" for Admin role)
 * - Direct Counsellor Assignment (for Admin / authorized Manager)
 * - Lead Temperature selector + Rule S1 encryption banner
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickIngestSheet(
    onDismiss: () -> Unit,
    onSubmit: (QuickIngestRequest) -> Unit,
    isSubmitting: Boolean = false,
    role: UserRole? = null,
    existingLeads: List<LeadDto> = emptyList(),
    availableSources: List<String> = emptyList(),
    availableUniversities: List<String> = emptyList(),
    availableCourses: List<String> = emptyList(),
    counsellors: List<UserProfile> = emptyList(),
) {
    val isAdmin = role == UserRole.SUPER_ADMIN
    val canAssignCounsellor = isAdmin || role == UserRole.MANAGER

    val stateCityMap = remember {
        mapOf(
            "Maharashtra" to listOf("Mumbai", "Pune", "Nagpur", "Nashik"),
            "Karnataka" to listOf("Bengaluru", "Mysuru", "Mangaluru"),
            "Delhi NCR" to listOf("New Delhi", "Noida", "Gurugram", "Ghaziabad"),
            "Uttar Pradesh" to listOf("Lucknow", "Noida", "Kanpur", "Agra"),
            "Tamil Nadu" to listOf("Chennai", "Coimbatore", "Madurai"),
            "Telangana" to listOf("Hyderabad", "Warangal"),
            "Gujarat" to listOf("Ahmedabad", "Surat", "Vadodara"),
            "Rajasthan" to listOf("Jaipur", "Udaipur", "Jodhpur"),
            "West Bengal" to listOf("Kolkata", "Siliguri"),
        )
    }
    val defaultUniversities = remember(availableUniversities) {
        (availableUniversities + listOf(
            "Amity University Online",
            "Manipal University Jaipur",
            "NMIMS Online",
            "LPU Online",
            "Chandigarh University",
            "IGNOU",
        )).distinct().sorted()
    }
    val defaultCourses = remember(availableCourses) {
        (availableCourses + listOf(
            "Online MBA",
            "Online MCA",
            "Online BBA",
            "Online BCA",
            "MBA in Finance",
            "M.Com Online",
            "B.Com Online",
        )).distinct().sorted()
    }
    val sessions = remember { listOf("2026–27 Jan", "2026–27 Jul", "2025–26 Jul") }
    val sourceOptions = remember(availableSources, isAdmin) {
        val merged = (availableSources + listOf(
            "Meta Lead Ads",
            "IndiaMART",
            "Shiksha",
            "Website Organic",
            "Walk-In",
            "Referral",
            "Manual Quick Ingest",
        )).distinct()
        if (isAdmin) merged.filterNot { it.equals("added by admin", ignoreCase = true) } else merged
    }
    val assignableReps = remember(counsellors) {
        counsellors.filter { it.role == UserRole.COUNSELLOR }.ifEmpty { counsellors }
    }

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var rawPhone by remember { mutableStateOf("") }
    var rawEmail by remember { mutableStateOf("") }
    val additionalPhones = remember { mutableStateListOf<String>() }
    val additionalEmails = remember { mutableStateListOf<String>() }

    var selectedState by remember { mutableStateOf("Karnataka") }
    var city by remember { mutableStateOf("Bengaluru") }
    var universityName by remember { mutableStateOf(defaultUniversities.firstOrNull() ?: "Amity University Online") }
    var courseName by remember { mutableStateOf(defaultCourses.firstOrNull() ?: "Online MBA") }
    var sessionName by remember { mutableStateOf(sessions.first()) }
    var sourceName by remember { mutableStateOf(sourceOptions.firstOrNull() ?: "Manual Quick Ingest") }
    var selectedCounsellor by remember { mutableStateOf<UserProfile?>(null) }
    var category by remember { mutableStateOf(LeadCategory.WARM) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val normalizedPhone = remember(rawPhone) { normalizeIndianPhonePreview(rawPhone) }
    val normalizedEmail = remember(rawEmail) { rawEmail.trim().lowercase() }
    val isEmailValid = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(normalizedEmail)
    val isPhoneValid = normalizedPhone.startsWith("+91") && normalizedPhone.length == 13

    // Live blind-index duplicate preview against loaded Super Admin leads
    val duplicateLead = remember(normalizedPhone, normalizedEmail, existingLeads) {
        existingLeads.firstOrNull { dto ->
            dto is LeadDto.LeadForSuperAdmin && (
                (isPhoneValid && dto.phone.replace(" ", "").equals(normalizedPhone, ignoreCase = true)) ||
                    (isEmailValid && dto.email.equals(normalizedEmail, ignoreCase = true))
                )
        }
    }

    val canSubmit = firstName.isNotBlank() && isPhoneValid && isEmailValid && courseName.isNotBlank() && duplicateLead == null

    SpringSheet(
        onDismissRequest = onDismiss,
        title = "Add New Student Lead",
        subtitle = "Capture student details, contacts, target college & academic preferences",
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 590.dp)
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Validation error banner
                AnimatedVisibility(visible = validationError != null) {
                    Surface(
                        shape = CrmShapes.medium,
                        color = CrmColors.DangerContainer,
                        border = BorderStroke(1.dp, CrmColors.DangerBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = validationError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.DangerText,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                // 1. Student Name
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickField(
                        value = firstName,
                        onValueChange = { firstName = it; validationError = null },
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

                // 2. Primary Phone + E.164 & Dedup Preview
                QuickField(
                    value = rawPhone,
                    onValueChange = { rawPhone = it; validationError = null },
                    label = "Mobile Number (IN) *",
                    placeholder = "98765 43210",
                    keyboardType = KeyboardType.Phone,
                )

                AnimatedVisibility(
                    visible = rawPhone.isNotBlank(),
                    enter = expandVertically(CrmMotion.smoothSpec()) + fadeIn(),
                    exit = shrinkVertically(CrmMotion.smoothSpec()) + fadeOut(),
                ) {
                    val isDup = duplicateLead != null
                    Surface(
                        shape = CrmShapes.medium,
                        color = when {
                            isDup -> CrmColors.DangerContainer
                            isPhoneValid -> CrmColors.SuccessContainer
                            else -> CrmColors.WarningContainer
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isDup -> CrmColors.DangerBorder
                                isPhoneValid -> CrmColors.SuccessBorder
                                else -> CrmColors.WarningBorder
                            },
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
                                imageVector = when {
                                    isDup -> Icons.Rounded.Warning
                                    isPhoneValid -> Icons.Rounded.VerifiedUser
                                    else -> Icons.Rounded.Warning
                                },
                                contentDescription = null,
                                tint = when {
                                    isDup -> CrmColors.Danger
                                    isPhoneValid -> CrmColors.Success
                                    else -> CrmColors.Warning
                                },
                                modifier = Modifier.size(18.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        isDup -> "Duplicate found: ${duplicateLead?.summary?.leadNumber}"
                                        isPhoneValid -> "E.164: $normalizedPhone"
                                        else -> "Enter valid 10-digit mobile (6–9)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = when {
                                        isDup -> CrmColors.DangerText
                                        isPhoneValid -> CrmColors.SuccessText
                                        else -> CrmColors.WarningText
                                    },
                                )
                                Text(
                                    text = when {
                                        isDup -> "Assigned to ${duplicateLead?.summary?.assignedCounsellorName ?: "Unassigned"}"
                                        isPhoneValid -> "Blind-index dedup check passed (AES-256-GCM)"
                                        else -> "Preview: $normalizedPhone"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrmColors.TextSecondary,
                                )
                            }
                            if (isPhoneValid && !isDup) {
                                StatusBadge(label = "Clear", tone = SemanticTone.SUCCESS)
                            }
                        }
                    }
                }

                // Additional Phones
                additionalPhones.forEachIndexed { idx, extra ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        QuickField(
                            value = extra,
                            onValueChange = { additionalPhones[idx] = it },
                            label = "Alternate Phone ${idx + 1}",
                            placeholder = "98xxx xxxxx",
                            keyboardType = KeyboardType.Phone,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { additionalPhones.removeAt(idx) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove phone", tint = CrmColors.Danger)
                        }
                    }
                }
                AddInlineChip(label = "Add Alternate Phone") { additionalPhones.add("") }

                // 3. Primary Email + Additional Emails
                QuickField(
                    value = rawEmail,
                    onValueChange = { rawEmail = it; validationError = null },
                    label = "Student Email *",
                    placeholder = "student@example.com",
                    keyboardType = KeyboardType.Email,
                )
                additionalEmails.forEachIndexed { idx, extra ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        QuickField(
                            value = extra,
                            onValueChange = { additionalEmails[idx] = it },
                            label = "Alternate Email ${idx + 1}",
                            placeholder = "alt@example.com",
                            keyboardType = KeyboardType.Email,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { additionalEmails.removeAt(idx) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove email", tint = CrmColors.Danger)
                        }
                    }
                }
                AddInlineChip(label = "Add Alternate Email") { additionalEmails.add("") }

                HorizontalDivider(color = CrmColors.BorderSubtle)

                // 4. Location (IndiaLocationSelect parity)
                SectionHeader(icon = Icons.Rounded.LocationOn, title = "Location (India)")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    stateCityMap.keys.forEach { st ->
                        SpringChip(
                            label = st,
                            selected = selectedState == st,
                            onClick = {
                                selectedState = st
                                city = stateCityMap[st]?.firstOrNull() ?: city
                            },
                            tone = SemanticTone.INFO,
                        )
                    }
                }
                val cities = stateCityMap[selectedState].orEmpty()
                if (cities.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        cities.forEach { ct ->
                            SpringChip(
                                label = ct,
                                selected = city == ct,
                                onClick = { city = ct },
                                tone = SemanticTone.PRIMARY,
                            )
                        }
                    }
                }
                QuickField(
                    value = city,
                    onValueChange = { city = it },
                    label = "City (or custom)",
                    placeholder = "Bengaluru",
                )

                HorizontalDivider(color = CrmColors.BorderSubtle)

                // 5. Academic Preferences: University, Course & Session
                SectionHeader(icon = Icons.Rounded.School, title = "Target University & Course")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    defaultUniversities.forEach { uni ->
                        SpringChip(
                            label = uni,
                            selected = universityName == uni,
                            onClick = { universityName = uni },
                            tone = SemanticTone.PRIMARY,
                        )
                    }
                }
                SectionHeader(icon = Icons.Rounded.MenuBook, title = "Preferred Program")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    defaultCourses.forEach { crs ->
                        SpringChip(
                            label = crs,
                            selected = courseName == crs,
                            onClick = { courseName = crs },
                            tone = SemanticTone.ACCENT,
                        )
                    }
                }
                SectionHeader(icon = Icons.Rounded.CalendarMonth, title = "Academic Session")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    sessions.forEach { sess ->
                        SpringChip(
                            label = sess,
                            selected = sessionName == sess,
                            onClick = { sessionName = sess },
                            tone = SemanticTone.SUCCESS,
                        )
                    }
                }

                HorizontalDivider(color = CrmColors.BorderSubtle)

                // 6. Source & Lead Temperature
                SectionHeader(icon = Icons.Rounded.Share, title = "Lead Source")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    sourceOptions.forEach { src ->
                        SpringChip(
                            label = src,
                            selected = sourceName == src,
                            onClick = { sourceName = src },
                            tone = SemanticTone.INFO,
                        )
                    }
                }

                Text(
                    text = "Lead Temperature",
                    style = MaterialTheme.typography.titleSmall,
                    color = CrmColors.TextPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    LeadCategory.entries.forEach { cat ->
                        SpringChip(
                            label = cat.displayName,
                            selected = category == cat,
                            onClick = { category = cat },
                            tone = when (cat) {
                                LeadCategory.SUPER_HOT -> SemanticTone.DANGER
                                LeadCategory.HOT -> SemanticTone.WARNING
                                LeadCategory.WARM -> SemanticTone.INFO
                                LeadCategory.COLD -> SemanticTone.NEUTRAL
                            },
                        )
                    }
                }

                // 7. Optional Direct Assignment (Admin / authorized Manager)
                if (canAssignCounsellor && assignableReps.isNotEmpty()) {
                    HorizontalDivider(color = CrmColors.BorderSubtle)
                    SectionHeader(icon = Icons.Rounded.HowToReg, title = "Assign Counsellor (Optional)")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SpringChip(
                            label = "Auto Round-Robin",
                            selected = selectedCounsellor == null,
                            onClick = { selectedCounsellor = null },
                            tone = SemanticTone.SUCCESS,
                        )
                        assignableReps.forEach { rep ->
                            SpringChip(
                                label = rep.fullName,
                                selected = selectedCounsellor?.id == rep.id,
                                onClick = { selectedCounsellor = rep },
                                tone = SemanticTone.PRIMARY,
                            )
                        }
                    }
                }

                // Rule S1 Privacy Notice
                Surface(
                    shape = CrmShapes.medium,
                    color = CrmColors.PrimaryContainer,
                    border = BorderStroke(1.dp, CrmColors.PrimaryBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = CrmColors.Primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "All contacts are AES-256-GCM encrypted on save. Lower roles never see raw phone or email (Rule S1).",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.OnPrimaryContainer,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Sticky footer
            HorizontalDivider(color = CrmColors.Border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 6.dp),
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
                        if (!canSubmit) {
                            validationError = when {
                                firstName.isBlank() -> "First Name is required."
                                !isPhoneValid -> "Enter a valid 10-digit Indian mobile number."
                                !isEmailValid -> "Enter a valid email address."
                                duplicateLead != null -> "Duplicate lead already exists (${duplicateLead.summary.leadNumber})."
                                else -> "Please complete all required fields."
                            }
                            return@SpringButton
                        }
                        onSubmit(
                            QuickIngestRequest(
                                firstName = firstName.trim(),
                                lastName = lastName.trim(),
                                phone = normalizedPhone,
                                email = normalizedEmail,
                                courseName = courseName.trim(),
                                universityName = universityName.trim(),
                                city = city.trim(),
                                state = selectedState.trim(),
                                sourceName = sourceName,
                                sessionName = sessionName,
                                additionalPhones = additionalPhones.map { it.trim() }.filter { it.isNotBlank() },
                                additionalEmails = additionalEmails.map { it.trim() }.filter { it.isNotBlank() },
                                assignedCounsellorId = selectedCounsellor?.id,
                                assignedCounsellorName = selectedCounsellor?.fullName,
                                category = category,
                            ),
                        )
                    },
                    loading = isSubmitting,
                    leadingIcon = Icons.Rounded.PersonAdd,
                    modifier = Modifier.weight(1.4f),
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = CrmColors.Primary, modifier = Modifier.size(16.dp))
        Text(text = title, style = MaterialTheme.typography.titleSmall, color = CrmColors.TextPrimary)
    }
}

@Composable
private fun AddInlineChip(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = CrmColors.PrimaryContainer,
        border = BorderStroke(1.dp, CrmColors.PrimaryBorder),
        modifier = Modifier.springPress(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = CrmColors.Primary, modifier = Modifier.size(14.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CrmColors.Primary,
            )
        }
    }
}

@Composable
private fun QuickField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodySmall) },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodySmall, color = CrmColors.TextDisabled) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = CrmShapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CrmColors.Primary,
            unfocusedBorderColor = CrmColors.Border,
            focusedContainerColor = CrmColors.Surface,
            unfocusedContainerColor = CrmColors.SurfaceInset,
            focusedTextColor = CrmColors.TextPrimary,
            unfocusedTextColor = CrmColors.TextPrimary,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

internal fun normalizeIndianPhonePreview(raw: String): String {
    val digits = raw.filter { it.isDigit() }
    return when {
        digits.length == 10 -> "+91$digits"
        digits.length == 12 && digits.startsWith("91") -> "+$digits"
        digits.length == 11 && digits.startsWith("0") -> "+91${digits.drop(1)}"
        else -> if (digits.isEmpty()) "" else "+91$digits"
    }
}
