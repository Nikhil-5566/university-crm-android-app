package com.university.crm.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmElevation
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone
import com.university.crm.ui.theme.springPress
import kotlinx.coroutines.delay

/**
 * Pure white elevated card with hairline slate border, soft ambient tinted shadow,
 * and optional spring press physics when [onClick] is provided.
 */
@Composable
fun SpringCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(16.dp),
    containerColor: Color = CrmColors.Surface,
    borderColor: Color = CrmColors.Border,
    borderWidth: Dp = 1.dp,
    elevation: Dp = CrmElevation.Card,
    contentPadding: Dp = CrmSpacing.CardPadding,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val animatedElevation by animateDpAsState(
        targetValue = if (onClick != null && isPressed && enabled) 0.dp else elevation,
        animationSpec = CrmMotion.smoothSpec(),
        label = "springCardElevation",
    )
    val animatedBorder by animateColorAsState(
        targetValue = if (onClick != null && isPressed && enabled) CrmColors.PrimaryBorder else borderColor,
        animationSpec = CrmMotion.snappySpec(),
        label = "springCardBorder",
    )

    val pressModifier = if (onClick != null) {
        Modifier.springPress(
            enabled = enabled,
            pressedScale = 0.975f,
            interactionSource = interactionSource,
            onClick = onClick,
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .then(pressModifier)
            .shadow(
                elevation = animatedElevation,
                shape = shape,
                ambientColor = CrmColors.ShadowAmbient,
                spotColor = CrmColors.ShadowSpot,
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(borderWidth, animatedBorder),
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content,
        )
    }
}

/**
 * Staggered spring entrance wrapper for list cards, dashboard widgets, and hub tiles.
 */
@Composable
fun StaggeredSpringItem(
    index: Int,
    modifier: Modifier = Modifier,
    initialOffsetY: Float = 28f,
    stepDelayMs: Int = CrmMotion.StaggerStepMs,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val cappedIndex = index.coerceIn(0, CrmMotion.MaxStaggerItems)
        if (cappedIndex > 0) {
            delay((cappedIndex * stepDelayMs).toLong())
        }
        visible = true
    }

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = CrmMotion.SmoothSpring,
        label = "staggerAlpha",
    )
    val offsetY by animateFloatAsState(
        targetValue = if (visible) 0f else initialOffsetY,
        animationSpec = CrmMotion.GentleSpring,
        label = "staggerOffsetY",
    )
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.96f,
        animationSpec = CrmMotion.BouncySpring,
        label = "staggerScale",
    )

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha
            translationY = offsetY
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}

/**
 * KPI metric tile with spring-animated integer counter or text value,
 * soft tinted icon container, and optional trend badge.
 */
@Composable
fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tone: SemanticTone = SemanticTone.PRIMARY,
    trendText: String? = null,
    trendTone: SemanticTone = SemanticTone.SUCCESS,
    subtitle: String? = null,
    numericTarget: Int? = null,
    valuePrefix: String = "",
    valueSuffix: String = "",
    onClick: (() -> Unit)? = null,
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(numericTarget) { started = true }

    val animatedNumber by animateIntAsState(
        targetValue = if (started && numericTarget != null) numericTarget else 0,
        animationSpec = CrmMotion.gentleSpec(),
        label = "metricCounter",
    )
    val displayValue = if (numericTarget != null) {
        "$valuePrefix$animatedNumber$valueSuffix"
    } else {
        value
    }

    val toneColors = tone.colors

    SpringCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(toneColors.container),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = toneColors.solid,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            if (trendText != null) {
                StatusBadge(
                    label = trendText,
                    tone = trendTone,
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = displayValue,
            style = MaterialTheme.typography.headlineMedium,
            color = CrmColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = CrmColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = CrmColors.TextTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Tactile CRM list row card with leading icon/avatar, title, subtitle,
 * trailing badge or custom content, and spring press feedback.
 */
@Composable
fun SpringListItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    leadingTone: SemanticTone = SemanticTone.PRIMARY,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    showChevron: Boolean = false,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    SpringCard(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CrmSpacing.MinTouchTarget),
        onClick = onClick,
        enabled = enabled,
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(12.dp))
            } else if (leadingIcon != null) {
                val colors = leadingTone.colors
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.container),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = colors.solid,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (enabled) CrmColors.TextPrimary else CrmColors.TextDisabled,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = CrmColors.TextTertiary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingContent()
            }

            if (showChevron) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = CrmColors.TextDisabled,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
