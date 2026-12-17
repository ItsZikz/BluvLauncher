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

package com.zikz.bluvlauncher.ui.components

import androidx.compose.ui.graphics.Path

/**
 * Chamfered rectangle used by Bluv selection indicators: the top-start and bottom-end corners
 * are cut diagonally by [cut] pixels.
 */
fun chamferPath(left: Float, top: Float, right: Float, bottom: Float, cut: Float): Path = Path().apply {
    moveTo(left + cut, top)
    lineTo(right, top)
    lineTo(right, bottom - cut)
    lineTo(right - cut, bottom)
    lineTo(left, bottom)
    lineTo(left, top + cut)
    close()
}
