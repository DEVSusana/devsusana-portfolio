package com.devsusana.portfolio.styles

import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.silk.theme.colors.ColorMode

fun Modifier.fontSans(): Modifier = styleModifier { property("font-family", SitePalette.FONT_SANS) }
fun Modifier.fontMono(): Modifier = styleModifier { property("font-family", SitePalette.FONT_MONO) }

/**
 * Neutral editorial color palette for light and dark modes with a single primary accent.
 */
object SitePalette {
    const val FONT_SANS = "'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif"
    const val FONT_MONO = "'JetBrains Mono', ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace"

    // Single Primary Accent (Ink Blue in Light, Soft Sky Blue in Dark)
    fun primaryAction(colorMode: ColorMode): Color {
        return when (colorMode) {
            ColorMode.LIGHT -> Color.rgb(0x1D, 0x4E, 0xD8)
            ColorMode.DARK -> Color.rgb(0x60, 0xA5, 0xFA)
        }
    }

    fun primaryActionBg(colorMode: ColorMode): Color {
        return when (colorMode) {
            ColorMode.LIGHT -> Color.rgba(29, 78, 216, 0.08f)
            ColorMode.DARK -> Color.rgba(96, 165, 250, 0.12f)
        }
    }

    // Subtle Secondary Accents (kept for compatibility / minimal use)
    val androidGreen = Color.rgb(0x16, 0xA3, 0x4A)
    fun androidGreen(colorMode: ColorMode): Color = primaryAction(colorMode)
    fun androidGreenBg(colorMode: ColorMode): Color = primaryActionBg(colorMode)
    fun amberAccent(colorMode: ColorMode): Color = textPrimary(colorMode)
    fun coralAccent(colorMode: ColorMode): Color = textSecondary(colorMode)
    fun coralAccentBg(colorMode: ColorMode): Color = surface(colorMode)

    // Neutral Stone / Zinc Surfaces (no blue-tinted slate)
    fun background(colorMode: ColorMode): Color {
        return when (colorMode) {
            ColorMode.LIGHT -> Color.rgb(0xFA, 0xFA, 0xF9) // warm off-white
            ColorMode.DARK -> Color.rgb(0x11, 0x11, 0x13)  // neutral charcoal
        }
    }

    fun surface(colorMode: ColorMode): Color {
        return when (colorMode) {
            ColorMode.LIGHT -> Color.rgb(0xFF, 0xFF, 0xFF)
            ColorMode.DARK -> Color.rgb(0x18, 0x18, 0x1B)
        }
    }

    fun surfaceBorder(colorMode: ColorMode): Color {
        return when (colorMode) {
            ColorMode.LIGHT -> Color.rgb(0xE4, 0xE4, 0xE7)
            ColorMode.DARK -> Color.rgb(0x27, 0x27, 0x2A)
        }
    }

    fun textPrimary(colorMode: ColorMode): Color {
        return when (colorMode) {
            ColorMode.LIGHT -> Color.rgb(0x18, 0x18, 0x1B)
            ColorMode.DARK -> Color.rgb(0xF4, 0xF4, 0xF5)
        }
    }

    fun textSecondary(colorMode: ColorMode): Color {
        return when (colorMode) {
            ColorMode.LIGHT -> Color.rgb(0x52, 0x52, 0x5B)
            ColorMode.DARK -> Color.rgb(0xA1, 0xA1, 0xAA)
        }
    }
}
