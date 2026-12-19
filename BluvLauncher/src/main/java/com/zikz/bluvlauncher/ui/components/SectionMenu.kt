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

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient
import com.zikz.bluvlauncher.ui.theme.onGradient

/** Dark glass panel behind a vertical section list (Settings, Download, Version settings). */
@Composable
fun Modifier.sectionPanel(): Modifier {
    val shape = RoundedCornerShape(16.dp)
    val border = liquidGlassBorder()
    return this
        .clip(shape)
        .background(Color.Black.copy(alpha = 0.30f))
        .let { if (border != null) it.border(border, shape) else it }
}

/**
 * One row of a section list: icon and label side by side, the selected row filled with the
 * accent gradient. Same call shape as a navigation-rail item, so screens only swap the name.
 */
@Composable
fun SectionMenuItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    label: @Composable () -> Unit
) {
    val gradient = LocalAccentGradient.current
    val tint by animateColorAsState(
        targetValue = if (selected) gradient.onGradient() else LocalContentColor.current.copy(alpha = 0.85f),
        label = "SectionTint"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .drawBehind {
                if (selected) {
                    drawPath(
                        path = indicatorPath(0f, 0f, size.width, size.height, 10.dp.toPx()),
                        brush = Brush.linearGradient(listOf(gradient.start, gradient.end))
                    )
                }
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CompositionLocalProvider(LocalContentColor provides tint) {
            icon()
            label()
        }
    }
}
