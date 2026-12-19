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

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient

/**
 * Slim rounded progress bar filled with the accent gradient.
 * [progress] in 0..1, or null for an indeterminate sliding segment.
 */
@Composable
fun GradientProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier
) {
    val gradient = LocalAccentGradient.current
    val track = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    val slide = if (progress == null) {
        rememberInfiniteTransition(label = "BarSlide").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
            label = "BarSlideValue"
        )
    } else null

    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .drawBehind {
                val r = CornerRadius(size.height / 2f)
                drawRoundRect(track, cornerRadius = r)
                val brush = Brush.horizontalGradient(listOf(gradient.start, gradient.end))
                if (progress != null) {
                    val w = size.width * progress.coerceIn(0f, 1f)
                    if (w > 0f) drawRoundRect(brush, size = Size(w, size.height), cornerRadius = r)
                } else {
                    val seg = size.width * 0.32f
                    val x = (size.width + seg) * (slide?.value ?: 0f) - seg
                    drawRoundRect(brush, topLeft = Offset(x, 0f), size = Size(seg, size.height), cornerRadius = r)
                }
            }
    ) {
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.fillMaxHeight())
    }
}
