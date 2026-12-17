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

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.zikz.bluvlauncher.BuildKeys
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.coroutine.Task
import com.zikz.bluvlauncher.coroutine.TaskSystem
import com.zikz.bluvlauncher.game.version.installed.Version
import com.zikz.bluvlauncher.path.URL_ORIGINAL_PROJECT
import com.zikz.bluvlauncher.setting.AllSettings
import com.zikz.bluvlauncher.ui.AndroidStringText
import com.zikz.bluvlauncher.ui.androidText
import com.zikz.bluvlauncher.ui.components.BackgroundCard
import com.zikz.bluvlauncher.ui.components.CardTitleLayout
import com.zikz.bluvlauncher.ui.components.SimpleAlertDialog
import com.zikz.bluvlauncher.ui.components.TextRailItem
import com.zikz.bluvlauncher.ui.screens.BackStackNavKey
import com.zikz.bluvlauncher.ui.screens.NestedNavKey
import com.zikz.bluvlauncher.ui.screens.NormalNavKey
import com.zikz.bluvlauncher.ui.screens.TitledNavKey
import com.zikz.bluvlauncher.ui.screens.content.AccountManageScreen
import com.zikz.bluvlauncher.ui.screens.content.BuiltInFileManagerScreen
import com.zikz.bluvlauncher.ui.screens.content.DownloadScreen
import com.zikz.bluvlauncher.ui.screens.content.FileEditorScreen
import com.zikz.bluvlauncher.ui.screens.content.FileSelectorScreen
import com.zikz.bluvlauncher.ui.screens.content.HomePageEditorScreen
import com.zikz.bluvlauncher.ui.screens.content.LauncherScreen
import com.zikz.bluvlauncher.ui.screens.content.LicenseScreen
import com.zikz.bluvlauncher.ui.screens.content.CapeGalleryScreen
import com.zikz.bluvlauncher.ui.screens.content.RecordingsScreen
import com.zikz.bluvlauncher.ui.screens.content.LogViewScreen
import com.zikz.bluvlauncher.ui.screens.content.MultiplayerScreen
import com.zikz.bluvlauncher.ui.screens.content.SettingsScreen
import com.zikz.bluvlauncher.ui.screens.content.VersionExportScreen
import com.zikz.bluvlauncher.ui.screens.content.VersionSettingsScreen
import com.zikz.bluvlauncher.ui.screens.content.VersionsManageScreen
import com.zikz.bluvlauncher.ui.screens.content.WebViewScreen
import com.zikz.bluvlauncher.ui.screens.content.assetinfo.AssetInfoScreen
import com.zikz.bluvlauncher.ui.screens.content.navigateToDownload
import com.zikz.bluvlauncher.ui.screens.navigateTo
import com.zikz.bluvlauncher.ui.screens.onBack
import com.zikz.bluvlauncher.ui.screens.rememberTransitionSpec
import com.zikz.bluvlauncher.ui.theme.backgroundColor
import com.zikz.bluvlauncher.ui.theme.cardColor
import com.zikz.bluvlauncher.ui.theme.feativals.FestivalTitleText
import com.zikz.bluvlauncher.ui.theme.onBackgroundColor
import com.zikz.bluvlauncher.ui.theme.onCardColor
import com.zikz.bluvlauncher.utils.animation.getAnimateTween
import com.zikz.bluvlauncher.utils.festival.LocalFestivals
import com.zikz.bluvlauncher.utils.file.formatFileSize
import com.zikz.bluvlauncher.viewmodel.ErrorViewModel
import com.zikz.bluvlauncher.viewmodel.EventViewModel
import com.zikz.bluvlauncher.viewmodel.LocalBackgroundViewModel
import com.zikz.bluvlauncher.viewmodel.ModpackImportViewModel
import com.zikz.bluvlauncher.viewmodel.ScreenBackStackViewModel
import com.zikz.bluvlauncher.viewmodel.sendKeepScreen
import com.zikz.bluvlauncher.viewmodel.sendToast
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.animation.animateColorAsState
import com.zikz.bluvlauncher.ui.components.BackgroundCard
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient
import com.zikz.bluvlauncher.ui.theme.onGradient
import com.zikz.bluvlauncher.ui.components.chamferPath
import androidx.compose.foundation.Image
import androidx.compose.ui.text.style.TextOverflow

/**
 * Bluv navigation dock: a floating glass column on the left edge with the main destinations.
 * Replaces the old horizontal top bar; every destination and callback is the same as before.
 */
@Composable
internal fun <E : TitledNavKey> SideDock(
    mainScreenKey: E?,
    inLauncherScreen: Boolean,
    taskRunning: Boolean,
    isTasksExpanded: Boolean,
    modifier: Modifier = Modifier,
    contentColor: Color,
    toMainScreen: () -> Unit,
    toSettingsScreen: () -> Unit,
    toDownloadScreen: () -> Unit,
    toFileManagerScreen: () -> Unit,
    toMultiplayerScreen: () -> Unit,
    toRecordingsScreen: () -> Unit,
    changeExpandedState: () -> Unit,
) {
    val inFileManagerScreen = mainScreenKey is NormalNavKey.BuiltInFileManager
    val inMultiplayerScreen = mainScreenKey is NormalNavKey.Multiplayer
    val inRecordingsScreen = mainScreenKey is NormalNavKey.Recordings
    val inDownloadScreen = mainScreenKey is NestedNavKey.Download
    val inSettingsScreen = mainScreenKey is NestedNavKey.Settings
    val gradient = LocalAccentGradient.current

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        BackgroundCard(
            modifier = modifier,
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                //Brand mark
                Image(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(enabled = !inLauncherScreen, onClick = toMainScreen),
                    painter = painterResource(R.drawable.img_launcher),
                    contentDescription = BuildKeys.LAUNCHER_NAME
                )
                Box(
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .width(26.dp)
                        .height(2.dp)
                        .background(gradient.horizontal())
                )

                DockItem(
                    selected = inLauncherScreen,
                    painter = painterResource(R.drawable.ic_home_filled),
                    label = stringResource(R.string.generic_main_menu),
                    onClick = { if (!inLauncherScreen) toMainScreen() }
                )
                DockItem(
                    selected = inDownloadScreen,
                    painter = painterResource(R.drawable.ic_download_2_filled),
                    label = stringResource(R.string.generic_download),
                    onClick = { if (!inDownloadScreen) toDownloadScreen() }
                )
                DockItem(
                    selected = inFileManagerScreen,
                    painter = painterResource(R.drawable.ic_folder_outlined),
                    label = stringResource(R.string.page_title_file_manager),
                    onClick = { if (!inFileManagerScreen) toFileManagerScreen() }
                )
                DockItem(
                    selected = inMultiplayerScreen,
                    painter = painterResource(R.drawable.ic_group_filled),
                    label = stringResource(R.string.terracotta),
                    onClick = { if (!inMultiplayerScreen) toMultiplayerScreen() }
                )
                DockItem(
                    selected = inRecordingsScreen,
                    painter = painterResource(R.drawable.ic_videocam_outlined),
                    label = stringResource(R.string.page_title_recordings),
                    onClick = { if (!inRecordingsScreen) toRecordingsScreen() }
                )
                DockItem(
                    selected = inSettingsScreen,
                    painter = painterResource(R.drawable.ic_settings_filled),
                    label = stringResource(R.string.generic_setting),
                    onClick = { if (!inSettingsScreen) toSettingsScreen() }
                )

                //Task shortcut: only visible while background tasks exist and the task menu is closed
                AnimatedVisibility(visible = !(isTasksExpanded || taskRunning)) {
                    Column(
                        modifier = Modifier
                            .padding(top = 6.dp)
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable { changeExpandedState() }
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            modifier = Modifier.size(22.dp),
                            painter = painterResource(R.drawable.ic_assignment_filled),
                            contentDescription = stringResource(R.string.main_task_menu)
                        )
                        LinearProgressIndicator(modifier = Modifier.width(34.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DockItem(
    selected: Boolean,
    painter: Painter,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = LocalAccentGradient.current
    val on = gradient.onGradient()
    val tint by animateColorAsState(
        targetValue = if (selected) on else LocalContentColor.current.copy(alpha = 0.75f),
        label = "DockTint"
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(MaterialTheme.shapes.small)
            .drawBehind {
                if (selected) {
                    drawPath(
                        path = chamferPath(0f, 0f, size.width, size.height, 10.dp.toPx()),
                        brush = Brush.linearGradient(listOf(gradient.start, gradient.end))
                    )
                }
            }
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            modifier = Modifier.size(22.dp),
            painter = painter,
            contentDescription = label,
            tint = tint
        )
        Text(
            text = label,
            color = tint,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Slim header above the page content: back button, accent marker and the current page title.
 */
@Composable
internal fun ContentHeader(
    mainScreenKey: TitledNavKey?,
    inLauncherScreen: Boolean,
    contentColor: Color,
    onScreenBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val festivals = LocalFestivals.current
    val gradient = LocalAccentGradient.current
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val parentRes = mainScreenKey?.title
    val childRes = (mainScreenKey as? BackStackNavKey<*>)?.currentKey?.title

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(40.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(visible = !inLauncherScreen) {
                IconButton(
                    onClick = {
                        if (!inLauncherScreen) {
                            backDispatcher?.onBackPressed() ?: run { onScreenBack() }
                        }
                    }
                ) {
                    Icon(
                        modifier = Modifier.size(22.dp),
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.generic_back)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .width(3.dp)
                    .height(18.dp)
                    .background(gradient.vertical())
            )

            Crossfade(targetState = parentRes to childRes) { (parent, child) ->
                val style = MaterialTheme.typography.titleMedium
                if (parent == null) {
                    Column(verticalArrangement = Arrangement.Center) {
                        if (festivals.isEmpty()) {
                            Text(
                                text = BuildKeys.LAUNCHER_IDENTIFIER,
                                style = style,
                                softWrap = false,
                                maxLines = 1
                            )
                        } else {
                            FestivalTitleText(festivals = festivals, style = style, maxLines = 1)
                        }
                        Text(
                            modifier = Modifier.alpha(0.6f),
                            text = stringResource(R.string.launcher_fork_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            softWrap = false,
                            maxLines = 1
                        )
                    }
                } else {
                    val titleText = if (child != null) {
                        androidText(parent, androidText(" - "), child)
                    } else parent
                    AndroidStringText(text = titleText, style = style, softWrap = false, maxLines = 1)
                }
            }
        }
    }
}
