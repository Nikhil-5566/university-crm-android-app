package com.university.crm.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone
import com.university.crm.ui.theme.springPress

/**
 * Primary solid spring-animated button with >= 48dp accessible touch height,
 * soft tinted shadow, and built-in loading indicator.
 */
@Composable
fun SpringButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    containerColor: Color = CrmColors.Primary,
    contentColor: Color = CrmColors.OnPrimary,
    shape: Shape = RoundedCornerShape(14.dp),
    height: Dp = 50.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
) {
    val isInteractive = enabled && !loading
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor by animateColorAsState(
        targetValue = if (enabled) containerColor else CrmColors.SurfaceInset,
        animationSpec = CrmMotion.snappySpec(),
        label = "springButtonBg",
    )
    val fgColor by animateColorAsState(
        targetValue = if (enabled) contentColor else CrmColors.TextDisabled,
        animationSpec = CrmMotion.snappySpec(),
        label = "springButtonFg",
    )

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = CrmSpacing.MinTouchTarget)
            .height(height)
            .springPress(
                enabled = isInteractive,
                pressedScale = 0.96f,
                interactionSource = interactionSource,
                onClick = onClick,
            )
            .shadow(
                elevation = if (enabled) 4.dp else 0.dp,
                shape = shape,
                ambientColor = CrmColors.ShadowSpot,
                spotColor = CrmColors.ShadowSpot,
            ),
        shape = shape,
        color = bgColor,
        contentColor = fgColor,
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = fgColor,
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!loading && trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/**
 * Secondary outlined spring-animated button for daylight card actions.
 */
@Composable
fun SpringOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null,
    borderColor: Color = CrmColors.BorderStrong,
    contentColor: Color = CrmColors.TextPrimary,
    containerColor: Color = CrmColors.Surface,
    shape: Shape = RoundedCornerShape(14.dp),
    height: Dp = 48.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
) {
    val isInteractive = enabled && !loading
    val fgColor by animateColorAsState(
        targetValue = if (enabled) contentColor else CrmColors.TextDisabled,
        animationSpec = CrmMotion.snappySpec(),
        label = "springOutlinedFg",
    )

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = CrmSpacing.MinTouchTarget)
            .height(height)
            .springPress(
                enabled = isInteractive,
                pressedScale = 0.96f,
                onClick = onClick,
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, if (enabled) borderColor else CrmColors.Border),
        contentColor = fgColor,
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = fgColor,
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fgColor,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Tactile circular/rounded icon button with >= 48dp accessible hit area.
 */
@Composable
fun SpringIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = CrmColors.TextPrimary,
    containerColor: Color = CrmColors.Surface,
    borderColor: Color? = CrmColors.Border,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    shape: Shape = CircleShape,
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = CrmSpacing.MinTouchTarget, minHeight = CrmSpacing.MinTouchTarget)
            .springPress(
                enabled = enabled,
                pressedScale = 0.88f,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(size),
            shape = shape,
            color = if (enabled) containerColor else CrmColors.SurfaceInset,
            border = borderColor?.let { BorderStroke(1.dp, it) },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = if (enabled) tint else CrmColors.TextDisabled,
                    modifier = Modifier.size(iconSize),
                )
            }
        }
    }
}

/**
 * Selectable spring pill chip with snappy color/border transitions and bounce scale.
 */
@Composable
fun SpringChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    count: Int? = null,
    tone: SemanticTone = SemanticTone.PRIMARY,
    enabled: Boolean = true,
) {
    val toneColors = tone.colors
    val bgColor by animateColorAsState(
        targetValue = if (selected) toneColors.container else CrmColors.Surface,
        animationSpec = CrmMotion.snappySpec(),
        label = "chipBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) toneColors.border else CrmColors.Border,
        animationSpec = CrmMotion.snappySpec(),
        label = "chipBorder",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) toneColors.content else CrmColors.TextSecondary,
        animationSpec = CrmMotion.snappySpec(),
        label = "chipFg",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = CrmMotion.BouncySpring,
        label = "chipScale",
    )

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 36.dp)
            .springPress(
                enabled = enabled,
                pressedScale = 0.94f,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(20.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
            )
            if (count != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .padding(vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) toneColors.solid else CrmColors.TextTertiary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Horizontally scrollable row of spring filter chips with consistent 8dp touch spacing.
 */
@Composable
fun FilterChipRow(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    counts: Map<Int, Int> = emptyMap(),
    contentPadding: PaddingValues = PaddingValues(horizontal = CrmSpacing.ScreenHorizontal),
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(CrmSpacing.MinTouchGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, label ->
            SpringChip(
                label = label,
                selected = index == selectedIndex,
                count = counts[index],
                onClick = { onSelect(index) },
            )
        }
    }
}
