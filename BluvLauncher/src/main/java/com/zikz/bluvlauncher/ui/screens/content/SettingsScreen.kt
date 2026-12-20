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

import androidx.compose.foundation.basicMarquee
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.zikz.bluvlauncher.ui.theme.LocalAccentGradient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import com.zikz.bluvlauncher.ui.components.SectionMenuItem
import com.zikz.bluvlauncher.ui.components.sectionPanel
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.setting.AllSettings
import com.zikz.bluvlauncher.ui.base.BaseScreen
import com.zikz.bluvlauncher.ui.components.WarningCard
import com.zikz.bluvlauncher.ui.components.fadeEdge
import com.zikz.bluvlauncher.ui.screens.NestedNavKey
import com.zikz.bluvlauncher.ui.screens.NormalNavKey
import com.zikz.bluvlauncher.ui.screens.TitledNavKey
import com.zikz.bluvlauncher.ui.screens.content.elements.CategoryIcon
import com.zikz.bluvlauncher.ui.screens.content.elements.CategoryItem
import com.zikz.bluvlauncher.ui.screens.content.settings.AboutInfoScreen
import com.zikz.bluvlauncher.ui.screens.content.settings.ControlManageScreen
import com.zikz.bluvlauncher.ui.screens.content.settings.ControlSettingsScreen
import com.zikz.bluvlauncher.ui.screens.content.settings.GameSettingsScreen
import com.zikz.bluvlauncher.ui.screens.content.settings.GamepadSettingsScreen
import com.zikz.bluvlauncher.ui.screens.content.settings.JavaManageScreen
import com.zikz.bluvlauncher.ui.screens.content.settings.LauncherSettingsScreen
import com.zikz.bluvlauncher.ui.screens.content.settings.RendererSettingsScreen
import com.zikz.bluvlauncher.ui.screens.content.settings.TurnipDriversScreen
import com.zikz.bluvlauncher.ui.screens.navigateOnce
import com.zikz.bluvlauncher.ui.screens.onBack
import com.zikz.bluvlauncher.ui.screens.rememberTransitionSpec
import com.zikz.bluvlauncher.utils.animation.swapAnimateDpAsState
import com.zikz.bluvlauncher.viewmodel.ErrorViewModel
import com.zikz.bluvlauncher.viewmodel.EventViewModel
import com.zikz.bluvlauncher.viewmodel.ScreenBackStackViewModel

@Composable
fun SettingsScreen(
    key: NestedNavKey.Settings,
    backStackViewModel: ScreenBackStackViewModel,
    openLicenseScreen: (raw: Int) -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit
) {
    BaseScreen(
        screenKey = key,
        currentKey = backStackViewModel.mainScreen.currentKey
    ) { isVisible ->

        Row(modifier = Modifier.fillMaxSize()) {
            TabMenu(
                modifier = Modifier.fillMaxHeight(),
                isVisible = isVisible,
                settingsScreenKey = backStackViewModel.settingsScreen.currentKey,
                navigateTo = { settingKey ->
                    key.backStack.navigateOnce(settingKey)
                }
            )
            NavigationUI(
                key = key,
                mainScreenKey = backStackViewModel.mainScreen.currentKey,
                settingsScreenKey = backStackViewModel.settingsScreen.currentKey,
                onCurrentKeyChange = { newKey ->
                    backStackViewModel.settingsScreen.currentKey = newKey
                },
                openLicenseScreen = openLicenseScreen,
                toHomePageEditor = {
                    backStackViewModel.mainScreen.navigateTo(NormalNavKey.HomePageEditor)
                },
                eventViewModel = eventViewModel,
                submitError = submitError,
                modifier = Modifier.fillMaxHeight()
            )
        }
    }
}

private data class SettingGroup(@StringRes val titleRes: Int, val items: List<CategoryItem>)

//Grouped menu: launcher/general first, then everything about running the game, then managers
private val settingGroups = listOf(
    SettingGroup(
        R.string.settings_group_general,
        listOf(
            CategoryItem(NormalNavKey.Settings.Launcher, { CategoryIcon(R.drawable.ic_setting_launcher, R.string.settings_tab_launcher) }, R.string.settings_tab_launcher),
            CategoryItem(NormalNavKey.Settings.AboutInfo, { CategoryIcon(R.drawable.ic_info_outlined, R.string.settings_tab_info_about) }, R.string.settings_tab_info_about)
        )
    ),
    SettingGroup(
        R.string.settings_group_play,
        listOf(
            CategoryItem(NormalNavKey.Settings.Game, { CategoryIcon(R.drawable.ic_rocket_launch_filled, R.string.settings_tab_game) }, R.string.settings_tab_game),
            CategoryItem(NormalNavKey.Settings.Renderer, { CategoryIcon(R.drawable.ic_video_settings, R.string.settings_tab_renderer) }, R.string.settings_tab_renderer),
            CategoryItem(NormalNavKey.Settings.Control, { CategoryIcon(R.drawable.ic_videogame_asset_outlined, R.string.settings_tab_control) }, R.string.settings_tab_control),
            CategoryItem(NormalNavKey.Settings.Gamepad, { CategoryIcon(R.drawable.ic_sports_esports_outlined, R.string.settings_tab_gamepad) }, R.string.settings_tab_gamepad)
        )
    ),
    SettingGroup(
        R.string.settings_group_manage,
        listOf(
            CategoryItem(NormalNavKey.Settings.JavaManager, { CategoryIcon(R.drawable.ic_java, R.string.settings_tab_java_manage) }, R.string.settings_tab_java_manage),
            CategoryItem(NormalNavKey.Settings.ControlManager, { CategoryIcon(R.drawable.ic_videogame_asset_outlined, R.string.settings_tab_control_manage) }, R.string.settings_tab_control_manage)
        )
    )
)

@Composable
private fun TabMenu(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    settingsScreenKey: TitledNavKey?,
    navigateTo: (TitledNavKey) -> Unit
) {
    val xOffset by swapAnimateDpAsState(
        targetValue = (-40).dp,
        swapIn = isVisible,
        isHorizontal = true
    )
    val gradient = LocalAccentGradient.current
    val onAccent = if (gradient.start.luminance() > 0.6f) Color.Black else Color.White
    val idleContent = LocalContentColor.current

    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fadeEdge(scrollState)
            .width(176.dp)
            .padding(start = 8.dp)
            .offset { IntOffset(x = xOffset.roundToPx(), y = 0) }
            .sectionPanel()
            .verticalScroll(scrollState)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        settingGroups.forEachIndexed { index, group ->
            //Small group heading with an accent bar
            Row(
                modifier = Modifier.padding(start = 6.dp, top = if (index == 0) 0.dp else 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 3.dp, height = 12.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(gradient.start, gradient.end)))
                )
                Text(
                    text = stringResource(group.titleRes),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.alpha(0.65f),
                    maxLines = 1
                )
            }

            group.items.forEach { item ->
                val selected = settingsScreenKey == item.key
                val contentColor = if (selected) onAccent else idleContent
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(
                            if (selected) Brush.horizontalGradient(listOf(gradient.start, gradient.end))
                            else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .clickable { navigateTo(item.key) }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompositionLocalProvider(LocalContentColor provides contentColor) {
                        Box(modifier = Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                            item.icon()
                        }
                        Text(
                            modifier = Modifier.weight(1f),
                            text = stringResource(item.textRes),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationUI(
    key: NestedNavKey.Settings,
    mainScreenKey: TitledNavKey?,
    settingsScreenKey: TitledNavKey?,
    onCurrentKeyChange: (TitledNavKey?) -> Unit,
    openLicenseScreen: (raw: Int) -> Unit,
    toHomePageEditor: () -> Unit,
    eventViewModel: EventViewModel,
    submitError: (ErrorViewModel.ThrowableMessage) -> Unit,
    modifier: Modifier = Modifier
) {
    val backStack = key.backStack
    val currentKey = backStack.lastOrNull()
    LaunchedEffect(currentKey) {
        onCurrentKeyChange(currentKey)
    }

    Column(modifier = modifier) {
        if (AllSettings.showSettingsTip.state) {
            WarningCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                title = stringResource(R.string.generic_info),
                text = { Text(stringResource(R.string.settings_tip_import_export)) },
                onDismiss = { AllSettings.showSettingsTip.save(false) }
            )
        }

        if (backStack.isNotEmpty()) {
            NavDisplay(
                backStack = backStack,
                modifier = Modifier.weight(1f),
                onBack = {
                    onBack(backStack)
                },
                transitionSpec = rememberTransitionSpec(),
                popTransitionSpec = rememberTransitionSpec(),
                entryProvider = entryProvider {
                    entry<NormalNavKey.Settings.Renderer> {
                        RendererSettingsScreen(key, settingsScreenKey, mainScreenKey, eventViewModel)
                    }
                    entry<NormalNavKey.Settings.TurnipDrivers> {
                        TurnipDriversScreen(key, settingsScreenKey, mainScreenKey)
                    }
                    entry<NormalNavKey.Settings.Game> {
                        GameSettingsScreen(key, settingsScreenKey, mainScreenKey, eventViewModel)
                    }
                    entry<NormalNavKey.Settings.Control> {
                        ControlSettingsScreen(key, settingsScreenKey, mainScreenKey, eventViewModel, submitError)
                    }
                    entry<NormalNavKey.Settings.Gamepad> {
                        GamepadSettingsScreen(key, settingsScreenKey, mainScreenKey, eventViewModel)
                    }
                    entry<NormalNavKey.Settings.Launcher> {
                        LauncherSettingsScreen(
                            key = key,
                            settingsScreenKey = settingsScreenKey,
                            mainScreenKey = mainScreenKey,
                            eventViewModel = eventViewModel,
                            toHomePageEditor = toHomePageEditor,
                            submitError = submitError,
                        )
                    }
                    entry<NormalNavKey.Settings.JavaManager> {
                        JavaManageScreen(key, settingsScreenKey, mainScreenKey, eventViewModel, submitError)
                    }
                    entry<NormalNavKey.Settings.ControlManager> {
                        ControlManageScreen(key, settingsScreenKey, mainScreenKey, eventViewModel, submitError)
                    }
                    entry<NormalNavKey.Settings.AboutInfo> {
                        AboutInfoScreen(
                            key = key,
                            settingsScreenKey = settingsScreenKey,
                            mainScreenKey = mainScreenKey,
                            checkUpdate = {
                                eventViewModel.sendEvent(EventViewModel.Event.CheckUpdate)
                            },
                            openLicense = openLicenseScreen,
                            openLink = { url ->
                                eventViewModel.sendEvent(EventViewModel.Event.OpenLink(url))
                            }
                        )
                    }
                }
            )
        } else {
            Box(Modifier.weight(1f))
        }
    }
}
