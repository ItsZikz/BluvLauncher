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
import com.zikz.bluvlauncher.ui.components.indicatorPath
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.heightIn
import com.zikz.bluvlauncher.BuildConfig
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.RowScope
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import kotlinx.coroutines.delay
import androidx.compose.runtime.produceState
import androidx.compose.ui.text.style.TextOverflow

/**
 * Bluv navigation dock: a floating glass list on the left edge. Every destination keeps the same
 * behaviour as the old top bar; labels are always visible.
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

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        BackgroundCard(
            modifier = modifier,
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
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
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { changeExpandedState() }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                modifier = Modifier.size(20.dp),
                                painter = painterResource(R.drawable.ic_assignment_filled),
                                contentDescription = null
                            )
                            Text(
                                text = stringResource(R.string.main_task_menu),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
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
        targetValue = if (selected) on else LocalContentColor.current.copy(alpha = 0.82f),
        label = "DockTint"
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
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
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = painter,
            contentDescription = null,
            tint = tint
        )
        Text(
            text = label,
            color = tint,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Header chips above the page: brand + version, back button and page title on the left,
 * a Liquid Glass quick toggle and the clock on the right.
 */
@Composable
internal fun ContentHeader(
    mainScreenKey: TitledNavKey?,
    inLauncherScreen: Boolean,
    contentColor: Color,
    onScreenBack: () -> Unit,
    toMainScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val festivals = LocalFestivals.current
    val gradient = LocalAccentGradient.current
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val parentRes = mainScreenKey?.title
    val childRes = (mainScreenKey as? BackStackNavKey<*>)?.currentKey?.title
    val liquid = AllSettings.liquidGlass.state

    val clock by produceState(initialValue = "") {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        while (true) {
            value = fmt.format(Date())
            delay(20_000)
        }
    }

    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            //Brand chip
            HeaderChip(onClick = if (inLauncherScreen) null else toMainScreen) {
                Image(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    painter = painterResource(R.drawable.img_launcher),
                    contentDescription = null
                )
                Column {
                    if (festivals.isEmpty()) {
                        Text(
                            text = BuildKeys.LAUNCHER_IDENTIFIER,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    } else {
                        FestivalTitleText(festivals = festivals, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelSmall,
                        color = gradient.start,
                        maxLines = 1
                    )
                }
            }

            //Back chip
            AnimatedVisibility(visible = !inLauncherScreen) {
                HeaderChip(
                    onClick = { backDispatcher?.onBackPressed() ?: run { onScreenBack() } }
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = stringResource(R.string.generic_back)
                    )
                }
            }

            //Page title chip
            HeaderChip(modifier = Modifier.weight(1f, fill = false)) {
                Box(
                    modifier = Modifier
                        .size(width = 3.dp, height = 16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(gradient.vertical())
                )
                Crossfade(targetState = parentRes to childRes) { (parent, child) ->
                    val style = MaterialTheme.typography.labelLarge
                    if (parent == null) {
                        Text(text = stringResource(R.string.generic_main_menu), style = style, maxLines = 1, softWrap = false)
                    } else {
                        val titleText = if (child != null) {
                            androidText(parent, androidText(" - "), child)
                        } else parent
                        AndroidStringText(text = titleText, style = style, softWrap = false, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            //Liquid Glass quick toggle
            HeaderChip(onClick = { AllSettings.liquidGlass.save(!liquid) }) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (liquid) gradient.start else LocalContentColor.current.copy(alpha = 0.35f))
                )
                Text(
                    text = "Liquid Glass",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false
                )
            }

            //Clock chip
            HeaderChip {
                Text(
                    text = clock,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun HeaderChip(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(10.dp)
    val inner: @Composable () -> Unit = {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = content
        )
    }
    if (onClick != null) {
        BackgroundCard(modifier = modifier, shape = shape, onClick = onClick) { inner() }
    } else {
        BackgroundCard(modifier = modifier, shape = shape) { inner() }
    }
}
