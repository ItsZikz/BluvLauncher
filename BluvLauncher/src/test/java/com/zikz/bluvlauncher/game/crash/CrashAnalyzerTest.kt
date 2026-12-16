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

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashAnalyzerTest {
    @Test
    fun fabricMissingDependency() {
        val log = "Mod 'Iris' (iris) 1.6.4 requires any version of mod 'Sodium' (sodium), which is missing!"
        val r = CrashAnalyzer.parse(log, 1).single() as CrashReason.MissingDependency
        assertEquals("Iris", r.requester)
        assertEquals("sodium", r.requiredSlug)
        assertEquals(null, r.versionRange)
    }

    @Test
    fun fabricWrongVersion() {
        val log = "Mod 'Iris' (iris) 1.6.4 requires version 0.5.8 or later of mod 'Sodium' (sodium), " +
            "but only the wrong version is present: 0.4.10+build.27!"
        val r = CrashAnalyzer.parse(log, 1).single() as CrashReason.WrongVersion
        assertEquals("0.5.8", r.requiredVersion)
        assertEquals("0.4.10+build.27", r.installedVersion)
        assertEquals("sodium", r.requiredSlug)
    }

    @Test
    fun simpleWrongVersionFormat() {
        val log = "Mod 'iris' requires version 0.5.8+ of 'sodium', but only 0.4.10 is installed."
        val r = CrashAnalyzer.parse(log, 1).single() as CrashReason.WrongVersion
        assertEquals("0.5.8", r.requiredVersion)
        assertEquals("0.4.10", r.installedVersion)
    }

    @Test
    fun modResolutionExceptionMissing() {
        val log = "ModResolutionException: Mod iris requires version 0.5.0 of sodium, which is missing."
        val r = CrashAnalyzer.parse(log, 1).first() as CrashReason.MissingDependency
        assertEquals("sodium", r.requiredSlug)
        assertEquals("0.5.0", r.versionRange)
    }

    @Test
    fun forgeMissing() {
        val log = "\tMod ID: 'sodium', Requested by: 'iris', Expected range: '[0.5.0,)', Actual version: '[MISSING]'"
        val r = CrashAnalyzer.parse(log, 1).single() as CrashReason.MissingDependency
        assertEquals("iris", r.requester)
        assertEquals("0.5.0", r.versionRange)
    }

    @Test
    fun neoForgeWrongVersion() {
        val log = "- Mod iris requires sodium 0.5.8 or above\n\t\tCurrently, sodium is version 0.4.10"
        val r = CrashAnalyzer.parse(log, 1).single() as CrashReason.WrongVersion
        assertEquals("0.4.10", r.installedVersion)
    }

    @Test
    fun fabricApiSubmoduleMapsToFabricApi() {
        val log = "Mod 'X' (x) 1.0 requires any version of mod 'Fabric Networking API (V1)' (fabric-networking-api-v1), which is missing!"
        val r = CrashAnalyzer.parse(log, 1).single() as CrashReason.MissingDependency
        assertEquals("fabric-api", r.requiredSlug)
    }

    @Test
    fun rendererJavaMemory() {
        assertTrue(CrashAnalyzer.parse("GLFW error 65542: EGL: bad", 1).first() is CrashReason.RendererError)
        assertTrue(CrashAnalyzer.parse("java.lang.OutOfMemoryError: Java heap space", 1).first() is CrashReason.OutOfMemory)
        val j = CrashAnalyzer.parse(
            "UnsupportedClassVersionError: a/B has been compiled by a more recent version of the Java Runtime " +
                "(class file version 65.0), this version of the Java Runtime only recognizes class file versions up to 61.0", 1
        ).first() as CrashReason.JavaMismatch
        assertEquals("21", j.requiredJava)
    }

    @Test
    fun unknownFallback() {
        assertTrue(CrashAnalyzer.parse("nothing useful", 3).single() is CrashReason.Unknown)
    }

    @Test
    fun versionPicking() {
        assertEquals(-1, ModrinthFixer.compareVersions("0.4.10", "0.5.0"))
        assertEquals(1, ModrinthFixer.compareVersions("0.10.0", "0.9.9"))
    }

    @Test
    fun fabricUnquotedTargetMissing() {
        val log = "\t - Mod 'Sodium Extra' (sodium-extra) 0.5.4 requires version 0.5.0 or later of sodium, which is missing!"
        val r = CrashAnalyzer.parse(log, 1).single() as CrashReason.MissingDependency
        assertEquals("Sodium Extra", r.requester)
        assertEquals("sodium", r.requiredSlug)
        assertEquals("0.5.0", r.versionRange)
    }

    @Test
    fun fabricInstallLineWithoutRequester() {
        val log = "A potential solution has been determined, this may resolve your problem:\n" +
            "\t - Install fabric-api, version 0.92.0 or later.\n" +
            "Some of your mods are incompatible with the game or each other!"
        val r = CrashAnalyzer.parse(log, 1).first() as CrashReason.MissingDependency
        assertEquals("", r.requester)
        assertEquals("fabric-api", r.requiredSlug)
        assertEquals("0.92.0", r.versionRange)
    }

    @Test
    fun fabricReplaceLine() {
        val log = "\t - Replace mod 'Sodium' (sodium) 0.4.10 with version 0.5.8 or later."
        val r = CrashAnalyzer.parse(log, 1).first() as CrashReason.WrongVersion
        assertEquals("0.4.10", r.installedVersion)
        assertEquals("0.5.8", r.requiredVersion)
    }

    @Test
    fun duplicateTargetsAreMerged() {
        val log = "\t - Mod 'Sodium Extra' (sodium-extra) 0.5.4 requires version 0.5.0 or later of sodium, which is missing!\n" +
            "\t - Mod 'Iris' (iris) 1.6.4 requires version 0.5.8 or later of sodium, but only the wrong version is present: 0.4.10!"
        val list = CrashAnalyzer.parse(log, 1)
        assertEquals(1, list.size)
        assertTrue(list.single() is CrashReason.WrongVersion)
    }
}
