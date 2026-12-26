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

import com.zikz.bluvlauncher.path.PathManager
import java.io.File

/**
 * Clears only regenerable cache: downloaded home page, app icons, cached asset files
 * and temporary driver / log archives. Logs, accounts, games and settings are never touched.
 */
object CacheCleaner {
    private fun targets(): List<File> = listOf(
        PathManager.DIR_CACHE_HOME_PAGE,
        PathManager.DIR_CACHE_APP_ICON,
        File(PathManager.DIR_CACHE, "assets"),
        File(PathManager.DIR_CACHE, "vulkan_temp"),
        File(PathManager.DIR_CACHE, "logs.zip")
    )

    private fun File.sizeOnDisk(): Long = runCatching {
        if (isFile) length() else walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }.getOrDefault(0L)

    /** @return the number of bytes the cache currently uses */
    fun size(): Long = targets().sumOf { it.sizeOnDisk() }

    /**
     * Deletes the cache contents. Directories themselves are kept so code that expects them keeps working.
     * @return the number of bytes freed
     */
    fun clear(): Long {
        val before = size()
        targets().forEach { target ->
            runCatching {
                if (target.isDirectory) {
                    target.listFiles()?.forEach { it.deleteRecursively() }
                } else if (target.isFile) {
                    target.delete()
                }
            }
        }
        return (before - size()).coerceAtLeast(0L)
    }
}
