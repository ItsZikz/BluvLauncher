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

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.NavigationRailItemColors
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient
import com.zikz.bluvlauncher.ui.theme.onGradient
import androidx.compose.material3.NavigationRailItem as MaterialRailItem

/**
 * Drop-in replacement for Material 3 `NavigationRailItem`.
 * The selected item gets a roundeded accent-gradient tile instead of the stock pill indicator.
 * If a caller passes its own [colors], the stock indicator is kept.
 */
@Composable
fun NavigationRailItem(
    selected: Boolean,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: @Composable (() -> Unit)? = null,
    alwaysShowLabel: Boolean = true,
    colors: NavigationRailItemColors? = null,
    interactionSource: MutableInteractionSource? = null
) {
    if (colors != null) {
        MaterialRailItem(
            selected = selected,
            onClick = onClick,
            icon = icon,
            modifier = modifier,
            enabled = enabled,
            label = label,
            alwaysShowLabel = alwaysShowLabel,
            colors = colors,
            interactionSource = interactionSource
        )
        return
    }

    val gradient = LocalAccentGradient.current
    val on = gradient.onGradient()
    MaterialRailItem(
        selected = selected,
        onClick = onClick,
        icon = icon,
        modifier = modifier.drawBehind {
            if (selected) {
                val inset = 4.dp.toPx()
                val l = inset
                val r = size.width - inset
                val b = size.height - inset
                val path = indicatorPath(l, inset, r, b, 10.dp.toPx())
                drawPath(path, Brush.linearGradient(listOf(gradient.start, gradient.end)))
            }
        },
        enabled = enabled,
        label = label,
        alwaysShowLabel = alwaysShowLabel,
        colors = NavigationRailItemDefaults.colors(
            indicatorColor = Color.Transparent,
            selectedIconColor = on,
            selectedTextColor = on
        ),
        interactionSource = interactionSource
    )
}
