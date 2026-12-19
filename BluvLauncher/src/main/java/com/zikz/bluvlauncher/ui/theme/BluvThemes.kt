/*
 * Bluv Launcher (a fork of Zalith Launcher 2)
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Copyright (C) 2026 Zikz
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/gpl-3.0.txt>.
 */

package com.zikz.bluvlauncher.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance

/** Bluv Launcher brand color (default). */
val BluvGreen = Color(0xFF35D477)

/**
 * Accent gradient color pair. Used for primary buttons, selected-menu markers,
 * glass edges and the wallpaper tint.
 */
data class AccentGradient(val start: Color, val end: Color) {
    fun horizontal(): Brush = Brush.horizontalGradient(listOf(start, end))
    fun diagonal(): Brush = Brush.linearGradient(listOf(start, end))
    fun vertical(): Brush = Brush.verticalGradient(listOf(start, end))
}

/** Readable content color (dark or white) for text/icons drawn on top of this gradient. */
fun AccentGradient.onGradient(): Color =
    if (lerp(start, end, 0.5f).luminance() > 0.42f) Color(0xFF04120A) else Color.White

/**
 * Flow phase (0..1, looping) of the accent gradient, or null when animation is off.
 * It is a State so only draw scopes that read it are invalidated, never the composition.
 */
val LocalGradientPhase = compositionLocalOf<State<Float>?> { null }

val LocalAccentGradient = compositionLocalOf { AccentGradient(BluvGreen, Color(0xFF14B8A6)) }

private data class BluvPreset(val gradient: AccentGradient, val scheme: AccentGradient? = null)

private val presets: Map<ColorThemeType, BluvPreset> = mapOf(
    ColorThemeType.BLUV to BluvPreset(AccentGradient(BluvGreen, Color(0xFF14B8A6))),
    ColorThemeType.AURORA to BluvPreset(AccentGradient(Color(0xFF35D477), Color(0xFF3B82F6))),
    ColorThemeType.OCEAN to BluvPreset(AccentGradient(Color(0xFF22D3EE), Color(0xFF6366F1))),
    ColorThemeType.SUNSET to BluvPreset(AccentGradient(Color(0xFFFB923C), Color(0xFFEC4899))),
    ColorThemeType.SAKURA to BluvPreset(AccentGradient(Color(0xFFF9A8D4), Color(0xFFA78BFA))),
    ColorThemeType.ROYAL to BluvPreset(AccentGradient(Color(0xFFA78BFA), Color(0xFF38BDF8))),
    ColorThemeType.LAVA to BluvPreset(AccentGradient(Color(0xFFF97316), Color(0xFFEF4444))),
    ColorThemeType.MONO to BluvPreset(AccentGradient(Color(0xFFE5E7EB), Color(0xFF9CA3AF))),
    ColorThemeType.RED to BluvPreset(AccentGradient(Color(0xFFFF6B6B), Color(0xFFE11D48))),
    ColorThemeType.YELLOW to BluvPreset(AccentGradient(Color(0xFFFDE047), Color(0xFFF59E0B))),
    ColorThemeType.BLUE to BluvPreset(AccentGradient(Color(0xFF60A5FA), Color(0xFF2563EB))),
    ColorThemeType.PURPLE to BluvPreset(AccentGradient(Color(0xFFC084FC), Color(0xFF7C3AED))),
    ColorThemeType.PINK to BluvPreset(AccentGradient(Color(0xFFF9A8D4), Color(0xFFEC4899))),
    ColorThemeType.WHITE to BluvPreset(AccentGradient(Color(0xFFFFFFFF), Color(0xFFCBD5E1))),
    // Solid black accent for buttons; the rest of the UI uses light gray accents so text stays readable
    ColorThemeType.BLACK to BluvPreset(
        gradient = AccentGradient(Color(0xFF0A0A0A), Color(0xFF0A0A0A)),
        scheme = AccentGradient(Color(0xFFE5E7EB), Color(0xFF9CA3AF))
    ),
)

/** Built-in Bluv themes (green + gradient presets). */
fun isBluvPreset(type: ColorThemeType): Boolean = type in presets || type == ColorThemeType.CUSTOM_GRADIENT

fun accentGradientFor(type: ColorThemeType): AccentGradient? = presets[type]?.gradient

private val nearBlack = Color(0xFF050807)

/**
 * Builds a dark "liquid glass" [ColorScheme] from a gradient color pair.
 * Surfaces are near-black with a hint of the accent color so translucent cards
 * stay readable on top of the wallpaper.
 */
fun bluvColorScheme(type: ColorThemeType, dark: Boolean, custom: AccentGradient? = null): ColorScheme {
    val g = custom ?: presets[type]?.let { it.scheme ?: it.gradient } ?: presets.getValue(ColorThemeType.BLUV).gradient
    val start = g.start
    val end = g.end
    val mid = lerp(start, end, 0.5f)
    val tint = lerp(start, end, 0.3f)
    fun on(c: Color) = if (c.luminance() > 0.5f) Color(0xFF07130B) else Color.White
    return if (dark) {
        darkColorScheme(
            primary = start,
            onPrimary = lerp(start, Color.Black, 0.85f),
            primaryContainer = lerp(start, Color.Black, 0.6f),
            onPrimaryContainer = lerp(start, Color.White, 0.85f),
            inversePrimary = lerp(start, Color.Black, 0.35f),
            secondary = end,
            onSecondary = lerp(end, Color.Black, 0.85f),
            secondaryContainer = lerp(end, Color.Black, 0.62f),
            onSecondaryContainer = lerp(end, Color.White, 0.85f),
            tertiary = mid,
            onTertiary = lerp(mid, Color.Black, 0.85f),
            tertiaryContainer = lerp(mid, Color.Black, 0.62f),
            onTertiaryContainer = lerp(mid, Color.White, 0.85f),
            background = lerp(nearBlack, tint, 0.04f),
            onBackground = Color(0xFFE6F2EA),
            surface = lerp(nearBlack, tint, 0.05f),
            onSurface = Color(0xFFE6F2EA),
            surfaceVariant = lerp(nearBlack, tint, 0.14f),
            onSurfaceVariant = Color(0xFFB4C4BA),
            surfaceTint = start,
            inverseSurface = Color(0xFFE6F2EA),
            inverseOnSurface = Color(0xFF121A15),
            outline = Color(0xFF7C8F83),
            outlineVariant = lerp(nearBlack, tint, 0.22f),
            scrim = Color.Black,
            surfaceBright = lerp(nearBlack, tint, 0.17f),
            surfaceDim = nearBlack,
            surfaceContainerLowest = lerp(nearBlack, tint, 0.02f),
            surfaceContainerLow = lerp(nearBlack, tint, 0.06f),
            surfaceContainer = lerp(nearBlack, tint, 0.09f),
            surfaceContainerHigh = lerp(nearBlack, tint, 0.12f),
            surfaceContainerHighest = lerp(nearBlack, tint, 0.15f),
        )
    } else {
        val p = lerp(start, Color.Black, 0.38f)
        val s = lerp(end, Color.Black, 0.38f)
        val t = lerp(mid, Color.Black, 0.38f)
        lightColorScheme(
            primary = p,
            onPrimary = on(p),
            primaryContainer = lerp(start, Color.White, 0.65f),
            onPrimaryContainer = lerp(start, Color.Black, 0.8f),
            inversePrimary = start,
            secondary = s,
            onSecondary = on(s),
            secondaryContainer = lerp(end, Color.White, 0.68f),
            onSecondaryContainer = lerp(end, Color.Black, 0.8f),
            tertiary = t,
            onTertiary = on(t),
            tertiaryContainer = lerp(mid, Color.White, 0.68f),
            onTertiaryContainer = lerp(mid, Color.Black, 0.8f),
            background = lerp(Color.White, tint, 0.04f),
            onBackground = Color(0xFF0F1A13),
            surface = lerp(Color.White, tint, 0.04f),
            onSurface = Color(0xFF0F1A13),
            surfaceVariant = lerp(Color.White, tint, 0.16f),
            onSurfaceVariant = Color(0xFF3D4B42),
            surfaceTint = p,
            inverseSurface = Color(0xFF1B2620),
            inverseOnSurface = Color(0xFFEAF4EE),
            outline = Color(0xFF6B7C72),
            outlineVariant = lerp(Color.White, tint, 0.28f),
            scrim = Color.Black,
            surfaceBright = lerp(Color.White, tint, 0.02f),
            surfaceDim = lerp(Color.White, tint, 0.14f),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = lerp(Color.White, tint, 0.05f),
            surfaceContainer = lerp(Color.White, tint, 0.08f),
            surfaceContainerHigh = lerp(Color.White, tint, 0.11f),
            surfaceContainerHighest = lerp(Color.White, tint, 0.14f),
        )
    }
}

/**
 * Draws [shape] filled with the accent gradient. When [phase] is provided the gradient flows
 * horizontally in a seamless loop; the phase is only read while drawing.
 */
fun Modifier.accentFlow(
    shape: Shape,
    gradient: AccentGradient,
    phase: State<Float>?,
    alpha: Float = 1f
): Modifier = this.drawBehind {
    val outline = shape.createOutline(size, layoutDirection, this)
    val p = phase?.value ?: 0f
    val span = size.width.coerceAtLeast(1f) * 2f
    val brush = Brush.linearGradient(
        colors = listOf(gradient.start, gradient.end, gradient.start),
        start = Offset(p * span, 0f),
        end = Offset(p * span + span, 0f),
        tileMode = TileMode.Repeated
    )
    drawOutline(outline, brush, alpha)
}
