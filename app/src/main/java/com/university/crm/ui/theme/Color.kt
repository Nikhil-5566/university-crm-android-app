package com.university.crm.ui.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Strictly light-mode palette for the University CRM Android app.
 *
 * Inspired by clean enterprise SaaS/CRM light guidelines:
 * airy cool canvas, pure white elevated cards, hairline slate borders,
 * deep royal-blue primary actions, and soft pastel semantic badges with
 * WCAG AA (>= 4.5:1) text contrast.
 *
 * NO dark-mode tokens exist anywhere in this theme by design.
 */
object CrmColors {
    // Canvas & Surfaces
    val Canvas = Color(0xFFF6F8FC)
    val CanvasAlt = Color(0xFFF8FAFC)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceElevated = Color(0xFFFFFFFF)
    val SurfaceInset = Color(0xFFF1F5F9)
    val SurfaceHover = Color(0xFFEFF4FB)

    // Borders & Dividers
    val Border = Color(0xFFE2E8F0)
    val BorderSubtle = Color(0xFFEDF2F7)
    val BorderStrong = Color(0xFFCBD5E1)
    val FocusRing = Color(0xFF93C5FD)

    // Primary Brand (Royal Blue)
    val Primary = Color(0xFF2563EB)
    val PrimaryPressed = Color(0xFF1D4ED8)
    val PrimaryContainer = Color(0xFFEFF6FF)
    val PrimaryBorder = Color(0xFFBFDBFE)
    val OnPrimary = Color(0xFFFFFFFF)
    val OnPrimaryContainer = Color(0xFF1E40AF)

    // Secondary Accent (Refined Indigo)
    val Accent = Color(0xFF4F46E5)
    val AccentPressed = Color(0xFF4338CA)
    val AccentContainer = Color(0xFFEEF2FF)
    val AccentBorder = Color(0xFFC7D2FE)
    val OnAccentContainer = Color(0xFF3730A3)

    // Text Hierarchy
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF475569)
    val TextTertiary = Color(0xFF64748B)
    val TextMuted = TextTertiary
    val TextDisabled = Color(0xFF94A3B8)
    val TextOnBrand = Color(0xFFFFFFFF)

    // Compatibility surface/tint aliases
    val SurfaceSubtle = SurfaceInset
    val PrimaryDark = PrimaryPressed
    val PrimarySurface = PrimaryContainer
    val PrimaryTint = PrimaryContainer
    val AccentSurface = AccentContainer
    val AccentTint = AccentContainer
    val SuccessSurface = Color(0xFFECFDF5)
    val SuccessTint = Color(0xFFECFDF5)
    val WarningSurface = Color(0xFFFFFBEB)
    val WarningTint = Color(0xFFFFFBEB)
    val DangerSurface = Color(0xFFFFF1F2)
    val DangerTint = Color(0xFFFFF1F2)
    val InfoSurface = Color(0xFFF0F9FF)
    val InfoTint = Color(0xFFF0F9FF)

    // Semantic: Success (Emerald)
    val Success = Color(0xFF059669)
    val SuccessText = Color(0xFF047857)
    val SuccessContainer = Color(0xFFECFDF5)
    val SuccessBorder = Color(0xFFA7F3D0)

    // Semantic: Warning (Amber)
    val Warning = Color(0xFFD97706)
    val WarningText = Color(0xFFB45309)
    val WarningContainer = Color(0xFFFFFBEB)
    val WarningBorder = Color(0xFFFDE68A)

    // Semantic: Danger (Rose)
    val Danger = Color(0xFFE11D48)
    val DangerText = Color(0xFFBE123C)
    val DangerContainer = Color(0xFFFFF1F2)
    val DangerBorder = Color(0xFFFECDD3)

    // Semantic: Info (Sky)
    val Info = Color(0xFF0284C7)
    val InfoText = Color(0xFF0369A1)
    val InfoContainer = Color(0xFFF0F9FF)
    val InfoBorder = Color(0xFFBAE6FD)

    // Semantic: Neutral (Slate)
    val Neutral = Color(0xFF64748B)
    val NeutralText = Color(0xFF475569)
    val NeutralContainer = Color(0xFFF8FAFC)
    val NeutralBorder = Color(0xFFE2E8F0)

    // Tinted Ambient Shadows (soft blue-slate instead of harsh black)
    val ShadowAmbient = Color(0x140F172A)
    val ShadowSpot = Color(0x1A1E3A8A)
    val Scrim = Color(0x520F172A)

    // Shimmer Skeleton
    val SkeletonBase = Color(0xFFE2E8F0)
    val SkeletonHighlight = Color(0xFFF8FAFC)
}

@Immutable
data class SemanticToneColors(
    val solid: Color,
    val content: Color,
    val container: Color,
    val border: Color,
)

enum class SemanticTone {
    PRIMARY,
    ACCENT,
    SUCCESS,
    WARNING,
    DANGER,
    INFO,
    NEUTRAL;

    val colors: SemanticToneColors
        get() = when (this) {
            PRIMARY -> SemanticToneColors(
                solid = CrmColors.Primary,
                content = CrmColors.OnPrimaryContainer,
                container = CrmColors.PrimaryContainer,
                border = CrmColors.PrimaryBorder,
            )
            ACCENT -> SemanticToneColors(
                solid = CrmColors.Accent,
                content = CrmColors.OnAccentContainer,
                container = CrmColors.AccentContainer,
                border = CrmColors.AccentBorder,
            )
            SUCCESS -> SemanticToneColors(
                solid = CrmColors.Success,
                content = CrmColors.SuccessText,
                container = CrmColors.SuccessContainer,
                border = CrmColors.SuccessBorder,
            )
            WARNING -> SemanticToneColors(
                solid = CrmColors.Warning,
                content = CrmColors.WarningText,
                container = CrmColors.WarningContainer,
                border = CrmColors.WarningBorder,
            )
            DANGER -> SemanticToneColors(
                solid = CrmColors.Danger,
                content = CrmColors.DangerText,
                container = CrmColors.DangerContainer,
                border = CrmColors.DangerBorder,
            )
            INFO -> SemanticToneColors(
                solid = CrmColors.Info,
                content = CrmColors.InfoText,
                container = CrmColors.InfoContainer,
                border = CrmColors.InfoBorder,
            )
            NEUTRAL -> SemanticToneColors(
                solid = CrmColors.Neutral,
                content = CrmColors.NeutralText,
                container = CrmColors.NeutralContainer,
                border = CrmColors.NeutralBorder,
            )
        }
}

/**
 * Material 3 strictly light ColorScheme.
 * Always renders daylight surfaces regardless of device theme.
 */
internal val CrmLightColorScheme = lightColorScheme(
    primary = CrmColors.Primary,
    onPrimary = CrmColors.OnPrimary,
    primaryContainer = CrmColors.PrimaryContainer,
    onPrimaryContainer = CrmColors.OnPrimaryContainer,
    secondary = CrmColors.Accent,
    onSecondary = CrmColors.OnPrimary,
    secondaryContainer = CrmColors.AccentContainer,
    onSecondaryContainer = CrmColors.OnAccentContainer,
    tertiary = CrmColors.Info,
    onTertiary = CrmColors.OnPrimary,
    tertiaryContainer = CrmColors.InfoContainer,
    onTertiaryContainer = CrmColors.InfoText,
    background = CrmColors.Canvas,
    onBackground = CrmColors.TextPrimary,
    surface = CrmColors.Surface,
    onSurface = CrmColors.TextPrimary,
    surfaceVariant = CrmColors.SurfaceInset,
    onSurfaceVariant = CrmColors.TextSecondary,
    surfaceContainerLowest = CrmColors.Surface,
    surfaceContainerLow = CrmColors.CanvasAlt,
    surfaceContainer = CrmColors.Canvas,
    surfaceContainerHigh = CrmColors.SurfaceInset,
    surfaceContainerHighest = CrmColors.Border,
    outline = CrmColors.BorderStrong,
    outlineVariant = CrmColors.Border,
    error = CrmColors.Danger,
    onError = CrmColors.OnPrimary,
    errorContainer = CrmColors.DangerContainer,
    onErrorContainer = CrmColors.DangerText,
    scrim = CrmColors.Scrim,
)
