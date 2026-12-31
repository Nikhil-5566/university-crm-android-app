package com.university.crm.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Composition local providing direct access to [CrmColors] tokens.
 */
val LocalCrmColors = staticCompositionLocalOf { CrmColors }

/**
 * Convenient accessor matching MaterialTheme conventions.
 */
object CrmTheme {
    val colors: CrmColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCrmColors.current
}

/**
 * Root theme for the University Lead Management & Counselling CRM app.
 *
 * STRICTLY LIGHT MODE: this composable intentionally ignores system theme
 * settings and always renders with [CrmLightColorScheme] on daylight surfaces.
 */
@Composable
fun UniversityCrmTheme(
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalCrmColors provides CrmColors,
        LocalTextStyle provides CrmTypography.bodyMedium,
    ) {
        MaterialTheme(
            colorScheme = CrmLightColorScheme,
            typography = CrmTypography,
            shapes = CrmShapes,
            content = content,
        )
    }
}
