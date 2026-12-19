/*
 * Bluv Launcher (based on Zalith Launcher 2 Plus: https://github.com/Star1xr/ZalithLauncher2Plus)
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

package com.zikz.bluvlauncher.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.zikz.bluvlauncher.setting.AllSettings
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient
import androidx.compose.ui.unit.dp

/**
 * Bluv "liquid glass" effect: no blur, a glowing accent-gradient edge
 * and a soft sheen on top of dark translucent surfaces.
 */
@Composable
fun liquidGlassBorder(): BorderStroke? {
    if (!AllSettings.liquidGlass.state) return null
    val g = LocalAccentGradient.current
    //Light catches the top-left rim, the accent glows along the bottom-right edge
    return BorderStroke(
        width = 1.2.dp,
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.70f),
                0.28f to g.start.copy(alpha = 0.55f),
                0.62f to Color.White.copy(alpha = 0.08f),
                1.0f to g.end.copy(alpha = 0.70f),
            )
        )
    )
}

/** Soft specular sheen from the top plus a faint dark falloff at the bottom, only in liquid glass mode. */
@Composable
fun Modifier.liquidSheen(): Modifier {
    if (!AllSettings.liquidGlass.state) return this
    val g = LocalAccentGradient.current
    //Top-left catches a little light, the middle carries a faint accent tint, the bottom falls into black
    return this.background(
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.10f),
                0.35f to g.start.copy(alpha = 0.05f),
                0.75f to Color.Black.copy(alpha = 0.22f),
                1.0f to g.end.copy(alpha = 0.08f),
            )
        )
    )
}
