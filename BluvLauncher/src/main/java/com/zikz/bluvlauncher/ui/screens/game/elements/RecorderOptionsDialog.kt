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


package com.zikz.bluvlauncher.ui.screens.game.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.setting.AllSettings
import com.zikz.bluvlauncher.setting.enums.RecorderFps
import com.zikz.bluvlauncher.setting.enums.RecorderQuality
import com.zikz.bluvlauncher.setting.enums.RecorderResolution
import com.zikz.bluvlauncher.ui.components.SimpleAlertDialog

/**
 * Options shown before recording: resolution, FPS, quality and game audio.
 * The choices are saved to the recorder settings when "Start recording" is pressed.
 */
@Composable
fun RecorderOptionsDialog(
    onStart: () -> Unit,
    onDismiss: () -> Unit
) {
    var resolution by remember { mutableStateOf(AllSettings.recorderResolution.getValue()) }
    var fps by remember { mutableStateOf(AllSettings.recorderFps.getValue()) }
    var quality by remember { mutableStateOf(AllSettings.recorderQuality.getValue()) }
    var gameAudio by remember { mutableStateOf(AllSettings.recordGameAudio.getValue()) }

    SimpleAlertDialog(
        title = stringResource(R.string.game_menu_option_screen_recorder),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OptionGroup(stringResource(R.string.settings_game_recorder_resolution_title)) {
                    RecorderResolution.entries.forEach { item ->
                        OptionChip(
                            selected = resolution == item,
                            onClick = { resolution = item },
                            text = if (item == RecorderResolution.NATIVE)
                                stringResource(R.string.settings_game_recorder_resolution_native)
                            else "${item.height}p"
                        )
                    }
                }
                OptionGroup(stringResource(R.string.settings_game_recorder_fps_title)) {
                    RecorderFps.entries.forEach { item ->
                        OptionChip(
                            selected = fps == item,
                            onClick = { fps = item },
                            text = "${item.fps} FPS"
                        )
                    }
                }
                OptionGroup(stringResource(R.string.settings_game_recorder_quality_title)) {
                    RecorderQuality.entries.forEach { item ->
                        OptionChip(
                            selected = quality == item,
                            onClick = { quality = item },
                            text = stringResource(
                                when (item) {
                                    RecorderQuality.LOW -> R.string.settings_game_recorder_quality_low
                                    RecorderQuality.MEDIUM -> R.string.settings_game_recorder_quality_medium
                                    RecorderQuality.HIGH -> R.string.settings_game_recorder_quality_high
                                }
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.settings_game_recorder_audio_title),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Switch(checked = gameAudio, onCheckedChange = { gameAudio = it })
                }
            }
        },
        confirmText = stringResource(R.string.recorder_options_start),
        onConfirm = {
            AllSettings.recorderResolution.save(resolution)
            AllSettings.recorderFps.save(fps)
            AllSettings.recorderQuality.save(quality)
            AllSettings.recordGameAudio.save(gameAudio)
            onStart()
        },
        onCancel = onDismiss,
        onDismissRequest = onDismiss
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptionChip(selected: Boolean, onClick: () -> Unit, text: String) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        label = { Text(text) }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionGroup(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier.padding(top = 2.dp)
        ) { content() }
    }
}
