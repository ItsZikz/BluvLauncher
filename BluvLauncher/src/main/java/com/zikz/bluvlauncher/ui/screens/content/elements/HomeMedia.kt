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

package com.zikz.bluvlauncher.ui.screens.content.elements

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.zikz.bluvlauncher.R
import com.zikz.bluvlauncher.context.copyLocalFile
import com.zikz.bluvlauncher.contract.MediaPickerContract
import com.zikz.bluvlauncher.path.PathManager
import com.zikz.bluvlauncher.ui.components.VideoPlayer
import com.zikz.bluvlauncher.utils.image.isImageFile
import com.zikz.bluvlauncher.utils.video.isVideoFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

/** Home page slots that can hold a user photo / GIF / video. */
enum class HomeMediaSlot(val key: String) {
    HERO("hero"),
    VERSION("version"),
    PANEL("panel")
}

/** How the media is fitted into its slot. */
enum class HomeMediaScale(val key: String) {
    /** Fills the slot and crops the overflow (no distortion, no empty margins). */
    FILL("fill"),
    /** Shows the whole picture, possibly with empty margins. */
    FIT("fit"),
    /** Stretches the picture to exactly the slot's shape (may distort). */
    STRETCH("stretch")
}

/** Per-slot display settings. [opacity] is 0.1..1. */
data class HomeMediaConfig(
    val opacity: Float = 1f,
    val scale: HomeMediaScale = HomeMediaScale.FILL
)

/**
 * Stores one photo, GIF or video per [HomeMediaSlot] inside the launcher's private storage.
 * The file name suffix (`.image` / `.video`) records what the file is, so rendering never has to probe it.
 */
object HomeMedia {
    /** Bumped on every change so composables re-read the slot. */
    var version by mutableIntStateOf(0)
        private set

    class Entry(val file: File, val isVideo: Boolean)

    private fun dir(): File = File(PathManager.DIR_BACKGROUND, "home_media")

    private fun configFile(slot: HomeMediaSlot) = File(dir(), "${slot.key}.cfg")

    private fun readConfig(slot: HomeMediaSlot): HomeMediaConfig {
        return try {
            val file = configFile(slot)
            if (!file.isFile) return HomeMediaConfig()
            val values = file.readLines().mapNotNull { line ->
                val index = line.indexOf('=')
                if (index <= 0) null else line.substring(0, index).trim() to line.substring(index + 1).trim()
            }.toMap()
            HomeMediaConfig(
                opacity = (values["opacity"]?.toFloatOrNull() ?: 1f).coerceIn(0.1f, 1f),
                scale = HomeMediaScale.entries.firstOrNull { it.key == values["scale"] } ?: HomeMediaScale.FILL
            )
        } catch (_: Exception) {
            HomeMediaConfig()
        }
    }

    /** Observable by composables: any change recomposes whoever reads it. */
    private val configs = mutableStateMapOf<HomeMediaSlot, HomeMediaConfig>()

    init {
        //loaded once, when the object is first touched (PathManager is already initialized by then)
        HomeMediaSlot.entries.forEach { configs[it] = readConfig(it) }
    }

    fun getConfig(slot: HomeMediaSlot): HomeMediaConfig = configs[slot] ?: HomeMediaConfig()

    /**
     * Updates the slot's display settings. With [persist] = false only the in-memory value changes
     * (used while dragging the opacity slider so the preview is live without writing files).
     */
    fun setConfig(slot: HomeMediaSlot, config: HomeMediaConfig, persist: Boolean = true) {
        configs[slot] = config
        if (!persist) return
        try {
            val folder = dir()
            if (!folder.exists()) folder.mkdirs()
            configFile(slot).writeText("opacity=${config.opacity}\nscale=${config.scale.key}\n")
        } catch (_: Exception) {
            //settings are cosmetic; keep the in-memory value
        }
    }

    private fun imageFile(slot: HomeMediaSlot) = File(dir(), "${slot.key}.image")
    private fun videoFile(slot: HomeMediaSlot) = File(dir(), "${slot.key}.video")

    fun get(slot: HomeMediaSlot): Entry? {
        val video = videoFile(slot)
        if (video.isFile && video.length() > 0) return Entry(video, true)
        val image = imageFile(slot)
        if (image.isFile && image.length() > 0) return Entry(image, false)
        return null
    }

    fun clear(slot: HomeMediaSlot) {
        imageFile(slot).delete()
        videoFile(slot).delete()
        configFile(slot).delete()
        configs[slot] = HomeMediaConfig()
        version++
    }

    /** Copies [uri] into the slot. Throws if the selected file is neither an image nor a video. */
    suspend fun import(context: Context, slot: HomeMediaSlot, uri: Uri) {
        withContext(Dispatchers.IO) {
            val folder = dir()
            if (!folder.exists() && !folder.mkdirs()) error("Cannot create ${folder.absolutePath}")
            val temp = File(folder, "${slot.key}.tmp")
            try {
                temp.delete()
                context.copyLocalFile(uri, temp)
                val isImage = temp.isImageFile()
                val isVideo = !isImage && temp.isVideoFile()
                if (!isImage && !isVideo) error("The selected file is not an image or a video!")
                val target = if (isVideo) videoFile(slot) else imageFile(slot)
                imageFile(slot).delete()
                videoFile(slot).delete()
                if (!temp.renameTo(target)) {
                    temp.copyTo(target, overwrite = true)
                }
            } finally {
                temp.delete()
            }
        }
        version++
    }
}

/**
 * Fills its parent with the slot's photo/GIF/video, honouring the slot's opacity and scale mode.
 * Draws nothing if the slot is empty.
 */
@Composable
fun HomeMediaFill(slot: HomeMediaSlot, modifier: Modifier = Modifier.fillMaxSize()) {
    val entry = remember(slot, HomeMedia.version) { HomeMedia.get(slot) } ?: return
    val config = HomeMedia.getConfig(slot)
    val context = LocalContext.current
    val shown = modifier.alpha(config.opacity)
    if (entry.isVideo) {
        //the player view reads its resize mode only when created, so a new mode needs a new view
        key(config.scale) {
            VideoPlayer(
                videoUri = Uri.fromFile(entry.file),
                modifier = shown,
                resizeMode = when (config.scale) {
                    HomeMediaScale.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    HomeMediaScale.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    HomeMediaScale.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                },
                refreshTrigger = HomeMedia.version
            )
        }
    } else {
        val request = remember(entry.file, HomeMedia.version) {
            ImageRequest.Builder(context)
                .data(entry.file)
                .build()
        }
        AsyncImage(
            model = request,
            contentDescription = null,
            modifier = shown,
            contentScale = when (config.scale) {
                HomeMediaScale.FILL -> ContentScale.Crop
                HomeMediaScale.FIT -> ContentScale.Fit
                HomeMediaScale.STRETCH -> ContentScale.FillBounds
            }
        )
    }
}

/**
 * Small dialog to add / replace / remove the slot's media.
 * Pass [onDismiss] to close it; errors are reported through [onError].
 */
@Composable
fun HomeMediaDialog(
    slot: HomeMediaSlot,
    onDismiss: () -> Unit,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hasMedia = remember(slot, HomeMedia.version) { HomeMedia.get(slot) != null }
    val picker = rememberLauncherForActivityResult(
        contract = MediaPickerContract(allowImages = true, allowVideos = true, allowMultiple = false)
    ) { result ->
        val uri = result?.firstOrNull()
        if (uri != null) {
            scope.launch {
                try {
                    HomeMedia.import(context, slot, uri)
                    onDismiss()
                } catch (e: Exception) {
                    onError(e.message ?: e.toString())
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.home_media_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.home_media_summary))
                if (hasMedia) {
                    val config = HomeMedia.getConfig(slot)
                    var opacity by remember(slot) { mutableFloatStateOf(config.opacity) }
                    Text(
                        text = stringResource(R.string.home_media_opacity, (opacity * 100).roundToInt()),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Slider(
                        value = opacity,
                        onValueChange = {
                            opacity = it
                            HomeMedia.setConfig(slot, HomeMedia.getConfig(slot).copy(opacity = it), persist = false)
                        },
                        onValueChangeFinished = {
                            HomeMedia.setConfig(slot, HomeMedia.getConfig(slot).copy(opacity = opacity))
                        },
                        valueRange = 0.1f..1f
                    )
                    Text(
                        text = stringResource(R.string.home_media_scale),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HomeMediaScale.entries.forEach { scale ->
                            FilterChip(
                                selected = config.scale == scale,
                                onClick = { HomeMedia.setConfig(slot, HomeMedia.getConfig(slot).copy(scale = scale)) },
                                label = {
                                    Text(
                                        stringResource(
                                            when (scale) {
                                                HomeMediaScale.FILL -> R.string.home_media_scale_fill
                                                HomeMediaScale.FIT -> R.string.home_media_scale_fit
                                                HomeMediaScale.STRETCH -> R.string.home_media_scale_stretch
                                            }
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row {
                if (hasMedia) {
                    TextButton(onClick = {
                        HomeMedia.clear(slot)
                        onDismiss()
                    }) { Text(stringResource(R.string.home_media_remove)) }
                }
                TextButton(onClick = { picker.launch(Unit) }) {
                    Text(stringResource(R.string.home_media_choose))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.generic_cancel)) }
        }
    )
}
