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

package com.zikz.bluvlauncher.ui.screens.content.settings.layouts

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.setting.AllSettings
import com.zikz.bluvlauncher.ui.components.TitleAndSummary
import com.zikz.bluvlauncher.ui.theme.ColorThemeType
import com.zikz.bluvlauncher.ui.theme.accentGradientFor

/**
 * Accent color picker: one row of round gradient swatches that scrolls sideways.
 * A fading edge with an arrow on the right tells the user there is more to swipe to.
 */
@Composable
fun ThemeSwatchSettingsCard(
    title: String,
    position: CardPosition,
    entries: List<ColorThemeType>,
    getLabel: @Composable (ColorThemeType) -> String,
    modifier: Modifier = Modifier,
    summary: String? = null,
    onSwatchClick: (ColorThemeType) -> Unit = {},
) {
    val selected = AllSettings.launcherColorTheme.state
    SettingsCard(modifier = modifier, position = position) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TitleAndSummary(
                modifier = Modifier.padding(horizontal = 16.dp),
                title = title,
                summary = summary,
                titleStyle = MaterialTheme.typography.titleSmall,
                summaryStyle = MaterialTheme.typography.labelSmall
            )

            val listState = rememberLazyListState()
            val canScrollForward by remember { derivedStateOfCanScrollForward(listState) }
            Box(modifier = Modifier.fillMaxWidth()) {
                LazyRow(
                    state = listState,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(entries, key = { it.name }) { type ->
                        Swatch(
                            type = type,
                            label = getLabel(type),
                            isSelected = type == selected,
                            onClick = {
                                onSwatchClick(type)
                                if (AllSettings.launcherColorTheme.state != type) {
                                    AllSettings.launcherColorTheme.save(type)
                                }
                            }
                        )
                    }
                }
                if (canScrollForward) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(44.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                                )
                            ),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Icon(
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(18.dp)
                                .rotate(180f),
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

private fun derivedStateOfCanScrollForward(state: androidx.compose.foundation.lazy.LazyListState) =
    androidx.compose.runtime.derivedStateOf { state.canScrollForward }

@Composable
private fun Swatch(
    type: ColorThemeType,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val brush = swatchBrush(type)
    val ringColor = MaterialTheme.colorScheme.onSurface
    Column(
        modifier = Modifier
            .width(64.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .border(
                    border = if (isSelected) BorderStroke(2.dp, ringColor)
                    else BorderStroke(1.dp, ringColor.copy(alpha = 0.25f)),
                    shape = CircleShape
                )
                .padding(if (isSelected) 5.dp else 3.dp)
                .clip(CircleShape)
                .background(brush)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun swatchBrush(type: ColorThemeType): Brush {
    val g = if (type == ColorThemeType.CUSTOM_GRADIENT) null else accentGradientFor(type)
    val start = g?.start ?: Color(AllSettings.customGradientStart.state)
    val end = g?.end ?: Color(AllSettings.customGradientEnd.state)
    return Brush.linearGradient(listOf(start, end))
}
