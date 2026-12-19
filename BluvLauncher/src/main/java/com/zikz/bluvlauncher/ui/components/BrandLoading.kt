/*
 * Bluv Launcher (based on Zalith Launcher 2 Plus: https://github.com/Star1xr/ZalithLauncher2Plus)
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

package com.zikz.bluvlauncher.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.ui.theme.rememberBluvTypography

/**
 * Start-up screen: pure black, the logo breathes gently and the "Bluv Launcher" text has a soft
 * light sweep. Two infinite float animations only, so it stays very light.
 */
@Composable
fun BrandLoading(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "BrandLoading")
    val breathe = transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "BrandBreathe"
    )
    val sweep = transition.animateFloat(
        initialValue = -300f,
        targetValue = 700f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "BrandSweep"
    )

    Box(
        modifier = modifier.background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                modifier = Modifier
                    .size(96.dp)
                    .scale(breathe.value),
                painter = painterResource(R.drawable.img_launcher),
                contentDescription = null
            )
            Spacer(modifier = Modifier.height(18.dp))
            val base = Color(0xFF6B7F72)
            val brush = Brush.linearGradient(
                colors = listOf(base, Color.White, Color(0xFF35D477), base),
                start = Offset(sweep.value, 0f),
                end = Offset(sweep.value + 260f, 0f),
                tileMode = TileMode.Clamp
            )
            Text(
                text = "Bluv Launcher",
                style = rememberBluvTypography().headlineSmall.merge(
                    TextStyle(brush = brush, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                ),
                modifier = Modifier.alpha(0.98f)
            )
        }
    }
}
