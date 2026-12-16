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

package com.zikz.bluvlauncher.game.crash

import androidx.annotation.StringRes

/** Crash causes recognized from the logs. */
sealed class CrashReason {
    /** Mod [requester] requires mod [requiredName], which is not installed. */
    data class MissingDependency(
        val requester: String,
        val requiredName: String,
        val requiredSlug: String,
        val versionRange: String?
    ) : CrashReason()

    /** Mod [requester] requires [requiredName] version [requiredVersion], but [installedVersion] is installed. */
    data class WrongVersion(
        val requester: String,
        val requiredName: String,
        val requiredSlug: String,
        val requiredVersion: String,
        val installedVersion: String
    ) : CrashReason()

    data class RendererError(val detail: String) : CrashReason()
    data class OutOfMemory(val detail: String) : CrashReason()
    data class JavaMismatch(val requiredJava: String?) : CrashReason()
    data class ModResolution(val detail: String) : CrashReason()
    data class Unknown(val exitCode: Int) : CrashReason()
}

/** Mod loaders supported for automatic lookup on Modrinth. */
enum class FixLoader(val modrinthId: String) {
    FABRIC("fabric"),
    QUILT("quilt"),
    FORGE("forge"),
    NEOFORGE("neoforge");

    companion object {
        fun fromName(name: String?): FixLoader? = when (name?.uppercase()) {
            "FABRIC", "LEGACY_FABRIC", "BABRIC" -> FABRIC
            "QUILT" -> QUILT
            "FORGE" -> FORGE
            "NEOFORGE" -> NEOFORGE
            else -> null
        }
    }
}

/** Mod suggested for download. A null [version] means the newest compatible version. */
data class SuggestedMod(
    val slug: String,
    val displayName: String,
    val version: String?,
    val replaceInstalled: Boolean
)

data class CrashReport(
    @StringRes val titleResId: Int,
    val description: String,
    val actionMod: SuggestedMod?,
    val suggestion: String,
    val reason: CrashReason,
    val openRendererSettings: Boolean = false
)

/** Analysis input: game location and version info of the crashed session. */
data class CrashInput(
    val exitCode: Int,
    val launcherLog: java.io.File?,
    val gameHome: java.io.File?,
    val minecraftVersion: String?,
    val loader: FixLoader?
)
