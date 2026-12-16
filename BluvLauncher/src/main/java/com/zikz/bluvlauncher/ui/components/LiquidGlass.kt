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
    return BorderStroke(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.42f),
                g.start.copy(alpha = 0.30f),
                g.end.copy(alpha = 0.20f),
                Color.White.copy(alpha = 0.08f),
            )
        )
    )
}

/** Soft specular sheen from the top, only when liquid glass mode is on. */
@Composable
fun Modifier.liquidSheen(): Modifier {
    if (!AllSettings.liquidGlass.state) return this
    return this.background(
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.09f), Color.Transparent)
        )
    )
}
