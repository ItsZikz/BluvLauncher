/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
 * Modifications Copyright (C) 2026 ItsZikz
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
import com.zikz.bluvlauncher.ui.theme.onGradient
import com.zikz.bluvlauncher.ui.components.GradientProgressBar
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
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
import com.zikz.bluvlauncher.ui.screens.content.elements.MicrosoftDeviceCodeBanner
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.zikz.bluvlauncher.ui.theme.accentFlow
import com.zikz.bluvlauncher.ui.theme.LocalGradientPhase
import androidx.compose.ui.graphics.RectangleShape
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

@Composable
fun MainScreen(
    screenBackStackModel: ScreenBackStackViewModel,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val tasks by TaskSystem.tasksFlow.collectAsStateWithLifecycle()

    //监控当前是否有任务正在进行
    LaunchedEffect(tasks) {
        if (tasks.isEmpty()) {
            eventViewModel.sendKeepScreen(false)
        } else {
            //有任务正在进行，避免熄屏
            eventViewModel.sendKeepScreen(true)
        }
    }

    val isTaskMenuExpanded = AllSettings.launcherTaskMenuExpanded.state
    val showDisclaimer = AllSettings.disclaimerAccepted.state
    val context = androidx.compose.ui.platform.LocalContext.current

    if (!showDisclaimer) {
        SimpleAlertDialog(
            title = stringResource(R.string.disclaimer_title),
            text = stringResource(R.string.disclaimer_content),
            confirmText = stringResource(R.string.generic_got_it),
            dismissText = stringResource(R.string.disclaimer_original_repo),
            onConfirm = {
                AllSettings.disclaimerAccepted.save(true)
            },
            onDismiss = {
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(URL_ORIGINAL_PROJECT))
                context.startActivity(intent)
            }
        )
    }

    fun changeTasksExpandedState() {
        AllSettings.launcherTaskMenuExpanded.save(!isTaskMenuExpanded)
    }

    /** 回到主页面通用函数 */
    val toMainScreen: () -> Unit = {
        screenBackStackModel.mainScreen.clearWith(NormalNavKey.LauncherMain)
    }

    val mainScreenKey = screenBackStackModel.mainScreen.currentKey
    val inLauncherScreen = mainScreenKey == null || mainScreenKey is NormalNavKey.LauncherMain

    val isBackgroundValid = LocalBackgroundViewModel.current?.isValid == true
    val launcherBackgroundOpacity = AllSettings.launcherBackgroundOpacity.state.toFloat() / 100f

    val backgroundColor = if (isBackgroundValid) {
        backgroundColor().copy(alpha = launcherBackgroundOpacity)
    } else backgroundColor()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = backgroundColor,
        contentColor = onBackgroundColor()
    ) {
        Row(
            modifier = Modifier.fillMaxSize()
        ) {
            SideDock(
                modifier = Modifier
                    .width(64.dp)
                    .align(Alignment.CenterVertically)
                    .padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
                mainScreenKey = mainScreenKey,
                inLauncherScreen = inLauncherScreen,
                taskRunning = tasks.isEmpty(),
                isTasksExpanded = isTaskMenuExpanded,
                contentColor = onBackgroundColor(),
                toMainScreen = toMainScreen,
                toSettingsScreen = {
                    screenBackStackModel.mainScreen.removeAndNavigateTo(
                        removes = screenBackStackModel.clearBeforeNavKeys,
                        screenKey = screenBackStackModel.settingsScreen
                    )
                },
                toDownloadScreen = {
                    screenBackStackModel.navigateToDownload()
                },
                toFileManagerScreen = {
                    screenBackStackModel.mainScreen.navigateTo(
                        screenKey = NormalNavKey.BuiltInFileManager()
                    )
                },
                toMultiplayerScreen = {
                    screenBackStackModel.mainScreen.removeAndNavigateTo(
                        removes = screenBackStackModel.clearBeforeNavKeys,
                        screenKey = NormalNavKey.Multiplayer
                    )
                },
                toRecordingsScreen = {
                    screenBackStackModel.mainScreen.removeAndNavigateTo(
                        removes = screenBackStackModel.clearBeforeNavKeys,
                        screenKey = NormalNavKey.Recordings
                    )
                },
                changeExpandedState = {
                    changeTasksExpandedState()
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                ContentHeader(
                    mainScreenKey = mainScreenKey,
                    inLauncherScreen = inLauncherScreen,
                    contentColor = onBackgroundColor(),
                    onScreenBack = {
                        screenBackStackModel.mainScreen.backStack.removeFirstOrNull()
                    },
                    toMainScreen = toMainScreen,
                    toControlSettings = {
                        screenBackStackModel.mainScreen.removeAndNavigateTo(
                            removes = screenBackStackModel.clearBeforeNavKeys,
                            screenKey = screenBackStackModel.settingsScreen
                        )
                        screenBackStackModel.settingsScreen.navigateOnce(NormalNavKey.Settings.ControlManager)
                    },
                    toAccountScreen = {
                        screenBackStackModel.mainScreen.navigateTo(
                            screenKey = NormalNavKey.AccountManager(
                                com.zikz.bluvlauncher.ui.screens.content.FirstLoginMenu.NONE
                            )
                        )
                    }
                )

                //Spacer keeps the same 1.5.dp gap so the layout below does not shift (hairline removed)
                Spacer(modifier = Modifier.height(1.5.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    NavigationUI(
                        modifier = Modifier.fillMaxSize(),
                        screenBackStackModel = screenBackStackModel,
                        toMainScreen = toMainScreen,
                        eventViewModel = eventViewModel,
                        modpackImportViewModel = modpackImportViewModel,
                        submitError = submitError
                    )

                    MicrosoftDeviceCodeBanner(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                    )

                    TaskMenu(
                        tasks = tasks,
                        isExpanded = isTaskMenuExpanded,
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.36f)
                            .align(Alignment.CenterEnd)
                            .padding(all = 6.dp)
                    ) {
                        changeTasksExpandedState()
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationUI(
    modifier: Modifier = Modifier,
    screenBackStackModel: ScreenBackStackViewModel,
    toMainScreen: () -> Unit,
    eventViewModel: EventViewModel,
    modpackImportViewModel: ModpackImportViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val backStack = screenBackStackModel.mainScreen.backStack
    val currentKey = backStack.lastOrNull()

    LaunchedEffect(currentKey) {
        screenBackStackModel.mainScreen.currentKey = currentKey
    }

    if (backStack.isNotEmpty()) {
        /** 导航至版本详细信息屏幕 */
        val navigateToVersions: (Version) -> Unit = remember(screenBackStackModel) {
            { version ->
                screenBackStackModel.mainScreen.navigateTo(
                    screenKey = NestedNavKey.VersionSettings(version),
                    useClassEquality = true
                )
            }
        }
        /** 导航至整合包导出屏幕 */
        val navigateToExport: (Version) -> Unit = remember(screenBackStackModel) {
            { version ->
                screenBackStackModel.mainScreen.removeAndNavigateTo(
                    remove = NestedNavKey.VersionSettings::class,
                    screenKey = NestedNavKey.VersionExport(version),
                    useClassEquality = true
                )
            }
        }

        val provider = remember(
            screenBackStackModel,
            toMainScreen,
            eventViewModel,
            modpackImportViewModel,
            submitError,
            navigateToVersions,
            navigateToExport
        ) {
            entryProvider {
                entry<NormalNavKey.LauncherMain> {
                    LauncherScreen(
                        backStackViewModel = screenBackStackModel,
                        navigateToVersions = navigateToVersions,
                        onLaunchGame = { version ->
                            eventViewModel.sendEvent(
                                EventViewModel.Event.Launch.Game(version)
                            )
                        },
                        onOpenLink = {
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(it))
                        },
                        onHomePageEvent = { event ->
                            eventViewModel.sendEvent(EventViewModel.Event.HomePage.Event(event))
                        },
                        onNavigateToLog = { logPath ->
                            backStack.navigateTo(NormalNavKey.LogView(logPath))
                        }
                    )
                }
                entry<NestedNavKey.Settings> { key ->
                    SettingsScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        openLicenseScreen = { raw ->
                            backStack.navigateTo(NormalNavKey.License(raw))
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.License> { key ->
                    LicenseScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel
                    )
                }
                entry<NormalNavKey.AccountManager> { key ->
                    AccountManageScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        backToMainScreen = toMainScreen,
                        openLink = { url ->
                            eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url))
                        },
                        showToast = { text, duration ->
                            eventViewModel.sendToast(text, duration)
                        },
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.WebScreen> { key ->
                    WebViewScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.VersionsManager> {
                    VersionsManageScreen(
                        backScreenViewModel = screenBackStackModel,
                        navigateToVersions = navigateToVersions,
                        navigateToExport = navigateToExport,
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.FileSelector> { key ->
                    FileSelectorScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel
                    ) {
                        backStack.removeLastOrNull()
                    }
                }
                entry<NestedNavKey.VersionSettings> { key ->
                    VersionSettingsScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        backToMainScreen = toMainScreen,
                        onExportModpack = {
                            navigateToExport(key.version)
                        },
                        eventViewModel = eventViewModel,
                        submitError = submitError
                    )
                }
                entry<NestedNavKey.VersionExport> { key ->
                    VersionExportScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel,
                        backToMainScreen = toMainScreen
                    )
                }
                entry<NestedNavKey.Download> { key ->
                    DownloadScreen(
                        key = key,
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel,
                        modpackImportViewModel = modpackImportViewModel,
                        submitError = submitError
                    )
                }
                entry<NestedNavKey.AssetInfo> { key ->
                    AssetInfoScreen(
                        key = key,
                        mainScreenKey = screenBackStackModel.mainScreen.currentKey,
                        assetInfoScreenKey = key.currentKey,
                        eventViewModel = eventViewModel,
                        submitError = submitError,
                    )
                }
                entry<NormalNavKey.Multiplayer> {
                    MultiplayerScreen(
                        backScreenViewModel = screenBackStackModel,
                        eventViewModel = eventViewModel
                    )
                }
                entry<NormalNavKey.BuiltInFileManager> { key ->
                    BuiltInFileManagerScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        submitError = submitError,
                        navigateToEditor = { path ->
                            backStack.navigateTo(NormalNavKey.FileEditor(filePath = path))
                        }
                    )
                }
                entry<NormalNavKey.FileEditor> { key ->
                    FileEditorScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                        submitError = submitError
                    )
                }
                entry<NormalNavKey.HomePageEditor> {
                    HomePageEditorScreen(
                        backStackViewModel = screenBackStackModel,
                    )
                }
                entry<NormalNavKey.LogView> { key ->
                    LogViewScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                    )
                }
                entry<NormalNavKey.CapeGallery> { key ->
                    CapeGalleryScreen(
                        key = key,
                        backStackViewModel = screenBackStackModel,
                    )
                }
                entry<NormalNavKey.Recordings> {
                    RecordingsScreen(
                        backStackViewModel = screenBackStackModel,
                    )
                }

            }
        }

        NavDisplay(
            backStack = backStack,
            modifier = modifier,
            onBack = {
                onBack(backStack)
            },
            transitionSpec = rememberTransitionSpec(),
            popTransitionSpec = rememberTransitionSpec(),
            entryProvider = provider
        )
    } else {
        Box(modifier)
    }
}

@Composable
private fun TaskMenu(
    tasks: List<Task>,
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    changeExpandedState: () -> Unit = {}
) {
    val show = isExpanded && tasks.isNotEmpty()

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    AnimatedVisibility(
        modifier = modifier,
        enter = slideInHorizontally(
            initialOffsetX = { if (isRtl) -it else it },
            animationSpec = getAnimateTween()
        ) + fadeIn(),
        exit = slideOutHorizontally(
            targetOffsetX = { if (isRtl) -it else it },
            animationSpec = getAnimateTween()
        ) + fadeOut(),
        visible = show
    ) {
        BackgroundCard(
            modifier = Modifier
                .fillMaxSize()
                .padding(all = 6.dp),
            influencedByBackground = false,
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = backgroundColor().copy(alpha = 0.92f),
                contentColor = onBackgroundColor()
            ),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        modifier = Modifier.weight(1f),
                        text = stringResource(R.string.main_task_menu),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(LocalAccentGradient.current.diagonal())
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = tasks.size.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = LocalAccentGradient.current.onGradient()
                        )
                    }
                    IconButton(
                        modifier = Modifier.size(32.dp),
                        onClick = changeExpandedState
                    ) {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = stringResource(R.string.generic_collapse)
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    items(
                        items = tasks,
                        key = { it.id },
                        contentType = { "task" }
                    ) { task ->
                        val taskProgress by task.progress.collectAsStateWithLifecycle()
                        val taskMessage by task.message.collectAsStateWithLifecycle()
                        val rateBytesPerSec by task.rateBytesPerSec.collectAsStateWithLifecycle()

                        TaskItem(
                            taskProgress = taskProgress,
                            taskMessage = taskMessage,
                            rateBytesPerSec = rateBytesPerSec,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                        ) {
                            //取消任务
                            TaskSystem.cancelTask(task.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskItem(
    taskProgress: Float,
    taskMessage: AndroidStringText?,
    rateBytesPerSec: Long?,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium,
    color: Color = cardColor(false),
    contentColor: Color = onCardColor(),
    onCancelClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    taskMessage?.let { message ->
                        AndroidStringText(
                            text = message,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 2
                        )
                    }
                }
                IconButton(
                    modifier = Modifier.size(28.dp),
                    onClick = onCancelClick
                ) {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.generic_cancel)
                    )
                }
            }

            GradientProgressBar(progress = taskProgress.takeIf { it >= 0f })

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = taskProgress.takeIf { it >= 0f }?.let { "${(it * 100).toInt()}%" } ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = LocalAccentGradient.current.start
                )
                rateBytesPerSec?.let { bytes ->
                    val text = remember(bytes) { "${formatFileSize(bytes)}/s" }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.alpha(0.75f)
                    )
                }
            }
        }
    }
}
