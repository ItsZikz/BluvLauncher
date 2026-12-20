/*
 * Zalith Launcher 2
 * Copyright (C) 2025 MovTery <movtery228@qq.com> and contributors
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


package com.zikz.bluvlauncher.game.renderer

import android.content.Context
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.GLES20
import android.os.Build
import com.zikz.bluvlauncher.game.renderer.renderers.GL4ESRenderer
import com.zikz.bluvlauncher.game.renderer.renderers.KopperZinkRenderer
import com.zikz.bluvlauncher.game.renderer.renderers.NGGL4ESRenderer
import com.zikz.bluvlauncher.utils.device.checkVulkanSupport
import com.zikz.bluvlauncher.utils.logging.Logger
import com.zikz.bluvlauncher.utils.platform.getTotalMemory

private const val TAG = "AutoRenderer"

/** Identifier stored in the renderer setting when the launcher should choose the renderer itself. */
const val AUTO_RENDERER_ID = "auto"

/**
 * Pseudo renderer shown in the renderer list as "Automatic". It is never added to [Renderers] and never launched:
 * [Renderers.setCurrentRenderer] replaces it with the result of [pick].
 *
 * Choice (conservative, only built-in renderers):
 * - GPU without OpenGL ES 3: GL4ES.
 * - Adreno 6xx or newer with hardware Vulkan, Android 10+ and at least 6 GB RAM: Kopper Zink (Turnip).
 * - Everything else: Krypton Wrapper, the most compatible renderer (no Minecraft version limit).
 */
object AutoRenderer : RendererInterface {
    override fun getRendererId(): String = AUTO_RENDERER_ID
    override fun getUniqueIdentifier(): String = AUTO_RENDERER_ID
    override fun getRendererName(): String = "Automatic"
    override fun getRendererEnv(): Lazy<Map<String, String>> = lazy { emptyMap() }
    override fun getDlopenLibrary(): Lazy<List<String>> = lazy { emptyList() }
    override fun getRendererLibrary(): String = ""

    private class DeviceProfile(
        val glEsMajor: Int,
        val adrenoModel: Int,
        val hasVulkan: Boolean,
        val totalRamMb: Long
    )

    @Volatile private var appContext: Context? = null
    @Volatile private var profile: DeviceProfile? = null

    /** Must be called once with a context before [pick] can use Vulkan and RAM information. */
    fun setup(context: Context) {
        appContext = context.applicationContext
    }

    fun isAuto(id: String?): Boolean = id.isNullOrBlank() || id == AUTO_RENDERER_ID

    /** Returns a real renderer from [renderers]; falls back to the first one if nothing matches. */
    fun pick(renderers: List<RendererInterface>): RendererInterface {
        fun find(id: String) = renderers.find { it.getUniqueIdentifier() == id }
        val krypton = find(NGGL4ESRenderer.getUniqueIdentifier())
        val p = runCatching { getProfile() }.onFailure {
            Logger.warning(TAG, "Device detection failed, using the default renderer", it)
        }.getOrNull()

        val chosen = when {
            p == null -> krypton
            p.glEsMajor in 1..2 -> find(GL4ESRenderer.getUniqueIdentifier()) ?: krypton
            p.adrenoModel >= 600 && p.hasVulkan &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && p.totalRamMb >= 6000 ->
                find(KopperZinkRenderer.getUniqueIdentifier()) ?: krypton
            else -> krypton
        } ?: renderers[0]
        return chosen
    }

    private fun getProfile(): DeviceProfile {
        profile?.let { return it }
        return synchronized(this) {
            profile ?: detect().also { profile = it }
        }
    }

    private fun detect(): DeviceProfile {
        val ctx = appContext
        val (rendererString, glVersion) = queryGl()
        val adreno = Regex("adreno\\D*(\\d{3})", RegexOption.IGNORE_CASE)
            .find(rendererString)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        //reqGlEsVersion is the highest ES version the device supports (an ES2 context may report less)
        val esMajor = ctx?.let {
            runCatching {
                val am = it.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
                am.deviceConfigurationInfo.reqGlEsVersion ushr 16
            }.getOrNull()
        } ?: Regex("OpenGL ES (\\d+)").find(glVersion)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        val vulkan = ctx?.let { runCatching { checkVulkanSupport(it.packageManager) }.getOrDefault(false) } ?: false
        val ramMb = ctx?.let { runCatching { getTotalMemory(it) / (1024L * 1024L) }.getOrDefault(0L) } ?: 0L
        Logger.info(TAG, "GPU=\"$rendererString\" $glVersion vulkan=$vulkan ram=${ramMb}MB")
        return DeviceProfile(esMajor, adreno, vulkan, ramMb)
    }

    /** Reads GL_RENDERER and GL_VERSION from a temporary EGL context. Returns empty strings on failure. */
    private fun queryGl(): Pair<String, String> {
        val display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
        if (display == EGL14.EGL_NO_DISPLAY) return "" to ""
        if (!EGL14.eglInitialize(display, null, 0, null, 0)) return "" to ""
        var context = EGL14.EGL_NO_CONTEXT
        try {
            val configs = arrayOfNulls<EGLConfig>(1)
            val count = IntArray(1)
            val ok = EGL14.eglChooseConfig(
                display,
                intArrayOf(EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT, EGL14.EGL_NONE),
                0, configs, 0, 1, count, 0
            )
            val config = configs[0]
            if (!ok || count[0] == 0 || config == null) return "" to ""
            context = EGL14.eglCreateContext(
                display, config, EGL14.EGL_NO_CONTEXT,
                intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE), 0
            )
            if (context == EGL14.EGL_NO_CONTEXT) return "" to ""
            if (!EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, context)) return "" to ""
            return (GLES20.glGetString(GLES20.GL_RENDERER) ?: "") to (GLES20.glGetString(GLES20.GL_VERSION) ?: "")
        } finally {
            EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
            if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context)
            EGL14.eglTerminate(display)
        }
    }
}
