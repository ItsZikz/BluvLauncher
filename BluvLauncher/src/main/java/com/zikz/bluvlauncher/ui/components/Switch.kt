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

package com.zikz.bluvlauncher.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.IntOffset
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient
import com.zikz.bluvlauncher.ui.theme.LocalGradientPhase
import com.zikz.bluvlauncher.ui.theme.accentFlow
import androidx.compose.material3.Icon
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.zikz.bluvlauncher.R

@Composable
fun DefaultSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: SwitchColors = SwitchDefaults.colors(),
    interactionSource: MutableInteractionSource? = null
) {
    val gradient = LocalAccentGradient.current
    val progress by animateFloatAsState(if (checked) 1f else 0f, label = "BluvSwitch")
    val trackShape = CutCornerShape(topStart = 10.dp, topEnd = 2.dp, bottomEnd = 10.dp, bottomStart = 2.dp)
    val thumbShape = CutCornerShape(topStart = 6.dp, topEnd = 1.dp, bottomEnd = 6.dp, bottomStart = 1.dp)

    Box(
        modifier = modifier
            .size(width = 52.dp, height = 30.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(trackShape)
            .then(
                if (checked) Modifier.accentFlow(trackShape, gradient, LocalGradientPhase.current)
                else Modifier.background(SolidColor(colors.uncheckedTrackColor))
            )
            .border(
                width = 1.5.dp,
                color = if (checked) Color.Transparent else colors.uncheckedBorderColor,
                shape = trackShape
            )
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = onCheckedChange
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset((4.dp + 22.dp * progress).roundToPx(), 0) }
                .size(22.dp)
                .clip(thumbShape)
                .background(if (checked) Color.White else colors.uncheckedThumbColor),
            contentAlignment = Alignment.Center
        ) {
            Crossfade(targetState = checked, label = "BluvSwitchIcon") { on ->
                Icon(
                    modifier = Modifier.size(14.dp),
                    painter = painterResource(if (on) R.drawable.ic_check else R.drawable.ic_close),
                    contentDescription = null,
                    tint = if (on) Color(0xFF04120A) else colors.uncheckedTrackColor
                )
            }
        }
    }
}

/**
 * Represents the color used for the switch's track, depending on [enabled] and [checked].
 *
 * @param enabled whether the [Switch] is enabled or not
 * @param checked whether the [Switch] is checked or not
 */
@Stable
private fun SwitchColors.trackColor(enabled: Boolean, checked: Boolean): Color =
    if (enabled) {
        if (checked) checkedTrackColor else uncheckedTrackColor
    } else {
        if (checked) disabledCheckedTrackColor else disabledUncheckedTrackColor
    }