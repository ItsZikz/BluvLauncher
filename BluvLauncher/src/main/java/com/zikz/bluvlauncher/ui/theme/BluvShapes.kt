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

package com.zikz.bluvlauncher.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Bluv shape tokens. Plain rounded rectangles, with each size step tuned for its job:
 * tiny tags and bars stay nearly square, buttons and fields are softly rounded,
 * cards and dialogs get a calm medium radius. Primary buttons are pills ([BluvButtonShape]).
 */
val BluvShapes = Shapes(
    extraSmall = RoundedCornerShape(5.dp),   // tags, tiny bars, tooltips
    small = RoundedCornerShape(8.dp),        // buttons, text fields, list rows
    medium = RoundedCornerShape(12.dp),      // cards, menus
    large = RoundedCornerShape(16.dp),       // large cards, panels
    extraLarge = RoundedCornerShape(20.dp),  // dialogs, sheets, the dock
)

/** Default shape of buttons, switches and selection indicators. */
val BluvButtonShape = RoundedCornerShape(50)
