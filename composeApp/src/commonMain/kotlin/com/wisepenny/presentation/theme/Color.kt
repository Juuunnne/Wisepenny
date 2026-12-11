package com.wisepenny.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

object WisepennyColors {
    val BackgroundPrimary = Color(0xFF0A0F1A)
    val SurfaceElevated = Color(0xFF141B2A)
    val BorderSubtle = Color(0xFF1F2937)

    val AccentMint = Color(0xFF5EEAD4)
    val AccentMintPressed = Color(0xFF2DD4BF)
    val AccentMintSoft = Color(0xFFCCFBF1)

    /**
     * The mint for anything that sits on a light surface — a progress fill *or*
     * mint-coloured text. [AccentMint] reaches only 1.34:1 against
     * [SurfaceLightAlt] and 1.48:1 against [SurfaceLight], so both vanish on a
     * white card. This measures 4.97:1 against the light track (clearing the
     * 3:1 WCAG 1.4.11 floor for non-text UI) and 5.47:1 against white
     * (clearing the 4.5:1 floor for body text), so one token covers both.
     * teal-600 (#0D9488) was the first pick but only reaches 3.74:1 on white,
     * which is short for text — hence teal-700.
     */
    val AccentMintDeep = Color(0xFF0F766E)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFE5E7EB)
    val TextTertiary = Color(0xFF9CA3AF)
    val TextDisabled = Color(0xFF6B7280)

    val SurfaceLight = Color(0xFFFFFFFF)
    val SurfaceLightAlt = Color(0xFFF3F4F6)
    val TextOnLight = Color(0xFF0A0F1A)
    val TextOnLightMuted = Color(0xFF4B5563)

    val Success = Color(0xFF22C55E)
    val Danger = Color(0xFFEF4444)
    val Warning = Color(0xFFF59E0B)
    val Info = Color(0xFF3B82F6)
}

val WisepennyDarkColorScheme = darkColorScheme(
    primary = WisepennyColors.AccentMint,
    onPrimary = WisepennyColors.TextOnLight,
    primaryContainer = WisepennyColors.AccentMintSoft,
    onPrimaryContainer = WisepennyColors.TextOnLight,
    secondary = WisepennyColors.AccentMint,
    onSecondary = WisepennyColors.TextOnLight,
    background = WisepennyColors.BackgroundPrimary,
    onBackground = WisepennyColors.TextPrimary,
    surface = WisepennyColors.SurfaceElevated,
    onSurface = WisepennyColors.TextPrimary,
    surfaceVariant = WisepennyColors.SurfaceElevated,
    onSurfaceVariant = WisepennyColors.TextSecondary,
    outline = WisepennyColors.BorderSubtle,
    error = WisepennyColors.Danger,
    onError = WisepennyColors.TextPrimary,
)
