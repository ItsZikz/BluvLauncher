/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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

package com.zikz.bluvlauncher.ui.screens.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zikz.bluvlauncher.BuildKeys
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient

/**
 * "Bluv Launcher" title with a light accent sheen that sweeps across the letters.
 * Only the brush offset changes (draw phase), so it costs almost nothing.
 */
@Composable
fun BrandTitle(modifier: Modifier = Modifier, text: String = BuildKeys.LAUNCHER_NAME) {
    val accent = LocalAccentGradient.current
    val transition = rememberInfiniteTransition(label = "brand_sheen")
    val phase by transition.animateFloat(
        initialValue = -0.3f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1800, easing = LinearEasing), RepeatMode.Restart),
        label = "brand_sheen_phase"
    )
    val base = Color.White.copy(alpha = 0.55f)
    val brush = Brush.horizontalGradient(
        colorStops = arrayOf(
            0f to base,
            (phase - 0.18f).coerceIn(0f, 1f) to base,
            phase.coerceIn(0f, 1f) to accent.start,
            (phase + 0.18f).coerceIn(0f, 1f) to base,
            1f to base,
        )
    )
    Text(
        modifier = modifier,
        text = text,
        style = TextStyle(
            brush = brush,
            fontSize = MaterialTheme.typography.titleMedium.fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        ),
        maxLines = 1
    )
}
