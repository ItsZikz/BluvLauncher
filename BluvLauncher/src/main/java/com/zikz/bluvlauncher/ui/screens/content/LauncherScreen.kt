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

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.platform.LocalContext
import com.zikz.bluvlauncher.ui.screens.content.elements.HomeMedia
import com.zikz.bluvlauncher.ui.screens.content.elements.HomeMediaDialog
import com.zikz.bluvlauncher.ui.screens.content.elements.HomeMediaFill
import com.zikz.bluvlauncher.ui.screens.content.elements.HomeMediaSlot
import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import java.util.Locale
import com.zikz.bluvlauncher.game.download.assets.platform.Platform
import com.zikz.bluvlauncher.game.download.assets.platform.PlatformClasses
import com.zikz.bluvlauncher.game.download.assets.platform.PlatformSearchFilter
import com.zikz.bluvlauncher.game.download.assets.platform.PlatformSortField
import com.zikz.bluvlauncher.game.download.assets.platform.searchAssets
import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import com.zikz.bluvlauncher.ui.theme.onGradient
import androidx.compose.foundation.layout.IntrinsicSize
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import com.zikz.bluvlauncher.ui.components.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.window.Dialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.zikz.bluvlauncher.BuildConfig
import com.zikz.bluvlauncher.BuildKeys
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.game.account.AccountsManager
import com.zikz.bluvlauncher.game.version.installed.Version
import com.zikz.bluvlauncher.game.version.installed.VersionsManager
import com.zikz.bluvlauncher.ui.base.BaseScreen
import com.zikz.bluvlauncher.ui.components.BackgroundCard
import com.zikz.bluvlauncher.ui.components.MarkdownView
import com.zikz.bluvlauncher.ui.components.MarqueeText
import com.zikz.bluvlauncher.ui.components.ScalingActionButton
import com.zikz.bluvlauncher.ui.components.defaultMarkdownConfig
import com.iffly.compose.markdown.config.MarkdownRenderConfig
import com.iffly.compose.markdown.style.ListTheme
import com.iffly.compose.markdown.style.MarkdownTheme
import com.zikz.bluvlauncher.ui.screens.NestedNavKey
import com.zikz.bluvlauncher.ui.screens.NormalNavKey
import com.zikz.bluvlauncher.ui.screens.TitledNavKey
import com.zikz.bluvlauncher.ui.screens.content.elements.AccountAvatar
import com.zikz.bluvlauncher.ui.screens.content.elements.CommonVersionInfoLayout
import com.zikz.bluvlauncher.ui.screens.content.elements.AboutDialog
import com.zikz.bluvlauncher.ui.screens.content.elements.VersionIconImage
import com.zikz.bluvlauncher.ui.screens.game.elements.PerformanceSettingsDialog
import com.zikz.bluvlauncher.ui.screens.game.elements.PerformanceSettingsOperation
import com.zikz.bluvlauncher.ui.screens.main.custom_home.MarkdownBlock
import com.zikz.bluvlauncher.ui.screens.main.custom_home.customHomePage
import com.zikz.bluvlauncher.ui.theme.cardColor
import com.zikz.bluvlauncher.ui.screens.navigateTo
import com.zikz.bluvlauncher.ui.screens.removeAndNavigateTo
import com.zikz.bluvlauncher.utils.animation.swapAnimateDpAsState
import com.zikz.bluvlauncher.viewmodel.HomePageState
import com.zikz.bluvlauncher.viewmodel.LocalHomePageViewModel
import com.zikz.bluvlauncher.viewmodel.ScreenBackStackViewModel

@Composable
fun LauncherScreen(
    backStackViewModel: ScreenBackStackViewModel,
    navigateToVersions: (Version) -> Unit,
    onLaunchGame: (Version?) -> Unit,
    onOpenLink: (String) -> Unit,
    onHomePageEvent: (MarkdownBlock.Button.Event) -> Unit,
    onNavigateToLog: (String) -> Unit = {},
) {
    BaseScreen(
        screenKey = NormalNavKey.LauncherMain,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->
        var showAboutDialog by remember { mutableStateOf(false) }
        var performanceSettingsState by remember { mutableStateOf<PerformanceSettingsOperation>(PerformanceSettingsOperation.None) }

        if (showAboutDialog) {
            AboutDialog(onDismissRequest = { showAboutDialog = false })
        }

        PerformanceSettingsDialog(
            operation = performanceSettingsState,
            onDismissRequest = { performanceSettingsState = PerformanceSettingsOperation.None }
        )

        //The page scrolls vertically so the tabs, log and side image are always fully reachable on short screens
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val bottomHeight = maxOf(260.dp, (maxHeight - 20.dp) * 0.5f)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeHeroRow(
                isVisible = isVisible,
                onInstallClick = { backStackViewModel.navigateToDownload() },
                onFpsClick = {
                    performanceSettingsState = PerformanceSettingsOperation.Fps
                },
                onVersionsClick = {
                    backStackViewModel.mainScreen.removeAndNavigateTo(
                        remove = NestedNavKey.VersionSettings::class,
                        screenKey = NormalNavKey.VersionsManager
                    )
                },
                onInfoClick = {
                    showAboutDialog = true
                },
                onLaunchGame = onLaunchGame,
                toVersionManageScreen = {
                    backStackViewModel.mainScreen.removeAndNavigateTo(
                        remove = NestedNavKey.VersionSettings::class,
                        screenKey = NormalNavKey.VersionsManager
                    )
                },
                toVersionSettingsScreen = {
                    VersionsManager.currentVersion.value?.let { version ->
                        navigateToVersions(version)
                    }
                }
            )

            Row(
                modifier = Modifier
                    .height(bottomHeight)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompositionLocalProvider(
                    LocalUriHandler provides object : UriHandler {
                        override fun openUri(uri: String) {
                            onOpenLink(uri)
                        }
                    }
                ) {
                    ContentMenu(
                        modifier = Modifier.weight(5f),
                        isVisible = isVisible,
                        onHomePageEvent = onHomePageEvent,
                        onNavigateToLog = onNavigateToLog,
                        onOpenSearch = { tab ->
                            backStackViewModel.navigateToDownload(
                                when (tab) {
                                    HomeTab.MOD -> backStackViewModel.downloadModScreen
                                    HomeTab.SHADER -> backStackViewModel.downloadShadersScreen
                                    HomeTab.RESOURCEPACK -> backStackViewModel.downloadResourcePackScreen
                                    else -> null
                                }
                            )
                        },
                        onOpenVersionPage = { page ->
                            VersionsManager.currentVersion.value?.let { version ->
                                val key = NestedNavKey.VersionSettings(version)
                                key.clearWith(page)
                                backStackViewModel.mainScreen.removeAndNavigateTo(
                                    remove = NestedNavKey.VersionSettings::class,
                                    screenKey = key
                                )
                            }
                        }
                    )
                }

                HomeMediaPanel(
                    isVisible = isVisible,
                    modifier = Modifier
                        .weight(3f)
                        .fillMaxHeight()
                )
            }
        }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ContentMenu(
    isVisible: Boolean,
    onHomePageEvent: (MarkdownBlock.Button.Event) -> Unit,
    onNavigateToLog: (String) -> Unit,
    onOpenSearch: (HomeTab) -> Unit,
    onOpenVersionPage: (TitledNavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    val yOffset by swapAnimateDpAsState(
        targetValue = (-40).dp,
        swapIn = isVisible
    )

    val homePageViewModel = LocalHomePageViewModel.current
    val pageState by homePageViewModel.pageState.collectAsStateWithLifecycle()
    val config = defaultMarkdownConfig()

    Column(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (BuildConfig.DEBUG) {
            //debug版本关不掉的警告，防止有人把测试版当正式版用 XD
            BackgroundCard(shape = MaterialTheme.shapes.extraLarge) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.generic_warning),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.launcher_version_debug_warning, BuildKeys.LAUNCHER_NAME),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        modifier = Modifier
                            .alpha(0.8f)
                            .align(Alignment.End),
                        text = stringResource(R.string.launcher_version_debug_warning_cant_close),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Home tabs (changelog, latest log, mods, shaders, resource packs) fill the remaining space
        HomeTabs(
            modifier = Modifier.weight(1f),
            onNavigateToLog = onNavigateToLog,
            onOpenSearch = onOpenSearch,
            onOpenVersionPage = onOpenVersionPage
        )

        // Home page content below (only shown when configured)
        when (val state = pageState) {
            is HomePageState.Blank -> {}
            is HomePageState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LoadingIndicator()
                        Text(
                            text = stringResource(R.string.settings_launcher_home_page_loading),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
            is HomePageState.None -> {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    customHomePage(
                        blocks = state.page,
                        config = config,
                        onEvent = onHomePageEvent
                    )
                }
            }
        }
    }
}

private const val CHANGELOGS_URL = "https://raw.githubusercontent.com/ItsZikz/BluvLauncher/refs/heads/main/CHANGELOGS_UPDATE.md"
private const val CHANGELOGS_UPDATE_TR = "https://raw.githubusercontent.com/ItsZikz/BluvLauncher/refs/heads/main/CHANGELOGS_UPDATE_TR.md"
private const val CHANGELOGS_UPDATE_ID = "https://raw.githubusercontent.com/ItsZikz/BluvLauncher/refs/heads/main/CHANGELOGS_UPDATE_ID.md"

private enum class HomeTab(@StringRes val titleRes: Int, @DrawableRes val iconRes: Int) {
    MOD(R.string.home_tab_mod, R.drawable.ic_extension_outlined),
    SHADER(R.string.home_tab_shader, R.drawable.ic_lightbulb),
    RESOURCEPACK(R.string.home_tab_resourcepack, R.drawable.ic_format_paint_outlined),
    CHANGELOG(R.string.home_tab_changelog, R.drawable.ic_article_outlined),
    LOG(R.string.home_tab_log, R.drawable.ic_terminal_outlined)
}

@Composable
private fun HomeTabs(
    onNavigateToLog: (String) -> Unit,
    onOpenSearch: (HomeTab) -> Unit,
    onOpenVersionPage: (TitledNavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tab by rememberSaveable { mutableStateOf(HomeTab.MOD) }
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HomeTab.entries.forEach { entry ->
                HomeTabChip(
                    label = stringResource(entry.titleRes),
                    iconRes = entry.iconRes,
                    selected = tab == entry,
                    onClick = { tab = entry }
                )
            }
        }

        Box(modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
        ) {
            when (tab) {
                HomeTab.CHANGELOG -> ChangelogCard(modifier = Modifier.fillMaxSize())
                HomeTab.LOG -> LastLogCard(
                    modifier = Modifier.fillMaxSize(),
                    onNavigateToLog = onNavigateToLog
                )
                HomeTab.MOD -> ResourceTabCard(
                    modifier = Modifier.fillMaxSize(),
                    classes = PlatformClasses.MOD,
                    icon = painterResource(R.drawable.ic_extension_outlined),
                    title = stringResource(R.string.mods_manage),
                    summary = stringResource(R.string.home_tab_mod_summary),
                    manageEnabled = currentVersion != null,
                    onExplore = { onOpenSearch(HomeTab.MOD) },
                    onManage = { onOpenVersionPage(NormalNavKey.Versions.ModsManager) }
                )
                HomeTab.SHADER -> ResourceTabCard(
                    modifier = Modifier.fillMaxSize(),
                    classes = PlatformClasses.SHADERS,
                    icon = painterResource(R.drawable.ic_image_outlined),
                    title = stringResource(R.string.shader_pack_manage),
                    summary = stringResource(R.string.home_tab_shader_summary),
                    manageEnabled = currentVersion != null,
                    onExplore = { onOpenSearch(HomeTab.SHADER) },
                    onManage = { onOpenVersionPage(NormalNavKey.Versions.ShadersManager) }
                )
                HomeTab.RESOURCEPACK -> ResourceTabCard(
                    modifier = Modifier.fillMaxSize(),
                    classes = PlatformClasses.RESOURCE_PACK,
                    icon = painterResource(R.drawable.ic_folder_zip_outlined),
                    title = stringResource(R.string.resource_pack_manage),
                    summary = stringResource(R.string.home_tab_resourcepack_summary),
                    manageEnabled = currentVersion != null,
                    onExplore = { onOpenSearch(HomeTab.RESOURCEPACK) },
                    onManage = { onOpenVersionPage(NormalNavKey.Versions.ResourcePackManager) }
                )
            }
        }
    }
}

@Composable
private fun HomeTabChip(
    label: String,
    @DrawableRes iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val gradient = LocalAccentGradient.current
    val onAccent = if (gradient.start.luminance() > 0.6f) Color.Black else Color.White
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) Brush.horizontalGradient(listOf(gradient.start, gradient.end))
                else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.08f)))
            )
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        val tint = if (selected) onAccent else LocalContentColor.current
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                modifier = Modifier.size(18.dp),
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = tint
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = tint,
                maxLines = 1
            )
        }
    }
}

/** Minimal data of a "top downloads" entry shown on the Home tab tiles */
private data class TopAsset(
    val title: String,
    val iconUrl: String?,
    val downloads: Long
)

//Kept for the whole session so switching tabs does not re-query the platform
private val topAssetsCache = mutableStateMapOf<PlatformClasses, List<TopAsset>>()

private fun formatDownloads(count: Long): String = when {
    count >= 1_000_000_000L -> String.format(Locale.US, "%.1fB", count / 1_000_000_000.0)
    count >= 1_000_000L -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
    count >= 1_000L -> String.format(Locale.US, "%.1fK", count / 1_000.0)
    else -> count.toString()
}

@Composable
private fun ResourceTabCard(
    classes: PlatformClasses,
    icon: Painter,
    title: String,
    summary: String,
    manageEnabled: Boolean,
    onExplore: () -> Unit,
    onManage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gradient = LocalAccentGradient.current
    val onAccent = if (gradient.start.luminance() > 0.6f) Color.Black else Color.White
    val top = topAssetsCache[classes]

    //Top 3 most downloaded on Modrinth; on failure the tiles simply stay as placeholders
    LaunchedEffect(classes) {
        if (topAssetsCache[classes] != null) return@LaunchedEffect
        searchAssets(
            searchPlatform = Platform.MODRINTH,
            searchFilter = PlatformSearchFilter(sortField = PlatformSortField.DOWNLOADS, limit = 3),
            platformClasses = classes,
            onSuccess = { result ->
                val list = result.getAssetsPage(classes).data.take(3).map { (data, _) ->
                    TopAsset(
                        title = data.platformTitle(),
                        iconUrl = data.platformIconUrl(),
                        downloads = data.platformDownloadCount()
                    )
                }
                if (list.isNotEmpty()) topAssetsCache[classes] = list
            },
            onError = { }
        )
    }

    BackgroundCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(gradient.start, gradient.end))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = icon,
                        contentDescription = null,
                        tint = onAccent
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (manageEnabled) summary else stringResource(R.string.home_tab_no_version),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.alpha(0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ScalingActionButton(
                    onClick = onExplore,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = stringResource(R.string.home_tab_explore), maxLines = 1)
                }
                ScalingActionButton(
                    onClick = onManage,
                    enabled = manageEnabled,
                    colors = ButtonDefaults.filledTonalButtonColors(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(text = stringResource(R.string.home_tab_manage), maxLines = 1)
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (index in 0 until 3) {
                    val asset = top?.getOrNull(index)
                    TopAssetTile(
                        rank = index + 1,
                        asset = asset,
                        onClick = onExplore,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

/** Square tile for one top-downloaded entry; a null [asset] renders a quiet placeholder */
@Composable
private fun TopAssetTile(
    rank: Int,
    asset: TopAsset?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradient = LocalAccentGradient.current
    val onAccent = if (gradient.start.luminance() > 0.6f) Color.Black else Color.White
    val shape = MaterialTheme.shapes.large
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Black.copy(alpha = 0.35f))))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.35f), gradient.start.copy(alpha = 0.25f), Color.Transparent)
                ),
                shape = shape
            )
            .clickable(enabled = asset != null, onClick = onClick)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            if (asset?.iconUrl != null) {
                AsyncImage(
                    model = asset.iconUrl,
                    contentDescription = asset.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = "#$rank",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = onAccent,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(gradient.start, gradient.end)))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            )
        }
        if (asset != null) {
            Text(
                text = asset.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    modifier = Modifier.size(12.dp),
                    painter = painterResource(R.drawable.ic_download),
                    contentDescription = null,
                )
                Text(
                    text = formatDownloads(asset.downloads),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.alpha(0.8f),
                    maxLines = 1
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.7f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.10f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.4f)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.07f))
            )
        }
    }
}

@Composable
private fun LastLogCard(
    modifier: Modifier = Modifier,
    onNavigateToLog: (String) -> Unit
) {
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val logFile = remember(currentVersion) {
        currentVersion?.let { VersionsManager.getLatestLog(it) }
    }
    val logExists = remember(logFile) { logFile?.exists() == true }

    BackgroundCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        onClick = {
            if (logExists) logFile?.absolutePath?.let { onNavigateToLog(it) }
        },
        enabled = logExists
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.stats_last_log),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
                if (!logExists || logFile == null) {
                    Text(
                        text = stringResource(R.string.stats_no_log),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.alpha(0.6f)
                    )
                } else {
                    Text(
                        text = remember(logFile) {
                            try {
                                logFile.readText().take(2000)
                            } catch (e: Exception) { "" }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .alpha(0.5f)
                            .bottomFade(36.dp, cardColor())
                    )
                    Text(
                        text = stringResource(R.string.stats_click_for_more),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                }
            }
            if (logExists) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_play_arrow_filled),
                        contentDescription = stringResource(R.string.generic_open_link),
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VersionSelector(
    onLaunchGame: (Version?) -> Unit,
    toVersionManageScreen: () -> Unit,
    toVersionSettingsScreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val version by VersionsManager.currentVersion.collectAsStateWithLifecycle()
    val isRefreshing by VersionsManager.isRefreshing.collectAsStateWithLifecycle()

        var showList by remember { mutableStateOf(false) }
        var versionManagerRow by remember { mutableStateOf<LayoutCoordinates?>(null) }
        Box(
            modifier = modifier
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .onGloballyPositioned { coordinates ->
                            versionManagerRow = coordinates
                        }
                ) {
                    VersionManagerLayout(
                        isRefreshing = isRefreshing,
                        version = version,
                        modifier = Modifier
                            .padding(4.dp)
                            .fillMaxWidth(),
                        swapToVersionManage = toVersionManageScreen,
                        openListMenu = { showList = true },
                    )
                }
                version?.takeIf { !isRefreshing && it.isValid() }?.let {
                    IconButton(
                        modifier = Modifier.padding(end = 8.dp),
                        onClick = toVersionSettingsScreen
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings_filled),
                            contentDescription = stringResource(R.string.versions_manage_settings)
                        )
                    }
                }
            }

            val menuAnchor = versionManagerRow
            val menuAnchorBounds = menuAnchor?.boundsInParent()
            val menuAnchorX = menuAnchorBounds?.left ?: 0f
            val menuAnchorHeight = menuAnchorBounds?.height ?: 0f

            DropdownMenu(
                expanded = showList && menuAnchor != null,
                onDismissRequest = { showList = false },
                modifier = Modifier.width(260.dp),
                offset = DpOffset(
                    x = with(LocalDensity.current) { menuAnchorX.toDp() },
                    y = with(LocalDensity.current) { (-menuAnchorHeight).toDp() } - 8.dp
                ),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                val versions by VersionsManager.versions.collectAsStateWithLifecycle()
                versions.forEach { version0 ->
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CommonVersionInfoLayout(
                                    modifier = Modifier.weight(1f),
                                    version = version0,
                                    iconSize = 28.dp
                                )
                                IconButton(
                                    onClick = {
                                        onLaunchGame(version0)
                                        showList = false
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_play_arrow_filled),
                                        contentDescription = stringResource(R.string.main_launch_game),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        onClick = {
                            if (version == version0) return@DropdownMenuItem
                            VersionsManager.saveVersion(version0)
                            showList = false
                        }
                    )
                }
            }
        }
}

@Composable
private fun HomeMediaPanel(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val yOffset by swapAnimateDpAsState(
        targetValue = (-40).dp,
        swapIn = isVisible
    )
    var showMediaDialog by remember { mutableStateOf(false) }
    val hasMedia = remember(HomeMedia.version) { HomeMedia.get(HomeMediaSlot.PANEL) != null }

    //Free slot (photo / GIF / video)
    BackgroundCard(
        modifier = modifier.offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
        shape = MaterialTheme.shapes.extraLarge,
        onClick = { showMediaDialog = true }
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            HomeMediaFill(HomeMediaSlot.PANEL)
            if (!hasMedia) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(8.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(22.dp),
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        tint = LocalContentColor.current.copy(alpha = 0.7f)
                    )
                    Text(
                        text = stringResource(R.string.home_media_add_hint),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.alpha(0.7f)
                    )
                }
            }
        }
    }

    if (showMediaDialog) {
        HomeMediaDialog(
            slot = HomeMediaSlot.PANEL,
            onDismiss = { showMediaDialog = false },
            onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        )
    }
}

/**
 * Top of the home page: a welcome hero with quick shortcuts (performance overlay, versions, about)
 * next to a card that jumps straight to installing a Minecraft version.
 */
@Composable
private fun HomeHeroRow(
    isVisible: Boolean,
    onInstallClick: () -> Unit,
    onFpsClick: () -> Unit,
    onVersionsClick: () -> Unit,
    onInfoClick: () -> Unit,
    onLaunchGame: (Version?) -> Unit,
    toVersionManageScreen: () -> Unit,
    toVersionSettingsScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val yOffset by swapAnimateDpAsState(
        targetValue = (-32).dp,
        swapIn = isVisible
    )
    val gradient = LocalAccentGradient.current
    var showHeroMediaDialog by remember { mutableStateOf(false) }
    val heroHasMedia = remember(HomeMedia.version) { HomeMedia.get(HomeMediaSlot.HERO) != null }
    var showVersionMediaDialog by remember { mutableStateOf(false) }
    val versionHasMedia = remember(HomeMedia.version) { HomeMedia.get(HomeMediaSlot.VERSION) != null }
    val currentVersion by VersionsManager.currentVersion.collectAsStateWithLifecycle()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .offset { IntOffset(x = 0, y = yOffset.roundToPx()) },
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BackgroundCard(
            modifier = Modifier
                .weight(6f)
                .fillMaxHeight(),
            shape = MaterialTheme.shapes.large
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                //Optional photo / GIF / video behind the hero; the scrim keeps the text readable
                Box(modifier = Modifier.matchParentSize()) {
                    HomeMediaFill(HomeMediaSlot.HERO)
                    if (heroHasMedia) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.55f))
                                    )
                                )
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_welcome),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.alpha(0.7f)
                    )
                    Text(
                        text = "Minecraft Java",
                        style = MaterialTheme.typography.headlineSmall.copy(brush = gradient.horizontal()),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.home_hero_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.alpha(0.75f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        QuickAction(
                            modifier = Modifier.weight(1f),
                            icon = painterResource(R.drawable.ic_video_settings),
                            label = stringResource(R.string.game_menu_option_fps_settings),
                            onClick = onFpsClick
                        )
                        QuickAction(
                            modifier = Modifier.weight(1f),
                            icon = painterResource(R.drawable.ic_assignment_filled),
                            label = stringResource(R.string.page_title_version_manage),
                            onClick = onVersionsClick
                        )
                        QuickAction(
                            modifier = Modifier.weight(1f),
                            icon = painterResource(R.drawable.ic_info_outlined),
                            label = stringResource(R.string.about_launcher_title),
                            onClick = onInfoClick
                        )
                    }
                }

                //Button to add / change the hero photo, GIF or video
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .clickable { showHeroMediaDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        painter = painterResource(R.drawable.ic_image_outlined),
                        contentDescription = stringResource(R.string.home_media_title),
                        tint = Color.White
                    )
                }
            }
        }

        //Minecraft version card: the selected version, Launch/Install and an optional photo/GIF/video
        BackgroundCard(
            modifier = Modifier
                .weight(4f)
                .fillMaxHeight(),
            shape = MaterialTheme.shapes.large
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.matchParentSize()) {
                    HomeMediaFill(HomeMediaSlot.VERSION)
                    if (versionHasMedia) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.55f))
                                    )
                                )
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.padding(end = 38.dp)) {
                        Text(
                            text = stringResource(R.string.home_release_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.home_release_text),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.alpha(0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    VersionSelector(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .background(Color.Black.copy(alpha = 0.28f)),
                        onLaunchGame = onLaunchGame,
                        toVersionManageScreen = toVersionManageScreen,
                        toVersionSettingsScreen = toVersionSettingsScreen
                    )
                    //With a version selected the main button launches the game; otherwise it installs one
                    ScalingActionButton(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (currentVersion != null) onLaunchGame(null) else onInstallClick()
                        }
                    ) {
                        MarqueeText(
                            text = stringResource(
                                if (currentVersion != null) R.string.main_launch_game else R.string.home_release_install
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.4f))
                        .clickable { showVersionMediaDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        painter = painterResource(R.drawable.ic_image_outlined),
                        contentDescription = stringResource(R.string.home_media_title),
                        tint = Color.White
                    )
                }
            }
        }
    }

    if (showHeroMediaDialog) {
        HomeMediaDialog(
            slot = HomeMediaSlot.HERO,
            onDismiss = { showHeroMediaDialog = false },
            onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        )
    }
    if (showVersionMediaDialog) {
        HomeMediaDialog(
            slot = HomeMediaSlot.VERSION,
            onDismiss = { showVersionMediaDialog = false },
            onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
        )
    }
}

@Composable
private fun QuickAction(
    icon: Painter,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackgroundCard(
        modifier = modifier,
        shape = CircleShape,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = icon,
                contentDescription = null,
                tint = LocalAccentGradient.current.start
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VersionManagerLayout(
    isRefreshing: Boolean,
    version: Version?,
    swapToVersionManage: () -> Unit,
    openListMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(shape = MaterialTheme.shapes.large)
            .combinedClickable(
                role = Role.Button,
                onClick = swapToVersionManage,
                onLongClick = {
                    if (version != null) openListMenu()
                }
            )
            .padding(PaddingValues(all = 8.dp))
    ) {
        if (isRefreshing) {
            Box(modifier = Modifier.fillMaxWidth()) {
                LoadingIndicator(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.Center)
                )
            }
        } else {
            VersionIconImage(
                version = version,
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.CenterVertically)
            )
            Spacer(modifier = Modifier.width(8.dp))

            if (version == null) {
                Text(
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .basicMarquee(iterations = Int.MAX_VALUE),
                    text = stringResource(R.string.versions_manage_no_versions),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .align(Alignment.CenterVertically)
                ) {
                    Text(
                        modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                        text = version.getVersionName(),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                    if (version.isValid()) {
                        Text(
                            modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                            text = version.getVersionSummary(),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangelogCard(
    modifier: Modifier = Modifier
) {
    var content by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var showDialog by remember { mutableStateOf(false) }

    //"in" is the legacy code Android still reports for Indonesian on some versions
    val language = LocalConfiguration.current.locales[0].language
    val localizedUrl = when (language) {
        "tr" -> CHANGELOGS_UPDATE_TR
        "in", "id" -> CHANGELOGS_UPDATE_ID
        else -> CHANGELOGS_URL
    }

    LaunchedEffect(localizedUrl) {
        isLoading = true
        //the localized file is tried first; the default (English) file is the fallback
        content = withContext(Dispatchers.IO) {
            listOf(localizedUrl, CHANGELOGS_URL).distinct().firstNotNullOfOrNull { url ->
                try {
                    java.net.URL(url).readText().takeIf { it.isNotBlank() }
                } catch (_: Exception) {
                    null
                }
            }
        }
        isLoading = false
    }

    BackgroundCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        onClick = { if (content != null) showDialog = true }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 8.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
            ) {
                val isTablet = LocalConfiguration.current.screenWidthDp >= 600

                Text(
                    text = stringResource(R.string.stats_changelog),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
                when {
                    isLoading -> {
                        Text(
                            text = stringResource(R.string.stats_changelog_loading),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.alpha(0.6f)
                        )
                    }
                    content == null -> {
                        Text(
                            text = stringResource(R.string.generic_error),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.alpha(0.6f)
                        )
                    }
                    else -> {
                        val contentText = content!!
                        val previewText = remember(contentText) {
                            val lines = contentText.lines()
                            if (lines.size <= 2) contentText
                            else lines.dropLast(2).joinToString("\n")
                        }
                        val bodySize = if (isTablet) MaterialTheme.typography.bodySmall.fontSize else MaterialTheme.typography.labelSmall.fontSize
                        val primary = MaterialTheme.colorScheme.primary
                        val onSurface = MaterialTheme.colorScheme.onSurface
                        val cardConfig = remember(bodySize, primary, onSurface) {
                            MarkdownRenderConfig.Builder()
                                .markdownTheme(
                                    MarkdownTheme(
                                        textStyle = TextStyle(fontSize = bodySize, lineHeight = bodySize * 1.4f, color = onSurface),
                                        headStyle = mapOf(
                                            1 to TextStyle(fontSize = bodySize * 1.2f, lineHeight = bodySize * 1.5f, fontWeight = FontWeight.Bold, color = primary),
                                            2 to TextStyle(fontSize = bodySize * 1.1f, lineHeight = bodySize * 1.4f, fontWeight = FontWeight.Bold, color = primary),
                                            3 to TextStyle(fontSize = bodySize, lineHeight = bodySize * 1.3f, fontWeight = FontWeight.SemiBold, color = primary),
                                        ),
                                        listTheme = ListTheme(
                                            markerTextStyle = TextStyle(
                                                fontSize = bodySize,
                                                lineHeight = bodySize * 1.4f,
                                                textAlign = TextAlign.End,
                                                color = onSurface,
                                            ),
                                        ),
                                    )
                                )
                                .build()
                        }
                        MarkdownView(
                            content = previewText,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .bottomFade(48.dp, cardColor()),
                            config = cardConfig,
                        )
                        Text(
                            text = stringResource(R.string.stats_click_for_more),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }

    if (showDialog && content != null) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .fillMaxHeight(0.85f),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    val dialogConfig = defaultMarkdownConfig()
                    MarkdownView(
                        content = "# ${stringResource(R.string.stats_changelog)}\n\n${content!!}",
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        config = dialogConfig
                    )
                    Button(
                        onClick = { showDialog = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Text(text = stringResource(R.string.generic_close))
                    }
                }
            }
        }
    }
}

private fun Modifier.bottomFade(edgeHeight: androidx.compose.ui.unit.Dp, targetColor: Color = Color.Transparent): Modifier = this
    .graphicsLayer(clip = true)
    .drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    targetColor
                ),
                startY = size.height - edgeHeight.toPx(),
                endY = size.height
            ),
            size = size
        )
    }
