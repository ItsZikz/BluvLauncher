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

import com.zikz.bluvlauncher.game.crash_analysis.ModScanner
import com.zikz.bluvlauncher.path.URL_USER_AGENT
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

/** Result of the automatic fix. */
sealed class FixResult {
    data class Success(val fileName: String, val version: String, val backedUp: List<String>) : FixResult()
    data object NotFound : FixResult()
    data class Failure(val message: String) : FixResult()
}

/**
 * Finds a matching mod version on Modrinth and downloads the `.jar` straight into `mods/`.
 * A conflicting old mod is backed up (renamed to `.jar.disabled`) to avoid duplicate-mod conflicts.
 */
object ModrinthFixer {
    private const val API = "https://api.modrinth.com/v2"

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    private fun open(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", URL_USER_AGENT)
            setRequestProperty("Accept", "application/json")
        }

    /** GET request. Returns null on 404. */
    private fun getText(url: String): String? {
        val conn = open(url)
        try {
            return when (val code = conn.responseCode) {
                200 -> conn.inputStream.bufferedReader().use { it.readText() }
                404 -> null
                else -> error("HTTP $code")
            }
        } finally {
            conn.disconnect()
        }
    }

    /** Resolves a slug/name to a valid Modrinth project slug (direct lookup, then search). */
    private fun resolveSlug(slug: String, displayName: String): String? {
        getText("$API/project/${enc(slug)}")?.let { return JSONObject(it).optString("slug", slug) }
        val facets = enc("""[["project_type:mod"]]""")
        val body = getText("$API/search?query=${enc(displayName.ifBlank { slug })}&limit=5&facets=$facets") ?: return null
        val hits = JSONObject(body).optJSONArray("hits") ?: return null
        var first: String? = null
        for (i in 0 until hits.length()) {
            val h = hits.getJSONObject(i)
            val hs = h.optString("slug")
            if (first == null) first = hs
            if (hs.equals(slug, true) || h.optString("title").equals(displayName, true)) return hs
        }
        return first
    }

    /** Compares version numbers numerically, segment by segment. */
    internal fun compareVersions(a: String, b: String): Int {
        fun parts(s: String) = Regex("""\d+|[A-Za-z]+""").findAll(s).map { it.value }.toList()
        val pa = parts(a)
        val pb = parts(b)
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val x = pa.getOrNull(i) ?: return -1
            val y = pb.getOrNull(i) ?: return 1
            val nx = x.toLongOrNull()
            val ny = y.toLongOrNull()
            val c = if (nx != null && ny != null) nx.compareTo(ny) else x.compareTo(y, true)
            if (c != 0) return c
        }
        return 0
    }

    /** Picks the best (or closest) match for [wanted]; with no [wanted], the newest. */
    internal fun pickVersion(versions: JSONArray, wanted: String?): JSONObject? {
        val list = (0 until versions.length()).map { versions.getJSONObject(it) }
            .filter { (it.optJSONArray("files")?.length() ?: 0) > 0 }
        if (list.isEmpty()) return null
        fun rank(v: JSONObject) = when (v.optString("version_type")) { "release" -> 0; "beta" -> 1; else -> 2 }
        if (wanted == null) return list.minWithOrNull(compareBy<JSONObject> { rank(it) }.thenBy { list.indexOf(it) })
        list.firstOrNull { it.optString("version_number").let { n -> n == wanted || n.startsWith("$wanted+") || n.startsWith("$wanted-") } }
            ?.let { return it }
        list.firstOrNull { it.optString("version_number").contains(wanted) }?.let { return it }
        // Closest: the smallest version >= wanted, otherwise the highest one below it.
        val above = list.filter { compareVersions(it.optString("version_number").removePrefix("v"), wanted) >= 0 }
        if (above.isNotEmpty()) {
            return above.minWithOrNull(
                Comparator<JSONObject> { x, y -> compareVersions(x.optString("version_number"), y.optString("version_number")) }
                    .thenBy { rank(it) }
            )
        }
        return list.maxWithOrNull(
            Comparator<JSONObject> { x, y -> compareVersions(x.optString("version_number"), y.optString("version_number")) }
        )
    }

    private fun sha1(file: File): String {
        val md = MessageDigest.getInstance("SHA-1")
        file.inputStream().use { input ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    /** Renames old mod jars to `.jar.disabled` and returns the names that were backed up. */
    private fun backupOld(gameHome: File, slug: String, modsDir: File, keep: String): List<String> {
        val backed = mutableListOf<String>()
        for (jar in ModScanner.findJars(gameHome.absolutePath, slug)) {
            if (jar.name == keep) continue
            var target = File(modsDir, jar.name + ".disabled")
            if (target.exists()) target = File(modsDir, jar.name + "." + System.currentTimeMillis() + ".disabled")
            if (jar.renameTo(target)) backed += jar.name
        }
        return backed
    }

    suspend fun fix(
        mod: SuggestedMod,
        gameHome: File,
        minecraftVersion: String?,
        loader: FixLoader?,
        onStatus: (resolvedSlug: String) -> Unit = {}
    ): FixResult = withContext(Dispatchers.IO) {
        try {
            val slug = resolveSlug(mod.slug, mod.displayName) ?: return@withContext FixResult.NotFound
            onStatus(slug)

            val query = buildString {
                append("$API/project/${enc(slug)}/version")
                val params = mutableListOf<String>()
                loader?.let {
                    val loaders = if (it == FixLoader.QUILT) """["quilt","fabric"]""" else """["${it.modrinthId}"]"""
                    params += "loaders=${enc(loaders)}"
                }
                minecraftVersion?.let { params += "game_versions=${enc("""["$it"]""")}" }
                if (params.isNotEmpty()) append("?" + params.joinToString("&"))
            }
            val body = getText(query) ?: return@withContext FixResult.NotFound
            val version = pickVersion(JSONArray(body), mod.version) ?: return@withContext FixResult.NotFound

            val files = version.getJSONArray("files")
            val fileJson = (0 until files.length()).map { files.getJSONObject(it) }
                .let { l -> l.firstOrNull { it.optBoolean("primary") && it.optString("filename").endsWith(".jar") }
                    ?: l.firstOrNull { it.optString("filename").endsWith(".jar") } }
                ?: return@withContext FixResult.NotFound

            val fileName = File(fileJson.getString("filename")).name //prevent path traversal
            val modsDir = File(gameHome, "mods").also { it.mkdirs() }
            val target = File(modsDir, fileName)

            val backed = backupOld(gameHome, slug, modsDir, keep = fileName)
            if (!target.exists()) {
                val part = File(modsDir, "$fileName.part")
                val conn = open(fileJson.getString("url"))
                try {
                    if (conn.responseCode != 200) error("HTTP ${conn.responseCode}")
                    conn.inputStream.use { input -> part.outputStream().use { input.copyTo(it) } }
                } finally {
                    conn.disconnect()
                }
                val expected = fileJson.optJSONObject("hashes")?.optString("sha1").orEmpty()
                if (expected.isNotBlank() && !sha1(part).equals(expected, true)) {
                    part.delete()
                    error("checksum mismatch")
                }
                if (!part.renameTo(target)) {
                    part.delete()
                    error("cannot write ${target.name}")
                }
            }
            FixResult.Success(fileName, version.optString("version_number"), backed)
        } catch (e: Exception) {
            FixResult.Failure(e.message ?: e.javaClass.simpleName)
        }
    }
}
