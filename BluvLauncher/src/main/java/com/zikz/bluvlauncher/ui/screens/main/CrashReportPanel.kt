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

package com.zikz.bluvlauncher.ui.screens.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.game.crash.CrashReport
import com.zikz.bluvlauncher.game.crash.FixLoader
import com.zikz.bluvlauncher.game.crash.FixResult
import com.zikz.bluvlauncher.game.crash.ModrinthFixer
import com.zikz.bluvlauncher.ui.components.BackgroundCard
import kotlinx.coroutines.launch
import java.io.File

private sealed interface FixUiState {
    data object Idle : FixUiState
    data class Working(val text: String) : FixUiState
    data class Done(val text: String) : FixUiState
    data class Error(val text: String) : FixUiState
}

/**
 * Crash analysis panel: title, explanation, suggestion and dynamic action buttons
 * (download mod from Modrinth / open renderer settings / restart).
 */
@Composable
fun CrashReportPanel(
    reports: List<CrashReport>,
    gameHome: File?,
    minecraftVersion: String?,
    loader: FixLoader?,
    onOpenRendererSettings: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val states = remember { mutableStateMapOf<Int, FixUiState>() }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = stringResource(R.string.crash_report_header),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )

        reports.forEachIndexed { index, report ->
            val state = states[index] ?: FixUiState.Idle
            BackgroundCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(report.titleResId),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(text = report.description, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "\u2192 " + report.suggestion,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    val mod = report.actionMod
                    if (mod != null && gameHome != null && state !is FixUiState.Done) {
                        val label = if (mod.version != null) {
                            stringResource(R.string.crash_report_action_download_version, mod.displayName, mod.version)
                        } else {
                            stringResource(R.string.crash_report_action_download, mod.displayName)
                        }
                        Button(
                            enabled = state !is FixUiState.Working,
                            onClick = {
                                states[index] = FixUiState.Working(context.getString(R.string.crash_fix_searching, mod.displayName))
                                scope.launch {
                                    val result = ModrinthFixer.fix(mod, gameHome, minecraftVersion, loader) {
                                        states[index] = FixUiState.Working(context.getString(R.string.crash_fix_downloading, mod.displayName))
                                    }
                                    states[index] = when (result) {
                                        is FixResult.Success -> FixUiState.Done(
                                            context.getString(R.string.crash_fix_success, mod.displayName, result.version)
                                        )
                                        FixResult.NotFound -> FixUiState.Error(
                                            context.getString(R.string.crash_fix_not_found, mod.displayName)
                                        )
                                        is FixResult.Failure -> FixUiState.Error(
                                            context.getString(R.string.crash_fix_failed, mod.displayName, result.message)
                                        )
                                    }
                                }
                            }
                        ) {
                            Text(label)
                        }
                    }

                    if (report.openRendererSettings) {
                        Button(onClick = onOpenRendererSettings) {
                            Text(stringResource(R.string.crash_report_action_renderer))
                        }
                    }

                    when (state) {
                        is FixUiState.Working -> {
                            Text(state.text, style = MaterialTheme.typography.bodySmall)
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        is FixUiState.Done -> {
                            Text(state.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            Button(onClick = onRestart) {
                                Text(stringResource(R.string.crash_report_action_restart))
                            }
                        }
                        is FixUiState.Error -> Text(
                            state.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        FixUiState.Idle -> Unit
                    }
                }
            }
        }
    }
}
