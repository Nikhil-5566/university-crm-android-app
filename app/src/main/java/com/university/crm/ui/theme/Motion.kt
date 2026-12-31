package com.university.crm.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Spring physics specification library for the University CRM app.
 * Every interaction, navigation transition, card press, badge, sheet,
 * and list entrance should use these shared spring specs so the UI
 * feels consistently responsive, buoyant, and tactile.
 */
object CrmMotion {
    /** Playful tactile press & badges. */
    val BouncySpring: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    /** Tabs, chips, switches, and bottom nav bar indicator. */
    val SnappySpring: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessHigh,
    )

    /** Bottom sheets, cards, dialogs, and screen transitions. */
    val SmoothSpring: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    /** Staggered list entrances, counters, and metric reveals. */
    val GentleSpring: SpringSpec<Float> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow,
    )

    /** Generic typed helper for bouncy spring animations (Color, Dp, Float, etc.). */
    fun <T> bouncySpec(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    /** Generic typed helper for snappy spring animations. */
    fun <T> snappySpec(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessHigh,
    )

    /** Generic typed helper for smooth spring animations. */
    fun <T> smoothSpec(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    /** Generic typed helper for gentle spring animations. */
    fun <T> gentleSpec(): SpringSpec<T> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessLow,
    )

    /** Smooth IntOffset spring for slide transitions & nav pills. */
    val IntOffsetSmooth: SpringSpec<IntOffset> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    /** Snappy IntOffset spring for tab & chip sliding indicators. */
    val IntOffsetSnappy: SpringSpec<IntOffset> = spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessHigh,
    )

    /** Smooth IntSize spring for expandable cards and accordions. */
    val IntSizeSmooth: SpringSpec<IntSize> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    /** Standard stagger step delay in milliseconds between list items. */
    const val StaggerStepMs: Int = 45
    const val MaxStaggerItems: Int = 10
}

/**
 * Tactile spring scale modifier that shrinks smoothly while pressed and
 * springs back using [CrmMotion.BouncySpring], with optional subtle haptic feedback.
 */
fun Modifier.springPress(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    hapticEnabled: Boolean = true,
    interactionSource: MutableInteractionSource? = null,
    onClick: (() -> Unit)? = null,
): Modifier = composed {
    val resolvedSource = interactionSource ?: remember { MutableInteractionSource() }
    val isPressed by resolvedSource.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = CrmMotion.BouncySpring,
        label = "springPressScale",
    )

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            enabled = enabled,
            interactionSource = resolvedSource,
            indication = null,
            onClick = {
                if (hapticEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            },
        )
    } else {
        Modifier
    }

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(clickModifier)
}
