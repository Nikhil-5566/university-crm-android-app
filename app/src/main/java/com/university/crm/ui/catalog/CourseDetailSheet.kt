package com.university.crm.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.university.crm.core.model.Course
import com.university.crm.core.model.University
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringSheet
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.SemanticTone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CourseDetailSheet(
    course: Course,
    university: University,
    onDismiss: () -> Unit,
    onSharePitch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SpringSheet(
        onDismissRequest = onDismiss,
        title = course.name,
        subtitle = "${university.name} • ${course.level} • ${course.durationYears} yrs",
        modifier = modifier,
    ) {
        if (university.accreditations.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                university.accreditations.forEach { badge ->
                    StatusBadge(
                        label = badge.shortCode,
                        tone = SemanticTone.SUCCESS,
                        showDot = false,
                        icon = Icons.Rounded.Verified,
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        Text(
            text = "Eligibility",
            style = MaterialTheme.typography.titleSmall,
            color = CrmColors.TextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = course.eligibility,
            style = MaterialTheme.typography.bodyMedium,
            color = CrmColors.TextSecondary,
        )

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Fee Breakdown (INR)",
            style = MaterialTheme.typography.titleSmall,
            color = CrmColors.TextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        SpringCard(
            containerColor = CrmColors.SurfaceSubtle,
            elevation = 0.dp,
            contentPadding = PaddingValues(14.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            FeeBreakdownRow("Registration Fee", formatCatalogInr(course.feeStructure.registrationFeeInr))
            FeeBreakdownRow("Exam Fee (per term)", formatCatalogInr(course.feeStructure.examFeeInr))
            FeeBreakdownRow("Tuition Fee (per sem)", formatCatalogInr(course.feeStructure.tuitionFeePerSemInr))
            FeeBreakdownRow("Annual Plan", formatCatalogInr(course.feeStructure.annualFeeInr))
            FeeBreakdownRow(
                "Full Payment Plan",
                formatCatalogInr(course.feeStructure.fullPaymentFeeInr),
                emphasize = true,
            )
            if (course.feeStructure.cashbackAvailableInr > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                StatusBadge(
                    label = "Cashback up to ${formatCatalogInr(course.feeStructure.cashbackAvailableInr)}",
                    tone = SemanticTone.SUCCESS,
                    showDot = false,
                )
            }
        }

        if (course.brochures.isNotEmpty()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Course Brochures (${course.brochures.size})",
                style = MaterialTheme.typography.titleSmall,
                color = CrmColors.TextPrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            course.brochures.forEach { brochure ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CrmColors.DangerTint)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = brochure.fileName,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    StatusBadge(
                        label = "${String.format("%.1f", brochure.fileSizeMb)} MB",
                        tone = SemanticTone.DANGER,
                        showDot = false,
                        icon = Icons.Rounded.PictureAsPdf,
                    )
                }
            }
        }

        university.sampleCertificate?.let { cert ->
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CrmColors.WarningTint)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Sample Certificate: ${cert.fileName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CrmColors.TextPrimary,
                    modifier = Modifier.weight(1f),
                )
                StatusBadge(
                    label = "${String.format("%.1f", cert.fileSizeMb)} MB",
                    tone = SemanticTone.WARNING,
                    showDot = false,
                    icon = Icons.Rounded.WorkspacePremium,
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        SpringButton(
            text = "Share Fee Pitch & EMI",
            onClick = onSharePitch,
            leadingIcon = Icons.Rounded.Calculate,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun FeeBreakdownRow(
    label: String,
    value: String,
    emphasize: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (emphasize) CrmColors.TextPrimary else CrmColors.TextSecondary,
            fontWeight = if (emphasize) FontWeight.SemiBold else FontWeight.Normal,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = if (emphasize) CrmColors.Primary else CrmColors.TextPrimary,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
        )
    }
}
