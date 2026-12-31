package com.university.crm.ui.catalog

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.university.crm.core.data.AppContainer
import com.university.crm.core.model.Course
import com.university.crm.core.model.CourseBrochure
import com.university.crm.core.model.University
import com.university.crm.ui.components.CrmSearchBar
import com.university.crm.ui.components.EmptyState
import com.university.crm.ui.components.FilterChipRow
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone

@Composable
fun CatalogScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenEmiCalculator: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val vm: CatalogViewModel = viewModel(factory = CatalogViewModel.factory(container.repository))
    val universities by vm.universities.collectAsState()
    val feedback by vm.feedbackMessage.collectAsState()

    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedCoursePair by remember { mutableStateOf<Pair<University, Course>?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearMessages()
        }
    }

    val filteredUniversities = remember(universities, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) universities
        else universities.filter { univ ->
            univ.name.lowercase().contains(q) ||
                univ.location.lowercase().contains(q) ||
                univ.accreditations.any { it.name.lowercase().contains(q) || it.shortCode.lowercase().contains(q) } ||
                univ.courses.any { it.name.lowercase().contains(q) || it.code.lowercase().contains(q) }
        }
    }

    val allBrochures = remember(filteredUniversities) {
        filteredUniversities.flatMap { univ ->
            univ.courses.flatMap { course ->
                course.brochures.map { brochure -> Triple(univ, course, brochure) }
            }
        }
    }

    val certUniversities = remember(filteredUniversities) {
        filteredUniversities.filter { it.sampleCertificate != null }
    }

    val tabs = listOf("Programs", "Brochures", "Certificates")
    val counts = listOf(
        filteredUniversities.sumOf { it.courses.size },
        allBrochures.size,
        certUniversities.size,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = CrmColors.Canvas,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SpringTopBar(
                title = "Academic Catalog",
                subtitle = "${universities.size} universities • Accreditations, fees & assets",
                onBackClick = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                CrmSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Search university, course, NAAC/UGC...",
                )
                Spacer(modifier = Modifier.height(10.dp))
                FilterChipRow(
                    items = tabs,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    counts = counts,
                    contentPadding = PaddingValues(0.dp),
                )
            }

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(CrmMotion.snappySpec()) togetherWith fadeOut(CrmMotion.snappySpec())
                },
                label = "catalog_tab",
            ) { tab ->
                when (tab) {
                    0 -> ProgramsTabList(
                        universities = filteredUniversities,
                        onSelectCourse = { u, c -> selectedCoursePair = u to c },
                        onOpenEmi = onOpenEmiCalculator,
                    )
                    1 -> BrochuresTabList(
                        brochures = allBrochures,
                        onPreview = { name -> vm.showMessage("Streaming PDF preview: $name") },
                    )
                    else -> CertificatesTabList(
                        universities = certUniversities,
                        onPreview = { name -> vm.showMessage("Opening certificate preview: $name") },
                    )
                }
            }
        }
    }

    selectedCoursePair?.let { (university, course) ->
        CourseDetailSheet(
            course = course,
            university = university,
            onDismiss = { selectedCoursePair = null },
            onSharePitch = {
                selectedCoursePair = null
                onOpenEmiCalculator(university.id)
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgramsTabList(
    universities: List<University>,
    onSelectCourse: (University, Course) -> Unit,
    onOpenEmi: (String) -> Unit,
) {
    if (universities.isEmpty()) {
        EmptyState(
            title = "No matching universities",
            subtitle = "Try clearing your search filter to browse all programs.",
            icon = Icons.Rounded.School,
            modifier = Modifier.padding(24.dp),
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(universities, key = { _, u -> u.id }) { idx, univ ->
            StaggeredSpringItem(index = idx) {
                SpringCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CrmColors.PrimaryTint),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = CrmColors.Primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = univ.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = CrmColors.TextMuted,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${univ.location} • ${univ.code}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrmColors.TextSecondary,
                                )
                            }
                        }
                        StatusBadge(
                            label = univ.emiPolicy?.policyType?.code?.uppercase() ?: "STD",
                            tone = SemanticTone.INFO,
                            showDot = false,
                        )
                    }

                    if (univ.accreditations.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Approved By",
                            style = MaterialTheme.typography.labelSmall,
                            color = CrmColors.TextMuted,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            univ.accreditations.forEach { badge ->
                                StatusBadge(
                                    label = badge.shortCode,
                                    tone = SemanticTone.SUCCESS,
                                    showDot = false,
                                    icon = Icons.Rounded.Verified,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    univ.courses.forEach { course ->
                        SpringCard(
                            onClick = { onSelectCourse(univ, course) },
                            containerColor = CrmColors.SurfaceSubtle,
                            borderColor = CrmColors.Border,
                            elevation = 0.dp,
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = course.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrmColors.TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = "${course.level} • ${course.durationYears} yrs • ${course.feeStructure.semesters} semesters",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrmColors.TextSecondary,
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = formatCatalogInr(course.feeStructure.fullPaymentFeeInr),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrmColors.Primary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Full Fee",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrmColors.TextMuted,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    SpringOutlinedButton(
                        text = "Open EMI Calculator",
                        onClick = { onOpenEmi(univ.id) },
                        leadingIcon = Icons.Rounded.Calculate,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun BrochuresTabList(
    brochures: List<Triple<University, Course, CourseBrochure>>,
    onPreview: (String) -> Unit,
) {
    if (brochures.isEmpty()) {
        EmptyState(
            title = "No brochures uploaded",
            subtitle = "Course PDF brochures (up to 500 MB streaming) appear here.",
            icon = Icons.Rounded.MenuBook,
            modifier = Modifier.padding(24.dp),
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemsIndexed(brochures, key = { _, item -> item.third.id }) { idx, (univ, course, brochure) ->
            StaggeredSpringItem(index = idx) {
                SpringCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CrmColors.DangerTint),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = null,
                                tint = CrmColors.Danger,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = brochure.fileName,
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "${univ.name} • ${course.code}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(
                                    label = "${String.format("%.1f", brochure.fileSizeMb)} MB PDF",
                                    tone = SemanticTone.INFO,
                                    showDot = false,
                                )
                                StatusBadge(
                                    label = "Max ${brochure.maxAllowedMb} MB",
                                    tone = SemanticTone.NEUTRAL,
                                    showDot = false,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SpringButton(
                        text = "Stream Preview",
                        onClick = { onPreview(brochure.fileName) },
                        leadingIcon = Icons.Rounded.Description,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun CertificatesTabList(
    universities: List<University>,
    onPreview: (String) -> Unit,
) {
    if (universities.isEmpty()) {
        EmptyState(
            title = "No sample certificates",
            subtitle = "Approved university sample certificates (up to 25 MB) appear here.",
            icon = Icons.Rounded.WorkspacePremium,
            modifier = Modifier.padding(24.dp),
        )
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemsIndexed(universities, key = { _, u -> u.id }) { idx, univ ->
            val cert = univ.sampleCertificate ?: return@itemsIndexed
            StaggeredSpringItem(index = idx) {
                SpringCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(CrmColors.WarningTint),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = CrmColors.Warning,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = univ.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = cert.fileName,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextSecondary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusBadge(
                                label = "${String.format("%.1f", cert.fileSizeMb)} MB • ${cert.contentType.substringAfterLast('/').uppercase()}",
                                tone = SemanticTone.ACCENT,
                                showDot = false,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SpringOutlinedButton(
                        text = "Preview Sample Certificate",
                        onClick = { onPreview(cert.fileName) },
                        leadingIcon = Icons.Rounded.WorkspacePremium,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
