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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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

/** Home page slots that can hold a user photo / GIF / video. */
enum class HomeMediaSlot(val key: String) {
    HERO("hero"),
    PANEL("panel")
}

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

/** Fills its parent with the slot's photo/GIF/video; draws nothing if the slot is empty. */
@Composable
fun HomeMediaFill(slot: HomeMediaSlot, modifier: Modifier = Modifier.fillMaxSize()) {
    val entry = remember(slot, HomeMedia.version) { HomeMedia.get(slot) } ?: return
    val context = LocalContext.current
    if (entry.isVideo) {
        VideoPlayer(
            videoUri = Uri.fromFile(entry.file),
            modifier = modifier,
            refreshTrigger = HomeMedia.version
        )
    } else {
        val request = remember(entry.file, HomeMedia.version) {
            ImageRequest.Builder(context)
                .data(entry.file)
                .build()
        }
        AsyncImage(
            model = request,
            contentDescription = null,
            modifier = modifier,
            contentScale = ContentScale.Crop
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
        text = { Text(stringResource(R.string.home_media_summary)) },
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
