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

package com.zikz.bluvlauncher.viewmodel

import com.zikz.bluvlauncher.upgrade.RemoteData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpgradeVersionTest {
    @Test
    fun tagToVersionCode() {
        assertEquals(1, versionCodeFromTag("v0.0.1"))
        assertEquals(102, versionCodeFromTag("0.1.2"))
        assertEquals(10000, versionCodeFromTag("v1.0.0-beta"))
        assertEquals(10203, versionCodeFromTag("Bluv 1.2.3"))
        assertNull(versionCodeFromTag("latest"))
    }

    @Test
    fun newerReleaseIsDetected() {
        assertTrue(versionCodeFromTag("v0.0.2")!! > 1)
        assertTrue(versionCodeFromTag("v0.0.10")!! > versionCodeFromTag("v0.0.9")!!)
        assertTrue(versionCodeFromTag("v0.1.0")!! > versionCodeFromTag("v0.0.99")!!)
    }

    @Test
    fun archFromAssetName() {
        assertEquals(RemoteData.RemoteFile.Arch.ARM64, archFromFileName("BluvLauncher-0.0.2-arm64-v8a.apk"))
        assertEquals(RemoteData.RemoteFile.Arch.ARM, archFromFileName("BluvLauncher-0.0.2-armeabi-v7a.apk"))
        assertEquals(RemoteData.RemoteFile.Arch.X86_64, archFromFileName("BluvLauncher-0.0.2-x86_64.apk"))
        assertEquals(RemoteData.RemoteFile.Arch.ALL, archFromFileName("BluvLauncher-0.0.2.apk"))
    }
}
