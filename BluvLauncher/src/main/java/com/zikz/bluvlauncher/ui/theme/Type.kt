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

package com.zikz.bluvlauncher.ui.theme

import android.content.Context
import android.content.res.AssetManager
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

/**
 * Main launcher font: Oxanium (SIL Open Font License 1.1).
 *
 * The variable font file `assets/fonts/Oxanium.ttf` is downloaded automatically by the Gradle task
 * `oxaniumFont` at build time (see build.gradle.kts). If the file is missing, the launcher
 * still runs with the system font, so a font problem can never crash it.
 */
private const val OXANIUM_ASSET = "fonts/Oxanium.ttf"

private val OXANIUM_WEIGHTS = listOf(
    FontWeight.ExtraLight, FontWeight.Light, FontWeight.Normal,
    FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold
)

@Volatile
private var cachedFamily: FontFamily? = null

/** Creates the Oxanium [FontFamily] from assets, or [FontFamily.Default] if unavailable. */
fun loadOxanium(context: Context): FontFamily {
    cachedFamily?.let { return it }
    val assets: AssetManager = context.applicationContext.assets
    val exists = try {
        assets.list("fonts")?.contains("Oxanium.ttf") == true
    } catch (_: Exception) {
        false
    }
    val family = if (exists) {
        FontFamily(
            OXANIUM_WEIGHTS.map { weight ->
                Font(
                    path = OXANIUM_ASSET,
                    assetManager = assets,
                    weight = weight,
                    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
                )
            }
        )
    } else {
        FontFamily.Default
    }
    cachedFamily = family
    return family
}

private fun Typography.withFamily(family: FontFamily): Typography {
    fun TextStyle.f() = copy(fontFamily = family)
    return copy(
        displayLarge = displayLarge.f(), displayMedium = displayMedium.f(), displaySmall = displaySmall.f(),
        headlineLarge = headlineLarge.f(), headlineMedium = headlineMedium.f(), headlineSmall = headlineSmall.f(),
        titleLarge = titleLarge.f(), titleMedium = titleMedium.f(), titleSmall = titleSmall.f(),
        bodyLarge = bodyLarge.f(), bodyMedium = bodyMedium.f(), bodySmall = bodySmall.f(),
        labelLarge = labelLarge.f(), labelMedium = labelMedium.f(), labelSmall = labelSmall.f(),
        displayLargeEmphasized = displayLargeEmphasized.f(), displayMediumEmphasized = displayMediumEmphasized.f(),
        displaySmallEmphasized = displaySmallEmphasized.f(), headlineLargeEmphasized = headlineLargeEmphasized.f(),
        headlineMediumEmphasized = headlineMediumEmphasized.f(), headlineSmallEmphasized = headlineSmallEmphasized.f(),
        titleLargeEmphasized = titleLargeEmphasized.f(), titleMediumEmphasized = titleMediumEmphasized.f(),
        titleSmallEmphasized = titleSmallEmphasized.f(), bodyLargeEmphasized = bodyLargeEmphasized.f(),
        bodyMediumEmphasized = bodyMediumEmphasized.f(), bodySmallEmphasized = bodySmallEmphasized.f(),
        labelLargeEmphasized = labelLargeEmphasized.f(), labelMediumEmphasized = labelMediumEmphasized.f(),
        labelSmallEmphasized = labelSmallEmphasized.f(),
    )
}

/** Material 3 typography with every style using Oxanium. */
@Composable
fun rememberBluvTypography(): Typography {
    val context = LocalContext.current
    return remember(context) { Typography().withFamily(loadOxanium(context)) }
}
