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

import android.content.Context
import com.zikz.bluvlauncher.R
import java.io.File
import java.io.RandomAccessFile
import java.util.regex.Pattern

/**
 * Analyzes `latest.log`, the launcher log and `crash-reports/` after the JVM exits with a non-zero code,
 * then translates the cause into the active language (see strings.xml `crash_report_*`).
 * Supports Fabric, Quilt, Forge and NeoForge log formats.
 */
object CrashAnalyzer {
    private const val MAX_READ_BYTES = 2L * 1024 * 1024
    private const val CRASH_REPORT_MAX_AGE_MS = 15L * 60 * 1000

    private val OPT = setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE)

    // ---- Fabric / Quilt ----------------------------------------------------------------
    // Mod 'Iris' (iris) 1.6.4 requires version 0.5.8 or later of mod 'Sodium' (sodium), <tail>
    private val FABRIC_BASE = Regex(
        """Mod[ \t]+'([^']+)'[ \t]*(?:\(([^)]+)\))?[ \t]*(?:[^\s',]+[ \t]+)?requires[ \t]+(.+?)[ \t]+of[ \t]+(?:mod[ \t]+)?'([^']+)'[ \t]*(?:\(([^)]+)\))?[ \t]*,[ \t]*(.*)$""",
        OPT
    )
    // Fabric Loader 0.14+: target written without quotes
    // Mod 'Sodium Extra' (sodium-extra) 0.5.4 requires version 0.5.0 or later of sodium, which is missing!
    private val FABRIC_UNQUOTED = Regex(
        """Mod[ \t]+'([^']+)'[ \t]*(?:\(([^)]+)\))?[ \t]*(?:[^\s',]+[ \t]+)?requires[ \t]+(.+?)[ \t]+of[ \t]+(?:mod[ \t]+)?([A-Za-z0-9_.-]+)[ \t]*,[ \t]*(.*)$""",
        OPT
    )
    // "A potential solution" lines printed by Fabric/Quilt:
    //  - Install fabric-api, version 0.92.0 or later.      - Install sodium, any version.
    private val INSTALL_LINE = Regex(
        """-[ \t]+Install[ \t]+(?:mod[ \t]+)?(?:'([^']+)'[ \t]*\(([^)]+)\)|([A-Za-z0-9_.-]+))[ \t]*,[ \t]*(any[ \t]+version|version[ \t]+(.+?))[ \t]*\.?[ \t]*$""",
        OPT
    )
    //  - Replace mod 'Sodium' (sodium) 0.4.10 with version 0.5.8 or later.
    private val REPLACE_LINE = Regex(
        """-[ \t]+Replace[ \t]+mod[ \t]+'([^']+)'[ \t]*\(([^)]+)\)[ \t]+(\S+)[ \t]+with[ \t]+version[ \t]+(.+?)[ \t]*\.?[ \t]*$""",
        OPT
    )
    // Mod 'iris' requires mod 'sodium'
    private val SIMPLE_REQ = Regex("""Mod[ \t]+'([^']+)'[ \t]+requires[ \t]+(?:mod[ \t]+)?'([^']+)'""", OPT)
    // ModResolutionException: Mod iris requires version 0.5.0 of sodium, which is missing.
    private val NOQUOTE_MISSING = Regex(
        """Mod[ \t]+([^\s']+)[ \t]+requires[ \t]+(?:(?:any[ \t]+)?version[ \t]+(\S+)[ \t]+of[ \t]+)?(?:mod[ \t]+)?([^\s',]+),[ \t]*which[ \t]+is[ \t]+missing""",
        OPT
    )

    // ---- Forge / NeoForge --------------------------------------------------------------
    private val FORGE_MODID = Regex(
        """Mod ID:[ \t]*'([^']+)',[ \t]*Requested by:[ \t]*'([^']+)',[ \t]*Expected range:[ \t]*'([^']*)',[ \t]*Actual version:[ \t]*'([^']*)'""",
        OPT
    )
    private val NEOFORGE_21 = Regex(
        """Mod[ \t]+(\S+)[ \t]+requires[ \t]+(\S+)[ \t]+(\S+)[ \t]+or[ \t]+above[ \t]*[\r\n]+[ \t]*Currently,[ \t]+\S+[ \t]+is[ \t]+(not installed|version[ \t]+(\S+))""",
        OPT
    )
    private val FORGE_OLD = Regex("""Mod[ \t]+(\S+)[ \t]+\(([^)]+)\)[ \t]+requires[ \t]+\[([\w.-]+)(?:@([^\]]*))?\]""", OPT)

    // ---- Renderer / GPU ----------------------------------------------------------------
    private val RENDERER_PATTERNS: List<Pair<Regex, (MatchResult) -> String>> = listOf(
        Regex("""GLFW error[ \t]+(\d+)""", OPT) to { m -> "GLFW error ${m.groupValues[1]}" },
        Regex("""\b(EGL_(?:BAD|NOT)_[A-Z_]+)""") to { m -> m.groupValues[1] },
        Regex("""(?:Vulkan|Zink)[^\n]{0,40}(?:initiali[sz]ation|init)[^\n]{0,20}fail""", OPT) to { _ -> "Vulkan/Zink" },
        Regex("""UnsatisfiedLinkError[^\n]*(?:lwjgl|glfw|openal|gl4es|ltw|zink|libEGL|libGL)""", OPT) to { _ -> "LWJGL native" },
        Regex("""Failed to locate library:[ \t]*(\S*(?:lwjgl|glfw|gl4es|ltw|zink)\S*)""", OPT) to { m -> m.groupValues[1] },
        Regex("""Pixel format not accelerated|GLX: Failed to create context|Failed to create OpenGL context""", OPT) to { _ -> "OpenGL context" },
    )

    // ---- Memory / Java -----------------------------------------------------------------
    private val OOM = Regex(
        """OutOfMemoryError:?[ \t]*(Java heap space|Metaspace|GC overhead limit exceeded|[Uu]nable to create (?:new )?native thread|Direct buffer memory|Compressed class space)?"""
    )
    private val HEAP_RESERVE = Regex("""Could not reserve enough space for (?:object|\d+KB object) heap""", OPT)
    private val UNSUPPORTED_CLASS = Regex(
        """UnsupportedClassVersionError:[^\n]*?class file version (\d+)\.\d+[^\n]*?up to (\d+)\.\d+""", OPT
    )
    private val REQUIRES_JAVA = Regex("""(?:requires|needs|require)[ \t]+(?:at least[ \t]+)?Java[ \t]+(\d+)""", OPT)

    // ---- General resolution error ------------------------------------------------------
    private val GENERAL_RESOLUTION = Regex(
        """(?:ModResolutionException|IncompatibleModsException|FormattedException|ModLoadingException)[:\s]+([^\n]{3,200})""", OPT
    )
    private val INCOMPATIBLE_SET = Regex("""(Incompatible mod set!|Some of your mods are incompatible with the game or each other!)""", OPT)

    private val SYSTEM_IDS = setOf(
        "minecraft", "fabricloader", "fabric-loader", "quilt_loader", "quilt-loader",
        "forge", "neoforge", "fml", "javafml", "lowcodefml", "mixinextras_internal"
    )
    private val VERSION_TOKEN = Regex("""\d[\w.+-]*""")

    // =====================================================================================
    // Log reading
    // =====================================================================================

    /** Reads the tail of a file (at most [MAX_READ_BYTES]) so huge logs do not exhaust memory. */
    private fun readTail(file: File): String = try {
        RandomAccessFile(file, "r").use { raf ->
            val len = raf.length()
            val start = (len - MAX_READ_BYTES).coerceAtLeast(0)
            raf.seek(start)
            val buf = ByteArray((len - start).toInt())
            raf.readFully(buf)
            String(buf, Charsets.UTF_8)
        }
    } catch (_: Exception) {
        ""
    }

    /** Combines the launcher log, `logs/latest.log` and the newest crash report. */
    fun readLogs(input: CrashInput): String {
        val parts = LinkedHashMap<String, String>()
        fun add(f: File?) {
            if (f != null && f.isFile && !parts.containsKey(f.absolutePath)) parts[f.absolutePath] = readTail(f)
        }
        add(input.launcherLog)
        val home = input.gameHome
        if (home != null) {
            add(File(home, "logs/latest.log"))
            val reports = File(home, "crash-reports")
            val newest = reports.listFiles { f -> f.isFile && f.extension.equals("txt", true) }
                ?.filter { System.currentTimeMillis() - it.lastModified() <= CRASH_REPORT_MAX_AGE_MS }
                ?.maxByOrNull { it.lastModified() }
            add(newest)
        }
        return parts.values.joinToString("\n")
    }

    // =====================================================================================
    // Parser
    // =====================================================================================

    private fun clean(s: String?) = s.orEmpty().trim().trim('\'', '"', '`').trim()

    /** Extracts a version number from ranges such as "0.5.8+", "[0.5.8,)" or "version 0.5.8 or later". Null for "any". */
    internal fun extractVersion(range: String?): String? {
        if (range.isNullOrBlank()) return null
        if (range.trim().startsWith("any", true)) return null
        val token = VERSION_TOKEN.find(range)?.value ?: return null
        return token.trimEnd('.', '+', '-', '!', ',')
    }

    private fun slugOf(id: String?, name: String): String {
        val raw = clean(id).ifBlank { name }.lowercase().replace(' ', '-')
        // Submodul Fabric API (fabric-networking-api-v1, fabric-resource-loader-v0, ...) -> proyek Fabric API
        if (raw != "fabric-api" && raw.startsWith("fabric-") && (Regex("-v\\d+$").containsMatchIn(raw) || "-api-" in raw || raw == "fabric-api-base")) {
            return "fabric-api"
        }
        return when (raw) {
            "fabric" -> "fabric-api"
            else -> raw
        }
    }

    /** Pure parser (no Android dependencies) so it is easy to unit test. */
    fun parse(log: String, exitCode: Int): List<CrashReason> {
        val specific = LinkedHashMap<String, CrashReason>()

        fun addDep(requester: String, targetName: String, targetId: String?, range: String?, installed: String?) {
            val tid = clean(targetId).ifBlank { clean(targetName) }.lowercase()
            val req = clean(requester)
            if (tid == "java") {
                specific["java"] = CrashReason.JavaMismatch(extractVersion(range))
                return
            }
            if (tid in SYSTEM_IDS) {
                specific["sys:$req:$tid"] = CrashReason.ModResolution("$req -> $tid ${range.orEmpty()}".trim())
                return
            }
            val slug = slugOf(targetId, clean(targetName))
            val name = clean(targetName).ifBlank { slug }
            val wanted = extractVersion(range)
            val key = "dep:${req.lowercase()}:$slug"
            if (installed != null && !installed.contains("MISSING", true) && wanted != null) {
                specific[key] = CrashReason.WrongVersion(req, name, slug, wanted, clean(installed))
            } else if (!specific.containsKey(key)) {
                specific[key] = CrashReason.MissingDependency(req, name, slug, wanted)
            }
        }

        for (m in FABRIC_BASE.findAll(log)) {
            val tail = m.groupValues[6]
            val range = m.groupValues[3]
            when {
                tail.contains("which is missing", true) ->
                    addDep(m.groupValues[1], m.groupValues[4], m.groupValues[5], range, null)
                tail.startsWith("but", true) -> {
                    val installed = VERSION_TOKEN.find(tail.removePrefix("but"))?.value?.trimEnd('.', '!', ',')
                    if (installed != null) addDep(m.groupValues[1], m.groupValues[4], m.groupValues[5], range, installed)
                }
            }
        }
        for (m in FABRIC_UNQUOTED.findAll(log)) {
            val tail = m.groupValues[5]
            val range = m.groupValues[3]
            when {
                tail.contains("which is missing", true) ->
                    addDep(m.groupValues[1], m.groupValues[4], m.groupValues[4], range, null)
                tail.startsWith("but", true) -> {
                    val installed = VERSION_TOKEN.find(tail.removePrefix("but"))?.value?.trimEnd('.', '!', ',')
                    if (installed != null) addDep(m.groupValues[1], m.groupValues[4], m.groupValues[4], range, installed)
                }
            }
        }
        for (m in NOQUOTE_MISSING.findAll(log)) {
            val req = clean(m.groupValues[1])
            val tgt = clean(m.groupValues[3])
            if (specific.keys.none { it.startsWith("dep:${req.lowercase()}:") && it.endsWith(":${slugOf(tgt, tgt)}") }) {
                addDep(req, tgt, tgt, m.groupValues[2].ifBlank { null }, null)
            }
        }
        for (m in SIMPLE_REQ.findAll(log)) {
            val req = clean(m.groupValues[1])
            val tgt = clean(m.groupValues[2])
            if (specific.keys.none { it.startsWith("dep:${req.lowercase()}:") && it.endsWith(":${slugOf(tgt, tgt)}") }) {
                addDep(req, tgt, tgt, null, null)
            }
        }
        for (m in FORGE_MODID.findAll(log)) {
            addDep(m.groupValues[2], m.groupValues[1], m.groupValues[1], m.groupValues[3], m.groupValues[4].ifBlank { "[MISSING]" })
        }
        for (m in NEOFORGE_21.findAll(log)) {
            val installed = m.groups[5]?.value
            addDep(m.groupValues[1], m.groupValues[2], m.groupValues[2], m.groupValues[3], installed ?: "[MISSING]")
        }
        for (m in FORGE_OLD.findAll(log)) {
            addDep(m.groupValues[1], m.groupValues[3], m.groupValues[3], m.groupValues[4].ifBlank { null }, null)
        }

        // Fabric/Quilt "potential solution" lines: used when no "requires ..." message was found
        fun hasDepFor(slug: String) = specific.keys.any { it.startsWith("dep:") && it.endsWith(":$slug") }
        for (m in REPLACE_LINE.findAll(log)) {
            val slug = slugOf(m.groupValues[2], m.groupValues[1])
            if (!hasDepFor(slug)) addDep("", m.groupValues[1], m.groupValues[2], m.groupValues[4], m.groupValues[3])
        }
        for (m in INSTALL_LINE.findAll(log)) {
            val id = m.groupValues[2].ifBlank { m.groupValues[3] }
            val name = m.groupValues[1].ifBlank { id }
            val slug = slugOf(id, name)
            if (!hasDepFor(slug)) addDep("", name, id, m.groupValues[5].ifBlank { null }, null)
        }

        // Java
        UNSUPPORTED_CLASS.find(log)?.let { m ->
            val required = m.groupValues[1].toIntOrNull()?.minus(44)?.toString()
            specific["java"] = CrashReason.JavaMismatch(required)
        }
        if ("java" !in specific) {
            REQUIRES_JAVA.find(log)?.let { specific["java"] = CrashReason.JavaMismatch(it.groupValues[1]) }
        }

        // Memory
        OOM.find(log)?.let { m ->
            specific["oom"] = CrashReason.OutOfMemory(m.groupValues[1].ifBlank { "heap" })
        } ?: HEAP_RESERVE.find(log)?.let {
            specific["oom"] = CrashReason.OutOfMemory("heap reserve")
        } ?: run {
            if (exitCode == 137) specific["oom"] = CrashReason.OutOfMemory("OOM killer (137)")
        }

        // Renderer
        for ((regex, label) in RENDERER_PATTERNS) {
            val m = regex.find(log) ?: continue
            specific["renderer"] = CrashReason.RendererError(label(m))
            break
        }

        // General
        if (specific.keys.none { it.startsWith("dep:") || it == "java" || it.startsWith("sys:") }) {
            val detail = GENERAL_RESOLUTION.find(log)?.groupValues?.get(1)?.trim()
                ?: INCOMPATIBLE_SET.find(log)?.groupValues?.get(1)
            if (detail != null && "OutOfMemory" !in detail) specific["resolution"] = CrashReason.ModResolution(detail)
        }

        // Several mods can request the same mod: merge them into one report per target mod
        // (wrong-version first, then the highest requested version) so there is a single download button.
        fun slugOfReason(r: CrashReason) = when (r) {
            is CrashReason.MissingDependency -> r.requiredSlug
            is CrashReason.WrongVersion -> r.requiredSlug
            else -> null
        }
        fun versionOfReason(r: CrashReason) = when (r) {
            is CrashReason.MissingDependency -> r.versionRange
            is CrashReason.WrongVersion -> r.requiredVersion
            else -> null
        }
        val merged = LinkedHashMap<String, CrashReason>()
        val others = mutableListOf<CrashReason>()
        for (reason in specific.values) {
            val slug = slugOfReason(reason)
            if (slug == null) { others += reason; continue }
            val old = merged[slug]
            val better = when {
                old == null -> true
                old is CrashReason.WrongVersion && reason is CrashReason.MissingDependency -> false
                old is CrashReason.MissingDependency && reason is CrashReason.WrongVersion -> true
                else -> compareVer(versionOfReason(reason), versionOfReason(old)) > 0
            }
            if (better) merged[slug] = reason
        }
        specific.clear()
        merged.values.forEachIndexed { i, r -> specific["m$i"] = r }
        others.forEachIndexed { i, r -> specific["o$i"] = r }

        val ordered = specific.values.sortedBy {
            when (it) {
                is CrashReason.WrongVersion -> 0
                is CrashReason.MissingDependency -> 1
                is CrashReason.JavaMismatch -> 2
                is CrashReason.OutOfMemory -> 3
                is CrashReason.RendererError -> 4
                is CrashReason.ModResolution -> 5
                is CrashReason.Unknown -> 6
            }
        }
        return ordered.ifEmpty { listOf(CrashReason.Unknown(exitCode)) }
    }

    private fun compareVer(a: String?, b: String?): Int = when {
        a == null && b == null -> 0
        a == null -> -1
        b == null -> 1
        else -> ModrinthFixer.compareVersions(a, b)
    }

    // =====================================================================================
    // Localized report building (strings.xml follows the launcher locale)
    // =====================================================================================

    fun analyze(context: Context, input: CrashInput): List<CrashReport> {
        val log = readLogs(input)
        return parse(log, input.exitCode).map { toReport(context, it) }
    }

    fun toReport(context: Context, reason: CrashReason): CrashReport = when (reason) {
        is CrashReason.MissingDependency -> {
            val desc = when {
                reason.requester.isBlank() && reason.versionRange != null ->
                    context.getString(R.string.crash_report_desc_missing_dep_anon_version, reason.requiredName, reason.versionRange)
                reason.requester.isBlank() ->
                    context.getString(R.string.crash_report_desc_missing_dep_anon, reason.requiredName)
                reason.versionRange != null ->
                    context.getString(R.string.crash_report_desc_missing_dep_version, reason.requester, reason.requiredName, reason.versionRange)
                else ->
                    context.getString(R.string.crash_report_desc_missing_dep, reason.requester, reason.requiredName)
            }
            CrashReport(
                R.string.crash_report_title_missing_dep, desc,
                SuggestedMod(reason.requiredSlug, reason.requiredName, reason.versionRange, replaceInstalled = false),
                context.getString(R.string.crash_report_suggest_missing_dep, reason.requiredName),
                reason
            )
        }
        is CrashReason.WrongVersion -> CrashReport(
            R.string.crash_report_title_wrong_version,
            if (reason.requester.isBlank()) {
                context.getString(R.string.crash_report_desc_wrong_version_anon, reason.requiredName, reason.requiredVersion, reason.installedVersion)
            } else {
                context.getString(R.string.crash_report_desc_wrong_version, reason.requester, reason.requiredName, reason.requiredVersion, reason.installedVersion)
            },
            SuggestedMod(reason.requiredSlug, reason.requiredName, reason.requiredVersion, replaceInstalled = true),
            context.getString(R.string.crash_report_suggest_wrong_version, reason.requiredName, reason.requiredVersion),
            reason
        )
        is CrashReason.RendererError -> CrashReport(
            R.string.crash_report_title_renderer,
            context.getString(R.string.crash_report_desc_renderer, reason.detail),
            null,
            context.getString(R.string.crash_report_suggest_renderer),
            reason,
            openRendererSettings = true
        )
        is CrashReason.OutOfMemory -> CrashReport(
            R.string.crash_report_title_oom,
            context.getString(R.string.crash_report_desc_oom, reason.detail),
            null,
            context.getString(R.string.crash_report_suggest_oom),
            reason
        )
        is CrashReason.JavaMismatch -> CrashReport(
            R.string.crash_report_title_java,
            context.getString(R.string.crash_report_desc_java, reason.requiredJava?.let { "Java $it" } ?: "?"),
            null,
            context.getString(R.string.crash_report_suggest_java, reason.requiredJava ?: "?"),
            reason
        )
        is CrashReason.ModResolution -> CrashReport(
            R.string.crash_report_title_mod_resolution,
            context.getString(R.string.crash_report_desc_mod_resolution, reason.detail),
            null,
            context.getString(R.string.crash_report_suggest_mod_resolution),
            reason
        )
        is CrashReason.Unknown -> CrashReport(
            R.string.crash_report_title_unknown,
            context.getString(R.string.crash_report_desc_unknown, reason.exitCode.toString()),
            null,
            context.getString(R.string.crash_report_suggest_unknown),
            reason
        )
    }
}
