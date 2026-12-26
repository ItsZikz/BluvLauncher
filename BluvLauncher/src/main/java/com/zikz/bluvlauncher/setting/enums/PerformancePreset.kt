/*
 * Bluv Launcher
 * Copyright (C) 2026 ItsZikz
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

package com.zikz.bluvlauncher.setting.enums

import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.bridge.ZLBridge
import com.zikz.bluvlauncher.setting.AllSettings

/**
 * One-tap frame rate presets. It only maps onto the existing frame rate limit settings,
 * so nothing else changes and [CUSTOM] is simply "the limit was set by hand".
 */
enum class PerformancePreset(val textRes: Int, val fps: Int?) {
    /** No limit, the default behavior */
    MAX(R.string.settings_performance_preset_max, null),

    /** Capped at 60 FPS */
    BALANCED(R.string.settings_performance_preset_balanced, 60),

    /** Capped at 30 FPS, saves battery and heat */
    SAVER(R.string.settings_performance_preset_saver, 30),

    /** Not selectable, shown when the limit was changed manually */
    CUSTOM(R.string.settings_performance_preset_custom, null);

    /** Writes this preset into the frame rate limit settings. [CUSTOM] does nothing. */
    fun apply() {
        if (this == CUSTOM) return
        val limit = fps
        if (limit == null) {
            AllSettings.fpsLimitEnabled.save(false)
            ZLBridge.fpsLimitSet(0)
        } else {
            AllSettings.fpsLimit.save(limit)
            AllSettings.fpsLimitEnabled.save(true)
            ZLBridge.fpsLimitSet(limit)
        }
    }

    companion object {
        /** Reads the preset that matches the current frame rate limit settings. */
        fun current(): PerformancePreset {
            if (!AllSettings.fpsLimitEnabled.state) return MAX
            return entries.firstOrNull { it.fps != null && it.fps == AllSettings.fpsLimit.state } ?: CUSTOM
        }
    }
}
