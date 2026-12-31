package com.university.crm.ui.catalog

import androidx.compose.animation.core.animateIntAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.core.model.EmiPolicyType
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone
import kotlin.math.roundToLong

@Composable
fun EmiCalculatorScreen(
    container: AppContainer,
    onBack: () -> Unit,
    initialUniversityId: String? = null,
    initialLeadId: String? = null,
    modifier: Modifier = Modifier,
) {
    val vm: CatalogViewModel = viewModel(factory = CatalogViewModel.factory(container.repository))
    val universities by vm.universities.collectAsState()
    val savedPitches by vm.savedFeePitches.collectAsState()
    val leads by vm.leads.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessages()
        }
    }

    var selectedUnivId by remember(universities, initialUniversityId) {
        mutableStateOf(
            initialUniversityId
                ?: universities.firstOrNull()?.id
                ?: "",
        )
    }
    val selectedUniv = universities.firstOrNull { it.id == selectedUnivId } ?: universities.firstOrNull()
    val selectedCourse = selectedUniv?.courses?.firstOrNull()
    var selectedTerm by remember { mutableStateOf("full_payment") }
    var selectedPartnerIdx by remember { mutableIntStateOf(0) }
    var selectedTenureMonths by remember { mutableIntStateOf(12) }
    var downPaymentFraction by remember { mutableFloatStateOf(0.10f) }

    val baseFee = when (selectedTerm) {
        "annual" -> selectedCourse?.feeStructure?.annualFeeInr ?: 90_000L
        "semester" -> selectedCourse?.feeStructure?.tuitionFeePerSemInr ?: 45_000L
        else -> selectedCourse?.feeStructure?.fullPaymentFeeInr ?: 180_000L
    }
    val cashback = selectedCourse?.feeStructure?.cashbackAvailableInr ?: 0L
    val downPaymentInr = (baseFee * downPaymentFraction).roundToLong()

    val partners = selectedUniv?.emiPolicy?.partners.orEmpty()
    val activePartner = partners.getOrNull(selectedPartnerIdx) ?: partners.firstOrNull()
    val availableTenures = activePartner?.availableTenures?.ifEmpty { listOf(6, 9, 12, 18, 24) }
        ?: listOf(6, 9, 12, 18, 24)

    LaunchedEffect(activePartner) {
        if (selectedTenureMonths !in availableTenures) {
            selectedTenureMonths = availableTenures.first()
        }
    }

    val calculation = remember(baseFee, downPaymentInr, cashback, selectedTenureMonths, activePartner) {
        CatalogViewModel.calculateEmi(
            baseFeeInr = baseFee,
            downPaymentInr = downPaymentInr,
            cashbackInr = cashback,
            tenureMonths = selectedTenureMonths,
            partner = activePartner,
        )
    }

    val animatedMonthly by animateIntAsState(
        targetValue = calculation.monthlyInstallmentInr.toInt(),
        animationSpec = CrmMotion.bouncySpec(),
        label = "emi_monthly_spring",
    )

    val policyLabels = remember {
        listOf(
            "Amrita", "NMIMS", "CUOL", "Amity", "DYP Pune", "UPES", "LPU", "Shoolini",
            "Sharda", "UU", "GLA", "VGU", "DYP Mumbai", "Galgotias", "KUK", "Andhra",
            "Parul", "MUJ", "SMU",
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "EMI & Fee Calculator",
                subtitle = "19-university loan policies & live fee pitches",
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
                StaggeredSpringItem(index = 0) {
                    SpringCard(
                        containerColor = CrmColors.PrimaryTint,
                        borderColor = CrmColors.Primary.copy(alpha = 0.25f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = if (selectedUniv?.emiPolicy?.policyType == EmiPolicyType.NO_LOAN) {
                                        "Direct Self-Pay Amount"
                                    } else {
                                        "Estimated Monthly Installment"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrmColors.PrimaryDark,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${formatCatalogInr(animatedMonthly.toLong())}/mo",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CrmColors.Primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            StatusBadge(
                                label = if (calculation.isZeroCost) "0% NO-COST" else "${activePartner?.roiPercent ?: 0.0}% ROI",
                                tone = if (calculation.isZeroCost) SemanticTone.SUCCESS else SemanticTone.INFO,
                                showDot = false,
                                icon = Icons.Rounded.Calculate,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Financed: ${formatCatalogInr(calculation.principalInr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                            Text(
                                text = "Net Payable: ${formatCatalogInr(calculation.netPayableInr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }

            item {
                StaggeredSpringItem(index = 1) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Select University (19 Policy Catalog)",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(universities, key = { it.id }) { univ ->
                                SpringChip(
                                    label = univ.name,
                                    selected = univ.id == selectedUniv?.id,
                                    onClick = {
                                        selectedUnivId = univ.id
                                        selectedPartnerIdx = 0
                                    },
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Supported policies: ${policyLabels.joinToString(", ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrmColors.TextMuted,
                        )
                        selectedUniv?.emiPolicy?.let { policy ->
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusBadge(
                                label = policy.policyType.displayName,
                                tone = when (policy.policyType) {
                                    EmiPolicyType.NO_LOAN -> SemanticTone.WARNING
                                    EmiPolicyType.MATRIX -> SemanticTone.ACCENT
                                    EmiPolicyType.STANDARD -> SemanticTone.SUCCESS
                                },
                                showDot = false,
                            )
                        }
                    }
                }
            }

            item {
                StaggeredSpringItem(index = 2) {
                    SpringCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Payment Term",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "full_payment" to "Full",
                                "annual" to "Annual",
                                "semester" to "Semester",
                            ).forEach { (key, label) ->
                                SpringChip(
                                    label = label,
                                    selected = selectedTerm == key,
                                    onClick = { selectedTerm = key },
                                )
                            }
                        }

                        if (partners.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Loan Partner",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(partners) { idx, partner ->
                                    SpringChip(
                                        label = partner.partnerName,
                                        selected = idx == selectedPartnerIdx,
                                        onClick = { selectedPartnerIdx = idx },
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Tenure: $selectedTenureMonths months",
                            style = MaterialTheme.typography.titleSmall,
                            color = CrmColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(availableTenures) { tenure ->
                                SpringChip(
                                    label = "${tenure}m",
                                    selected = selectedTenureMonths == tenure,
                                    onClick = { selectedTenureMonths = tenure },
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Down Payment (${(downPaymentFraction * 100).toInt()}%)",
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = formatCatalogInr(downPaymentInr),
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.Primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Slider(
                            value = downPaymentFraction,
                            onValueChange = { downPaymentFraction = it },
                            valueRange = 0f..0.5f,
                            colors = SliderDefaults.colors(
                                thumbColor = CrmColors.Primary,
                                activeTrackColor = CrmColors.Primary,
                                inactiveTrackColor = CrmColors.Border,
                            ),
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Processing Fee: ${formatCatalogInr(calculation.processingFeeInr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                            Text(
                                text = "Stamp Duty: ${formatCatalogInr(calculation.stampDutyInr)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        SpringButton(
                            text = "Save Fee Pitch Snapshot",
                            onClick = {
                                val targetUniv = selectedUniv ?: return@SpringButton
                                val targetLeadId = initialLeadId ?: leads.firstOrNull()?.summary?.id ?: "lead-demo"
                                vm.saveFeePitch(
                                    leadId = targetLeadId,
                                    university = targetUniv,
                                    course = selectedCourse,
                                    paymentTerm = selectedTerm,
                                    calc = calculation,
                                    partner = activePartner,
                                )
                            },
                            leadingIcon = Icons.Rounded.BookmarkAdd,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (savedPitches.isNotEmpty()) {
                item {
                    Text(
                        text = "Saved Fee Pitches (${savedPitches.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = CrmColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                itemsIndexed(savedPitches, key = { _, p -> p.id }) { idx, pitch ->
                    StaggeredSpringItem(index = idx) {
                        SpringCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${pitch.universityName} • ${pitch.courseName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrmColors.TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "Term: ${pitch.paymentTerm} • ${pitch.createdAt}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                }
                                StatusBadge(
                                    label = if (pitch.emiEnabled) "${pitch.emiTenureMonths ?: 0}m EMI" else "Direct",
                                    tone = if (pitch.emiEnabled) SemanticTone.SUCCESS else SemanticTone.INFO,
                                    showDot = false,
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (pitch.emiEnabled && pitch.emiMonthlyInr != null) {
                                    "Net ${formatCatalogInr(pitch.netPayableInr)} • ${formatCatalogInr(pitch.emiMonthlyInr)}/mo (${pitch.emiPartnerName.orEmpty()})"
                                } else {
                                    "Net Payable: ${formatCatalogInr(pitch.netPayableInr)}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.Primary,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}
