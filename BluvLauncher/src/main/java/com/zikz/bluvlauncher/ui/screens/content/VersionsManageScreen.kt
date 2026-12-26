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

package com.zikz.bluvlauncher.ui.screens.content

import android.content.Context
import android.os.Environment
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.scrollbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.zikz.bluvlauncher.ui.components.SimpleTextInputField
import com.zikz.bluvlauncher.ui.theme.itemColor
import com.zikz.bluvlauncher.ui.theme.onItemColor
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.game.path.GamePathManager
import com.zikz.bluvlauncher.game.version.installed.Version
import com.zikz.bluvlauncher.game.version.installed.VersionComparator
import com.zikz.bluvlauncher.game.version.installed.VersionMover
import com.zikz.bluvlauncher.game.version.installed.VersionType
import com.zikz.bluvlauncher.game.version.installed.VersionsManager
import com.zikz.bluvlauncher.game.version.installed.cleanup.GameAssetCleaner
import com.zikz.bluvlauncher.ui.activities.MainActivity
import com.zikz.bluvlauncher.ui.base.BaseScreen
import com.zikz.bluvlauncher.ui.components.BackgroundCard
import com.zikz.bluvlauncher.ui.components.CardTitleLayout
import com.zikz.bluvlauncher.ui.components.EdgeDirection
import com.zikz.bluvlauncher.ui.components.IconTextButton
import com.zikz.bluvlauncher.ui.components.MarqueeText
import com.zikz.bluvlauncher.ui.components.ScalingActionButton
import com.zikz.bluvlauncher.ui.components.ScalingLabel
import com.zikz.bluvlauncher.ui.components.fadeEdge
import com.zikz.bluvlauncher.ui.screens.NormalNavKey
import com.zikz.bluvlauncher.ui.screens.content.elements.CleanupOperation
import com.zikz.bluvlauncher.ui.screens.content.elements.GameFolderOperation
import com.zikz.bluvlauncher.ui.screens.content.elements.GameFolderOperationDialog
import com.zikz.bluvlauncher.ui.screens.content.elements.GamePathItemLayout
import com.zikz.bluvlauncher.ui.screens.content.elements.GamePathOperation
import com.zikz.bluvlauncher.ui.screens.content.elements.VersionCategory
import com.zikz.bluvlauncher.ui.screens.content.elements.VersionCategoryItem
import com.zikz.bluvlauncher.ui.screens.content.elements.VersionBarAction
import com.zikz.bluvlauncher.ui.screens.content.elements.VersionCategorySegments
import com.zikz.bluvlauncher.ui.screens.content.elements.VersionItemCallbacks
import com.zikz.bluvlauncher.ui.screens.content.elements.VersionItemLayout
import com.zikz.bluvlauncher.ui.screens.content.elements.VersionsOperation
import com.zikz.bluvlauncher.utils.ShortcutUtils
import com.zikz.bluvlauncher.utils.animation.swapAnimateDpAsState
import com.zikz.bluvlauncher.utils.canHandlePermission
import com.zikz.bluvlauncher.utils.checkStoragePermissions
import com.zikz.bluvlauncher.viewmodel.ErrorViewModel
import com.zikz.bluvlauncher.viewmodel.EventViewModel
import com.zikz.bluvlauncher.viewmodel.ScreenBackStackViewModel
import com.zikz.bluvlauncher.viewmodel.sendKeepScreen
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private class VersionsScreenViewModel : ViewModel() {
    /** 版本类别分类 */
    var versionCategory by mutableStateOf(VersionCategory.ALL)
        private set
    /** 重排序刷新key */
    var resortKey by mutableIntStateOf(0)
        private set

    /** 游戏路径相关操作 */
    var gamePathOperation by mutableStateOf<GamePathOperation>(GamePathOperation.None)

    /** 全部版本的数量 */
    var allVersionsCount by mutableIntStateOf(0)
    /** 原版版本数量 */
    var vanillaVersionsCount by mutableIntStateOf(0)
    /** 模组加载器版本数量 */
    var modloaderVersionsCount by mutableIntStateOf(0)

    fun startRefreshVersions() {
        if (!VersionsManager.isRefreshing.value) {
            VersionsManager.refresh("VersionsScreenViewModel.startRefreshVersions")
        }
    }

    private var currentJob: Job? = null
    private var mutex: Mutex = Mutex()

    /**
     * 变更当前版本列表的过滤类型
     */
    fun changeCategory(category: VersionCategory) {
        currentJob?.cancel()
        currentJob = viewModelScope.launch {
            mutex.withLock {
                this@VersionsScreenViewModel.versionCategory = category
            }
        }
    }

    /**
     * 重新排序当前版本列表
     */
    fun resortVersions() {
        resortKey++
    }

    /** 清理游戏文件操作 */
    var cleanupOperation by mutableStateOf<CleanupOperation>(CleanupOperation.None)

    /** 游戏无用资源清理者 */
    var cleaner by mutableStateOf<GameAssetCleaner?>(null)

    /** 游戏文件夹操作（移动版本） */
    var gameFolderOperation by mutableStateOf<GameFolderOperation>(GameFolderOperation.None)

    /** 版本移动器 */
    var mover by mutableStateOf<VersionMover?>(null)

    fun startMoveVersions(
        context: Context,
        versions: List<Version>,
        targetPath: String,
        onStart: () -> Unit = {},
        onStop: () -> Unit = {},
        onComplete: ((List<String>, List<Pair<String, String>>) -> Unit)? = null
    ) {
        mover = VersionMover(
            context = context,
            scope = viewModelScope,
            versions = versions,
            sourceGameHome = GamePathManager.currentPath.value,
            targetGamePath = targetPath,
            changeState = { gameFolderOperation = it }
        ).also {
            gameFolderOperation = GameFolderOperation.MoveVersionsProgress(it)
            it.start(
                onEnd = { moved, failed ->
                    mover = null
                    gameFolderOperation = GameFolderOperation.MoveVersionsResult(moved, failed)
                    onComplete?.invoke(moved, failed)
                    onStop()
                },
                onThrowable = { th ->
                    mover = null
                    gameFolderOperation = GameFolderOperation.None
                    onStop()
                }
            )
        }
        onStart()
    }

    fun cancelMove() {
        mover?.cancel()
        mover = null
        gameFolderOperation = GameFolderOperation.None
    }

    fun cleanUnusedFiles(
        onStart: () -> Unit = {},
        onStop: () -> Unit = {}
    ) {
        cleaner = GameAssetCleaner(
            scope = viewModelScope
        ).also {
            cleanupOperation = CleanupOperation.Clean
            it.start(
                onEnd = { count, size ->
                    cleaner = null
                    cleanupOperation = CleanupOperation.Success(count, size)
                    onStop()
                },
                onThrowable = { th ->
                    cleaner = null
                    cleanupOperation = CleanupOperation.Error(th)
                    onStop()
                }
            )
        }
        onStart()
    }

    fun cancelCleaner() {
        cleaner?.cancel()
        cleaner = null
        cleanupOperation = CleanupOperation.None
    }

    override fun onCleared() {
        cancelCleaner()
        cancelMove()
        currentJob?.cancel()
    }
}

@Composable
private fun rememberVersionViewModel() : VersionsScreenViewModel {
    return viewModel(
        key = NormalNavKey.VersionsManager.toString()
    ) {
        VersionsScreenViewModel()
    }
}

@Composable
private fun rememberVersions(
    versions: StateFlow<List<Version>>,
    viewModel: VersionsScreenViewModel,
): State<List<Version>> {
    val vers by versions.collectAsStateWithLifecycle()
    val category = viewModel.versionCategory
    val resortKey = viewModel.resortKey

    return remember(vers, category, resortKey) {
        derivedStateOf {
            viewModel.allVersionsCount = vers.size

            val vanillaVersions = vers
                .filter { ver -> ver.versionType == VersionType.VANILLA }
                .also { viewModel.vanillaVersionsCount = it.size }
            val modloaderVersions = vers
                .filter { ver -> ver.versionType == VersionType.MODLOADERS }
                .also { viewModel.modloaderVersionsCount = it.size }

            when (category) {
                VersionCategory.ALL -> vers
                VersionCategory.VANILLA -> vanillaVersions
                VersionCategory.MODLOADER -> modloaderVersions
            }.sortedWith(VersionComparator)
        }
    }
}

@Composable
fun VersionsManageScreen(
    backScreenViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    val viewModel = rememberVersionViewModel()
    val context = LocalContext.current

    val versions by rememberVersions(VersionsManager.versions, viewModel)
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()

    GamePathOperation(
        gamePathOperation = viewModel.gamePathOperation,
        changeState = { viewModel.gamePathOperation = it },
        submitError = submitError
    )

    GameFolderOperationDialog(
        operation = viewModel.gameFolderOperation,
        changeState = { viewModel.gameFolderOperation = it },
        versions = versions,
        onStartMove = { selectedVersions, targetPath ->
            viewModel.startMoveVersions(
                context = context,
                versions = selectedVersions,
                targetPath = targetPath,
                onStart = { eventViewModel.sendKeepScreen(true) },
                onStop = { eventViewModel.sendKeepScreen(false) }
            )
        }
    )

    BaseScreen(
        screenKey = NormalNavKey.VersionsManager,
        currentKey = backScreenViewModel.mainScreen.currentKey
    ) { isVisible ->
        Row {
            LeftMenu(
                isVisible = isVisible,
                isRefreshing = isRefreshing,
                swapToFileSelector = { path ->
                    backScreenViewModel.mainScreen.backStack.navigateToFileSelector(
                        startPath = path,
                        selectFile = false,
                        saveKey = NormalNavKey.VersionsManager
                    ) { path ->
                        viewModel.gamePathOperation = GamePathOperation.AddNewPath(path)
                    }
                },
                onCleanupGameFiles = {
                    if (viewModel.cleanupOperation == CleanupOperation.None) {
                        viewModel.cleanupOperation = CleanupOperation.Tip
                    }
                },
                onMoveVersions = {
                    viewModel.gameFolderOperation = GameFolderOperation.MoveVersionsSelect
                },
                changePathOperation = {
                    viewModel.gamePathOperation = it
                },
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(2.5f)
            )

            VersionsLayout(
                isVisible = isVisible,
                isRefreshing = isRefreshing,
                versions = versions,
                currentVersion = currentVersion,
                versionCategory = viewModel.versionCategory,
                onCategoryChange = { viewModel.changeCategory(it) },
                allVersionsCount = viewModel.allVersionsCount,
                vanillaVersionsCount = viewModel.vanillaVersionsCount,
                modloaderVersionsCount = viewModel.modloaderVersionsCount,
                navigateToVersions = navigateToVersions,
                navigateToExport = navigateToExport,
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(7.5f)
                    .padding(vertical = 12.dp)
                    .padding(end = 12.dp),
                submitError = submitError,
                onRefresh = {
                    viewModel.startRefreshVersions()
                },
                onVersionPinned = {
                    viewModel.resortVersions()
                },
                onInstall = {
                    backScreenViewModel.navigateToDownload()
                }
            )

            CleanupOperation(
                operation = viewModel.cleanupOperation,
                changeOperation = { viewModel.cleanupOperation = it },
                cleaner = viewModel.cleaner,
                onClean = {
                    viewModel.cleanUnusedFiles(
                        onStart = {
                            eventViewModel.sendKeepScreen(true)
                        },
                        onStop = {
                            eventViewModel.sendKeepScreen(false)
                        }
                    )
                },
                onCancel = {
                    viewModel.cancelCleaner()
                    eventViewModel.sendKeepScreen(false)
                },
                submitError = submitError
            )
        }
    }
}

@Composable
private fun LeftMenu(
    isVisible: Boolean,
    isRefreshing: Boolean,
    swapToFileSelector: (path: String) -> Unit,
    onCleanupGameFiles: () -> Unit,
    onMoveVersions: () -> Unit,
    changePathOperation: (GamePathOperation) -> Unit,
    modifier: Modifier = Modifier
) {
    val surfaceXOffset by swapAnimateDpAsState(
        targetValue = (-40).dp,
        swapIn = isVisible,
        isHorizontal = true
    )

    Column(
        modifier = modifier.offset { IntOffset(x = surfaceXOffset.roundToPx(), y = 0) },
    ) {
        val gamePaths by GamePathManager.gamePathData.collectAsStateWithLifecycle()
        val currentPath by GamePathManager.currentPath.collectAsStateWithLifecycle()
        val context = LocalContext.current

        //Game folders sit in their own rounded card, buttons stay below it
        BackgroundCard(
            modifier = Modifier
                .padding(start = 12.dp, end = 4.dp, top = 12.dp, bottom = 4.dp)
                .fillMaxWidth()
                .weight(1f),
            shape = MaterialTheme.shapes.extraLarge
        ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(all = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(gamePaths, key = { it.id }) { pathItem ->
                GamePathItemLayout(
                    item = pathItem,
                    selected = currentPath == pathItem.path,
                    enabled = canHandlePermission,
                    onClick = {
                        if (!isRefreshing) { //避免频繁刷新，防止currentGameInfo意外重置
                            if (pathItem.id == GamePathManager.DEFAULT_ID) {
                                GamePathManager.saveDefaultPath()
                            } else {
                                (context as? MainActivity)?.let { activity ->
                                    checkStoragePermissions(
                                        activity = activity,
                                        message = activity.getString(R.string.versions_manage_game_storage_permissions),
                                        messageSdk30 = activity.getString(R.string.versions_manage_game_storage_permissions_sdk30),
                                        hasPermission = {
                                            GamePathManager.saveCurrentPath(pathItem.id)
                                        }
                                    )
                                }
                            }
                        }
                    },
                    onDelete = {
                        changePathOperation(GamePathOperation.DeletePath(pathItem))
                    },
                    onRename = {
                        changePathOperation(GamePathOperation.RenamePath(pathItem))
                    }
                )
            }
        }
        }

        ScalingActionButton(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(top = 8.dp)
                .fillMaxWidth(),
            onClick = {
                (context as? MainActivity)?.let { activity ->
                    checkStoragePermissions(
                        activity = activity,
                        message = activity.getString(R.string.versions_manage_game_path_storage_permissions),
                        messageSdk30 = activity.getString(R.string.versions_manage_game_path_storage_permissions_sdk30),
                        hasPermission = {
                            swapToFileSelector(Environment.getExternalStorageDirectory().absolutePath)
                        }
                    )
                }
            },
            enabled = canHandlePermission
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(6.dp))
            MarqueeText(text = stringResource(R.string.versions_manage_game_path_add_new))
        }

        ScalingActionButton(
            modifier = Modifier
                .padding(PaddingValues(horizontal = 12.dp, vertical = 8.dp))
                .fillMaxWidth(),
            onClick = onMoveVersions,
            colors = ButtonDefaults.filledTonalButtonColors()
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painterResource(R.drawable.ic_folder_zip_outlined),
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(6.dp))
            MarqueeText(text = stringResource(R.string.versions_manage_move_versions))
        }

        ScalingActionButton(
            modifier = Modifier
                .padding(PaddingValues(horizontal = 12.dp, vertical = 8.dp))
                .fillMaxWidth(),
            onClick = onCleanupGameFiles,
            colors = ButtonDefaults.filledTonalButtonColors()
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painterResource(R.drawable.ic_delete_filled),
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(6.dp))
            MarqueeText(text = stringResource(R.string.versions_manage_cleanup))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VersionsLayout(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    isRefreshing: Boolean,
    versions: List<Version>,
    currentVersion: Version?,
    versionCategory: VersionCategory,
    onCategoryChange: (VersionCategory) -> Unit,
    allVersionsCount: Int,
    vanillaVersionsCount: Int,
    modloaderVersionsCount: Int,
    navigateToVersions: (Version) -> Unit,
    navigateToExport: (Version) -> Unit,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    onRefresh: () -> Unit,
    onVersionPinned: () -> Unit,
    onInstall: () -> Unit,
) {
    val context = LocalContext.current
    val surfaceYOffset by swapAnimateDpAsState(
        targetValue = (-40).dp,
        swapIn = isVisible
    )

    BackgroundCard(
        modifier = modifier.offset { IntOffset(x = 0, y = surfaceYOffset.roundToPx()) },
        shape = MaterialTheme.shapes.extraLarge
    ) {
        if (isRefreshing) { //版本正在刷新中
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingIndicator()
            }
        } else {
            var versionsOperation by remember { mutableStateOf<VersionsOperation>(VersionsOperation.None) }
            VersionsOperation(
                versionsOperation = versionsOperation,
                updateVersionsOperation = { versionsOperation = it },
                submitError = submitError
            )

            Column(modifier = Modifier.fillMaxSize()) {
                CardTitleLayout {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VersionCategorySegments(
                            modifier = Modifier.weight(1f),
                            selected = versionCategory,
                            counts = mapOf(
                                VersionCategory.ALL to allVersionsCount,
                                VersionCategory.VANILLA to vanillaVersionsCount,
                                VersionCategory.MODLOADER to modloaderVersionsCount
                            ),
                            onChange = onCategoryChange
                        )
                        VersionBarAction(
                            icon = R.drawable.ic_refresh,
                            description = stringResource(R.string.generic_refresh),
                            onClick = onRefresh
                        )
                        VersionBarAction(
                            icon = R.drawable.ic_download,
                            description = stringResource(R.string.versions_manage_install_new),
                            onClick = onInstall,
                            filled = true
                        )
                    }
                }

                var searchQuery by remember { mutableStateOf("") }
                val shownVersions = remember(versions, searchQuery) {
                    val query = searchQuery.trim()
                    if (query.isEmpty()) versions
                    else versions.filter { it.getVersionName().contains(query, ignoreCase = true) }
                }

                if (versions.isNotEmpty()) {
                    SimpleTextInputField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        hint = {
                            Text(
                                text = stringResource(R.string.versions_manage_search),
                                style = TextStyle(
                                    color = LocalContentColor.current,
                                    fontSize = 12.sp
                                )
                            )
                        },
                        color = itemColor(),
                        contentColor = onItemColor(),
                        singleLine = true
                    )
                }

                if (shownVersions.isNotEmpty()) {
                    val scrollState = rememberLazyListState()
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .scrollbar(
                                state = scrollState.scrollIndicatorState,
                                orientation = Orientation.Vertical,
                            )
                            .clipToBounds(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        state = scrollState,
                    ) {
                        items(shownVersions, key = { it.toString() }) { version ->
                            val callbacks = remember(version) {
                                VersionItemCallbacks(
                                    submitError = submitError,
                                    onSelected = {
                                        if (version == currentVersion) return@VersionItemCallbacks
                                        if (!VersionsManager.saveVersion(version)) {
                                            //不允许选择无效版本
                                            versionsOperation = VersionsOperation.InvalidDelete(version)
                                        }
                                    },
                                    onSettingsClick = { navigateToVersions(version) },
                                    onRenameClick = { versionsOperation = VersionsOperation.Rename(version) },
                                    onCopyClick = { versionsOperation = VersionsOperation.Copy(version) },
                                    onExportClick = { navigateToExport(version) },
                                    onDeleteClick = { versionsOperation = VersionsOperation.Delete(version) },
                                    onPinned = onVersionPinned,
                                    onAddShortcutClick = { ShortcutUtils.pinVersion(context, version) }
                                )
                            }
                            VersionItemLayout(
                                version = version,
                                selected = version == currentVersion,
                                callbacks = callbacks,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .animateItem()
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        ScalingLabel(
                            modifier = Modifier.align(Alignment.Center),
                            text = stringResource(
                                if (versions.isEmpty()) R.string.versions_manage_no_versions
                                else R.string.versions_manage_no_match
                            )
                        )
                    }
                }
            }
        }
    }
}
