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

package com.zikz.bluvlauncher.utils

import com.zikz.bluvlauncher.setting.launcherMMKV

/**
 * Counts how long each game version has been open. The game handler adds time in small steps
 * while it runs, so a force close only loses the last few seconds.
 */
object PlayTimeTracker {
    const val STEP_MS = 30_000L

    private fun key(versionName: String) = "playtime_$versionName"

    /** @return the total play time of the version in milliseconds */
    fun get(versionName: String): Long = runCatching {
        launcherMMKV().getLong(key(versionName), 0L)
    }.getOrDefault(0L)

    fun add(versionName: String, millis: Long) {
        if (millis <= 0L) return
        runCatching {
            val mmkv = launcherMMKV()
            mmkv.putLong(key(versionName), mmkv.getLong(key(versionName), 0L) + millis)
        }
    }

    /** @return e.g. "2h 15m", or null when the version was played for less than a minute */
    fun format(millis: Long): String? {
        val totalMinutes = millis / 60_000L
        if (totalMinutes <= 0L) return null
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return if (hours > 0L) "${hours}h ${minutes}m" else "${minutes}m"
    }
}
