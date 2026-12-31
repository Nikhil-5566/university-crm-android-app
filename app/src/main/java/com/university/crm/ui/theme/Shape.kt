package com.university.crm.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Corner radii, spacing scale, and elevation tiers for the University CRM UI.
 */
val CrmShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

object CrmSpacing {
    val Xxs = 2.dp
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 20.dp
    val Xxl = 24.dp
    val Xxxl = 32.dp

    // Lowercase aliases (distinct @JvmName to avoid JVM getter clash with PascalCase)
    @get:JvmName("getXxsDp") val xxs = Xxs
    @get:JvmName("getXsDp") val xs = Xs
    @get:JvmName("getSmDp") val sm = Sm
    @get:JvmName("getMdDp") val md = Md
    @get:JvmName("getLgDp") val lg = Lg
    @get:JvmName("getXlDp") val xl = Xl
    @get:JvmName("getXxlDp") val xxl = Xxl
    @get:JvmName("getXxxlDp") val xxxl = Xxxl

    /** Minimum accessible touch target per Material / ui-ux-pro-max rules. */
    val MinTouchTarget = 48.dp
    val MinTouchGap = 8.dp
    val CardPadding = 16.dp
    val ScreenHorizontal = 16.dp
    val BottomNavHeight = 68.dp
}

object CrmElevation {
    val Flat = 0.dp
    val Card = 2.dp
    val Floating = 6.dp
    val NavBar = 10.dp
    val Modal = 14.dp
}

// PascalCase compatibility aliases on Material 3 Shapes
val Shapes.ExtraSmall get() = extraSmall
val Shapes.Small get() = small
val Shapes.Medium get() = medium
val Shapes.Large get() = large
val Shapes.ExtraLarge get() = extraLarge
