package com.gtech.samplefood.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.gtech.samplefood.config.BrandConfig.Palette

/**
 * App colour tokens. Brand colours come from [com.gtech.samplefood.config.BrandConfig.Palette];
 * darker shades and light tints are derived so a new palette needs only five values.
 */
object BrandColors {
    private val white = Color(0xFFFFFFFF)
    private val black = Color(0xFF000000)

    val Primary = Color(Palette.PRIMARY)
    val PrimaryDark = lerp(Primary, black, 0.32f)
    val PrimaryLight = lerp(Primary, white, 0.12f)
    val PrimaryTint = lerp(Primary, white, 0.89f)
    val Secondary = Color(Palette.SECONDARY)
    val Accent = Color(Palette.ACCENT)
    val AccentDark = lerp(Accent, black, 0.3f)   // accent used as text — keeps contrast on light backgrounds
    val AccentTint = lerp(Accent, white, 0.8f)
    val TextDark = Color(Palette.TEXT)
    val TextMuted = lerp(TextDark, white, 0.38f)
    val Background = Color(Palette.BACKGROUND)
    val Surface = white
    val Divider = lerp(Background, black, 0.05f)
    val Outline = lerp(Background, black, 0.12f)

    // Functional colours (not brand-specific)
    val Veg = Color(0xFF1E8E3E)
    val NonVeg = Color(0xFFC0392B)
    val Success = Color(0xFF1E8E3E)
    val SuccessTint = Color(0xFFE3F4E8)
    val Error = Color(0xFFC0392B)
    val ErrorTint = Color(0xFFFBE5E2)
    val Star = Accent
    val Scrim = Color(0x99000000)
    val Shimmer = lerp(Background, black, 0.04f)
    val ShimmerHighlight = lerp(Background, white, 0.5f)
}
